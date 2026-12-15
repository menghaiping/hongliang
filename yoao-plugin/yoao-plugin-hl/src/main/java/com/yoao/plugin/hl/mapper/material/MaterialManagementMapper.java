package com.yoao.plugin.hl.mapper.material;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.material.MaterialManagementEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 素材管理 Mapper 接口
 * </p>
 *
 * @author myk
 * @since 2026-10-26
 */
public interface MaterialManagementMapper extends YoaoBaseMapper<MaterialManagementEntity> {

    IPage<MaterialManagementEntity> getMaterialListByCodePage(Page<MaterialManagementEntity> page, @Param("params") Map<String, Object> params);
}
