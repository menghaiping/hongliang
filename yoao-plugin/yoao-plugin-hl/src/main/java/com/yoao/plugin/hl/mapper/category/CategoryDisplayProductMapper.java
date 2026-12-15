package com.yoao.plugin.hl.mapper.category;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.category.CategoryDisplayProductEntity;
import com.yoao.plugin.hl.vo.category.CategoryDisplayProductDTO;
import com.yoao.plugin.hl.vo.category.CodeAndNameDTO;
import com.yoao.plugin.hl.vo.category.GetCategoryDTO;
import com.yoao.plugin.hl.vo.category.GetCategoryDisplayByProductCodeDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 类目产品列表 Mapper 接口
 * </p>
 *
 * @author myk
 * @since 2021-01-21
 */
public interface CategoryDisplayProductMapper extends YoaoBaseMapper<CategoryDisplayProductEntity> {


    /**
     * 分页查询当前类目关联的所有实体
     *
     * @param page
     * @param params
     * @return
     */
    IPage<CategoryDisplayProductDTO> pageQueryCategoryEntity(@Param("page") IPage<CategoryDisplayProductDTO> page, @Param("params") Map<String, Object> params);

    /**
     * 查询类目,列表结构,无递归,根据关联内容
     *
     * @param list {@link List}
     * @return {@link GetCategoryDTO}
     * @author myk
     */
    List<CodeAndNameDTO> getCategoryListByProduct(@Param("list") List<String> list);

    List<String> getProductCodeByCategoryDisplayProductCode(@Param("categoryDisplayCode") String categoryDisplayCode, @Param("categoryDisplayConfigCode") String categoryDisplayConfigCode);

    List<CategoryDisplayProductEntity> getProductCodeByCategoryDisplayConfigCode(@Param("categoryDisplayCode") String categoryDisplayCode, @Param("categoryDisplayConfigCode") String categoryDisplayConfigCode);

    void deleteBySynchronizationType(@Param("list") List<String> list, @Param("type") String type);

    List<GetCategoryDisplayByProductCodeDTO> getCategoryDisplayByProductCode(@Param("list") List<String> list);
}
