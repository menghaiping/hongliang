package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.system.cache.OrgCacheTask;
import com.yoao.plugin.system.dto.OrgSaveRequest;
import com.yoao.plugin.system.entity.SystemOrg;
import com.yoao.plugin.system.entity.SystemUserOrg;
import com.yoao.plugin.system.mapper.SystemOrgMapper;
import com.yoao.plugin.system.mapper.SystemUserOrgMapper;
import com.yoao.plugin.system.vo.OrgListView;
import com.yoao.plugin.system.vo.OrgSelectView;
import com.yoao.plugin.system.vo.OrgTreeNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class OrgDomainService {

    private static final String TREE_NODE_SEPARATOR = ".";

    @Autowired
    private SystemOrgMapper orgMapper;

    @Autowired
    private SystemUserOrgMapper userOrgMapper;

    @Autowired
    private OrgCacheTask orgCacheTask;

    public SystemOrg getById(Long id) {
        SystemOrg cached = orgCacheTask.getById(id);
        if (cached != null) {
            return cached;
        }
        SystemOrg org = orgMapper.selectById(id);
        orgCacheTask.cache(org);
        return org;
    }

    public SystemOrg getByCode(String code) {
        SystemOrg cached = orgCacheTask.getByCode(code);
        if (cached != null) {
            return cached;
        }
        SystemOrg org = orgMapper.selectOne(new LambdaQueryWrapper<SystemOrg>()
            .eq(SystemOrg::getCode, code)
            .last("limit 1"));
        orgCacheTask.cache(org);
        return org;
    }

    public OrgListView getView(Long id) {
        SystemOrg org = requireById(id);
        OrgListView view = buildListView(org);
        orgCacheTask.cacheOrgDetail(view);
        return view;
    }

    public OrgListView getViewByCode(String code) {
        OrgListView cached = orgCacheTask.getOrgDetail(code);
        if (cached != null) {
            return cached;
        }
        SystemOrg org = getByCode(code);
        if (org == null) {
            throw new BizException("error.plugin.system.organization-not-found");
        }
        OrgListView view = buildListView(org);
        orgCacheTask.cacheOrgDetail(view);
        return view;
    }

    public List<SystemOrg> listAll(Integer status, String name) {
        return orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>()
            .eq(status != null, SystemOrg::getStatus, status)
            .like(name != null && !name.trim().isEmpty(), SystemOrg::getName, name)
            .orderByAsc(SystemOrg::getSortOrder, SystemOrg::getId));
    }

    public PageResult<OrgListView> pageOrgs(long pageNum, long pageSize, Integer status, String name) {
        Page<SystemOrg> page = new Page<SystemOrg>(pageNum, pageSize);
        Page<SystemOrg> result = orgMapper.selectPage(page, new LambdaQueryWrapper<SystemOrg>()
            .eq(status != null, SystemOrg::getStatus, status)
            .like(name != null && !name.trim().isEmpty(), SystemOrg::getName, name)
            .orderByAsc(SystemOrg::getSortOrder, SystemOrg::getId));
        return new PageResult<OrgListView>(result.getCurrent(), result.getSize(), result.getTotal(), buildListViews(result.getRecords()));
    }

    public List<OrgTreeNode> listTree(Integer status, String name) {
        List<SystemOrg> allOrgs = listAll(status, null);
        if (allOrgs.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 构建ID到节点的映射
        Map<Long, OrgTreeNode> nodeMap = new LinkedHashMap<>();
        for (SystemOrg org : allOrgs) {
            nodeMap.put(org.getId(), toTreeNode(org));
        }

        // 2. 构建父子关系
        List<OrgTreeNode> roots = new ArrayList<>();
        for (SystemOrg org : allOrgs) {
            OrgTreeNode node = nodeMap.get(org.getId());
            Long parentId = org.getParentId();

            // 判断是否为根节点（parentId为null或0）
            if (parentId == null || parentId == 0L) {
                roots.add(node);
            } else {
                // 找到父节点，将当前节点添加为子节点
                OrgTreeNode parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    parentNode.getChildren().add(node);
                } else {
                    // 父节点不存在，作为根节点（容错处理）
                    roots.add(node);
                }
            }
        }

        // 3. 过滤（按名称搜索）
        return filterOrgTrees(roots, name);
    }

    private OrgTreeNode toTreeNode(SystemOrg org) {
        OrgTreeNode node = new OrgTreeNode();
        node.setId(org.getId());
        node.setParentId(org.getParentId());
        node.setCode(org.getCode());
        node.setTreeNode(org.getTreeNode());
        node.setName(org.getName());
        node.setSortOrder(org.getSortOrder());
        node.setStatus(org.getStatus());
        node.setRemark(org.getRemark());
        node.setProvince(org.getProvince());
        node.setCity(org.getCity());
        node.setDistrict(org.getDistrict());
        node.setDetailAddress(org.getDetailAddress());
        node.setCoordinates(org.getCoordinates());
        node.setCreateTime(org.getCreateTime());
        node.setChildren(new ArrayList<>());
        node.setIsCampus(org.getIsCampus());
        return node;
    }

    public List<OrgTreeNode> listTreeByUser(Long userId, Integer status, String name) {
        if (userId == null) {
            return listTree(status, name);
        }
        List<SystemUserOrg> userOrgs = userOrgMapper.selectList(new LambdaQueryWrapper<SystemUserOrg>()
            .eq(SystemUserOrg::getUserId, userId));
        if (userOrgs == null || userOrgs.isEmpty()) {
            return listTree(status, name);
        }

        Set<Long> rootOrgIds = userOrgs.stream()
            .map(SystemUserOrg::getOrgId)
            .filter(id -> id != null)
            .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
        if (rootOrgIds.isEmpty()) {
            return listTree(status, name);
        }

        List<SystemOrg> all = listAll(status, null);
        Set<Long> allowedIds = new LinkedHashSet<Long>(rootOrgIds);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (SystemOrg org : all) {
                if (org.getParentId() != null && allowedIds.contains(org.getParentId()) && allowedIds.add(org.getId())) {
                    changed = true;
                }
            }
        }

        List<SystemOrg> scoped = all.stream()
            .filter(org -> allowedIds.contains(org.getId()))
            .collect(java.util.stream.Collectors.toList());
        return filterOrgTrees(buildTree(scoped), name);
    }
    public List<OrgSelectView> listCampusSelectByUser(Long userId, Integer status, String name) {
        List<OrgTreeNode> scopedTree = listTreeByUser(userId, status, name);
        List<OrgSelectView> campuses = new ArrayList<OrgSelectView>();
        flattenCampuses(scopedTree, campuses);
        return campuses;
    }

    private void flattenCampuses(List<OrgTreeNode> nodes, List<OrgSelectView> campuses) {
        for (OrgTreeNode node : nodes) {
            if ("yes_no_yes".equals(node.getIsCampus())) {
                OrgSelectView campus = new OrgSelectView();
                campus.setId(node.getId());
                campus.setCode(node.getCode());
                campus.setName(node.getName());
                campus.setSortOrder(node.getSortOrder());
                campuses.add(campus);
            }
            flattenCampuses(node.getChildren(), campuses);
        }
    }

    @Transactional
    public SystemOrg create(OrgSaveRequest request) {
        validateParent(request.getParentId(), null);
        SystemOrg org = new SystemOrg();
        apply(org, request);
        org.setCode(CodeGenerator.ORG.getCode());
        org.setTreeNode(buildTreeNode(org.getParentId(), org.getCode()));
        orgMapper.insert(org);
        orgCacheTask.cache(org);
        orgCacheTask.cacheOrgDetail(buildListView(org));
        return org;
    }

    @Transactional
    public SystemOrg update(Long id, OrgSaveRequest request) {
        SystemOrg org = requireById(id);
        String oldTreeNode = org.getTreeNode();
        validateParent(request.getParentId(), id);
        apply(org, request);
        org.setTreeNode(buildTreeNode(org.getParentId(), org.getCode()));
        orgMapper.updateById(org);
        if (!equalsText(oldTreeNode, org.getTreeNode())) {
            refreshChildTreeNodes(org);
        }
        refreshOrgCache(org);
        return org;
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemOrg org = requireById(id);
        org.setStatus(status);
        orgMapper.updateById(org);
        refreshOrgCache(org);
    }

    @Transactional
    public void delete(Long id) {
        Long childCount = orgMapper.selectCount(new LambdaQueryWrapper<SystemOrg>().eq(SystemOrg::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BizException("error.plugin.system.delete-child-first");
        }
        Long userCount = userOrgMapper.selectCount(new LambdaQueryWrapper<SystemUserOrg>().eq(SystemUserOrg::getOrgId, id));
        if (userCount != null && userCount > 0) {
            throw new BizException("error.plugin.system.organization-has-users");
        }
        orgMapper.deleteById(id);
        orgCacheTask.delCacheById(id);
    }

    private void refreshOrgCache(SystemOrg org) {
        orgCacheTask.cache(org);
        orgCacheTask.cacheOrgDetail(buildListView(org));
        refreshChildOrgDetailCaches(org.getId());
    }

    private void refreshChildOrgDetailCaches(Long parentId) {
        if (parentId == null) {
            return;
        }
        List<SystemOrg> children = orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>()
            .eq(SystemOrg::getParentId, parentId));
        for (OrgListView view : buildListViews(children)) {
            orgCacheTask.cacheOrgDetail(view);
        }
    }

    private List<OrgTreeNode> buildTree(List<SystemOrg> orgs) {
        if (orgs.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, OrgTreeNode> nodeMap = new LinkedHashMap<Long, OrgTreeNode>();
        for (SystemOrg org : orgs) {
            OrgTreeNode node = new OrgTreeNode();
            node.setId(org.getId());
            node.setParentId(org.getParentId());
            node.setCode(org.getCode());
            node.setTreeNode(org.getTreeNode());
            node.setName(org.getName());
            node.setSortOrder(org.getSortOrder());
            node.setStatus(org.getStatus());
            node.setRemark(org.getRemark());
            node.setProvince(org.getProvince());
            node.setCity(org.getCity());
            node.setDistrict(org.getDistrict());
            node.setDetailAddress(org.getDetailAddress());
            node.setCoordinates(org.getCoordinates());
            node.setCreateTime(org.getCreateTime());
            node.setIsCampus(org.getIsCampus());
            nodeMap.put(node.getId(), node);
        }
        List<OrgTreeNode> roots = new ArrayList<OrgTreeNode>();
        for (OrgTreeNode node : nodeMap.values()) {
            if (node.getParentId() == null || node.getParentId() == 0L) {
                roots.add(node);
                continue;
            }
            OrgTreeNode parent = nodeMap.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    private List<OrgTreeNode> filterOrgTrees(List<OrgTreeNode> roots, String name) {
        if (name == null || name.trim().isEmpty()) {
            return roots;
        }
        String keyword = name.trim().toLowerCase();
        List<OrgTreeNode> filtered = new ArrayList<OrgTreeNode>();
        for (OrgTreeNode root : roots) {
            OrgTreeNode matched = filterOrgTree(root, keyword);
            if (matched != null) {
                filtered.add(matched);
            }
        }
        return filtered;
    }

    private OrgTreeNode filterOrgTree(OrgTreeNode node, String keyword) {
        boolean selfMatched = containsIgnoreCase(node.getName(), keyword);
        if (selfMatched) {
            return deepCopy(node);
        }
        List<OrgTreeNode> matchedChildren = new ArrayList<OrgTreeNode>();
        for (OrgTreeNode child : node.getChildren()) {
            OrgTreeNode matchedChild = filterOrgTree(child, keyword);
            if (matchedChild != null) {
                matchedChildren.add(matchedChild);
            }
        }
        if (matchedChildren.isEmpty()) {
            return null;
        }
        OrgTreeNode copy = copyNode(node);
        copy.setChildren(matchedChildren);
        return copy;
    }

    private OrgTreeNode deepCopy(OrgTreeNode node) {
        OrgTreeNode copy = copyNode(node);
        List<OrgTreeNode> children = new ArrayList<OrgTreeNode>();
        for (OrgTreeNode child : node.getChildren()) {
            children.add(deepCopy(child));
        }
        copy.setChildren(children);
        return copy;
    }

    private OrgTreeNode copyNode(OrgTreeNode node) {
        OrgTreeNode copy = new OrgTreeNode();
        copy.setId(node.getId());
        copy.setParentId(node.getParentId());
        copy.setCode(node.getCode());
        copy.setTreeNode(node.getTreeNode());
        copy.setName(node.getName());
        copy.setSortOrder(node.getSortOrder());
        copy.setStatus(node.getStatus());
        copy.setRemark(node.getRemark());
        copy.setProvince(node.getProvince());
        copy.setCity(node.getCity());
        copy.setDistrict(node.getDistrict());
        copy.setDetailAddress(node.getDetailAddress());
        copy.setCoordinates(node.getCoordinates());
        copy.setCreateTime(node.getCreateTime());
        copy.setIsCampus(node.getIsCampus());
        copy.setChildren(new ArrayList<OrgTreeNode>());
        return copy;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return source != null && source.toLowerCase().contains(keyword);
    }

    private SystemOrg requireById(Long id) {
        SystemOrg org = orgMapper.selectById(id);
        if (org == null) {
            throw new BizException("error.plugin.system.organization-not-found");
        }
        return org;
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (currentId != null && currentId.equals(parentId)) {
            throw new BizException("error.plugin.system.parent-menu-same");
        }
        SystemOrg parent = orgMapper.selectById(parentId);
        if (parent == null) {
            throw new BizException("error.plugin.system.parent-menu-not-found");
        }
        if (currentId != null && isChildOf(parent, currentId)) {
            throw new BizException("Parent organization cannot be child organization");
        }
    }

    private boolean isChildOf(SystemOrg org, Long ancestorId) {
        Long parentId = org.getParentId();
        while (parentId != null && parentId > 0L) {
            if (parentId.equals(ancestorId)) {
                return true;
            }
            SystemOrg parent = orgMapper.selectById(parentId);
            if (parent == null) {
                return false;
            }
            parentId = parent.getParentId();
        }
        return false;
    }

    private String buildTreeNode(Long parentId, String code) {
        String currentNode = formatTreeCode(code) + TREE_NODE_SEPARATOR;
        if (parentId == null || parentId == 0L) {
            return currentNode;
        }
        SystemOrg parent = requireById(parentId);
        return normalizeTreeNode(parent) + currentNode;
    }

    private String normalizeTreeNode(SystemOrg org) {
        if (org == null) {
            return "";
        }
        if (hasText(org.getTreeNode())) {
            return org.getTreeNode().endsWith(TREE_NODE_SEPARATOR) ? org.getTreeNode() : org.getTreeNode() + TREE_NODE_SEPARATOR;
        }
        return buildTreeNode(org.getParentId(), org.getCode());
    }

    private String formatTreeCode(String code) {
        if (!hasText(code)) {
            throw new BizException("Organization code must not be blank");
        }
        String trimmed = code.trim();
        if (trimmed.contains(TREE_NODE_SEPARATOR)) {
            throw new BizException("Organization code must not contain dot");
        }
        return trimmed;
    }

    private void refreshChildTreeNodes(SystemOrg parent) {
        List<SystemOrg> children = orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>()
            .eq(SystemOrg::getParentId, parent.getId()));
        for (SystemOrg child : children) {
            child.setTreeNode(normalizeTreeNode(parent) + formatTreeCode(child.getCode()) + TREE_NODE_SEPARATOR);
            orgMapper.updateById(child);
            refreshOrgCache(child);
            refreshChildTreeNodes(child);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean equalsText(String left, String right) {
        if (left == null) {
            return right == null;
        }
        return left.equals(right);
    }

    private void apply(SystemOrg org, OrgSaveRequest request) {
        org.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        org.setName(request.getName());
        org.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        org.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        org.setRemark(request.getRemark());
        org.setProvince(request.getProvince());
        org.setCity(request.getCity());
        org.setDistrict(request.getDistrict());
        org.setDetailAddress(request.getDetailAddress());
        org.setCoordinates(request.getCoordinates());
        org.setIsCampus(request.getIsCampus() == null ? "yes_no_no" : request.getIsCampus());
    }

    private OrgListView buildListView(SystemOrg org) {
        List<OrgListView> views = buildListViews(Collections.singletonList(org));
        return views.get(0);
    }

    private List<OrgListView> buildListViews(List<SystemOrg> orgs) {
        if (orgs.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, String> parentNameMap = loadParentNameMap(orgs);
        List<OrgListView> views = new ArrayList<OrgListView>(orgs.size());
        for (SystemOrg org : orgs) {
            OrgListView view = new OrgListView();
            view.setId(org.getId());
            view.setParentId(org.getParentId());
            view.setParentName(resolveParentName(org.getParentId(), parentNameMap));
            view.setCode(org.getCode());
            view.setTreeNode(org.getTreeNode());
            view.setName(org.getName());
            view.setSortOrder(org.getSortOrder());
            view.setStatus(org.getStatus());
            view.setRemark(org.getRemark());
            view.setProvince(org.getProvince());
            view.setCity(org.getCity());
            view.setDistrict(org.getDistrict());
            view.setDetailAddress(org.getDetailAddress());
            view.setCoordinates(org.getCoordinates());
            view.setCreateTime(org.getCreateTime());
            views.add(view);
        }
        return views;
    }

    private Map<Long, String> loadParentNameMap(List<SystemOrg> orgs) {
        Set<Long> parentIds = new LinkedHashSet<Long>();
        for (SystemOrg org : orgs) {
            if (org.getParentId() != null && org.getParentId() > 0L) {
                parentIds.add(org.getParentId());
            }
        }
        if (parentIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SystemOrg> parents = orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>().in(SystemOrg::getId, parentIds));
        Map<Long, String> parentNameMap = new LinkedHashMap<Long, String>();
        for (SystemOrg parent : parents) {
            parentNameMap.put(parent.getId(), parent.getName());
        }
        return parentNameMap;
    }

    private String resolveParentName(Long parentId, Map<Long, String> parentNameMap) {
        if (parentId == null || parentId == 0L) {
            return null;
        }
        return parentNameMap.get(parentId);
    }

    public List<OrgSelectView> getAllCampuses(Integer status, String name) {
        List<SystemOrg> orgList = orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>()
            .eq(status != null, SystemOrg::getIsCampus, status)
            .eq(SystemOrg::getIsCampus, "yes_no_yes")
            .like(name != null && !name.trim().isEmpty(), SystemOrg::getName, name)
            .orderByAsc(SystemOrg::getSortOrder, SystemOrg::getId));
        if(CollectionUtils.isEmpty(orgList)) {
            return Collections.emptyList();
        }

        return orgList.stream().map(item -> {
            OrgSelectView view = new OrgSelectView();
            view.setId(item.getId());
            view.setCode(item.getCode());
            view.setName(item.getName());
            view.setSortOrder(item.getSortOrder());
            view.setCoordinates(item.getCoordinates());
            return view;
        }).toList();
    }
}


