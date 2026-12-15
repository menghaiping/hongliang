package com.yoao.plugin.hl.mapper.category;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.category.CategoryDisplayEntityEntity;
import com.yoao.plugin.hl.vo.category.CategoryDisplayEntityDTO;
import com.yoao.plugin.hl.vo.category.GetAssociatedPersonDTO;
import com.yoao.plugin.hl.vo.category.GetCategoryByCategoryDisplayDTO;
import com.yoao.plugin.hl.vo.category.GetCategoryDisplayAndCategoryInfoDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 展示类目关联内容 Mapper 接口
 * </p>
 *
 * @author myk
 * @since 2020-11-23
 */
public interface CategoryDisplayEntityMapper extends YoaoBaseMapper<CategoryDisplayEntityEntity> {

    IPage<CategoryDisplayEntityDTO> getCategoryDisplayAssociationList(@Param("page") IPage<CategoryDisplayEntityEntity> page, @Param("params") Map<String, Object> params);

    List<CategoryDisplayEntityDTO> getChildrenCategoryDisplayList(@Param("entityCode") String entityCode, @Param("content") String content);

    List<GetCategoryByCategoryDisplayDTO> getCategoryByCategoryDisplay(@Param("code") String code, @Param("type") String type, @Param("display") String display, @Param("basic") String basic);

    List<GetCategoryDisplayAndCategoryInfoDTO> getCategoryDisplayAndCategoryInfo(@Param("list") List<String> list);

    void updateSortToNull(@Param("categoryDisplayCode") String categoryDisplayCode, @Param("categoryDisplayEntityCode") String categoryDisplayEntityCode, @Param("sortNo") Integer sortNo, @Param("userId") Long userId);

    List<GetAssociatedPersonDTO> getAssociatedPerson(@Param("list") List<String> list);

    void deleteBySynchronizationType(@Param("list") List<String> list, @Param("type") String type);

}
