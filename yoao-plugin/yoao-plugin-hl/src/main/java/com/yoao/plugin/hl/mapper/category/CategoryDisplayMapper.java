package com.yoao.plugin.hl.mapper.category;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.category.CategoryDisplayEntity;
import com.yoao.plugin.hl.vo.category.GetNameAndConfigNameByCodeListDTO;

import java.util.List;

/**
 * <p>
 * 展示类目 Mapper 接口
 * </p>
 *
 * @author myk
 * @since 2020-11-23
 */
public interface CategoryDisplayMapper extends YoaoBaseMapper<CategoryDisplayEntity> {


    /**
     * @param code {@link String} 展示类目code
     * @return {@link List}
     */
    List<CategoryDisplayEntity> getCategoryAndChildren(String code);

    /**
     * 通过 parentCode 统计数量，包括逻辑删除的
     *
     * @param parentCode {@link String} parentCode
     * @return {@link Integer} 总数
     */
    Integer getCountByParentCode(String parentCode);


    List<GetNameAndConfigNameByCodeListDTO> getNameAndConfigNameByCodeList(List<String> list);

    List<CategoryDisplayEntity> getCategorySimpleByConfigCode(String configCode);

}
