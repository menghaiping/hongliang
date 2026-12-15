package com.yoao.plugin.hl.service.category;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.constant.CategoryConstant;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.category.AddCategoryDisplayConfigReq;
import com.yoao.plugin.hl.dto.category.GetCategoryDisplayConfigPageReq;
import com.yoao.plugin.hl.dto.category.SetUpSynchronizationReq;
import com.yoao.plugin.hl.dto.category.UpdateCategoryDisplayConfigReq;
import com.yoao.plugin.hl.entity.category.*;
import com.yoao.plugin.hl.mapper.category.*;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.category.CategoryDisplayConfigDTO;
import com.yoao.plugin.hl.vo.category.GetCategoryDisplayConfigDtlResp;
import com.yoao.plugin.hl.vo.category.GetCategoryDisplayConfigPageResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 展示类目配置service
 * </p>
 *
 * @author myk
 * @since 2020-11-24
 */
@Service
@Slf4j
public class CategoryDisplayConfigServiceImpl extends CategoryBaseServiceImpl {


    @Autowired
    private CategoryDisplayConfigMapper categoryDisplayConfigMapper;


    @Autowired
    private CategoryDisplayEntityScopeMapper categoryDisplayEntityScopeMapper;

    @Autowired
    private CategoryDisplayMapper categoryDisplayMapper;

    @Autowired
    private CategoryDisplayEntityMapper categoryDisplayEntityMapper;

    @Autowired
    private CategoryDisplayProductMapper categoryDisplayProductMapper;
    @Autowired
    private SystemCacheService systemCacheService;


    /**
     * 分页查询 展示类目列表
     *
     * @param req {@link GetCategoryDisplayConfigPageReq}
     * @return {@link IPage}
     */
    public IPage<GetCategoryDisplayConfigPageResp> getCategoryDisplayConfigPage(GetCategoryDisplayConfigPageReq req) {
        IPage<CategoryDisplayConfigEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(GetCategoryDisplayConfigPageResp.class);
        IPage<CategoryDisplayConfigDTO> resp = categoryDisplayConfigMapper.getCategoryDisplayConfigPage(page, params);

        if (CollectionUtils.isNotEmpty(resp.getRecords())) {
            return resp.convert(e -> {
                //循环中设置 name
                e.setJoinConditionName(systemCacheService.getDictNameByCode(e.getJoinCondition()));
                e.setStatusName(systemCacheService.getDictNameByCode(e.getStatus()));
                e.setIsJoinDirectoryName(systemCacheService.getDictNameByCode(e.getIsJoinDirectory()));
                return CopierCopyUtils.convertTo(e, GetCategoryDisplayConfigPageResp.class);
            });
        }
        return resp.convert(e -> CopierCopyUtils.convertTo(e, GetCategoryDisplayConfigPageResp.class));
    }


    /**
     * 添加展示类目配置
     *
     * @param req {@link AddCategoryDisplayConfigReq}
     * @return true or false
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean addCategoryDisplayConfig(AddCategoryDisplayConfigReq req) {
        //校验类目层级
        super.judgeCategoryMaxLevel(req.getCategoryMaxLevel());

        String categoryDisplayConfigCode = CodeGenerator.CATEGORY_DISPLAY_CONFIG_CODE.getCode();
        CategoryDisplayConfigEntity categoryDisplayConfigEntity = CopierCopyUtils.convertTo(req, CategoryDisplayConfigEntity.class);
        if (StringUtils.isEmpty(req.getCategoryBizType())) {
            categoryDisplayConfigEntity.setCategoryBizType(CategoryConstant.CATEGORY_BIZ_TYPE_ROUTINE);
        }
        categoryDisplayConfigEntity.setCreateBy(req.getUserId());
        categoryDisplayConfigEntity.setCode(categoryDisplayConfigCode);
        if (StringUtils.isEmpty(categoryDisplayConfigEntity.getIsJoinDirectory())) {
            categoryDisplayConfigEntity.setIsJoinDirectory(CommonConstant.NO);
        }


        // this.addCategoryDisplayBusinessSegmentScope(req.getBusinessSegmentScopeList(), req.getUserId(), categoryDisplayConfigCode);

        this.addCategoryDisplayEntityScope(req.getEntityScopeList(), req.getUserId(), categoryDisplayConfigCode);

        return categoryDisplayConfigMapper.insert(categoryDisplayConfigEntity) > 0;
    }


    /**
     * 添加展示类目内容关联范围
     *
     * @param entityScopeList           {@link List}
     * @param userId                    {@link Long}
     * @param categoryDisplayConfigCode {@link String}
     */
    private void addCategoryDisplayEntityScope(List<String> entityScopeList, Long userId, String categoryDisplayConfigCode) {
        List<CategoryDisplayEntityScopeEntity> collect = entityScopeList.stream()
                .distinct()
                .map(e -> {
                    CategoryDisplayEntityScopeEntity ScopeEntity = new CategoryDisplayEntityScopeEntity();
                    ScopeEntity.setCategoryDisplayConfigCode(categoryDisplayConfigCode);
                    ScopeEntity.setEntityBizType(e);
                    ScopeEntity.setCreateBy(userId);
                    return ScopeEntity;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            categoryDisplayEntityScopeMapper.insertBatch(collect);
        }
    }


    /**
     * 删除展示类目配置
     *
     * @param code   {@link String}
     * @param userId {@link Long}
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategoryDisplayConfig(String code, Long userId) {
        CategoryDisplayConfigEntity one = categoryDisplayConfigMapper.lambdaQuery()
                .select(CategoryDisplayConfigEntity::getCategoryModelType,
                        CategoryDisplayConfigEntity::getStatus)
                .eq(CategoryDisplayConfigEntity::getCode, code)
                .one();
        if (Objects.isNull(one)) {
            throw new BizException("找不到类目配置");
        }
        this.judgeCategoryByDelete(one.getCategoryModelType(), one.getStatus());

        List<CategoryDisplayEntity> list = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getCode)
                .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, code)
                .list();

        if (CollectionUtils.isNotEmpty(list)) {
            //删除关联内容
            List<String> collect = list.stream().distinct().map(CategoryDisplayEntity::getCode).collect(Collectors.toList());

            this.deleteCategoryDisplayEntity(userId, collect);
            //删除关联列表
            this.deleteCategoryDisplayProduct(userId, collect);

            //同步
            categoryDisplayService.setUpSynchronization(new SetUpSynchronizationReq(collect, Boolean.TRUE, userId));

        }
        this.deleteCategoryDisplayByConfigCode(code, userId);

        this.deleteDisplayEntityScopeByConfigCode(code, userId);

        // this.deleteCategoryDisplayBusinessSegmentScope(code, userId);

        return categoryDisplayConfigMapper.removeBatchByCode(Collections.singletonList(code), userId) > 0;
    }


    /**
     * 删除展示类目配置的时候删除当前配置下所有类目的关联内容
     *
     * @param userId {@link Long}
     * @param list   {@link List}
     * @return
     * @author myk
     */
    private void deleteCategoryDisplayProduct(Long userId, List<String> list) {
        categoryDisplayProductMapper.lambdaUpdate()
                .set(CategoryDisplayProductEntity::getDeleted, 1)
                .set(CategoryDisplayProductEntity::getUpdateBy, userId)
                .set(CategoryDisplayProductEntity::getUpdateTime, LocalDateTime.now())
                .in(CategoryDisplayProductEntity::getCategoryDisplayCode, list)
                .update();
    }


    /**
     * 删除展示类目业务板块范围   共学 共商
     *
     * @param code   {@link String}展示类目code
     * @param userId {@link Long} 用户id
     */
    /*private void deleteCategoryDisplayBusinessSegmentScope(String code, Long userId) {
        categoryDisplayBusinessSegmentScopeMapper.lambdaUpdate()
                .set(CategoryDisplayBusinessSegmentScopeEntity::getIsDelete, 1)
                .set(CategoryDisplayBusinessSegmentScopeEntity::getUpdateBy, userId)
                .set(CategoryDisplayBusinessSegmentScopeEntity::getGmtModified, LocalDateTime.now())
                .eq(CategoryDisplayBusinessSegmentScopeEntity::getCategoryDisplayConfigCode, code)
                .update();
    }*/


    /**
     * 删除展示类目内容关联范围
     *
     * @param code   {@link String} 展示类目配置code
     * @param userId {@link Long}
     */
    private void deleteDisplayEntityScopeByConfigCode(String code, Long userId) {
        categoryDisplayEntityScopeMapper.lambdaUpdate()
                .set(CategoryDisplayEntityScopeEntity::getDeleted, 1)
                .set(CategoryDisplayEntityScopeEntity::getUpdateBy, userId)
                .eq(CategoryDisplayEntityScopeEntity::getCategoryDisplayConfigCode, code)
                .update();
    }

    /**
     * 删除展示类目
     *
     * @param code   {@link String} 展示类目配置code
     * @param userId {@link Long}
     */
    private void deleteCategoryDisplayByConfigCode(String code, Long userId) {
        categoryDisplayMapper.lambdaUpdate()
                .set(CategoryDisplayEntity::getUpdateBy, userId)
                .set(CategoryDisplayEntity::getDeleted, 1)
                .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, code)
                .update();
    }

    /**
     * 删除展示类目关联内容
     *
     * @param userId {@link Long}
     * @param list   {@link List}
     */
    private void deleteCategoryDisplayEntity(Long userId, List<String> list) {
        categoryDisplayEntityMapper.lambdaUpdate()
                .set(CategoryDisplayEntityEntity::getUpdateBy, userId)
                .set(CategoryDisplayEntityEntity::getDeleted, 1)
                .in(CategoryDisplayEntityEntity::getCategoryDisplayCode, list)
                .update();
    }


    /**
     * 获取展示类目配置信息
     *
     * @param code {@link}
     * @return
     */
    public GetCategoryDisplayConfigDtlResp getCategoryDisplayConfigDtl(String code) {
        CategoryDisplayConfigDTO dtl = categoryDisplayConfigMapper.getCategoryDisplayConfigDtl(code);
        if (Objects.isNull(dtl)) {
            return null;
        }

        dtl.setStatusName(systemCacheService.getDictNameByCode(dtl.getStatus()));
        dtl.setJoinConditionName(systemCacheService.getDictNameByCode(dtl.getJoinCondition()));
        dtl.setCategoryModelTypeName(systemCacheService.getDictNameByCode(dtl.getCategoryModelType()));
        dtl.setCategoryModelTypeName(systemCacheService.getDictNameByCode(dtl.getCategoryModelTypeName()));
       /* if (CollectionUtils.isNotEmpty(dtl.getBusinessSegmentScopeList())) {
            dtl.getBusinessSegmentScopeList().forEach(e -> {
                e.setBusinessSegmentName(businessSegmentMap.get(e.getBusinessSegmentCode()));
            });
        }*/
        return CopierCopyUtils.convertTo(dtl,
                GetCategoryDisplayConfigDtlResp.class);
    }


    /**
     * 修改基础展示类目配置
     *
     * @param req {@link UpdateCategoryDisplayConfigReq}
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategoryDisplayConfig(UpdateCategoryDisplayConfigReq req) {
        CategoryDisplayConfigEntity one = categoryDisplayConfigMapper.lambdaQuery()
                .select(CategoryDisplayConfigEntity::getJoinCondition, CategoryDisplayConfigEntity::getCategoryMaxLevel, CategoryDisplayConfigEntity::getIsJoinDirectory)
                .eq(CategoryDisplayConfigEntity::getCode, req.getCode())
                .one();

        if (Objects.isNull(one)) {
            throw new BizException("找不到类目配置");
        }

        //多处关联不可以变成单处关联
        if (Objects.nonNull(req.getJoinCondition())) {
            this.checkJoinCondition(one.getJoinCondition(), req.getJoinCondition());
        }
        //校验层级
        super.judgeCategoryMaxLevel(req.getCategoryMaxLevel());

        if (one.getCategoryMaxLevel() > req.getCategoryMaxLevel()) {
            throw new BizException("修改的层级只能更大不能更小");
        }

        //如果原来是 是否, 就不能改成是
        if (Objects.nonNull(req.getIsJoinDirectory()) && CommonConstant.NO.equals(one.getIsJoinDirectory())
                && CommonConstant.YES.equals(req.getIsJoinDirectory())) {
            throw new BizException("是否只能关联子节点不能从'否'改成'是'");
        }


        //如果停用则进行同步
        if (CommonConstant.DICT_STATUS_ENABLE.equals(req.getStatus())) {
            List<String> categoryCodeList = categoryDisplayMapper.lambdaQuery()
                    .select(CategoryDisplayEntity::getCode)
                    .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, req.getCode())
                    .list()
                    .stream()
                    .map(CategoryDisplayEntity::getCode)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(categoryCodeList)) {
                categoryDisplayService.deleteCategoryDisplayProduct(categoryCodeList, req.getUserId());
                // 同步数据
                categoryDisplayService.setUpSynchronization(
                        new SetUpSynchronizationReq(categoryCodeList, Boolean.TRUE, req.getUserId())
                );
            }
        }


        return this.modifyCategoryDisplayConfig(req);
    }


    /**
     * 修改 展示类目配置
     *
     * @return
     */
    private boolean modifyCategoryDisplayConfig(UpdateCategoryDisplayConfigReq req) {
        return categoryDisplayConfigMapper.lambdaUpdate()
                .set(CategoryDisplayConfigEntity::getDescribe, req.getDescribe())
                .set(CategoryDisplayConfigEntity::getStatus, req.getStatus())
                .set(CategoryDisplayConfigEntity::getName, req.getName())
                .set(CategoryDisplayConfigEntity::getUpdateBy, req.getUserId())
                .set(CategoryDisplayConfigEntity::getCategoryMaxLevel, req.getCategoryMaxLevel())
                .set(StringUtils.isNotBlank(req.getJoinCondition()), CategoryDisplayConfigEntity::getJoinCondition, req.getJoinCondition())
                .set(StringUtils.isNotBlank(req.getIsJoinDirectory()), CategoryDisplayConfigEntity::getIsJoinDirectory, req.getIsJoinDirectory())
                .eq(CategoryDisplayConfigEntity::getCode, req.getCode())
                .update();
    }

    /**
     * 校验
     *
     * @param beforeJoinCondition
     * @param afterJoinCondition
     */
    private void checkJoinCondition(String beforeJoinCondition, String afterJoinCondition) {
        if (beforeJoinCondition.equals(afterJoinCondition)) {
            return;
        }
        if (beforeJoinCondition.equals(CategoryConstant.JOIN_CONDITION_MULTIPLE_ASSOCIATION) && afterJoinCondition.equals(CategoryConstant.JOIN_CONDITION_SINGLE_ASSOCIATION)) {
            throw new BizException("多处关联不可以换成单处关联");
        }
    }
}
