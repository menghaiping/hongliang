package com.yoao.plugin.hl.job;

import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.plugin.hl.service.onlineStudy.OnlineStudyServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author cc
 * @description: 0/5 0 * * * ?,定时上架线上课程
 * @date 2026/9/16 14:58
 */
@Component
public class OnlineStudyShelfJobHandler implements JobHandler {

    @Autowired
    private OnlineStudyServiceImpl studyService;


    @Override
    public String jobKey() {
        return "onlineStudy.auto.shelf";
    }

    @Override
    public void execute(JobExecutionContext context) {
        studyService.jobOnlineStudyOnline(GlobalConstant.Number.ONE_LONG);
    }
}
