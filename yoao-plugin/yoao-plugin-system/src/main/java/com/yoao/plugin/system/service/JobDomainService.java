package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.scheduler.core.DynamicJobScheduler;
import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandlerRegistry;
import com.yoao.boot.scheduler.handler.JobParameterSchema;
import com.yoao.plugin.system.dto.JobSaveRequest;
import com.yoao.plugin.system.entity.SystemJob;
import com.yoao.plugin.system.mapper.SystemJobMapper;
import com.yoao.plugin.system.vo.JobView;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 定时任务领域服务，负责任务配置持久化和运行时调度注册。
 */
@Service
public class JobDomainService {

    private static final Logger log = LoggerFactory.getLogger(JobDomainService.class);

    @Autowired
    private SystemJobMapper jobMapper;

    @Autowired
    private DynamicJobScheduler dynamicJobScheduler;

    @Autowired
    private JobHandlerRegistry jobHandlerRegistry;

    private final ConcurrentMap<Long, ReentrantLock> jobLocks = new ConcurrentHashMap<Long, ReentrantLock>();

    public PageResult<JobView> pageJobs(long pageNum, long pageSize, String jobKey, String jobName, Integer status) {
        Page<SystemJob> page = new Page<SystemJob>(pageNum, pageSize);
        Page<SystemJob> result = jobMapper.selectPage(page, new LambdaQueryWrapper<SystemJob>()
            .like(StringUtils.isNotBlank(jobKey), SystemJob::getJobKey, StringUtils.trimToEmpty(jobKey))
            .like(StringUtils.isNotBlank(jobName), SystemJob::getJobName, StringUtils.trimToEmpty(jobName))
            .eq(status != null, SystemJob::getStatus, status)
            .orderByDesc(SystemJob::getId));
        return new PageResult<JobView>(result.getCurrent(), result.getSize(), result.getTotal(), buildViews(result.getRecords()));
    }

    public JobView getView(Long id) {
        return buildViews(Collections.singletonList(requireById(id))).get(0);
    }

    public Map<String, String> supportedHandlers() {
        return jobHandlerRegistry.supportedHandlers();
    }

    public Map<String, JobParameterSchema> supportedHandlerSchemas() {
        return jobHandlerRegistry.supportedHandlerSchemas();
    }

    @Transactional
    public JobView create(JobSaveRequest request) {
        validateJob(request.getJobKey(), request.getCronExpression());
        SystemJob job = new SystemJob();
        apply(job, request);
        jobMapper.insert(job);
        refreshSchedule(job);
        return getView(job.getId());
    }

    @Transactional
    public JobView update(Long id, JobSaveRequest request) {
        SystemJob job = requireById(id);
        validateJob(request.getJobKey(), request.getCronExpression());
        apply(job, request);
        jobMapper.updateById(job);
        refreshSchedule(job);
        return getView(id);
    }

    @Transactional
    public JobView updateCron(Long id, String cronExpression) {
        SystemJob job = requireById(id);
        validateCron(cronExpression);
        job.setCronExpression(StringUtils.trim(cronExpression));
        jobMapper.updateById(job);
        refreshSchedule(job);
        return getView(id);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemJob job = requireById(id);
        job.setStatus(status == null ? 0 : status);
        jobMapper.updateById(job);
        refreshSchedule(job);
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        dynamicJobScheduler.cancel(taskId(id));
        jobLocks.remove(id);
        jobMapper.deleteById(id);
    }

    public void runOnce(Long id) {
        executeJob(id);
    }

    public void loadEnabledJobs() {
        List<SystemJob> jobs = jobMapper.selectList(new LambdaQueryWrapper<SystemJob>()
            .eq(SystemJob::getStatus, 1)
            .orderByAsc(SystemJob::getId));
        for (SystemJob job : jobs) {
            try {
                validateJob(job.getJobKey(), job.getCronExpression());
                refreshSchedule(job);
            } catch (Exception ex) {
                log.warn("定时任务启动注册失败，jobId={}，jobKey={}", job.getId(), job.getJobKey(), ex);
            }
        }
    }

    public void executeJob(Long jobId) {
        SystemJob job = jobMapper.selectById(jobId);
        if (job == null || !Integer.valueOf(1).equals(job.getStatus())) {
            return;
        }
        if (!jobHandlerRegistry.supports(job.getJobKey())) {
            markFailure(jobId, "未注册任务处理器：" + job.getJobKey());
            return;
        }

        ReentrantLock lock = lockFor(jobId);
        boolean locked = false;
        boolean needLock = !Integer.valueOf(1).equals(job.getAllowConcurrent());
        if (needLock) {
            locked = lock.tryLock();
            if (!locked) {
                log.info("定时任务正在执行，本次触发已跳过，jobId={}，jobKey={}", jobId, job.getJobKey());
                return;
            }
        }

        LocalDateTime now = LocalDateTime.now();
        markStarted(jobId, now);
        try {
            jobHandlerRegistry.execute(job.getJobKey(), new JobExecutionContext(jobId, job.getJobKey(), job.getParams(), now));
            markSuccess(jobId, LocalDateTime.now());
        } catch (Exception ex) {
            log.error("定时任务执行异常，jobId={}，jobKey={}", jobId, job.getJobKey(), ex);
            markFailure(jobId, truncate(ex.getMessage(), 500));
        } finally {
            if (needLock && locked) {
                lock.unlock();
            }
        }
    }

    private void refreshSchedule(final SystemJob job) {
        String taskId = taskId(job.getId());
        if (!Integer.valueOf(1).equals(job.getStatus())) {
            dynamicJobScheduler.cancel(taskId);
            return;
        }
        dynamicJobScheduler.reschedule(taskId, job.getCronExpression(), new Runnable() {
            @Override
            public void run() {
                executeJob(job.getId());
            }
        });
    }

    private void validateJob(String jobKey, String cronExpression) {
        if (!jobHandlerRegistry.supports(jobKey)) {
            throw new BizException("error.plugin.system.job-handler-not-found", jobKey);
        }
        validateCron(cronExpression);
    }

    private void validateCron(String cronExpression) {
        try {
            dynamicJobScheduler.validateCron(StringUtils.trim(cronExpression));
        } catch (Exception ex) {
            throw new BizException("error.plugin.system.job-cron-invalid");
        }
    }

    private SystemJob requireById(Long id) {
        SystemJob job = jobMapper.selectById(id);
        if (job == null) {
            throw new BizException("error.plugin.system.job-not-found");
        }
        return job;
    }

    private void apply(SystemJob job, JobSaveRequest request) {
        job.setJobKey(StringUtils.trim(request.getJobKey()));
        job.setJobName(StringUtils.trim(request.getJobName()));
        job.setCronExpression(StringUtils.trim(request.getCronExpression()));
        job.setParams(StringUtils.trimToNull(request.getParams()));
        job.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        job.setAllowConcurrent(request.getAllowConcurrent() == null ? 0 : request.getAllowConcurrent());
        job.setRemark(StringUtils.trimToNull(request.getRemark()));
    }

    private List<JobView> buildViews(List<SystemJob> jobs) {
        List<JobView> views = new ArrayList<JobView>();
        for (SystemJob job : jobs) {
            JobView view = new JobView();
            view.setId(job.getId());
            view.setJobKey(job.getJobKey());
            view.setJobName(job.getJobName());
            view.setCronExpression(job.getCronExpression());
            view.setParams(job.getParams());
            view.setStatus(job.getStatus());
            view.setAllowConcurrent(job.getAllowConcurrent());
            view.setScheduled(dynamicJobScheduler.isScheduled(taskId(job.getId())));
            view.setLastRunTime(job.getLastRunTime());
            view.setLastSuccessTime(job.getLastSuccessTime());
            view.setLastErrorMessage(job.getLastErrorMessage());
            view.setRemark(job.getRemark());
            view.setCreateTime(job.getCreateTime());
            view.setUpdateTime(job.getUpdateTime());
            views.add(view);
        }
        return views;
    }

    private void markStarted(Long jobId, LocalDateTime runTime) {
        jobMapper.update(null, new LambdaUpdateWrapper<SystemJob>()
            .eq(SystemJob::getId, jobId)
            .set(SystemJob::getLastRunTime, runTime));
    }

    private void markSuccess(Long jobId, LocalDateTime successTime) {
        jobMapper.update(null, new LambdaUpdateWrapper<SystemJob>()
            .eq(SystemJob::getId, jobId)
            .set(SystemJob::getLastSuccessTime, successTime)
            .set(SystemJob::getLastErrorMessage, null));
    }

    private void markFailure(Long jobId, String message) {
        jobMapper.update(null, new LambdaUpdateWrapper<SystemJob>()
            .eq(SystemJob::getId, jobId)
            .set(SystemJob::getLastErrorMessage, message));
    }

    private ReentrantLock lockFor(Long jobId) {
        ReentrantLock lock = jobLocks.get(jobId);
        if (lock != null) {
            return lock;
        }
        ReentrantLock newLock = new ReentrantLock();
        ReentrantLock oldLock = jobLocks.putIfAbsent(jobId, newLock);
        return oldLock == null ? newLock : oldLock;
    }

    private String taskId(Long jobId) {
        return "system-job-" + jobId;
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return null;
        }
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }
}
