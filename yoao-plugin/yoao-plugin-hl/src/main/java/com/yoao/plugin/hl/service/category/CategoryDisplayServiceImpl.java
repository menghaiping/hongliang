package com.yoao.plugin.hl.service.category;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Maps;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.constant.CategoryConstant;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.category.*;
import com.yoao.plugin.hl.entity.category.*;
import com.yoao.plugin.hl.mapper.category.*;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.service.onlineStudy.OnlineStudyServiceImpl;
import com.yoao.plugin.hl.vo.category.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 展示类目 service
 * </p>
 *
 * @author myk
 * @since 2020-11-24
 */
@Slf4j
@Service
public class CategoryDisplayServiceImpl extends CategoryBaseServiceImpl {


    @Autowired
    private CategoryDisplayMapper categoryDisplayMapper;

    @Autowired
    private CategoryDisplayConfigMapper categoryDisplayConfigMapper;

    @Autowired
    private CategoryDisplayEntityMapper categoryDisplayEntityMapper;

    @Autowired
    private CategoryDisplayEntityScopeMapper categoryDisplayEntityScopeMapper;


    @Autowired
    private OnlineStudyServiceImpl onlineStudyService;

    @Autowired
    private CategoryDisplayProductMapper categoryDisplayProductMapper;

    @Autowired
    private OnlineStudyMapper onlineStudyMapper;
    @Autowired
    private SystemCacheService systemCacheService;

    /**
     * 获取基础类目列表
     *
     * @param displayConfigCode {@link String} 展示类目配置code
     * @return
     */
    public List<GetCategoryDisplayResp> getCategoryDisplay(String displayConfigCode) {
        //查出所有
        List<CategoryDisplayEntity> list = categoryDisplayMapper.lambdaQuery()
                .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, displayConfigCode)
                .orderByAsc(CategoryDisplayEntity::getTreeEncode)
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<GetCategoryDisplayResp> resp = CopierCopyUtils.convertTo(
                list.stream().peek(e -> e.setImgIcon(e.getImgIcon()))
                        .filter(e -> e.getParentCode().equals(CommonConstant.TREE_IS_LEAF_NO)).collect(Collectors.toList()),
                GetCategoryDisplayResp.class
        );
        resp.stream().sorted(Comparator.comparing(GetCategoryDisplayResp::getId)).forEach(e -> this.assemblingChildren(e, list));
        //组装孩子
        return resp;
    }

    /**
     * 拼接数据
     *
     * @param resp
     * @param list
     */
    private void assemblingChildren(GetCategoryDisplayResp resp, List<CategoryDisplayEntity> list) {
        if (resp.getIsLeaf().equals(CommonConstant.TREE_IS_LEAF_YES)) {
            return;
        }
        List<GetCategoryDisplayResp> children = CopierCopyUtils.convertTo(
                list.stream().filter(e -> e.getParentCode().equals(resp.getCode())).collect(Collectors.toList()),
                GetCategoryDisplayResp.class
        );
        resp.setChildren(children);
        children.forEach(e -> this.assemblingChildren(e, list));
    }


    /**
     * 修改基础类目名称
     *
     * @param code {@link String} 展示类目code
     * @param name {@link String} 展示类目名称
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategoryDisplayName(String code, String name, String imgIcon, Long userId) {
        CategoryDisplayEntity categoryDisplayEntity = categoryDisplayMapper.selectByCode(code);
        if (Objects.isNull(categoryDisplayEntity)) {
            throw new BizException("找不到类目,code:{}", code);
        }
        categoryDisplayEntity.setImgIcon(imgIcon);
        categoryDisplayEntity.setUpdateBy(userId);
        if (StringUtils.isEmpty(name)) {
            return categoryDisplayMapper.updateById(categoryDisplayEntity) > 0;
        }
        categoryDisplayEntity.setCategoryName(name);
        String pathName = super.getNewPathNameByUpdateCategoryName(name, categoryDisplayEntity.getPathName());
        List<CategoryDisplayEntity> list = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getPathName, CategoryDisplayEntity::getId)
                .likeRight(CategoryDisplayEntity::getPathId, categoryDisplayEntity.getPathId())
                .ne(CategoryDisplayEntity::getCode, categoryDisplayEntity.getCode())
                .list();
        if (CollectionUtils.isEmpty(list)) {
            categoryDisplayEntity.setPathName(pathName);
            return categoryDisplayMapper.updateById(categoryDisplayEntity) > 0;
        } else {
            list.forEach(e -> e.setPathName(e.getPathName().replaceFirst(categoryDisplayEntity.getParentCode(), pathName)));
            categoryDisplayEntity.setPathName(pathName);
            //list.add(categoryDisplayEntity);
            list.forEach(item -> {
                categoryDisplayMapper.updateById(item);
            });
            return Boolean.TRUE;
        }
    }


    /**
     * 删除展示类目
     *
     * @param code {@link String} 基础类目code
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategoryDisplay(String code, Long userId) {

        CategoryDisplayEntity categoryDisplayEntity = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getParentCode)
                .eq(CategoryDisplayEntity::getCode, code)
                .one();
        if (Objects.isNull(categoryDisplayEntity)) {
            throw new BizException("类目类别不存在");
        }

        List<CategoryDisplayEntity> list = categoryDisplayMapper.getCategoryAndChildren(code);
        if (CollectionUtils.isNotEmpty(list)) {
            int i = categoryDisplayMapper.removeBatchById(list.stream()
                    .map(CategoryDisplayEntity::getId)
                    .collect(Collectors.toList()), userId);

            //删除类目产品列表
            List<String> collect = list.stream().map(CategoryDisplayEntity::getCode).collect(Collectors.toList());
            this.deleteCategoryDisplayEntity(collect, userId);
            //删除类目关联内容
            this.deleteCategoryDisplayProduct(collect, userId);

            //设置同步时间
            this.setUpSynchronization(
                    new SetUpSynchronizationReq(list.stream()
                            .map(CategoryDisplayEntity::getCode)
                            .collect(Collectors.toList()),
                            Boolean.TRUE,
                            userId
                    )
            );
            //设置是否是 叶子节点
            this.updateParentIsLeafToYes(categoryDisplayEntity.getParentCode(), userId);

            return i > 0;
        }
        return false;

    }

    /**
     * 重新设置展示类目关联内容
     *
     * @param req
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean setUpSynchronization(SetUpSynchronizationReq req) {
        if (CollectionUtils.isNotEmpty(req.getEntityCodeList())) {
            //如果不是空,  说明是 删除了产品,直接删除 关联表数据就行,不需要重新给类目设置同步时间
            if (Objects.isNull(req.getType())) {
                categoryDisplayEntityMapper.lambdaUpdate()
                        .set(CategoryDisplayEntityEntity::getDeleted, 1)
                        .set(CategoryDisplayEntityEntity::getUpdateTime, LocalDateTime.now())
                        .set(Objects.nonNull(req.getUserId()), CategoryDisplayEntityEntity::getUpdateBy, req.getUserId())
                        .in(CategoryDisplayEntityEntity::getEntityCode, req.getEntityCodeList())
                        .update();
                categoryDisplayProductMapper.lambdaUpdate()
                        .set(CategoryDisplayProductEntity::getDeleted, 1)
                        .set(CategoryDisplayProductEntity::getUpdateTime, LocalDateTime.now())
                        .set(Objects.nonNull(req.getUserId()), CategoryDisplayProductEntity::getUpdateBy, req.getUserId())
                        .in(CategoryDisplayProductEntity::getProductCode, req.getEntityCodeList())
                        .update();
                return Boolean.TRUE;
            } else {
                //根据类型删除
                categoryDisplayEntityMapper.deleteBySynchronizationType(req.getEntityCodeList(), this.getTypeByUpSynchronization(req.getType()));
                categoryDisplayProductMapper.deleteBySynchronizationType(req.getEntityCodeList(), this.getTypeByUpSynchronization(req.getType()));
                return Boolean.TRUE;
            }
        }
        // 1. 查询关联的类目
        List<CategoryDisplayEntityEntity> list = categoryDisplayEntityMapper.lambdaQuery()
                .select(CategoryDisplayEntityEntity::getCode, CategoryDisplayEntityEntity::getCategoryDisplayCode)
                .in(CategoryDisplayEntityEntity::getEntityCode, req.getEntityList())
                .list();
        if (CollectionUtils.isEmpty(list)) {
            this.updateProductStatusByCodeList(req.getEntityList());
            return Boolean.TRUE;
        }
        List<String> categoryCodeList = list.stream()
                .map(CategoryDisplayEntityEntity::getCategoryDisplayCode)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (req.getIsDelete()) {
            // 删除操作不能删除类目的时候做  不然不知道哪些展示类目需要被同步
            categoryDisplayEntityMapper.removeBatchByCodes(
                    list.stream().map(CategoryDisplayEntityEntity::getCode).collect(Collectors.toList()), req.getUserId()
            );
        }
        if (CollectionUtils.isNotEmpty(req.getEntityList())) {
            categoryCodeList.addAll(req.getEntityList());
        }
        this.updateProductStatusByCodeList(categoryCodeList);
        return Boolean.TRUE;
    }


    /**
     * 1=积分商品, 2=分销, 3=会员, 4=严选， null=普通  116339501700278888751334
     *
     * @param type {@link Integer}
     * @return {@link String}
     * @author myk
     */
    private String getTypeByUpSynchronization(Integer type) {
        if (Objects.isNull(type)) {
            return null;
        }
        switch (type) {
            case 1:
                return CategoryConstant.CATEGORY_BIZ_TYPE_INTEGRAL;
            case 2:
                return CategoryConstant.CATEGORY_BIZ_TYPE_DISTRIBUTION;
            case 3:
                return CategoryConstant.CATEGORY_BIZ_TYPE_VIP;
            case 4:
                return CategoryConstant.CATEGORY_BIZ_TYPE_CHOICE;
            default:
                return null;
        }
    }


    /**
     * 删除类目的时候 删除类目产品列表
     *
     * @param list   {@link List}
     * @param userId {@link Long}
     * @return
     * @author myk
     */
    public void deleteCategoryDisplayProduct(List<String> list, Long userId) {
        if (CollectionUtils.isNotEmpty(list)) {
            categoryDisplayProductMapper.lambdaUpdate()
                    .set(CategoryDisplayProductEntity::getDeleted, 1)
                    .set(CategoryDisplayProductEntity::getUpdateTime, LocalDateTime.now())
                    .set(CategoryDisplayProductEntity::getUpdateBy, userId)
                    .in(CategoryDisplayProductEntity::getCategoryDisplayCode, list)
                    .update();
        }
    }

    /**
     * 删除类目的时候 删除展示类目关联内容
     *
     * @param list   {@link Object}
     * @param userId {@link Object}
     * @return
     * @author myk
     */
    private void deleteCategoryDisplayEntity(List<String> list, Long userId) {
        if (CollectionUtils.isNotEmpty(list)) {
            categoryDisplayEntityMapper.lambdaUpdate()
                    .set(CategoryDisplayEntityEntity::getDeleted, 1)
                    .set(CategoryDisplayEntityEntity::getUpdateTime, LocalDateTime.now())
                    .set(CategoryDisplayEntityEntity::getUpdateBy, userId)
                    .in(CategoryDisplayEntityEntity::getCategoryDisplayCode, list)
                    .update();
        }
    }


    /**
     * 修改父类    把父类是叶子节点的改成 NO   新增的时候用
     *
     * @param parentCode {@link String}
     * @param userId     {@link Long}
     */
    private void updateParentIsLeafToNo(String parentCode, Long userId) {
        if (GlobalConstant.DEFAULT_PARENT_CODE.equals(parentCode)) {
            return;
        }
        CategoryDisplayEntity categoryDisplayEntity = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getId, CategoryDisplayEntity::getIsLeaf)
                .eq(CategoryDisplayEntity::getCode, parentCode)
                .one();
        if (categoryDisplayEntity != null && CommonConstant.TREE_IS_LEAF_YES.equals(categoryDisplayEntity.getIsLeaf())) {
            categoryDisplayEntity.setIsLeaf(CommonConstant.TREE_IS_LEAF_NO);
            categoryDisplayEntity.setUpdateBy(userId);
            categoryDisplayMapper.updateById(categoryDisplayEntity);
        }
    }


    /**
     * 修改父类    把父类是叶子节点的改成 Yes       删除的时候用
     *
     * @param parentCode {@link String}
     * @param userId     {@link Long}
     */
    private void updateParentIsLeafToYes(String parentCode, Long userId) {
        if (parentCode.equals(GlobalConstant.DEFAULT_PARENT_CODE)) {
            return;
        }
        if (!categoryDisplayMapper.exists(new LambdaQueryWrapper<CategoryDisplayEntity>().eq(CategoryDisplayEntity::getParentCode, parentCode))) {
            categoryDisplayMapper.lambdaUpdate()
                    .set(CategoryDisplayEntity::getIsLeaf, CommonConstant.TREE_IS_LEAF_YES)
                    .set(CategoryDisplayEntity::getUpdateBy, userId)
                    .eq(CategoryDisplayEntity::getCode, parentCode)
                    .update();
        }


    }


    /**
     * 生成  treeEncode
     *
     * @param parentCode {@link String} code
     * @return {@link String} ex:001.001.001
     */
    private String generateTreeEncode(String parentCode) {
        Integer count = categoryDisplayMapper.getCountByParentCode(parentCode);
        if ("0".equals(parentCode)) {
            return String.format("%06d", (count + 1));
        } else {
            return String.format("%s%s%06d", this.getOrganizationPartialInfoByCode(parentCode), GlobalConstant.Symbol.SPOT, (count + 1));
        }
    }

    /**
     * 获取 Organization 部分信息
     *
     * @param code {@link String} code
     * @return getTreeEncode
     */
    private String getOrganizationPartialInfoByCode(String code) {
        CategoryDisplayEntity one = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getTreeEncode)
                .eq(CategoryDisplayEntity::getCode, code)
                .one();
        if (null == one || null == one.getTreeEncode()) {
            log.error("获取部分信息失败，该数据所属父级不存在。organizationParentCode:{}", code);
            return "777777";
        }
        return one.getTreeEncode();
    }


    /**
     * 新增展示类目
     *
     * @param req {@link AddCategoryDisplayReq}
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Long addCategoryDisplay(AddCategoryDisplayReq req) {

        String treeEncode = this.generateTreeEncode(req.getParentCode());
        //查询层级
        this.verificationLevel(req.getCategoryDisplayConfigCode(), treeEncode);

        //校验 是否只能关联子节点
        this.verifyThatOnlyLeafNodesCanBeAssociated(req.getParentCode(), req.getCategoryDisplayConfigCode());
        //CategoryDisplayConfigEntity categoryDisplayConfigEntity = categoryDisplayConfigMapper.selectByCode(req.getCategoryDisplayConfigCode());
        CategoryDisplayEntity categoryDisplayEntity = CopierCopyUtils.convertTo(req, CategoryDisplayEntity.class);
        categoryDisplayEntity.setCode(CodeGenerator.CATEGORY_DISPLAY_CODE.getCode());
        categoryDisplayEntity.setTreeEncode(treeEncode);
        categoryDisplayEntity.setCreateBy(req.getUserId());
        categoryDisplayEntity.setIsLeaf(CommonConstant.TREE_IS_LEAF_YES);
        categoryDisplayEntity.setSyncProductStatus(CategoryConstant.SYNC_PRODUCT_STATUS_WAIT);
        categoryDisplayEntity.setImgIcon(req.getImgIcon());


        this.updateParentIsLeafToNo(req.getParentCode(), req.getUserId());

        categoryDisplayMapper.insert(categoryDisplayEntity);

        //生成 pathName 和 PathId
        if (!categoryDisplayEntity.getParentCode().equals(GlobalConstant.DEFAULT_PARENT_CODE)) {
            // 查询父code Name 和Id 保存到 pathName
            CategoryDisplayEntity parent = categoryDisplayMapper.lambdaQuery()
                    .select(CategoryDisplayEntity::getPathId, CategoryDisplayEntity::getCategoryName, CategoryDisplayEntity::getPathName)
                    .eq(CategoryDisplayEntity::getCode, req.getParentCode())
                    .one();
            categoryDisplayEntity.setPathName(parent.getPathName() + ">" + req.getCategoryName());
            categoryDisplayEntity.setPathId(parent.getPathId() + "," + categoryDisplayEntity.getId());
        } else {
            categoryDisplayEntity.setPathId(categoryDisplayEntity.getId() + "");
            categoryDisplayEntity.setPathName(categoryDisplayEntity.getCategoryName());
        }
        categoryDisplayMapper.updateById(categoryDisplayEntity);
        return categoryDisplayEntity.getId();


    }


    /**
     * 新增类目节点的时候校验是否只能关联叶子节点
     *
     * @param parentCode                {@link String}
     * @param categoryDisplayConfigCode {@link String}
     * @return
     * @author myk
     */
    private void verifyThatOnlyLeafNodesCanBeAssociated(String parentCode, String categoryDisplayConfigCode) {
        if (GlobalConstant.DEFAULT_PARENT_CODE.equals(parentCode)) {
            return;
        }
        CategoryDisplayConfigEntity categoryDisplayConfigEntity = categoryDisplayConfigMapper.lambdaQuery()
                .select(CategoryDisplayConfigEntity::getCode, CategoryDisplayConfigEntity::getIsJoinDirectory)
                .eq(CategoryDisplayConfigEntity::getCode, categoryDisplayConfigCode)
                .one();
        if (Objects.isNull(categoryDisplayConfigEntity)) {
            throw new BizException("找不到类目,code:{}", categoryDisplayConfigCode);
        }
        if (CommonConstant.YES.equals(categoryDisplayConfigEntity.getIsJoinDirectory())) {
            //查询父节点是否有关联的
            boolean exists = categoryDisplayEntityMapper.exists(
                    new LambdaQueryWrapper<CategoryDisplayEntityEntity>()
                            .eq(CategoryDisplayEntityEntity::getCategoryDisplayCode, parentCode)
            );
            if (exists) {
                throw new BizException("只能叶子节点关联内容,不能进行此操作!");
            }
        }
    }


    /**
     * 验证级别 是否超过配置所设置的 级别
     *
     * @param categoryDisplayConfigCode {@link String} 配置code
     * @param treeEncode                {@link String} 类目code
     */
    private void verificationLevel(String categoryDisplayConfigCode, String treeEncode) {
        CategoryDisplayConfigEntity categoryDisplayConfigEntity = categoryDisplayConfigMapper.lambdaQuery()
                .select(CategoryDisplayConfigEntity::getCategoryMaxLevel)
                .eq(CategoryDisplayConfigEntity::getCode, categoryDisplayConfigCode)
                .one();
        if (categoryDisplayConfigEntity == null) {
            throw new BizException("找不到类目配置");
        }
        this.checkCategoryMaxLevel(treeEncode, categoryDisplayConfigEntity.getCategoryMaxLevel());
    }

    /**
     * 分页展示类目关联内容列表
     *
     * @param req
     * @return
     */
    public IPage<GetCategoryDisplayAssociationListResp> getCategoryDisplayAssociationList(GetCategoryDisplayAssociationListReq req, String joinType) {
        IPage<CategoryDisplayEntityEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(GetCategoryDisplayAssociationListResp.class, "tcde.sort_no", Boolean.TRUE);
        params.put("joinType", joinType);
        IPage<CategoryDisplayEntityDTO> iPage = categoryDisplayEntityMapper.getCategoryDisplayAssociationList(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return iPage.convert(e -> CopierCopyUtils.convertTo(e, GetCategoryDisplayAssociationListResp.class));
        }

        // 按照类型分组
        HashMap<String, List<String>> hashMap = iPage.getRecords().stream()
                .collect(Collectors.groupingBy(
                        CategoryDisplayEntityDTO::getEntityType,
                        HashMap::new,
                        Collectors.mapping(
                                CategoryDisplayEntityDTO::getEntityCode,
                                Collectors.toList()
                        )
                ));

        //拼接数据
        Map<String, GetCategoryDisplayAssociationListResp> map = this.splicingDataByAssociationList(hashMap);

        //查询类目信息
        Map<String, GetCategoryDisplayAndCategoryInfoDTO> categoryMap = this.getCategoryDisplayAndCategoryInfo(hashMap);
        //转换返回
        IPage<GetCategoryDisplayAssociationListResp> resp = iPage.convert(e -> {
            e.setEntityTypeName(systemCacheService.getDictNameByCode(e.getEntityType()));
            e.setJoinTypeName(systemCacheService.getDictNameByCode(e.getJoinType()));
            return CopierCopyUtils.convertTo(e, GetCategoryDisplayAssociationListResp.class);
        });
        resp.getRecords()
                .forEach(e -> this.convertResp(e, map.get(e.getEntityCode()), categoryMap.get(e.getEntityCode())));
        return resp;
    }

    public List<GetCategoryDisplayAssociationListNoAuthResp> getCategoryDisplayAssociationListNoAuth(GetCategoryDisplayAssociationListReq req, String joinType) {
        IPage<CategoryDisplayEntityEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(GetCategoryDisplayAssociationListResp.class, "tcde.sort_no", Boolean.TRUE);
        params.put("joinType", joinType);
        IPage<CategoryDisplayEntityDTO> iPage = categoryDisplayEntityMapper.getCategoryDisplayAssociationList(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return Collections.emptyList();
        }
        //转换返回
        IPage<GetCategoryDisplayAssociationListResp> resp = iPage.convert(e -> {
            return CopierCopyUtils.convertTo(e, GetCategoryDisplayAssociationListResp.class);
        });
        List<String> onlineStudyList = resp.getRecords().stream().filter(t -> CommonConstant.DICT_BUSINESS_PRODUCT_ONLINE_STUDY.equals(t.getEntityType()))
                .map(GetCategoryDisplayAssociationListResp::getEntityCode).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(onlineStudyList)) {
            onlineStudyList = new ArrayList<>();
        }

        List<GetCategoryDisplayAssociationListResp> categoryList = resp.getRecords().stream().filter(t -> CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY.equals(t.getEntityType())).collect(Collectors.toList());
        List<String> finalOnlineStudyList = onlineStudyList;
        /*categoryList.forEach(category -> {
            GetCategoryAssociationListReq getCategoryAssociationListReq = new GetCategoryAssociationListReq();
            getCategoryAssociationListReq.setCategoryCode(category.getEntityCode());
            getCategoryAssociationListReq.setCategoryType(CommonConstant.DICT_BUSINESS_PRODUCT_ONLINE_STUDY);
            getCategoryAssociationListReq.setPageSize(GlobalConstant.Number.TEN_THOUSAND_LONG);
            IPage<GetCategoryAssociationListResp> categoryAssociationList = categoryService.getCategoryAssociationList(getCategoryAssociationListReq);
            if (CollectionUtils.isNotEmpty(categoryAssociationList.getRecords())) {
                List<String> collect = categoryAssociationList.getRecords().stream().map(GetCategoryAssociationListResp::getCode).collect(Collectors.toList());
                finalOnlineStudyList.addAll(collect);
            }
        });*/
        if (CollectionUtils.isEmpty(finalOnlineStudyList)) {
            return Collections.emptyList();
        }
        List<GetCategoryDisplayAssociationListNoAuthDTO> getCategoryDisplayAssociationListNoAuthDTOList = onlineStudyMapper.getCategoryDisplayAssociationListNoAuth(finalOnlineStudyList);
        return CopierCopyUtils.convertTo(getCategoryDisplayAssociationListNoAuthDTOList, GetCategoryDisplayAssociationListNoAuthResp.class);
    }


    /**
     * 查询基础类目和展示类目的信息
     *
     * @param hashMap {@link HashMap}
     * @return {@link Map<String,GetCategoryDisplayAndCategoryInfoDTO>}
     * @author myk
     */
    private Map<String, GetCategoryDisplayAndCategoryInfoDTO> getCategoryDisplayAndCategoryInfo(HashMap<String, List<String>> hashMap) {
        List<String> category = hashMap.get(CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY);
        List<String> displayCategory = hashMap.get(CategoryConstant.ENTITY_TYPE_DISPLAY_CATEGORY);
        if (CollectionUtils.isEmpty(category) && CollectionUtils.isEmpty(displayCategory)) {
            return new HashMap<>(1);
        }
        return categoryDisplayEntityMapper.getCategoryDisplayAndCategoryInfo(
                        Stream.of(category, displayCategory).filter(Objects::nonNull).flatMap(Collection::stream).distinct().collect(Collectors.toList()))
                .stream()
                .collect(Collectors.toMap(
                        GetCategoryDisplayAndCategoryInfoDTO::getCode,
                        v -> v,
                        (k1, k2) -> k1
                ));
    }


    /**
     * 拼接返回值
     *
     * @param e
     * @param resp
     * @param dto
     */
    private void convertResp(GetCategoryDisplayAssociationListResp e, GetCategoryDisplayAssociationListResp resp, GetCategoryDisplayAndCategoryInfoDTO dto) {
        if (Objects.nonNull(resp)) {
            e.setType(resp.getType());
            e.setTypeName(resp.getTypeName());
            e.setEntityName(resp.getEntityName());
            e.setImage(resp.getImage());
            e.setStatus(resp.getStatus());
            e.setStatusName(resp.getStatusName());
        }
        if (Objects.nonNull(dto)) {
            e.setEntityName(dto.getEntityName());
            e.setTypeName(dto.getTypeName());
            e.setType(dto.getType());
            e.setStatus(dto.getStatus());
            e.setStatusName(systemCacheService.getDictNameByCode(dto.getStatus()));
        }
    }


    /**
     * 根据分组好的 Map(k是关联类型,v实体的code) 来查询所有数据
     *
     * @param hashMap {@link HashMap}
     * @return {@link Map} k是关联实体的 code
     */
    private Map<String, GetCategoryDisplayAssociationListResp> splicingDataByAssociationList(HashMap<String, List<String>> hashMap) {
        return Stream.of(
                        //线下课程
                        this.getResp(hashMap, CategoryConstant.CATEGORY_TYPE_OFFLINE_COURSES),
                        //线上课程
                        this.getResp(hashMap, CategoryConstant.CATEGORY_TYPE_ONLINE_COURSES),
                        //商品信息
                        this.getResp(hashMap, CategoryConstant.CATEGORY_TYPE_PHYSICAL_GOODS),
                        //品牌
                        this.getResp(hashMap, CategoryConstant.CATEGORY_TYPE_GOODS_BRAND)
                )
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(GetCategoryDisplayAssociationListResp::getCode, v -> v, (k, v) -> k));
    }


    /**
     * 获取数据
     *
     * @param hashMap
     * @param constant
     * @return
     */
    private List<GetCategoryDisplayAssociationListResp> getResp(HashMap<String, List<String>> hashMap, String constant) {
        List<String> list = hashMap.get(constant);
        if (CollectionUtils.isNotEmpty(list)) {
            switch (constant) {
               /* case CategoryConstant.CATEGORY_TYPE_OFFLINE_COURSES:
                    //线下课程
                    return offlineCourseService.getCategoryAssociationCourseList(list).stream()
                            .map(e -> {
                                GetCategoryDisplayAssociationListResp resp = CopierCopyUtils.convertTo(e, GetCategoryDisplayAssociationListResp.class);
                                resp.setEntityName(e.getName());
                                return resp;
                            })
                            .collect(Collectors.toList());*/

                case CategoryConstant.CATEGORY_TYPE_ONLINE_COURSES:
                    //线上课程
                    return onlineStudyService.getCategoryAssociationCourseList(list).stream()
                            .map(e -> {
                                GetCategoryDisplayAssociationListResp resp = CopierCopyUtils.convertTo(e, GetCategoryDisplayAssociationListResp.class);
                                resp.setEntityName(e.getName());
                                return resp;
                            })
                            .collect(Collectors.toList());
              /*  case CategoryConstant.CATEGORY_TYPE_PHYSICAL_GOODS:
                    //商品
                    return super.getCategoryAssociationGoodsList(list).stream()
                            .map(e -> {
                                GetCategoryDisplayAssociationListResp resp = CopierCopyUtils.convertTo(e, GetCategoryDisplayAssociationListResp.class);
                                resp.setEntityName(e.getName());
                                return resp;
                            })
                            .collect(Collectors.toList());

                case CategoryConstant.CATEGORY_TYPE_GOODS_BRAND:
                    //品牌
                    return Collections.emptyList();*/
            }
        }
        return Collections.emptyList();
    }


    /**
     * @param records
     * @param configCode
     * @param token
     */
    private void createParameters(List<GetCategoryDisplayAssociationListResp> records, String configCode, String token) {
        Map<String, List<GetCategoryDisplayAssociationListResp>> contentMap = new HashMap<>(16);
        List<GetCategoryDisplayAssociationListResp> categoryList = new ArrayList<>();

        this.createContentMapAndCategoryList(records, contentMap, categoryList);

        if (categoryList.size() > 0) {
            this.matchingDataByCategoryList(categoryList, configCode, token);

        }
    }


    /**
     * 关联的类目处理
     *
     * @param categoryList
     * @param configCode
     * @param token
     */
    private void matchingDataByCategoryList(List<GetCategoryDisplayAssociationListResp> categoryList, String configCode, String token) {
        List<String> collect = categoryList.stream()
                .map(GetCategoryDisplayAssociationListResp::getCategoryDisplayCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            Map<String, GetNameAndConfigNameByCodeListDTO> dtoMap = categoryDisplayMapper.getNameAndConfigNameByCodeList(collect)
                    .stream().collect(Collectors.toMap(GetNameAndConfigNameByCodeListDTO::getCode, v -> v));
            ;
            if (dtoMap.isEmpty()) {
                categoryList.forEach(e -> {
                    e.setEntityTypeName(dtoMap.get(e.getCategoryDisplayCode()).getConfigName());
                    e.setEntityName(dtoMap.get(e.getCategoryDisplayCode()).getName());
                    //保存子类别
                    List<CategoryDisplayEntityDTO> childrenList = categoryDisplayEntityMapper.getChildrenCategoryDisplayList(e.getEntityCode(), CategoryConstant.JOIN_TYPE_CONTENT);
                    if (CollectionUtils.isNotEmpty(childrenList)) {

                        childrenList.forEach(f -> {
                            e.setEntityTypeName(systemCacheService.getDictNameByCode(f.getEntityType()));
                            e.setJoinTypeName(systemCacheService.getDictNameByCode(f.getJoinType()));
                        });
                        List<GetCategoryDisplayAssociationListResp> categoryDisplayList = CopierCopyUtils.convertTo(childrenList, GetCategoryDisplayAssociationListResp.class);
                        this.createParameters(categoryDisplayList, configCode, token);
                    }
                });
            }
        }

    }


    /**
     * 分割数据
     *
     * @param records
     * @param contentMap
     * @param categoryList
     */
    private void createContentMapAndCategoryList(List<GetCategoryDisplayAssociationListResp> records, Map<String, List<GetCategoryDisplayAssociationListResp>> contentMap, List<GetCategoryDisplayAssociationListResp> categoryList) {
        for (GetCategoryDisplayAssociationListResp record : records) {
            if (CategoryConstant.JOIN_TYPE_CATEGORY.equals(record.getJoinType())) {
                categoryList.add(record);
            }
            if (CategoryConstant.JOIN_TYPE_CONTENT.equals(record.getJoinType())) {
                List<GetCategoryDisplayAssociationListResp> list = contentMap.get(record.getEntityType());
                if (CollectionUtils.isEmpty(list)) {
                    list = new ArrayList<>();
                    list.add(record);
                    contentMap.put(record.getEntityType(), list);
                } else {
                    list.add(record);
                }
            }
        }
    }


    /**
     * 获取关联选择下拉框
     *
     * @param categoryDisplayConfigCode {@link String}展示类目配置code
     * @return
     */
    public List<GetRelatedContentResp> getRelatedContent(String categoryDisplayConfigCode) {
        List<CategoryDisplayEntityScopeEntity> list = categoryDisplayEntityScopeMapper
                .lambdaQuery()
                .select(CategoryDisplayEntityScopeEntity::getEntityBizType)
                .eq(CategoryDisplayEntityScopeEntity::getCategoryDisplayConfigCode, categoryDisplayConfigCode)
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        return list
                .stream()
                .filter(Objects::nonNull)
                .map(e -> new GetRelatedContentResp(e.getEntityBizType(), systemCacheService.getDictNameByCode(e.getEntityBizType())))
                .collect(Collectors.toList());
    }

    /**
     * 获取 所有展示类目配置的名称和code
     *
     * @return
     */
    public List<GetRelatedContentResp> getCategoryDisplayConfigList(String code) {
        if (CategoryConstant.ENTITY_TYPE_DISPLAY_CATEGORY.equals(code)) {
            //展示类目
            List<CategoryDisplayConfigEntity> list = categoryDisplayConfigMapper.lambdaQuery()
                    .select(CategoryDisplayConfigEntity::getName, CategoryDisplayConfigEntity::getCode)
                    .list();
            if (CollectionUtils.isEmpty(list)) {
                return Collections.emptyList();
            }
            return list.stream()
                    .map(e -> new GetRelatedContentResp(e.getCode(), e.getName()))
                    .collect(Collectors.toList());
        }

        /*if (CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY.equals(code)) {
            //基础类目
            List<CategoryConfigEntity> list = categoryConfigMapper.lambdaQuery()
                    .select(CategoryConfigEntity::getCode, CategoryConfigEntity::getName)
                    .list();
            if (CollectionUtils.isEmpty(list)) {
                return Collections.emptyList();
            }
            return list.stream()
                    .map(e -> new GetRelatedContentResp(e.getCode(), e.getName()))
                    .collect(Collectors.toList());
        }*/
        return Collections.emptyList();
    }


    /**
     * 关联内容接口
     *
     * @param req {@link ConnectCategoryDisplayByContentReq}
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean connectByCategoryDisplay(ConnectCategoryDisplayByContentReq req) {
        CategoryDisplayEntity categoryDisplayEntity = categoryDisplayMapper.selectByCode(req.getCategoryDisplayCode());
        if (Objects.isNull(categoryDisplayEntity)) {
            throw new BizException("找不到类目,code:{}", req.getCategoryDisplayCode());
        }
        CategoryDisplayConfigEntity categoryDisplayConfigEntity = categoryDisplayConfigMapper.selectByCode(categoryDisplayEntity.getCategoryDisplayConfigCode());
        if (Objects.isNull(categoryDisplayConfigEntity)) {
            throw new BizException("找不到类目,code:{}", categoryDisplayEntity.getCategoryDisplayConfigCode());
        }
        if (CommonConstant.YES.equals(categoryDisplayConfigEntity.getIsJoinDirectory()) && CommonConstant.TREE_IS_LEAF_NO.equals(categoryDisplayEntity.getIsLeaf())) {
            //查询当前节点是否是叶子节点
            throw new BizException("只能叶子节点关联内容,不能进行此操作!");
        }


        if (CollectionUtils.isNotEmpty(req.getCodeList())) {
            categoryDisplayEntityMapper.removeBatchByCodes(req.getCodeList(), req.getUserId());
        }

        List<CategoryDisplayEntityEntity> list = categoryDisplayEntityMapper.lambdaQuery()
                .select(CategoryDisplayEntityEntity::getEntityCode)
                .eq(CategoryDisplayEntityEntity::getCategoryDisplayCode, req.getCategoryDisplayCode())
                .list();
        Map<String, String> map = list.stream()
                .map(CategoryDisplayEntityEntity::getEntityCode)
                .collect(Collectors.toMap(k -> k, v -> v, (k1, k2) -> k1));

        //自增长
        AtomicInteger index = new AtomicInteger(1);
        List<CategoryDisplayEntityEntity> collect = req.getList().stream()
                .distinct()
                .filter(e -> StringUtils.isEmpty(map.get(e.getEntityCode())))
                .map(e -> {
                    CategoryDisplayEntityEntity categoryDisplayEntityEntity = new CategoryDisplayEntityEntity();
                    categoryDisplayEntityEntity.setJoinType(CategoryConstant.JOIN_TYPE_CONTENT);
                    categoryDisplayEntityEntity.setCreateBy(req.getUserId());
                    categoryDisplayEntityEntity.setCode(CodeGenerator.CATEGORY_DISPLAY_ENTITY_CODE.getCode());
                    categoryDisplayEntityEntity.setSortNo(this.getSortNo(req.getCategoryDisplayCode()) + index.getAndIncrement());
                    categoryDisplayEntityEntity.setCategoryDisplayCode(req.getCategoryDisplayCode());
                    categoryDisplayEntityEntity.setEntityCode(e.getEntityCode());
                    categoryDisplayEntityEntity.setEntityType(req.getEntityType());
                    categoryDisplayEntityEntity.setEntityId(e.getEntityId());
                    return categoryDisplayEntityEntity;
                })
                .collect(Collectors.toList());
        categoryDisplayEntityMapper.insertBatch(collect);
        //同步
        return categoryDisplayService.setUpSynchronization(new SetUpSynchronizationReq(Collections.singletonList(req.getCategoryDisplayCode()), req.getUserId()));
    }


    /**
     * 获取排序字段
     *
     * @param categoryDisplayCode
     * @return
     */
    private int getSortNo(String categoryDisplayCode) {
        return categoryDisplayEntityMapper.lambdaQuery()
                .eq(CategoryDisplayEntityEntity::getCategoryDisplayCode, categoryDisplayCode)
                .eq(CategoryDisplayEntityEntity::getDeleted, 0)
                .count().intValue();
    }


    /**
     * 关联类目
     *
     * @param categoryDisplayCode
     * @param list
     * @param userId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean connectCategoryDisplayByCategory(String categoryDisplayCode, List<ConnectCategoryDisplayByCategoryReqInfo> list, Long userId) {
        list.forEach(e -> {
            if (categoryDisplayCode.equals(e.getCode())) {
                throw new BizException("类目不能关联自己");
            }
        });
        categoryDisplayEntityMapper.lambdaUpdate()
                .set(CategoryDisplayEntityEntity::getDeleted, 1)
                .set(CategoryDisplayEntityEntity::getUpdateBy, userId)
                .set(CategoryDisplayEntityEntity::getCreateTime, LocalDateTime.now())
                .eq(CategoryDisplayEntityEntity::getCategoryDisplayCode, categoryDisplayCode)
                .in(CategoryDisplayEntityEntity::getEntityCode, list.stream().map(ConnectCategoryDisplayByCategoryReqInfo::getCode).collect(Collectors.toList()))
                .eq(CategoryDisplayEntityEntity::getJoinType, CategoryConstant.JOIN_TYPE_CATEGORY)
                .update();

        AtomicInteger sortNo = new AtomicInteger(this.getSortNo(categoryDisplayCode) + 1);
        List<CategoryDisplayEntityEntity> collect = list.stream()
                .map(e -> {
                    CategoryDisplayEntityEntity categoryDisplayEntityEntity = new CategoryDisplayEntityEntity();
                    categoryDisplayEntityEntity.setJoinType(CategoryConstant.JOIN_TYPE_CATEGORY);
                    categoryDisplayEntityEntity.setEntityType(e.getType());
                    categoryDisplayEntityEntity.setEntityId(e.getId());
                    categoryDisplayEntityEntity.setEntityCode(e.getCode());
                    categoryDisplayEntityEntity.setCategoryDisplayCode(categoryDisplayCode);
                    categoryDisplayEntityEntity.setCreateBy(userId);
                    categoryDisplayEntityEntity.setSortNo(sortNo.getAndIncrement());
                    categoryDisplayEntityEntity.setCode(CodeGenerator.CATEGORY_DISPLAY_ENTITY_CODE.getCode());
                    return categoryDisplayEntityEntity;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            categoryDisplayEntityMapper.insertBatch(collect);
            categoryDisplayService.setUpSynchronization(new SetUpSynchronizationReq(Collections.singletonList(categoryDisplayCode), userId));
        }
        return true;
    }

    /**
     * 递归设置PathId字段
     *
     * @param e       {@link CategoryDisplayEntity}
     * @param collect {@link List}
     * @param doList  {@link List}
     */
    private void recursionDownSettingPathId(CategoryDisplayEntity e, List<CategoryDisplayEntity> collect, List<CategoryDisplayEntity> doList) {
        if (CollectionUtils.isNotEmpty(collect)) {
            collect.forEach(f -> {
                f.setPathId(e.getPathId() + GlobalConstant.Symbol.COMMA + f.getId());
                this.recursionDownSettingPathId(
                        f,
                        doList.stream()
                                .filter(v -> v.getParentCode().equals(f.getCode()))
                                .collect(Collectors.toList()),
                        doList
                );
            });
        }

    }

    /**
     * 递归添加数据
     *
     * @param userId     用户名
     * @param map        所有的展示类目
     * @param code       展示类目配置code
     * @param e          子节点展示类目
     * @param entityMap  所有的展示类目的关联对象
     * @param doList     最后要新增的展示类目 初次是空的 往里面添加数据  如果不是顶级节点就一直递归往上  一直往里添加数据
     * @param entityList 最后要新增的展示类目关联对象 初次是空的  往里面添加数据  如果entityMap是空 则说明类目没有任何关联的实体 或者没有 选择关联实体  所以不添加数据
     * @param newMap     因为 e 修改了code 之后再从map里面取对象就会取不到导致数据错误 所以添加一个 newMap保存新老code 递归的时候可以获取父级code
     */
    private void createCategoryDisplayByRecursion(
            Long userId,
            Map<String, CategoryDisplayEntity> map,
            String code,
            CategoryDisplayEntity e,
            Map<String, List<CategoryDisplayEntityEntity>> entityMap,
            List<CategoryDisplayEntity> doList,
            List<CategoryDisplayEntityEntity> entityList,
            Map<String, String> newMap) {
        String categoryDisplayCode = CodeGenerator.CATEGORY_DISPLAY_CODE.getCode();
        if (Objects.nonNull(newMap.get(e.getCode()))) {
            return;
        }
        newMap.put(e.getCode(), categoryDisplayCode);
        newMap.put(categoryDisplayCode, e.getCode());
        String parentCode = GlobalConstant.DEFAULT_PARENT_CODE;
        //先查父级
        if (!e.getParentCode().equals(GlobalConstant.DEFAULT_PARENT_CODE)) {
            this.createCategoryDisplayByRecursion(userId, map, code, map.get(e.getParentCode()), entityMap, doList, entityList, newMap);
            parentCode = newMap.get(e.getParentCode());
        }

        if (MapUtils.isNotEmpty(entityMap)) {
            List<CategoryDisplayEntityEntity> entityDOS = entityMap.get(e.getCode());
            if (CollectionUtils.isNotEmpty(entityDOS)) {
                entityDOS.forEach(f -> {
                    f.setId(null);
                    f.setCode(CodeGenerator.CATEGORY_DISPLAY_ENTITY_CODE.getCode());
                    f.setCategoryDisplayCode(categoryDisplayCode);
                    f.setCreateBy(userId);
                    f.setUpdateBy(null);
                    f.setCreateTime(null);
                    f.setUpdateTime(null);
                });
                entityList.addAll(entityDOS);
            }
        }
        e.setCategoryDisplayConfigCode(code);
        e.setId(null);
        e.setCode(categoryDisplayCode);
        e.setParentCode(parentCode);
        e.setCreateBy(userId);
        e.setPathId(null);
        e.setUpdateTime(null);
        e.setUpdateBy(null);
        doList.add(e);
    }


    /**
     * 获取当前类目已关联的类目
     *
     * @param code
     * @return
     */
    public List<GetCategoryByCategoryDisplayResp> getCategoryByCategoryDisplay(String code) {
        List<GetCategoryByCategoryDisplayDTO> list = categoryDisplayEntityMapper
                .getCategoryByCategoryDisplay(code, CategoryConstant.JOIN_TYPE_CATEGORY, CategoryConstant.ENTITY_TYPE_DISPLAY_CATEGORY, CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY);
        if (CollectionUtils.isNotEmpty(list)) {
            list.forEach(e -> e.setTypeName(systemCacheService.getDictNameByCode(e.getType())));
        }
        return CopierCopyUtils.convertTo(list, GetCategoryByCategoryDisplayResp.class);

    }

    /**
     * 移除关联内容
     *
     * @param code   {@link String} 关联内容表code
     * @param userId {@link Long}   用户id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategoryDisplayEntity(String code, Long userId) {
        CategoryDisplayEntityEntity categoryDisplayEntityEntity = categoryDisplayEntityMapper.selectByCode(code);
        if (Objects.isNull(categoryDisplayEntityEntity)) {
            throw new BizException("找不到类目,code:{}", code);
        }

        //设置同步
        categoryDisplayService.setUpSynchronization(new SetUpSynchronizationReq(
                Collections.singletonList(categoryDisplayEntityEntity.getCategoryDisplayCode()),
                userId)
        );

        return categoryDisplayEntityMapper.removeBatchByCode(Collections.singletonList(code), userId) > 0;
    }

    /**
     * 设置排序
     *
     * @param categoryDisplayEntityCode {@link String}关联内容code
     * @param sortNo                    {@link Integer}排序
     * @param userId                    {@link Long}用户id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSort(String categoryDisplayEntityCode, Integer sortNo, Long userId) {
        CategoryDisplayEntityEntity categoryDisplayEntityEntity = categoryDisplayEntityMapper.selectByCode(categoryDisplayEntityCode);
        if (Objects.isNull(categoryDisplayEntityEntity)) {
            throw new BizException("[{0}]，该项数据不存在，请刷新后重试", categoryDisplayEntityCode);
        }
        if (Objects.nonNull(sortNo)) {
            // sortNo是Null  代表取消排序,  取消排序不需要替换
            if (sortNo < 0) {
                throw new BizException("排序不能设置为负数，请输入正确的排序数字");
            }
            categoryDisplayEntityMapper.updateSortToNull(categoryDisplayEntityEntity.getCategoryDisplayCode(), null, sortNo, userId);
        }
        categoryDisplayEntityMapper.updateSortToNull(null, categoryDisplayEntityCode, sortNo, userId);

        return categoryDisplayService.setUpSynchronization(new SetUpSynchronizationReq(
                Collections.singletonList(categoryDisplayEntityEntity.getCategoryDisplayCode()),
                userId
        ));
    }

    /**
     * 校验类目是否有资格关联类目
     * 1. 不能关联自己
     * 2. 只能查询当前类目的配置下  有没有其他类目关联了当前类目 ,不进行其他操作
     * ps:( a是单处关联,关联b,c类目,b c类目的关联内容不会做校验,只校验 a类目的配置下 有没有其他类目关联了 b/c类目)
     *
     * @param req
     * @return
     */
    public boolean checkWhetherItCanBeAssociatedByCategory(CheckWhetherItCanBeAssociatedByCategoryReq req) {
        if (req.getCategoryDisplayPassiveCodeList().contains(req.getCategoryDisplayCode())) {
            throw new BizException("类目不能关联自己");
        }
        //1. 查询类目配置,看看是不是单处关联    如果是多出关联就直接返回true
        CategoryDisplayConfigEntity ConfigEntity = categoryDisplayConfigMapper.selectByCode(req.getCategoryDisplayConfigCode());
        if (Objects.isNull(ConfigEntity)) {
            throw new BizException("找不到类目配置,code:{}", req.getCategoryDisplayConfigCode());
        }
        if (ConfigEntity.getJoinCondition().equals(CategoryConstant.JOIN_CONDITION_MULTIPLE_ASSOCIATION)) {
            return true;
        }
        //判断 isJoinDirectory字段
        if (ConfigEntity.getIsJoinDirectory().equals(CommonConstant.YES)) {
            CategoryDisplayEntity byCode = categoryDisplayMapper.selectByCode(req.getCategoryDisplayCode());
            if (CommonConstant.TREE_IS_LEAF_NO.equals(byCode.getIsLeaf())) {
                throw new BizException("只能叶子节点关联内容,不能进行此操作!");
            }
        }

        List<CategoryDisplayEntity> list = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getCode)
                .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, ConfigEntity.getCode())
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return true;
        }
        List<CategoryDisplayEntityEntity> resp = categoryDisplayEntityMapper.lambdaQuery()
                .in(CategoryDisplayEntityEntity::getCategoryDisplayCode, list.stream().map(CategoryDisplayEntity::getCode).collect(Collectors.toList()))
                .eq(CategoryDisplayEntityEntity::getEntityType, CategoryConstant.JOIN_TYPE_CATEGORY)
                .in(CategoryDisplayEntityEntity::getEntityCode, req.getCategoryDisplayPassiveCodeList())
                .list();
        if (CollectionUtils.isNotEmpty(resp)) {
            throw new BizException("[{0}]，该类目已被其他类目关联", req.getCategoryDisplayCode());
        }
        return true;
    }

    /**
     * 展示类目根据类目code和entityType 查询当前类目下已关联的内容不包含已关联的类目
     *
     * @param req
     * @return
     */
    public IPage<GetCategoryDisplayAssociationListResp> getCategoryDisplayAssociationListByCategoryCodeAndType(GetCategoryDisplayAssociationListByCategoryCodeAndTypeReq req) {
        if (req.getEntityType().equals(CategoryConstant.ENTITY_TYPE_DISPLAY_CATEGORY)) {
            //展示类目
            GetCategoryDisplayAssociationListReq newReq = CopierCopyUtils.convertTo(req, GetCategoryDisplayAssociationListReq.class);
            newReq.setCategoryDisplayCode(req.getCategoryCode());
            return this.getCategoryDisplayAssociationList(newReq, CategoryConstant.JOIN_TYPE_CONTENT);
        }
        /*if (req.getEntityType().equals(CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY)) {
            //基础类目
            CategoryDO oneByCode = categoryService.getOneByCode(req.getCategoryCode());
            GetCategoryAssociationListReq newReq = MapperCopyUtils.convertTo(req, GetCategoryAssociationListReq.class);
            CategoryConfigEntity categoryConfigEntity = categoryConfigMapper.lambdaQuery()
                    .select(CategoryConfigEntity::getCategoryType)
                    .eq(CategoryConfigEntity::getCode, oneByCode.getCategoryConfigCode())
                    .one();
            newReq.setCategoryType(categoryConfigEntity.getCategoryType());
            newReq.setCategoryCode(req.getCategoryCode());
            IPage<GetCategoryAssociationListResp> page = categoryService.getCategoryAssociationList(newReq);
            Map<String, String> dictMap = getDictMap(categoryConfigEntity.getCategoryType(), CategoryConstant.JOIN_TYPE_CONTENT);
            return page.convert(e -> {
                GetCategoryDisplayAssociationListResp resp = CopierCopyUtils.convertTo(e, GetCategoryDisplayAssociationListResp.class);
                resp.setJoinType(CategoryConstant.JOIN_TYPE_CONTENT);
                resp.setJoinTypeName(systemCacheService.getDictNameByCode(CategoryConstant.JOIN_TYPE_CONTENT));
                resp.setEntityType(categoryConfigEntity.getCategoryType());
                resp.setEntityTypeName(e.getCategoryTypeName());
                resp.setEntityName(e.getName());
                return resp;
            });
        }*/
        return new Page<>();
    }

    /**
     * 查询排序是否已被设置 true为已经被设置
     *
     * @param categoryDisplayCode {@link String}
     * @param sortNo              {@link Integer}
     * @return
     */
    public boolean querySortSet(String categoryDisplayCode, Integer sortNo) {
        return categoryDisplayEntityMapper.lambdaQuery()
                .eq(CategoryDisplayEntityEntity::getCategoryDisplayCode, categoryDisplayCode)
                .eq(CategoryDisplayEntityEntity::getSortNo, sortNo)
                .eq(CategoryDisplayEntityEntity::getDeleted, 0)
                .count() > 0;
    }


    /**
     * 查看当前内容是否可以关联,1.可以关联 返回true,  2.有问题则会报错
     *
     * @param req {@link CheckConnectCategoryDisplayByContentReq}
     * @return
     */
    public List<String> checkConnectCategoryDisplayByContent(CheckConnectCategoryDisplayByContentReq req) {
        // 1. 获取当前配置下所有的 类目关联的内容
        List<CategoryDisplayEntity> categoryDisplayEntityList = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getCode)
                .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, req.getCategoryDisplayConfigCode())
                .list();
        if (CollectionUtils.isEmpty(categoryDisplayEntityList)) {
            throw new BizException("该项数据不存在，请刷新后重试");
        }

        // 2. 获取当前配置下 所有关联的类目的内容
        List<CategoryDisplayEntityEntity> categoryDisplayEntityEntityList = categoryDisplayEntityMapper.lambdaQuery()
                .select(CategoryDisplayEntityEntity::getCode, CategoryDisplayEntityEntity::getJoinType, CategoryDisplayEntityEntity::getEntityCode)
                .in(CategoryDisplayEntityEntity::getCategoryDisplayCode,
                        categoryDisplayEntityList.stream()
                                .map(CategoryDisplayEntity::getCode)
                                .collect(Collectors.toList())
                )
                .list();
        if (CollectionUtils.isEmpty(categoryDisplayEntityEntityList)) {
            return Collections.emptyList();
        }

        Map<String, ConnectCategoryDisplayByContentReqInfo> map = req.getList().stream()
                .collect(Collectors.toMap(ConnectCategoryDisplayByContentReqInfo::getEntityCode, v -> v, (k1, k2) -> k1));
        // 3. 返回校验结果,如果是不通过则返回需要替换掉的code  关联的时候直接删除即可
        return Stream.of(categoryDisplayEntityMapper.lambdaQuery()
                                .select(CategoryDisplayEntityEntity::getCode, CategoryDisplayEntityEntity::getJoinType, CategoryDisplayEntityEntity::getEntityCode)
                                .eq(CategoryDisplayEntityEntity::getJoinType, CategoryConstant.JOIN_TYPE_CONTENT)
                                .in(CategoryDisplayEntityEntity::getCategoryDisplayCode, categoryDisplayEntityEntityList.stream()
                                        .map(CategoryDisplayEntityEntity::getCode)
                                        .collect(Collectors.toList()))
                                .list(),
                        categoryDisplayEntityEntityList)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .filter(f -> Objects.nonNull(map.get(f.getEntityCode())))
                .map(CategoryDisplayEntityEntity::getCode)
                .collect(Collectors.toList());
    }


    /**
     * 分页查询当前类目关联的所有实体
     *
     * @param req {@link PageQueryCategoryEntityReq}
     * @return
     */
    public IPage<PageQueryCategoryEntityResp> pageQueryCategoryEntity(PageQueryCategoryEntityReq req) {
        IPage<CategoryDisplayProductDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        params.put("orderByColumn", "tcdp.sort_no");
        IPage<CategoryDisplayProductDTO> resp = categoryDisplayProductMapper.pageQueryCategoryEntity(page, params);
        if (CollectionUtils.isEmpty(resp.getRecords())) {
            return resp.convert(e -> CopierCopyUtils.convertTo(e, PageQueryCategoryEntityResp.class));
        }
        Map<String, PageQueryCategoryEntityResp> respMap = this.getEntityDataByCode(
                resp.getRecords()
                        .stream()
                        .map(e -> new GetEntityDataByCodeDTO(e.getProductCode(), e.getProductType()))
                        .collect(Collectors.toList())
        );

        return resp.convert(e -> {
            PageQueryCategoryEntityResp iPage = respMap.get(e.getProductCode());
            iPage.setProductClassificationCode(e.getProductType());
            iPage.setProductClassificationName(systemCacheService.getDictNameByCode(e.getProductType()));
            return iPage;
        });
    }

    /**
     * 展示类目获取数据
     *
     * @param list {@link GetEntityDataByCodeDTO}
     * @return
     */
    public Map<String, PageQueryCategoryEntityResp> getEntityDataByCode(List<GetEntityDataByCodeDTO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new HashMap<>();
        }
        //创建需要查询的List
        ArrayList<String> offlineCourseList = new ArrayList<>();
        ArrayList<String> onlineCourseList = new ArrayList<>();
        ArrayList<String> goodsInfoList = new ArrayList<>();
        ArrayList<String> brandInfoList = new ArrayList<>();
        list.forEach(e -> {
            if (e.getType().equals(CategoryConstant.CATEGORY_TYPE_OFFLINE_COURSES)) {
                offlineCourseList.add(e.getCode());
            }
            if (e.getType().equals(CategoryConstant.CATEGORY_TYPE_ONLINE_COURSES)) {
                onlineCourseList.add(e.getCode());
            }
            if (e.getType().equals(CategoryConstant.CATEGORY_TYPE_PHYSICAL_GOODS)) {
                goodsInfoList.add(e.getCode());
            }
            if (e.getType().equals(CategoryConstant.CATEGORY_TYPE_GOODS_BRAND)) {
                brandInfoList.add(e.getCode());
            }
        });
        return Stream.of(
                        //查询  可改成操作
                        //offlineCourseService.getCategoryAssociationCourseList(offlineCourseList),
                        onlineStudyService.getCategoryAssociationCourseList(onlineCourseList)
                        //this.getCategoryAssociationGoodsList(goodsInfoList)
                )
                .map(e -> CopierCopyUtils.convertTo(e, PageQueryCategoryEntityResp.class))
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(PageQueryCategoryEntityResp::getCode, v -> v, (k1, k2) -> k1));
    }

    /**
     * 重新设置待同步时间
     *
     * @param list
     */
    public void updateProductStatusByCodeList(List<String> list) {
        if (CollectionUtils.isNotEmpty(list)) {
            categoryDisplayMapper.lambdaUpdate()
                    //设置状态为待同步
                    .set(CategoryDisplayEntity::getSyncProductStatus, CategoryConstant.SYNC_PRODUCT_STATUS_WAIT)
                    .in(CategoryDisplayEntity::getCode, list)
                    .update();
        }
    }


    /**
     * 定时任务同步接口
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean jobCategoryDisplaySynchronization() {
        // 获取 展示类目同步失败
        CategoryDisplayEntity categoryDisplayEntity = categoryDisplayMapper.lambdaQuery()
                .in(CategoryDisplayEntity::getSyncProductStatus, Arrays.asList(CategoryConstant.SYNC_PRODUCT_STATUS_FAIL, CategoryConstant.SYNC_PRODUCT_STATUS_WAIT))
                .or()
                .isNull(CategoryDisplayEntity::getSyncProductStatus)
                .one();
        if (Objects.isNull(categoryDisplayEntity)) {
            return Boolean.TRUE;
        }
        try {
            //修改同步数据
            categoryDisplayEntity.setSyncProductTime(LocalDateTime.now());
            categoryDisplayEntity.setSyncProductStatus(CategoryConstant.SYNC_PRODUCT_STATUS_SUCCESS);
            categoryDisplayMapper.updateById(categoryDisplayEntity);
            // 删除保存好的展示类目内容
            this.deleteDisplayCategoryProduct(categoryDisplayEntity.getCode());
            // 查询展示类目关联的内容和类目
            List<CategoryDisplayEntityEntity> categoryDisplayEntityList = categoryDisplayEntityMapper.lambdaQuery()
                    .eq(CategoryDisplayEntityEntity::getCategoryDisplayCode, categoryDisplayEntity.getCode())
                    .list();
            if (CollectionUtils.isEmpty(categoryDisplayEntityList)) {
                return Boolean.TRUE;
            }
            //基础类目和展示类目停用之后不会进行同步操作
            Map<String, String> map = categoryDisplayEntityMapper.getCategoryDisplayAndCategoryInfo(
                            categoryDisplayEntityList.stream()
                                    .filter(e -> e.getJoinType().equals(CategoryConstant.JOIN_TYPE_CATEGORY))
                                    .map(CategoryDisplayEntityEntity::getEntityCode)
                                    .collect(Collectors.toList()))
                    .stream()
                    .filter(e -> Objects.nonNull(e.getStatus()))
                    .collect(Collectors.toMap(
                            GetCategoryDisplayAndCategoryInfoDTO::getCode,
                            GetCategoryDisplayAndCategoryInfoDTO::getStatus,
                            (k1, k2) -> k1
                    ));

            //获取展示类目
            Map<String, List<CategoryDisplayProductEntity>> categoryDisplayMap = this.getCategoryProductByCategoryDisplay(
                    categoryDisplayEntityList.stream()
                            .filter(e -> e.getJoinType().equals(CategoryConstant.JOIN_TYPE_CATEGORY) && e.getEntityType().equals(CategoryConstant.ENTITY_TYPE_DISPLAY_CATEGORY))
                            .filter(e -> Objects.nonNull(map.get(e.getEntityCode())) && CommonConstant.DICT_STATUS_ENABLE.equals(map.get(e.getEntityCode())))
                            .map(CategoryDisplayEntityEntity::getEntityCode)
                            .collect(Collectors.toList()));

            //获取基础类目
            Map<String, List<CategoryDisplayProductEntity>> categoryMap = this.getCategoryProductBtByCategory(
                    categoryDisplayEntityList.stream()
                            .filter(e -> e.getJoinType().equals(CategoryConstant.JOIN_TYPE_CATEGORY) && e.getEntityType().equals(CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY))
                            .filter(e -> Objects.nonNull(map.get(e.getEntityCode())) && CommonConstant.DICT_STATUS_ENABLE.equals(map.get(e.getEntityCode())))
                            .map(CategoryDisplayEntityEntity::getEntityCode)
                            .collect(Collectors.toList()));

            //循环拼接用于新增
            List<CategoryDisplayProductEntity> list = new ArrayList<>();
            categoryDisplayEntityList.forEach(e -> {
                if (e.getEntityType().equals(CategoryConstant.ENTITY_TYPE_DISPLAY_CATEGORY)) {
                    //展示类目
                    this.createDisplayCategoryProduct(list, e, categoryDisplayMap);
                }
                if (e.getEntityType().equals(CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY)) {
                    //基础类目
                    this.createDisplayCategoryProduct(list, e, categoryMap);
                }
                if (e.getJoinType().equals(CategoryConstant.JOIN_TYPE_CONTENT)) {
                    //关联内容
                    this.createDisplayCategoryProduct(list, e, null);
                }
            });
            //保存新数据
            categoryDisplayProductMapper.insertBatch(list);
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            //修改同步数据
            categoryDisplayEntity.setSyncProductTime(LocalDateTime.now());
            categoryDisplayEntity.setSyncProductStatus(CategoryConstant.SYNC_PRODUCT_STATUS_FAIL);
            categoryDisplayMapper.updateById(categoryDisplayEntity);
            return Boolean.FALSE;
        }
    }

    /**
     * 获取基础类目的关联内容
     *
     * @param list
     * @return
     */
    private Map<String, List<CategoryDisplayProductEntity>> getCategoryProductBtByCategory(List<String> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Maps.newHashMap();
        }
        //查询产品信息
        //查线上课程
        List<GetCategoryProductByCategoryResp> respList = new ArrayList<>();
        //线下课程
        //respList.addAll(offlineCourseService.getCategoryProductByCategory(list));
        //线上课程
        respList.addAll(onlineStudyService.getCategoryProductByCategory(list));
        //商品
        //respList.addAll(goodsInfoService.getCategoryProductByCategory(list));
        if (CollectionUtils.isEmpty(respList)) {
            return Maps.newHashMap();
        }
        return respList.stream()
                .map(e -> {
                    CategoryDisplayProductEntity resp = new CategoryDisplayProductEntity();
                    resp.setSortNo(e.getSortNo());
                    resp.setProductType(e.getType());
                    resp.setProductCode(e.getCode());
                    //此时的展示类目code 其实是基础类目code 只是用来map分组,分组后再get时候重新设置展示类目code
                    resp.setCategoryDisplayCode(e.getCategoryCode());
                    return resp;
                })
                .collect(Collectors.groupingBy(CategoryDisplayProductEntity::getCategoryDisplayCode));
    }


    /**
     * 获取展示类目的关联内容
     *
     * @param list
     * @return
     */
    private Map<String, List<CategoryDisplayProductEntity>> getCategoryProductByCategoryDisplay(List<String> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new HashMap<>(1);
        }
        List<CategoryDisplayEntityEntity> categoryDisplayEntityEntityList = categoryDisplayEntityMapper.lambdaQuery()
                .select(CategoryDisplayEntityEntity::getCategoryDisplayCode,
                        CategoryDisplayEntityEntity::getEntityCode,
                        CategoryDisplayEntityEntity::getEntityId,
                        CategoryDisplayEntityEntity::getSortNo,
                        CategoryDisplayEntityEntity::getEntityType)
                .in(CategoryDisplayEntityEntity::getCategoryDisplayCode, list)
                .eq(CategoryDisplayEntityEntity::getJoinType, CategoryConstant.JOIN_TYPE_CONTENT)
                .list();
        if (CollectionUtils.isEmpty(categoryDisplayEntityEntityList)) {
            return new HashMap<>(1);
        }
        return categoryDisplayEntityEntityList.stream()
                .map(e -> {
                    CategoryDisplayProductEntity categoryDisplayProductEntity = new CategoryDisplayProductEntity();
                    categoryDisplayProductEntity.setProductCode(e.getEntityCode());
                    categoryDisplayProductEntity.setProductType(e.getEntityType());
                    categoryDisplayProductEntity.setCategoryDisplayCode(e.getCategoryDisplayCode());
                    categoryDisplayProductEntity.setSortNo(Objects.isNull(e.getSortNo()) ? 1 : e.getSortNo());
                    return categoryDisplayProductEntity;
                })
                .collect(Collectors.groupingBy(CategoryDisplayProductEntity::getCategoryDisplayCode));
    }


    /**
     * 组装 数据
     *
     * @param list
     * @param categoryDisplayEntityEntity
     */
    private void createDisplayCategoryProduct(List<CategoryDisplayProductEntity> list, CategoryDisplayEntityEntity categoryDisplayEntityEntity, Map<String, List<CategoryDisplayProductEntity>> map) {
        categoryDisplayEntityEntity.setSortNo(Objects.isNull(categoryDisplayEntityEntity.getSortNo()) ? 100 << 16 : categoryDisplayEntityEntity.getSortNo() << 16);
        if (categoryDisplayEntityEntity.getJoinType().equals(CategoryConstant.JOIN_TYPE_CONTENT)) {
            CategoryDisplayProductEntity categoryDisplayProductEntity = new CategoryDisplayProductEntity();
            categoryDisplayProductEntity.setProductCode(categoryDisplayEntityEntity.getEntityCode());
            categoryDisplayProductEntity.setProductType(categoryDisplayEntityEntity.getEntityType());
            categoryDisplayProductEntity.setCategoryDisplayCode(categoryDisplayEntityEntity.getCategoryDisplayCode());
            categoryDisplayProductEntity.setTreeEncode(categoryDisplayEntityEntity.getCategoryDisplayCode());
            categoryDisplayProductEntity.setSortNo(categoryDisplayEntityEntity.getSortNo());
            categoryDisplayProductEntity.setUpdateTime(LocalDateTime.now());
            list.add(categoryDisplayProductEntity);
        } else if (categoryDisplayEntityEntity.getJoinType().equals(CategoryConstant.JOIN_TYPE_CATEGORY)) {
            List<CategoryDisplayProductEntity> categoryDisplayProductEntityList = map.get(categoryDisplayEntityEntity.getEntityCode());
            if (CollectionUtils.isNotEmpty(categoryDisplayProductEntityList)) {
                categoryDisplayProductEntityList.forEach(e -> {
                    e.setCategoryDisplayCode(categoryDisplayEntityEntity.getCategoryDisplayCode());
                    e.setSortNo(categoryDisplayEntityEntity.getSortNo() + e.getSortNo());
                    e.setTreeEncode(categoryDisplayEntityEntity.getCategoryDisplayCode() + ">" + categoryDisplayEntityEntity.getEntityCode());
                    list.add(e);
                });
            }
        }
    }


    /**
     * 删除保存好的展示类目内容
     */
    private void deleteDisplayCategoryProduct(String code) {
        categoryDisplayProductMapper.lambdaUpdate()
                .set(CategoryDisplayProductEntity::getDeleted, 1)
                .set(CategoryDisplayProductEntity::getUpdateTime, LocalDateTime.now())
                .eq(CategoryDisplayProductEntity::getCategoryDisplayCode, code)
                .update();
    }


    /**
     * 获取所有配置权限校验
     *
     * <p>
     * 1.type 获取所有  用type 来区分是基础类目还是展示类目<br/>
     * 2.distinctCode 去重, 在查询其他类目的时候  不显示自己本身,  关联其他类目时<br/>
     * 3.categoryDisplayConfigCode 展示类目关联其他类目的时候用来查询自己的范围  所显示的类目配置<br/>
     * 4.categoryType,  在没有展示配置code时使用,直接查找包含此类型的类目配置<br/>
     * </P>
     *
     * @param req {@link GetCategoryConfigListReq}
     * @return {@link List<GetRelatedContentResp>}
     * @author myk
     */
    public List<GetRelatedContentResp> getCategoryConfigList(GetCategoryConfigListReq req) {

        if (CategoryConstant.ENTITY_TYPE_DISPLAY_CATEGORY.equals(req.getType())) {
            //展示类目
            List<CategoryDisplayEntityScopeEntity> list = Collections.emptyList();

            if (StringUtils.isNotBlank(req.getCategoryDisplayConfigCode())) {
                list = categoryDisplayEntityScopeMapper.lambdaQuery()
                        .select(CategoryDisplayEntityScopeEntity::getEntityBizType)
                        .eq(CategoryDisplayEntityScopeEntity::getCategoryDisplayConfigCode, req.getCategoryDisplayConfigCode())
                        .list();
            }

            List<CodeAndNameDTO> resp = categoryDisplayConfigMapper.getCategoryConfigList(
                    req.getCategoryType(),
                    list.stream().map(CategoryDisplayEntityScopeEntity::getEntityBizType).collect(Collectors.toList())
            );
            if (CollectionUtils.isEmpty(resp)) {
                return Collections.emptyList();
            }
            return resp.stream()
                    .map(e -> new GetRelatedContentResp(e.getCode(), e.getName()))
                    .filter(e -> !e.getCode().equals(req.getDistinctCode()))
                    .collect(Collectors.toList());
        }

        /*if (CategoryConstant.ENTITY_TYPE_BASIC_CATEGORY.equals(req.getType())) {
            //基础类目
            List<CategoryConfigEntity> list = categoryConfigMapper.lambdaQuery()
                    .select(CategoryConfigEntity::getCode, CategoryConfigEntity::getName)
                    .eq(StringUtils.areNotEmpty(req.getCategoryType()), CategoryConfigEntity::getCategoryType, req.getCategoryType())
                    .list();
            if (CollectionUtils.isEmpty(list)) {
                return Collections.emptyList();
            }
            return list.stream()
                    .map(e -> new GetRelatedContentResp(e.getCode(), e.getName()))
                    .filter(e -> !e.getCode().equals(req.getDistinctCode()))
                    .collect(Collectors.toList());
        }*/

        return Collections.emptyList();


    }


    /**
     * 查询类目,列表结构,无递归,根据关联内容
     *
     * @param req {@link Object}
     * @return {@link List<GetCategoryListByProductResp>}
     * @author myk
     */
    public List<GetCategoryListByProductResp> getCategoryListByProduct(CodeListRequest req) {
        List<CodeAndNameDTO> resp = categoryDisplayProductMapper.getCategoryListByProduct(req.getCodes());
        if (CollectionUtils.isEmpty(resp)) {
            return Collections.emptyList();
        }
        return CopierCopyUtils.convertTo(resp, GetCategoryListByProductResp.class);
    }


    /**
     * 韩克横私人定制之线下课程
     *
     * @param req {@link Object}
     * @return {@link IPage< PageCategoryEntityOfflineCategoryResp>}
     * @author myk
     */
    public IPage<PageCategoryEntityOfflineCategoryResp> pageCategoryEntityOfflineCategory(PageQueryCategoryEntityReq req) {
        Map<String, Object> params = req.toBeanMap(PageCategoryEntityOfflineCategoryResp.class, "tcdp.sort_no");
        IPage<CategoryDisplayProductDTO> resp = categoryDisplayProductMapper.pageQueryCategoryEntity(new Page<>(req.getPageNum(), req.getPageSize()), params);
        if (CollectionUtils.isEmpty(resp.getRecords())) {
            return resp.convert(e -> CopierCopyUtils.convertTo(e, PageCategoryEntityOfflineCategoryResp.class));
        }
        Map<String, PageQueryCategoryEntityResp> respMap = this.getEntityDataByCode(
                resp.getRecords()
                        .stream()
                        .map(e -> new GetEntityDataByCodeDTO(e.getProductCode(), e.getProductType()))
                        .collect(Collectors.toList())
        );

        return resp.convert(e -> {
            PageQueryCategoryEntityResp iPage = respMap.get(e.getProductCode());
            iPage.setProductClassificationCode(e.getProductType());
            iPage.setProductClassificationName(systemCacheService.getDictNameByCode(e.getProductType()));
            PageCategoryEntityOfflineCategoryResp convert = CopierCopyUtils.convertTo(iPage, PageCategoryEntityOfflineCategoryResp.class);
            convert.setCourseName(iPage.getName());
            convert.setCourseType(iPage.getType());
            convert.setCourseTypeName(iPage.getTypeName());
            return convert;
        });

    }


    /**
     * 获取类目名称
     *
     * @param codeList {@link Object}
     * @return {@link List<QueryChildrenCategoryByCodeResp>}
     * @author myk
     */
    public List<QueryChildrenCategoryByCodeResp> getCategoryNameByCodeList(List<String> codeList) {
        return categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getCode, CategoryDisplayEntity::getParentCode, CategoryDisplayEntity::getPathName, CategoryDisplayEntity::getCategoryName)
                .in(CategoryDisplayEntity::getCode, codeList)
                .list()
                .stream()
                .map(e -> CopierCopyUtils.convertTo(e, QueryChildrenCategoryByCodeResp.class))
                .collect(Collectors.toList());
    }

    public List<String> getProductCodeByCategoryDisplayProductCode(GetProductCodeByCategoryDisplayProductCodeReq req) {
        if (StringUtils.isEmpty(req.getCategoryDisplayCode()) && StringUtils.isEmpty(req.getCategoryDisplayConfigCode())) {
            return Collections.emptyList();
        }
        return categoryDisplayProductMapper.getProductCodeByCategoryDisplayProductCode(req.getCategoryDisplayCode(), req.getCategoryDisplayConfigCode());
    }


    /**
     * 查询展示类目子级
     *
     * @param code {@link Object}
     * @return {@link Object}
     * @author myk
     */
    public List<GetCategoryDisplayResp> getCategoryDisplayChild(String code) {
        List<CategoryDisplayEntity> list = categoryDisplayMapper.lambdaQuery()
                .eq(CategoryDisplayEntity::getParentCode, code)
                .orderByAsc(CategoryDisplayEntity::getTreeEncode)
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(e -> {
                    GetCategoryDisplayResp resp = CopierCopyUtils.convertTo(e, GetCategoryDisplayResp.class);
                    //resp.setImgIcon(WebUrlHelper.getStaticUrl(e.getImgIcon()));
                    return resp;
                })
                .collect(Collectors.toList());
    }


    /**
     * 根据类目配置code获取所有的关联内容的code
     *
     * @param req {@link Object}
     * @return {@link List<GetProductCodeByCategoryDisplayConfigCodeResp>}
     * @author myk
     */
    public List<GetProductCodeByCategoryDisplayConfigCodeResp> getProductCodeByCategoryDisplayConfigCode(GetProductCodeByCategoryDisplayProductCodeReq req) {
        List<CategoryDisplayProductEntity> resp = categoryDisplayProductMapper.getProductCodeByCategoryDisplayConfigCode(req.getCategoryDisplayCode(), req.getCategoryDisplayConfigCode());
        return resp.stream()
                .map(e -> CopierCopyUtils.convertTo(e, GetProductCodeByCategoryDisplayConfigCodeResp.class))
                .collect(Collectors.toList());
    }


    /**
     * 内部调用,递归查询子节点
     *
     * @param req {@link Object}
     * @return {@link List<String>}
     * @author myk
     */
    public List<String> getAllCategoryCodeByDisplayCategoryCode(CodeRequest req) {
        List<CategoryDisplayEntity> resp = categoryDisplayMapper.getCategoryAndChildren(req.getCode());
        if (CollectionUtils.isEmpty(resp)) {
            return Collections.emptyList();
        }
        return resp.stream()
                .map(CategoryDisplayEntity::getCode)
                .distinct()
                .collect(Collectors.toList());
    }


    /**
     * 展示类目获取 关联者信息 (包括当前节点的子节点)
     *
     * @param code {@link String}
     * @return {@link List<GetAssociatedPersonResp>}
     * @author myk
     */
    public List<GetAssociatedPersonResp> getAssociatedPerson(String code) {
        //查询出所有的子节点
        List<CategoryDisplayEntity> categoryCodeList = categoryDisplayMapper.getCategoryAndChildren(code);

        //查看子节点被哪些类目关联
        List<GetAssociatedPersonDTO> resp = categoryDisplayEntityMapper.getAssociatedPerson(categoryCodeList.stream().map(CategoryDisplayEntity::getCode).collect(Collectors.toList()));

        if (CollectionUtils.isEmpty(resp)) {
            return Collections.emptyList();
        }

        return resp.stream()
                .distinct()
                .map(e -> {
                    GetAssociatedPersonResp obj = CopierCopyUtils.convertTo(e, GetAssociatedPersonResp.class);
                    obj.setCategoryDisplayConfigStatusName(systemCacheService.getDictNameByCode(obj.getCategoryDisplayConfigStatus()));
                    return obj;
                })
                .collect(Collectors.toList());
    }


    /**
     * 根据categoryConfigCode获取所有的categoryCode
     *
     * @param code {@link String}
     * @return {@link List<String>}
     * @author myk
     */
    public List<String> getCategoryCodeByCategoryConfigCode(String code) {
        return categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getCode)
                .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, code)
                .list()
                .stream()
                .map(CategoryDisplayEntity::getCode)
                .collect(Collectors.toList());
    }


    /**
     * 产品库撤销关联后重新同步战术类目数据
     * 删除 t_category_display_entity,t_category_display_product 关联的数据即可,不需要再次同步
     *
     * @param req {@link ResynchronizeByProductLibraryReq}
     * @return {@link Boolean}
     * @author myk
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean resynchronizeByProductLibrary(ResynchronizeByProductLibraryReq req) {

        List<CategoryDisplayConfigEntity> categoryDisplayConfigEntityList = categoryDisplayConfigMapper.lambdaQuery()
                .select(CategoryDisplayConfigEntity::getCode)
                .in(CategoryDisplayConfigEntity::getCategoryBizType, req.getCodeList())
                .list();
        if (CollectionUtils.isEmpty(categoryDisplayConfigEntityList)) {
            log.warn("没有找到当前类型的展示类目:" + req.getType());
            return Boolean.TRUE;
        }
        List<CategoryDisplayEntity> categoryDisplayEntityList = categoryDisplayMapper.lambdaQuery()
                .select(CategoryDisplayEntity::getCode)
                .in(CategoryDisplayEntity::getCategoryDisplayConfigCode, categoryDisplayConfigEntityList.stream().map(CategoryDisplayConfigEntity::getCode).collect(Collectors.toList()))
                .list();

        if (CollectionUtils.isEmpty(categoryDisplayEntityList)) {
            return Boolean.TRUE;
        }
        List<String> collect = categoryDisplayEntityList.stream().map(CategoryDisplayEntity::getCode).collect(Collectors.toList());
        categoryDisplayEntityMapper.lambdaUpdate()
                .set(CategoryDisplayEntityEntity::getDeleted, 1)
                .set(CategoryDisplayEntityEntity::getUpdateBy, req.getUserId())
                .set(CategoryDisplayEntityEntity::getUpdateTime, LocalDateTime.now())
                .in(CategoryDisplayEntityEntity::getEntityCode, req.getCodeList())
                .in(CategoryDisplayEntityEntity::getCategoryDisplayCode, collect)
                .update();
        categoryDisplayProductMapper.lambdaUpdate()
                .set(CategoryDisplayProductEntity::getDeleted, 1)
                .set(CategoryDisplayProductEntity::getUpdateBy, req.getUserId())
                .set(CategoryDisplayProductEntity::getUpdateTime, LocalDateTime.now())
                .in(CategoryDisplayProductEntity::getProductCode, req.getCodeList())
                .in(CategoryDisplayProductEntity::getCategoryDisplayCode, collect)
                .update();

        return Boolean.TRUE;
    }


    /**
     * 获取展示类目下关联的所有产品code (包含子节点,类目关联数据)
     *
     * @param code {@link String}
     * @return {@link List<String>}
     * @author myk
     */
    public List<String> getProductCodeByCategoryDisplayCode(String code) {
        List<String> collect = categoryDisplayMapper.getCategoryAndChildren(code)
                .stream()
                .map(CategoryDisplayEntity::getCode)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return Collections.emptyList();
        }
        return categoryDisplayProductMapper.lambdaQuery()
                .select(CategoryDisplayProductEntity::getProductCode)
                .in(CategoryDisplayProductEntity::getCategoryDisplayCode, collect)
                .list()
                .stream()
                .map(CategoryDisplayProductEntity::getProductCode)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }


    /**
     * 获取所有展示类目节点，没有关联商品的类目剔除掉
     *
     * @param code {@link String}
     * @return {@link List<GetCategoryDisplayResp>}
     * @author myk
     */
    public List<GetCategoryDisplayResp> getCategoryDisplaySimple(String code) {
        //查出所有
        List<CategoryDisplayEntity> list = categoryDisplayMapper.getCategorySimpleByConfigCode(code);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream()
                .filter(e -> e.getParentCode().equals(CommonConstant.TREE_IS_LEAF_NO))
                .map(e -> CopierCopyUtils.convertTo(e, GetCategoryDisplayResp.class))
                .peek(e -> this.assemblingChildren(e, list))
                .sorted(Comparator.comparing(GetCategoryDisplayResp::getId))
                .collect(Collectors.toList());
    }


    public List<GetGoodsCategoryListResp> getCategoryDisplayByProductCode(String codes) {
        if (StringUtils.isEmpty(codes)) {
            return Collections.emptyList();
        }
        return CopierCopyUtils.convertTo(categoryDisplayProductMapper.getCategoryDisplayByProductCode(Arrays.asList(codes.split(","))), GetGoodsCategoryListResp.class);
    }

    public List<GetCategoryDisplayAssociationListNoAuthResp> getCategoryDisplayAllStudyOnline(GetCategoryDisplayAllStudyOnlineReq req) throws IOException {
        //获取展示类目所有二级类目
        List<String> secondCategoryCodes = categoryDisplayMapper.lambdaQuery()
                .eq(CategoryDisplayEntity::getCategoryDisplayConfigCode, req.getCategoryDisplayConfigCode())
                .eq(CategoryDisplayEntity::getParentCode, req.getCategoryDisplayCode())
                .list()
                .stream().map(CategoryDisplayEntity::getCode)
                .collect(Collectors.toList());
        //查一二级类目
        secondCategoryCodes.add(req.getCategoryDisplayCode());
        //ES搜索
        //SearchRequest searchRequest = new SearchRequest();
        //SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        //BoolQueryBuilder query = buildQuery(secondCategoryCodes);
        //searchRequest.indices(SearchIndexConstant.Alias.ALIAS_FULL_ONLINE_STUDY);
        //searchSourceBuilder.query(query);
        //searchRequest.source(searchSourceBuilder);
        //SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        //SearchHit[] hits = search.getHits().getHits();
        //return Arrays.stream(hits).map(SearchHit::getSourceAsString).map(sourceAsString -> JSON.parseObject(sourceAsString, OnlineStudyFullResp.class))
        //         .map(e->CopierCopyUtils.convertTo(e,GetCategoryDisplayAssociationListNoAuthResp.class)
        //         ).distinct().collect(Collectors.toList());
        //}

        //private BoolQueryBuilder buildQuery(List<String> secondCategoryCodes) {
        //    BoolQueryBuilder query = QueryBuilders.boolQuery();
        //    query.filter(QueryBuilders.termsQuery("categories.category_display_code.keyword", secondCategoryCodes.toArray()));
        //    //课程为上架状态
        //    query.filter(QueryBuilders.termQuery("status", CourseConstant.DICT_COURSE_STATUS_ON_SHELF));
        //    return query;
        return Collections.emptyList();
    }
}
