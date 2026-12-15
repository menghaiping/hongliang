-- 注册富文本图片清理任务
-- 默认每天凌晨 03:00 执行
-- 参数：临时图片 24 小时过期；正式孤儿图片保留 30 天；每批最多 500 条

INSERT INTO public.sys_job (
    id, job_key, job_name, cron_expression, params, status,
    allow_concurrent, remark, create_time, update_time, create_by, update_by, deleted
)
SELECT nextval(pg_get_serial_sequence('public.sys_job', 'id')),
       'title.rich-text-asset-clean',
       '清理富文本图片',
       '0 0 3 * * ?',
       '{"tempTtlMinutes":1440,"orphanRetainDays":30,"batchSize":500}',
       1,
       0,
       '清理超期临时图片和长期无引用的正式图片',
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP,
       1,
       1,
       0
WHERE NOT EXISTS (
    SELECT 1 FROM public.sys_job WHERE job_key = 'title.rich-text-asset-clean'
);

-- 已有任务同步改为 24 小时 TEMP TTL，保留其它参数不动
UPDATE public.sys_job
SET params = '{"tempTtlMinutes":1440,"orphanRetainDays":30,"batchSize":500}',
    update_time = CURRENT_TIMESTAMP
WHERE job_key = 'title.rich-text-asset-clean'
  AND deleted = 0;
