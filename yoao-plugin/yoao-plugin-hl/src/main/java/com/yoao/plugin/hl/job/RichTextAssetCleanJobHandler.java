package com.yoao.plugin.hl.job;

import com.yoao.boot.scheduler.handler.JobExecutionContext;
import com.yoao.boot.scheduler.handler.JobHandler;
import com.yoao.boot.scheduler.handler.JobParameterDefinition;
import com.yoao.boot.scheduler.handler.JobParameterSchema;
import com.yoao.plugin.hl.service.title.RichTextAssetCleanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 富文本图片清理定时任务。
 *
 * 默认参数：
 * {"tempTtlMinutes":1440,"orphanRetainDays":30,"batchSize":500}
 */
@Slf4j
@Component
public class RichTextAssetCleanJobHandler implements JobHandler {

    public static final String JOB_KEY = "title.rich-text-asset-clean";

    @Autowired
    private RichTextAssetCleanService richTextAssetCleanService;

    @Override
    public String jobKey() {
        return JOB_KEY;
    }

    @Override
    public String displayName() {
        return "清理富文本图片";
    }

    @Override
    public JobParameterSchema parameterSchema() {
        JobParameterSchema schema = JobParameterSchema.empty();
        schema.setDisplayName("清理富文本图片");
        schema.setDescription("清理超期临时图片和长期无引用的正式图片");
        schema.getFields().add(JobParameterDefinition.create(
                "tempTtlMinutes", "临时图片TTL(分钟)", "NUMBER", false));
        schema.getFields().add(JobParameterDefinition.create(
                "orphanRetainDays", "正式孤儿保留天数", "NUMBER", false));
        schema.getFields().add(JobParameterDefinition.create(
                "batchSize", "单批处理数量", "NUMBER", false));
        return schema;
    }

    @Override
    public void execute(JobExecutionContext context) {
        Map<String, Object> result = richTextAssetCleanService.clean(context == null ? null : context.getParams());
        log.info("富文本图片清理完成，jobKey={}, result={}", JOB_KEY, result);
    }
}
