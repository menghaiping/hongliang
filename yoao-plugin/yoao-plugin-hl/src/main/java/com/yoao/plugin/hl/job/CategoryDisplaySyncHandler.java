package com.yoao.plugin.hl.job;

import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.plugin.hl.service.category.CategoryDisplayServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author cc
 * @description: 每半小时跑一次同步类目数据
 * @date 2026/9/16 14:58
 */
@Component
public class CategoryDisplaySyncHandler implements JobHandler {

    @Autowired
    private CategoryDisplayServiceImpl categoryDisplayService;


    @Override
    public String jobKey() {
        return "category.display.sync";
    }

    @Override
    public void execute(JobExecutionContext context) {
        categoryDisplayService.jobCategoryDisplaySynchronization();
    }
}
