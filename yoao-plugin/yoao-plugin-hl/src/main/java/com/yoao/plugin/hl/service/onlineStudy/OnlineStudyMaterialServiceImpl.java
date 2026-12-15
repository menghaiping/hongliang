package com.yoao.plugin.hl.service.onlineStudy;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.plugin.hl.dto.onlineStudy.AddOnlineStudyMaterialReq;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyMaterialEntity;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMaterialMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.onlineStudy.GetOnlineStudyMaterialView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 线上课程--课程资源
 *
 * @author xl
 * @date 2020/9/15 10:57
 */
@Service
public class OnlineStudyMaterialServiceImpl {

    @Autowired
    private OnlineStudyMaterialMapper onlineStudyMaterialMapper;

    @Autowired
    @Lazy
    private OnlineStudyServiceImpl onlineStudyService;

    @Autowired
    private SystemCacheService systemCacheService;

    /**
     * 保存线上课程图片
     *
     * @param onlineStudyCode
     * @param onlineStudyMaterials
     * @param userId
     */
    public void saveOnlineStudyMaterials(String onlineStudyCode, List<AddOnlineStudyMaterialReq> onlineStudyMaterials, Long userId) {
        if (onlineStudyMaterials == null || onlineStudyMaterials.size() <= 0) {
            return;
        }
        List<OnlineStudyMaterialEntity> materials = onlineStudyMaterials.stream()
                .map(item -> {
                            OnlineStudyMaterialEntity onlineStudyMaterialEntity = new OnlineStudyMaterialEntity();
                            onlineStudyMaterialEntity.setMaterialBizType(item.getMaterialBizType());
                            onlineStudyMaterialEntity.setFilePath(item.getFilePath());
                            onlineStudyMaterialEntity.setFileType(item.getFileType());
                            onlineStudyMaterialEntity.setOnlineStudyCode(onlineStudyCode);
                            onlineStudyMaterialEntity.setSortNo(item.getSortNo());
                            onlineStudyMaterialEntity.setCreateBy(userId);
                            onlineStudyMaterialEntity.setUpdateBy(userId);
                            return onlineStudyMaterialEntity;
                        }
                ).collect(Collectors.toList());
        onlineStudyMaterialMapper.insertBatch(materials);
    }


    /**
     * 获取线上课程资源详情
     *
     * @param onlineStudyCode
     * @return
     */
    public List<GetOnlineStudyMaterialView> getOnlineStudyMaterials(String onlineStudyCode) {
        List<GetOnlineStudyMaterialView> materials = CopierCopyUtils.convertTo(onlineStudyMaterialMapper.lambdaQuery().eq(OnlineStudyMaterialEntity::getOnlineStudyCode, onlineStudyCode).list(), GetOnlineStudyMaterialView.class);
        if (materials.size() > 0) {
            //更改资源类型code为name
            for (GetOnlineStudyMaterialView material : materials) {
                material.setMaterialBizTypeName(systemCacheService.getDictNameByCode(material.getMaterialBizType()));
                material.setFilePath(material.getFilePath());
            }
        }
        return materials;
    }

    /**
     * 获取课程主图
     *
     * @param onlineStudyCode
     * @return {@link String}
     * @author xl
     * @date `2020/12/21` 11:36
     */
    public String getStudyMainPic(String onlineStudyCode) {
        return onlineStudyMaterialMapper.getMainPicByOnlineStudyCode(onlineStudyCode);
    }

    /**
     * 删除线上课程图片
     *
     * @param onlineStudyCode
     * @param userId
     */
    public void delStudyMaterial(String onlineStudyCode, Long userId) {
        LambdaUpdateWrapper<OnlineStudyMaterialEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OnlineStudyMaterialEntity::getOnlineStudyCode, onlineStudyCode);
        updateWrapper.set(OnlineStudyMaterialEntity::getDeleted, 1);
        updateWrapper.set(OnlineStudyMaterialEntity::getUpdateBy, userId);
        updateWrapper.set(OnlineStudyMaterialEntity::getUpdateTime, LocalDateTime.now());
        onlineStudyMaterialMapper.update(updateWrapper);
    }
}
