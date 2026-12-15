package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.system.dto.MenuSaveRequest;
import com.yoao.plugin.system.entity.SystemMenu;
import com.yoao.plugin.system.mapper.SystemMenuMapper;
import com.yoao.plugin.system.mapper.SystemRoleMenuMapper;
import com.yoao.plugin.system.vo.MenuTreeNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MenuDomainService {

    @Autowired
    private SystemMenuMapper menuMapper;

    @Autowired
    private SystemRoleMenuMapper roleMenuMapper;

    public SystemMenu getById(Long id) {
        return menuMapper.selectById(id);
    }

    public List<SystemMenu> listAll(Integer status, String name) {
        return menuMapper.selectList(new LambdaQueryWrapper<SystemMenu>()
            .eq(status != null, SystemMenu::getStatus, status)
            .like(StringUtils.hasText(name), SystemMenu::getName, name)
            .orderByAsc(SystemMenu::getSortOrder, SystemMenu::getId));
    }

    public PageResult<MenuTreeNode> pageMenus(long pageNum, long pageSize, Integer status, String name) {
        List<MenuTreeNode> roots = buildTree(listAll(status, null));
        List<MenuTreeNode> filteredRoots = filterMenuTrees(roots, name);
        return pageRootTrees(filteredRoots, pageNum, pageSize);
    }

    public List<MenuTreeNode> listTree(Integer status, String name) {
        List<MenuTreeNode> roots = buildTree(listAll(status, null));
        return filterMenuTrees(roots, name);
    }

    @Transactional
    public SystemMenu create(MenuSaveRequest request) {
        validateParent(request.getParentId(), null);
        SystemMenu menu = new SystemMenu();
        apply(menu, request);
        menu.setCode(CodeGenerator.MENU.getCode());
        menuMapper.insert(menu);
        return menu;
    }

    @Transactional
    public SystemMenu update(Long id, MenuSaveRequest request) {
        SystemMenu menu = requireById(id);
        validateParent(request.getParentId(), id);
        apply(menu, request);
        menuMapper.updateById(menu);
        return menu;
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        Long childCount = menuMapper.selectCount(new LambdaQueryWrapper<SystemMenu>().eq(SystemMenu::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BizException("error.plugin.system.delete-child-first");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<com.yoao.plugin.system.entity.SystemRoleMenu>()
            .eq(com.yoao.plugin.system.entity.SystemRoleMenu::getMenuId, id));
        menuMapper.deleteById(id);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemMenu menu = requireById(id);
        menu.setStatus(status);
        menuMapper.updateById(menu);
    }

    public List<MenuTreeNode> buildTree(List<SystemMenu> menus) {
        if (CollectionUtils.isEmpty(menus)) {
            return Collections.emptyList();
        }
        Map<Long, MenuTreeNode> nodeMap = new LinkedHashMap<Long, MenuTreeNode>();
        for (SystemMenu menu : menus) {
            MenuTreeNode node = new MenuTreeNode();
            node.setId(menu.getId());
            node.setParentId(menu.getParentId());
            node.setCode(menu.getCode());
            node.setName(menu.getName());
            node.setMenuType(menu.getMenuType());
            node.setRoutePath(menu.getRoutePath());
            node.setComponentPath(menu.getComponentPath());
            node.setRemoteUrl(menu.getRemoteUrl());
            node.setRemoteTarget(menu.getRemoteTarget());
            node.setIcon(menu.getIcon());
            node.setPermissionCode(menu.getPermissionCode());
            node.setVisible(menu.getVisible());
            node.setSortOrder(menu.getSortOrder());
            node.setStatus(menu.getStatus());
            node.setCreateTime(menu.getCreateTime());
            nodeMap.put(node.getId(), node);
        }
        List<MenuTreeNode> roots = new ArrayList<MenuTreeNode>();
        for (MenuTreeNode node : nodeMap.values()) {
            if (node.getParentId() == null || node.getParentId() == 0L) {
                roots.add(node);
                continue;
            }
            MenuTreeNode parent = nodeMap.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    private PageResult<MenuTreeNode> pageRootTrees(List<MenuTreeNode> roots, long pageNum, long pageSize) {
        int total = roots.size();
        int fromIndex = (int) Math.max(0L, (pageNum - 1L) * pageSize);
        int toIndex = Math.min(total, fromIndex + (int) pageSize);
        List<MenuTreeNode> records = fromIndex >= total
            ? Collections.<MenuTreeNode>emptyList()
            : roots.subList(fromIndex, toIndex);
        return new PageResult<MenuTreeNode>(pageNum, pageSize, total, records);
    }

    private List<MenuTreeNode> filterMenuTrees(List<MenuTreeNode> roots, String name) {
        if (!StringUtils.hasText(name)) {
            return roots;
        }
        String keyword = name.trim().toLowerCase();
        List<MenuTreeNode> filtered = new ArrayList<MenuTreeNode>();
        for (MenuTreeNode root : roots) {
            MenuTreeNode matched = filterMenuTree(root, keyword);
            if (matched != null) {
                filtered.add(matched);
            }
        }
        return filtered;
    }

    private MenuTreeNode filterMenuTree(MenuTreeNode node, String keyword) {
        boolean selfMatched = containsIgnoreCase(node.getName(), keyword);
        if (selfMatched) {
            return deepCopy(node);
        }
        List<MenuTreeNode> matchedChildren = new ArrayList<MenuTreeNode>();
        for (MenuTreeNode child : node.getChildren()) {
            MenuTreeNode matchedChild = filterMenuTree(child, keyword);
            if (matchedChild != null) {
                matchedChildren.add(matchedChild);
            }
        }
        if (matchedChildren.isEmpty()) {
            return null;
        }
        MenuTreeNode copy = copyNode(node);
        copy.setChildren(matchedChildren);
        return copy;
    }

    private MenuTreeNode deepCopy(MenuTreeNode node) {
        MenuTreeNode copy = copyNode(node);
        List<MenuTreeNode> children = new ArrayList<MenuTreeNode>();
        for (MenuTreeNode child : node.getChildren()) {
            children.add(deepCopy(child));
        }
        copy.setChildren(children);
        return copy;
    }

    private MenuTreeNode copyNode(MenuTreeNode node) {
        MenuTreeNode copy = new MenuTreeNode();
        copy.setId(node.getId());
        copy.setParentId(node.getParentId());
        copy.setCode(node.getCode());
        copy.setName(node.getName());
        copy.setMenuType(node.getMenuType());
        copy.setRoutePath(node.getRoutePath());
        copy.setComponentPath(node.getComponentPath());
        copy.setRemoteUrl(node.getRemoteUrl());
        copy.setRemoteTarget(node.getRemoteTarget());
        copy.setIcon(node.getIcon());
        copy.setPermissionCode(node.getPermissionCode());
        copy.setVisible(node.getVisible());
        copy.setSortOrder(node.getSortOrder());
        copy.setStatus(node.getStatus());
        copy.setCreateTime(node.getCreateTime());
        copy.setChildren(new ArrayList<MenuTreeNode>());
        return copy;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return source != null && source.toLowerCase().contains(keyword);
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (currentId != null && currentId.equals(parentId)) {
            throw new BizException("error.plugin.system.parent-menu-same");
        }
        SystemMenu parentMenu = menuMapper.selectById(parentId);
        if (parentMenu == null) {
            throw new BizException("error.plugin.system.parent-menu-not-found");
        }
    }

    private SystemMenu requireById(Long id) {
        SystemMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BizException("error.plugin.system.menu-not-found");
        }
        return menu;
    }

    private void apply(SystemMenu menu, MenuSaveRequest request) {
        menu.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        menu.setName(request.getName());
        menu.setMenuType(request.getMenuType());
        menu.setRoutePath(request.getRoutePath());
        menu.setComponentPath(request.getComponentPath());
        menu.setRemoteUrl(request.getRemoteUrl());
        menu.setRemoteTarget(StringUtils.hasText(request.getRemoteTarget()) ? request.getRemoteTarget() : "iframe");
        menu.setIcon(request.getIcon());
        menu.setPermissionCode(request.getPermissionCode());
        menu.setVisible(request.getVisible() == null ? 1 : request.getVisible());
        menu.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        menu.setStatus(request.getStatus() == null ? 1 : request.getStatus());
    }
}