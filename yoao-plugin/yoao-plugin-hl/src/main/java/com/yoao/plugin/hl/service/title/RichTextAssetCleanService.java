package com.yoao.plugin.hl.service.title;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.storage.FileStorageService;
import com.yoao.plugin.hl.entity.title.RichTextAssetDO;
import com.yoao.plugin.hl.entity.title.RichTextAssetRefDO;
import com.yoao.plugin.hl.mapper.title.RichTextAssetMapper;
import com.yoao.plugin.hl.mapper.title.RichTextAssetRefMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 富文本图片清理服务。
 *
 * 1. TEMP：预览/临时上传产生的资源，超过 TTL 后清理；
 * 2. NORMAL 孤儿：正式资源但已无任何引用，超过保留期后清理。
 */
@Slf4j
@Service
public class RichTextAssetCleanService {

    private static final int DEFAULT_BATCH_SIZE = 500;
    private static final int DEFAULT_TEMP_TTL_MINUTES = 24 * 60;
    private static final int DEFAULT_ORPHAN_RETAIN_DAYS = 30;

    @Autowired
    private RichTextAssetMapper richTextAssetMapper;
    @Autowired
    private RichTextAssetRefMapper richTextAssetRefMapper;
    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 按任务参数执行清理。
     *
     * 参数示例：
     * {"tempTtlMinutes":1440,"orphanRetainDays":30,"batchSize":500}
     */
    public Map<String, Object> clean(String params) {
        JSONObject json = StringUtils.isBlank(params) ? new JSONObject() : JSON.parseObject(params);
        int tempTtlMinutes = json.getIntValue("tempTtlMinutes");
        if (tempTtlMinutes <= 0) {
            tempTtlMinutes = DEFAULT_TEMP_TTL_MINUTES;
        }
        int orphanRetainDays = json.getIntValue("orphanRetainDays");
        if (orphanRetainDays <= 0) {
            orphanRetainDays = DEFAULT_ORPHAN_RETAIN_DAYS;
        }
        int batchSize = json.getIntValue("batchSize");
        if (batchSize <= 0) {
            batchSize = DEFAULT_BATCH_SIZE;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("tempTtlMinutes", tempTtlMinutes);
        result.put("orphanRetainDays", orphanRetainDays);
        result.put("batchSize", batchSize);
        result.put("tempDeleted", cleanTempAssets(tempTtlMinutes, batchSize));
        result.put("orphanDeleted", cleanOrphanAssets(orphanRetainDays, batchSize));
        return result;
    }

    /**
     * 清理超期临时图片。
     */
    public int cleanTempAssets(int ttlMinutes, int batchSize) {
        LocalDateTime expireTime = LocalDateTime.now().minusMinutes(ttlMinutes);
        List<RichTextAssetDO> assets = richTextAssetMapper.lambdaQuery()
                .eq(RichTextAssetDO::getStatus, "TEMP")
                .lt(RichTextAssetDO::getCreateTime, expireTime)
                .last("limit " + batchSize)
                .list();
        if (CollectionUtils.isEmpty(assets)) {
            return 0;
        }
        int deleted = 0;
        for (RichTextAssetDO asset : assets) {
            RichTextAssetRefDO ref = richTextAssetRefMapper.lambdaQuery()
                    .eq(RichTextAssetRefDO::getAssetId, asset.getId())
                    .last("limit 1")
                    .one();
            if (ref != null) {
                // 已经被引用的 TEMP 资源视为正式资源，避免清理时误删
                long count = richTextAssetRefMapper.lambdaQuery()
                        .eq(RichTextAssetRefDO::getAssetId, asset.getId())
                        .count();
                richTextAssetMapper.lambdaUpdate()
                        .eq(RichTextAssetDO::getId, asset.getId())
                        .set(RichTextAssetDO::getRefCount, (int) count)
                        .set(RichTextAssetDO::getStatus, "NORMAL")
                        .set(RichTextAssetDO::getLastRefTime, LocalDateTime.now())
                        .update();
                continue;
            }
            if (deleteAsset(asset)) {
                deleted++;
            }
        }
        return deleted;
    }

    /**
     * 清理长期无引用的正式图片。
     *
     * 这里二次校验 t_rich_text_asset_ref，避免 ref_count 因历史数据不准确而误删。
     */
    public int cleanOrphanAssets(int retainDays, int batchSize) {
        LocalDateTime expireTime = LocalDateTime.now().minusDays(retainDays);
        List<RichTextAssetDO> assets = richTextAssetMapper.lambdaQuery()
                .eq(RichTextAssetDO::getStatus, "NORMAL")
                .and(w -> w.isNull(RichTextAssetDO::getRefCount).or().le(RichTextAssetDO::getRefCount, 0))
                .lt(RichTextAssetDO::getCreateTime, expireTime)
                .last("limit " + batchSize)
                .list();
        if (CollectionUtils.isEmpty(assets)) {
            return 0;
        }
        int deleted = 0;
        for (RichTextAssetDO asset : assets) {
            RichTextAssetRefDO ref = richTextAssetRefMapper.lambdaQuery()
                    .eq(RichTextAssetRefDO::getAssetId, asset.getId())
                    .last("limit 1")
                    .one();
            if (ref != null) {
                long count = richTextAssetRefMapper.lambdaQuery()
                        .eq(RichTextAssetRefDO::getAssetId, asset.getId())
                        .count();
                richTextAssetMapper.lambdaUpdate()
                        .eq(RichTextAssetDO::getId, asset.getId())
                        .set(RichTextAssetDO::getRefCount, (int) count)
                        .update();
                continue;
            }
            if (deleteAsset(asset)) {
                deleted++;
            }
        }
        return deleted;
    }

    private boolean deleteAsset(RichTextAssetDO asset) {
        if (asset == null || StringUtils.isBlank(asset.getObjectKey())) {
            return false;
        }
        try {
            fileStorageService.delete(asset.getObjectKey());
        } catch (Exception e) {
            log.warn("富文本图片删除失败，assetId={}, objectKey={}, error={}",
                    asset.getId(), asset.getObjectKey(), e.getMessage());
            return false;
        }
        richTextAssetRefMapper.lambdaUpdate()
                .eq(RichTextAssetRefDO::getAssetId, asset.getId())
                .set(RichTextAssetRefDO::getDeleted, 1)
                .set(RichTextAssetRefDO::getUpdateTime, LocalDateTime.now())
                .update();
        richTextAssetMapper.lambdaUpdate()
                .eq(RichTextAssetDO::getId, asset.getId())
                .set(RichTextAssetDO::getDeleted, 1)
                .set(RichTextAssetDO::getUpdateTime, LocalDateTime.now())
                .update();
        return true;
    }
}
