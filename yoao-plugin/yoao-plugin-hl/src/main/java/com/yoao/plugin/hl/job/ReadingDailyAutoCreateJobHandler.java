package com.yoao.plugin.hl.job;

import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.plugin.hl.service.reading.ReadingDailyDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 每日一读自动创建定时任务
 * 每天凌晨00:01执行，如果当天没有每日一读稿件，则当天是星期几，就查询上周相同星期几的数据作为模板
 */
@Slf4j
@Component
public class ReadingDailyAutoCreateJobHandler implements JobHandler {

    @Autowired
    private ReadingDailyDomainService readingDailyDomainService;

    @Override
    public String jobKey() {
        return "reading.daily.auto-create";
    }

    @Override
    public void execute(JobExecutionContext context) {
        log.info("开始执行每日一读自动创建任务");
        try {
            Boolean result = readingDailyDomainService.autoCreateDailyManuscript();
            if (result) {
                log.info("每日一读自动创建成功");
            } else {
                log.info("每日一读已存在或无可用模板，跳过创建");
            }
        } catch (Exception e) {
            log.error("每日一读自动创建任务执行失败", e);
        }
    }
}
