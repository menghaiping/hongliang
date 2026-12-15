package com.yoao.plugin.hl.service.onlineStudy;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeListRequest;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.exception.ErrorCodeEnum;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.*;
import com.yoao.plugin.hl.entity.material.MaterialManagementEntity;
import com.yoao.plugin.hl.mapper.material.MaterialManagementMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.onlineStudy.GetMaterialManagementResp;
import com.yoao.plugin.hl.vo.onlineStudy.MaterialManagementListResp;
import com.yoao.plugin.hl.vo.onlineStudy.MaterialManagementTreeResp;
import com.yoao.plugin.hl.vo.title.ListUsernamesResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author tdd
 * @date 2026/10/19 14:39
 */
@Slf4j
@Service
public class MaterialManagementServiceImpl {

    @Autowired
    private MaterialManagementMapper materialManagementMapper;
    @Autowired
    private SystemCacheService systemCacheService;

    /**
     * 新增素材管理（类目/素材）
     *
     * @param req 新增参数
     * @return 新增数据的id
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean addMaterialManagement(AddMaterialManagementReq req) {
        String parentCode = StringUtils.isBlank(req.getParentCode()) ? GlobalConstant.DEFAULT_PARENT_CODE : req.getParentCode();
        MaterialManagementEntity parent = this.getParentByCode(parentCode);

        MaterialManagementEntity entity = CopierCopyUtils.convertTo(req, MaterialManagementEntity.class);
        entity.setCode(CodeGenerator.MATERIAL_MANAGEMENT_CODE.getShortCode());
        entity.setParentCode(parentCode);
        entity.setTreeEncode(this.generateTreeEncode(parentCode, parent));
        // 新增节点默认没有子节点
        entity.setIsLeaf(CommonConstant.TREE_IS_LEAF_YES);
        entity.setCreateBy(req.getUserId());
        // 先保存拿到自增id，再生成 pathName、pathId
        materialManagementMapper.save(entity);

        if (Objects.isNull(parent)) {
            entity.setPathName(entity.getCategoryName());
            entity.setPathId(String.valueOf(entity.getId()));
        } else {
            entity.setPathName(parent.getPathName() + ">" + entity.getCategoryName());
            entity.setPathId(parent.getPathId() + GlobalConstant.Symbol.COMMA + entity.getId());
            this.updateParentToNotLeaf(parent, req.getUserId());
        }
        entity.setUpdateBy(req.getUserId());
        return materialManagementMapper.updateById(entity) > 0;
    }

    /**
     * 根据code修改类目名称
     *
     * @param req 修改参数
     * @return 是否修改成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMaterialManagement(UpdateMaterialManagementReq req) {
        return materialManagementMapper.lambdaUpdate()
                .set(MaterialManagementEntity::getCategoryName, req.getCategoryName())
                .set(MaterialManagementEntity::getUpdateBy, req.getUserId())
                .set(MaterialManagementEntity::getUpdateTime, LocalDateTime.now())
                .eq(MaterialManagementEntity::getCode, req.getCode())
                .update();
    }

    /**
     * 根据code查询素材管理详情
     *
     * @param code 编码
     * @return 素材管理详情
     */
    public GetMaterialManagementResp getMaterialManagementByCode(String code) {
        MaterialManagementEntity entity = materialManagementMapper.lambdaQuery()
                .eq(MaterialManagementEntity::getCode, code)
                .one();
        if (Objects.isNull(entity)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "素材管理数据不存在");
        }
        return CopierCopyUtils.convertTo(entity, GetMaterialManagementResp.class);
    }

    /**
     * 根据code删除素材管理层级（连同其下所有子节点/素材）
     *
     * @param req 节点编码
     * @return 是否删除成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteMaterialManagementLayer(CodeRequest req) {
        MaterialManagementEntity node = materialManagementMapper.lambdaQuery()
                .eq(MaterialManagementEntity::getCode, req.getCode())
                .one();
        if (Objects.isNull(node)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "素材管理数据不存在");
        }
        // 逻辑删除当前节点（tree_encode = 自身）及其所有后代（tree_encode 以 自身. 开头）
        return materialManagementMapper.lambdaUpdate()
                .set(MaterialManagementEntity::getDeleted, 1)
                .set(MaterialManagementEntity::getUpdateTime, LocalDateTime.now())
                .set(MaterialManagementEntity::getUpdateBy, req.getUserId())
                .and(wrapper -> wrapper.eq(MaterialManagementEntity::getTreeEncode, node.getTreeEncode())
                        .or()
                        .likeRight(MaterialManagementEntity::getTreeEncode, node.getTreeEncode() + GlobalConstant.Symbol.SPOT))
                .update();
    }

    /**
     * 根据code删除单个素材
     *
     * @param req 素材编码
     * @return 是否删除成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteMaterialManagement(CodeListRequest req) {
        return materialManagementMapper.lambdaUpdate()
                .set(MaterialManagementEntity::getDeleted, 1)
                .set(MaterialManagementEntity::getUpdateTime, LocalDateTime.now())
                .set(MaterialManagementEntity::getUpdateBy, req.getUserId())
                .in(MaterialManagementEntity::getCode, req.getCodes())
                .update();
    }

    /**
     * 迁移节点（通过 type 区分场景）：
     * 1. type = 1：类目树拖拽迁移，单个节点（类目）迁移到目标类目下；
     * 2. type = 2：素材迁移，codeList 传多个素材code，批量迁移到目标类目下。
     * 迁移时会同步更新被迁移节点及其所有后代的层级信息
     *
     * @param req 迁移参数
     * @return 是否迁移成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean moveMaterialManagement(MoveMaterialManagementReq req) {
        Integer type = req.getType();
        // 1-类目树迁移，2-素材迁移
        if (!Integer.valueOf(1).equals(type) && !Integer.valueOf(2).equals(type)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "迁移类型不正确");
        }
        String targetParentCode = StringUtils.isBlank(req.getTargetParentCode()) ? GlobalConstant.DEFAULT_PARENT_CODE : req.getTargetParentCode();

        // 组装待迁移节点code，并去重
        Set<String> codes = new LinkedHashSet<>();
        if (Objects.nonNull(req.getCodeList())) {
            req.getCodeList().stream().filter(StringUtils::isNotBlank).forEach(codes::add);
        }
        if (codes.isEmpty()) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "被迁移节点不能为空");
        }
        // 类目树迁移仅支持单个节点
        if (Integer.valueOf(1).equals(type) && codes.size() > 1) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "类目树迁移仅支持单个节点");
        }
        for (String code : codes) {
            this.moveNode(code, targetParentCode, req.getUserId());
        }
        return true;
    }

    /**
     * 迁移单个节点到目标父级类目下
     *
     * @param code             被迁移节点code
     * @param targetParentCode 目标父级类目code
     * @param userId           操作人
     */
    private void moveNode(String code, String targetParentCode, Long userId) {
        // 被迁移节点
        MaterialManagementEntity node = materialManagementMapper.lambdaQuery()
                .eq(MaterialManagementEntity::getCode, code)
                .one();
        if (Objects.isNull(node)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "素材管理数据不存在");
        }
        // 不允许移动到自身
        if (targetParentCode.equals(node.getCode())) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "不能移动到自身");
        }
        String oldParentCode = node.getParentCode();

        // 目标父级类目
        MaterialManagementEntity newParent = this.getParentByCode(targetParentCode);

        // 不允许移动到自身下级（避免成环）
        if (Objects.nonNull(newParent)
                && (newParent.getTreeEncode().equals(node.getTreeEncode())
                || newParent.getTreeEncode().startsWith(node.getTreeEncode() + GlobalConstant.Symbol.SPOT))) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "不能移动到自身的下级类目中");
        }
        // 同父级无需移动
        if (oldParentCode.equals(targetParentCode)) {
            return;
        }

        // 原父级（用于后续判断是否需要置为叶子节点）
        MaterialManagementEntity oldParent = GlobalConstant.DEFAULT_PARENT_CODE.equals(oldParentCode) ? null : this.getParentByCode(oldParentCode);

        // 计算被迁移节点的新层级信息
        Long childCount = materialManagementMapper.lambdaQuery()
                .eq(MaterialManagementEntity::getParentCode, targetParentCode)
                .count();
        String newTreeEncode = Objects.isNull(newParent)
                ? String.format("%06d", childCount + 1)
                : newParent.getTreeEncode() + GlobalConstant.Symbol.SPOT + String.format("%06d", childCount + 1);
        String newPathName = Objects.isNull(newParent)
                ? node.getCategoryName()
                : newParent.getPathName() + ">" + node.getCategoryName();
        String newPathId = Objects.isNull(newParent)
                ? String.valueOf(node.getId())
                : newParent.getPathId() + GlobalConstant.Symbol.COMMA + node.getId();

        String oldTreeEncode = node.getTreeEncode();
        String oldPathName = node.getPathName();
        String oldPathId = node.getPathId();

        // 更新被迁移节点本身
        MaterialManagementEntity nodeUpdate = new MaterialManagementEntity();
        nodeUpdate.setId(node.getId());
        nodeUpdate.setParentCode(targetParentCode);
        nodeUpdate.setTreeEncode(newTreeEncode);
        nodeUpdate.setPathName(newPathName);
        nodeUpdate.setPathId(newPathId);
        nodeUpdate.setUpdateBy(userId);
        materialManagementMapper.updateById(nodeUpdate);

        // 更新所有后代节点的层级信息（前缀替换）
        String oldPrefix = oldTreeEncode + GlobalConstant.Symbol.SPOT;
        String newPrefix = newTreeEncode + GlobalConstant.Symbol.SPOT;
        List<MaterialManagementEntity> descendants = materialManagementMapper.lambdaQuery()
                .likeRight(MaterialManagementEntity::getTreeEncode, oldPrefix)
                .list();
        for (MaterialManagementEntity child : descendants) {
            MaterialManagementEntity childUpdate = new MaterialManagementEntity();
            childUpdate.setId(child.getId());
            childUpdate.setTreeEncode(newPrefix + child.getTreeEncode().substring(oldTreeEncode.length() + 1));
            childUpdate.setPathName(newPathName + child.getPathName().substring(oldPathName.length()));
            childUpdate.setPathId(newPathId + child.getPathId().substring(oldPathId.length()));
            childUpdate.setUpdateBy(userId);
            materialManagementMapper.updateById(childUpdate);
        }

        // 新父级改为非叶子节点
        if (Objects.nonNull(newParent)) {
            this.updateParentToNotLeaf(newParent, userId);
        }
        // 旧父级若已无子节点，改为叶子节点
        if (Objects.nonNull(oldParent)) {
            Long remain = materialManagementMapper.lambdaQuery()
                    .eq(MaterialManagementEntity::getParentCode, oldParentCode)
                    .count();
            if (remain == 0) {
                MaterialManagementEntity oldParentUpdate = new MaterialManagementEntity();
                oldParentUpdate.setId(oldParent.getId());
                oldParentUpdate.setIsLeaf(CommonConstant.TREE_IS_LEAF_YES);
                oldParentUpdate.setUpdateBy(userId);
                materialManagementMapper.updateById(oldParentUpdate);
            }
        }
    }

    /**
     * 获取上级类目，一级类目返回null
     *
     * @param parentCode 上级类目编码
     * @return 上级类目
     */
    private MaterialManagementEntity getParentByCode(String parentCode) {
        if (GlobalConstant.DEFAULT_PARENT_CODE.equals(parentCode)) {
            return null;
        }
        MaterialManagementEntity parent = materialManagementMapper.lambdaQuery()
                .eq(MaterialManagementEntity::getCode, parentCode)
                .one();
        if (Objects.isNull(parent)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "上级类目不存在");
        }
        return parent;
    }

    /**
     * 生成层级拼接字符串，如：000001.000002
     *
     * @param parentCode 上级类目编码
     * @param parent     上级类目
     * @return 层级拼接字符串
     */
    private String generateTreeEncode(String parentCode, MaterialManagementEntity parent) {
        Long childCount = materialManagementMapper.lambdaQuery()
                .eq(MaterialManagementEntity::getParentCode, parentCode)
                .count();
        if (Objects.isNull(parent)) {
            return String.format("%06d", childCount + 1);
        }
        return parent.getTreeEncode() + GlobalConstant.Symbol.SPOT + String.format("%06d", childCount + 1);
    }

    /**
     * 有子节点后把上级类目改为非叶子节点
     *
     * @param parent 上级类目
     * @param userId 操作人
     */
    private void updateParentToNotLeaf(MaterialManagementEntity parent, Long userId) {
        if (CommonConstant.TREE_IS_LEAF_NO.equals(parent.getIsLeaf())) {
            return;
        }
        MaterialManagementEntity parentUpdate = new MaterialManagementEntity();
        parentUpdate.setId(parent.getId());
        parentUpdate.setIsLeaf(CommonConstant.TREE_IS_LEAF_NO);
        parentUpdate.setUpdateBy(userId);
        materialManagementMapper.updateById(parentUpdate);
    }

    /**
     * 根据节点code分页查询直接挂在该节点下的素材信息（仅本层级，不含下级类目中的素材）
     *
     * @param req 查询参数（节点code + 分页）
     * @return 素材分页列表
     */
    public IPage<MaterialManagementListResp> getMaterialListByCode(GetMaterialListByCodeReq req) {
        MaterialManagementEntity node = materialManagementMapper.getByCode(req.getCode());
        if (Objects.isNull(node)) {
            throw new BizException(ErrorCodeEnum.COMMON_ERROR_CODE.code(), "素材管理数据不存在");
        }
        Page<MaterialManagementEntity> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = new HashMap<>();
        params.put("code", req.getCode());
        params.put("categoryName", req.getCategoryName());

        IPage<MaterialManagementEntity> materialPage = materialManagementMapper.getMaterialListByCodePage(page, params);
        if (CollectionUtils.isEmpty(materialPage.getRecords())) {
            return new Page<>();
        }
        //获取创建人信息
        Map<Long, ListUsernamesResp> userMap = systemCacheService.listUsernamesByIds(
                materialPage.getRecords().stream().map(MaterialManagementEntity::getCreateBy).collect(Collectors.toList()));

        return materialPage.convert(e -> {
            MaterialManagementListResp resp = CopierCopyUtils.convertTo(e, MaterialManagementListResp.class);
            ListUsernamesResp usernamesResp = userMap.get(e.getCreateBy());
            if (usernamesResp != null) {
                String name = usernamesResp.getUsername();
                String refCode = usernamesResp.getCode();
                String createByStr = (name != null ? name : "") + (refCode != null ? "(" + refCode + ")" : "");
                resp.setCreateBy(createByStr);
            }
            return resp;
        });
    }

    /**
     * 查询素材管理类目树（仅类目，不含素材）
     *
     * @return 类目树结构列表，一级节点为根
     */
    public List<MaterialManagementTreeResp> getMaterialManagementTree() {
        List<MaterialManagementEntity> allList = materialManagementMapper.lambdaQuery()
                .orderByAsc(MaterialManagementEntity::getId)
                .list();
        if (allList == null || allList.isEmpty()) {
            return Collections.emptyList();
        }
        // 类目树只保留类目节点，过滤掉素材节点（素材带有正片资源/资源类型）
        List<MaterialManagementEntity> list = allList.stream()
                .filter(e -> !this.isMaterial(e))
                .collect(Collectors.toList());
        List<MaterialManagementTreeResp> respList = CopierCopyUtils.convertTo(list, MaterialManagementTreeResp.class);
        // 一级节点
        List<MaterialManagementTreeResp> rootList = respList.stream()
                .filter(e -> GlobalConstant.DEFAULT_PARENT_CODE.equals(e.getParentCode()))
                .collect(Collectors.toList());
        rootList.forEach(e -> this.assemblingChildren(e, respList));
        return rootList;
    }

    /**
     * 递归组装子节点
     *
     * @param resp     当前节点
     * @param respList 全部节点
     */
    private void assemblingChildren(MaterialManagementTreeResp resp, List<MaterialManagementTreeResp> respList) {
        if (CommonConstant.TREE_IS_LEAF_YES.equals(resp.getIsLeaf())) {
            return;
        }
        List<MaterialManagementTreeResp> children = respList.stream()
                .filter(e -> resp.getCode().equals(e.getParentCode()))
                .collect(Collectors.toList());
        resp.setChildren(children);
        children.forEach(e -> this.assemblingChildren(e, respList));
    }

    /**
     * 判断节点是否为素材：素材带有正片资源/资源类型，纯类目没有
     *
     * @param node 节点
     * @return 是否为素材
     */
    private boolean isMaterial(MaterialManagementEntity node) {
        return StringUtils.isNotBlank(node.getPositiveMedia());
    }

    public Boolean updateMaterialManagementCover(UpdateMaterialManagementCoverReq req) {
        return materialManagementMapper.lambdaUpdate()
                .set(MaterialManagementEntity::getCoverImg, req.getCoverImg())
                .set(MaterialManagementEntity::getUpdateBy, req.getUserId())
                .set(MaterialManagementEntity::getUpdateTime, LocalDateTime.now())
                .eq(MaterialManagementEntity::getCode, req.getCode())
                .update();
    }
}
