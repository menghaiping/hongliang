package com.yoao.plugin.hl.mapper.category;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.category.CategoryDisplayConfigEntity;
import com.yoao.plugin.hl.vo.category.CategoryDisplayConfigDTO;
import com.yoao.plugin.hl.vo.category.CodeAndNameDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 展示类目配置 Mapper 接口
 * </p>
 *
 * @author myk
 * @since 2020-11-23
 */
public interface CategoryDisplayConfigMapper extends YoaoBaseMapper<CategoryDisplayConfigEntity> {


    /**
     * 分页获取展示类目配置列表
     *
     * @param page
     * @param params
     * @return
     */
    IPage<CategoryDisplayConfigDTO> getCategoryDisplayConfigPage(@Param("page") IPage<CategoryDisplayConfigEntity> page, @Param("params") Map<String, Object> params);


    /**
     * 获取展示类目配置详情
     *
     * @param code {@link}配置code
     * @return
     */
    CategoryDisplayConfigDTO getCategoryDisplayConfigDtl(String code);

    /**
     * 查询基础类目配置
     *
     * @param list         {@link List} 校验
     * @param categoryType {@link String} 类型
     * @return {@link List < CodeAndNameDTO >}
     * @author myk
     */
    List<CodeAndNameDTO> getCategoryConfigList(@Param("categoryType") String categoryType, @Param("list")  List<String> list);

}
