package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.system.dto.PostSaveRequest;
import com.yoao.plugin.system.entity.SystemPost;
import com.yoao.plugin.system.mapper.SystemPostMapper;
import com.yoao.plugin.system.vo.PostListView;
import com.yoao.plugin.system.vo.PostTreeNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostDomainService {

    @Autowired
    private SystemPostMapper postMapper;

    public SystemPost getById(Long id) {
        return postMapper.selectById(id);
    }

    public List<SystemPost> listAll(Integer status, String name) {
        return postMapper.selectList(new LambdaQueryWrapper<SystemPost>()
            .eq(status != null, SystemPost::getStatus, status)
            .like(name != null && !name.trim().isEmpty(), SystemPost::getName, name)
            .orderByAsc(SystemPost::getSortOrder, SystemPost::getId));
    }

    public PageResult<PostListView> pagePosts(long pageNum, long pageSize, Integer status, String name) {
        Page<SystemPost> page = new Page<SystemPost>(pageNum, pageSize);
        Page<SystemPost> result = postMapper.selectPage(page, new LambdaQueryWrapper<SystemPost>()
            .eq(status != null, SystemPost::getStatus, status)
            .like(name != null && !name.trim().isEmpty(), SystemPost::getName, name)
            .orderByAsc(SystemPost::getSortOrder, SystemPost::getId));
        return new PageResult<PostListView>(
            result.getCurrent(),
            result.getSize(),
            result.getTotal(),
            buildListViews(result.getRecords())
        );
    }

    public List<PostTreeNode> listTree(Integer status, String name) {
        List<PostTreeNode> roots = buildTree(listAll(status, null));
        return filterPostTrees(roots, name);
    }

    @Transactional
    public SystemPost create(PostSaveRequest request) {
        validateParent(request.getParentId(), null);
        SystemPost post = new SystemPost();
        apply(post, request);
        post.setCode(CodeGenerator.POST.getCode());
        postMapper.insert(post);
        return post;
    }

    @Transactional
    public SystemPost update(Long id, PostSaveRequest request) {
        SystemPost post = requireById(id);
        validateParent(request.getParentId(), id);
        apply(post, request);
        postMapper.updateById(post);
        return post;
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemPost post = requireById(id);
        post.setStatus(status);
        postMapper.updateById(post);
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        Long childCount = postMapper.selectCount(new LambdaQueryWrapper<SystemPost>().eq(SystemPost::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BizException("error.plugin.system.delete-child-first");
        }
        postMapper.deleteById(id);
    }

    private List<PostTreeNode> buildTree(List<SystemPost> posts) {
        if (posts.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, PostTreeNode> nodeMap = new LinkedHashMap<Long, PostTreeNode>();
        for (SystemPost post : posts) {
            PostTreeNode node = new PostTreeNode();
            node.setId(post.getId());
            node.setParentId(post.getParentId());
            node.setName(post.getName());
            node.setSortOrder(post.getSortOrder());
            node.setStatus(post.getStatus());
            node.setRemark(post.getRemark());
            node.setCreateTime(post.getCreateTime());
            nodeMap.put(node.getId(), node);
        }
        List<PostTreeNode> roots = new ArrayList<PostTreeNode>();
        for (PostTreeNode node : nodeMap.values()) {
            if (node.getParentId() == null || node.getParentId() == 0L) {
                roots.add(node);
                continue;
            }
            PostTreeNode parent = nodeMap.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    private List<PostTreeNode> filterPostTrees(List<PostTreeNode> roots, String name) {
        if (name == null || name.trim().isEmpty()) {
            return roots;
        }
        String keyword = name.trim().toLowerCase();
        List<PostTreeNode> filtered = new ArrayList<PostTreeNode>();
        for (PostTreeNode root : roots) {
            PostTreeNode matched = filterPostTree(root, keyword);
            if (matched != null) {
                filtered.add(matched);
            }
        }
        return filtered;
    }

    private PostTreeNode filterPostTree(PostTreeNode node, String keyword) {
        boolean selfMatched = containsIgnoreCase(node.getName(), keyword);
        if (selfMatched) {
            return deepCopy(node);
        }
        List<PostTreeNode> matchedChildren = new ArrayList<PostTreeNode>();
        for (PostTreeNode child : node.getChildren()) {
            PostTreeNode matchedChild = filterPostTree(child, keyword);
            if (matchedChild != null) {
                matchedChildren.add(matchedChild);
            }
        }
        if (matchedChildren.isEmpty()) {
            return null;
        }
        PostTreeNode copy = copyNode(node);
        copy.setChildren(matchedChildren);
        return copy;
    }

    private PostTreeNode deepCopy(PostTreeNode node) {
        PostTreeNode copy = copyNode(node);
        List<PostTreeNode> children = new ArrayList<PostTreeNode>();
        for (PostTreeNode child : node.getChildren()) {
            children.add(deepCopy(child));
        }
        copy.setChildren(children);
        return copy;
    }

    private PostTreeNode copyNode(PostTreeNode node) {
        PostTreeNode copy = new PostTreeNode();
        copy.setId(node.getId());
        copy.setParentId(node.getParentId());
        copy.setName(node.getName());
        copy.setSortOrder(node.getSortOrder());
        copy.setStatus(node.getStatus());
        copy.setRemark(node.getRemark());
        copy.setCreateTime(node.getCreateTime());
        copy.setChildren(new ArrayList<PostTreeNode>());
        return copy;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return source != null && source.toLowerCase().contains(keyword);
    }

    private SystemPost requireById(Long id) {
        SystemPost post = postMapper.selectById(id);
        if (post == null) {
            throw new BizException("error.plugin.system.post-not-found");
        }
        return post;
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (currentId != null && currentId.equals(parentId)) {
            throw new BizException("error.plugin.system.parent-post-same");
        }
        if (postMapper.selectById(parentId) == null) {
            throw new BizException("error.plugin.system.parent-post-not-found");
        }
    }

    private void apply(SystemPost post, PostSaveRequest request) {
        post.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        post.setName(request.getName());
        post.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        post.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        post.setRemark(request.getRemark());
    }

    private List<PostListView> buildListViews(List<SystemPost> posts) {
        if (posts.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, String> parentNameMap = loadParentNameMap(posts);
        List<PostListView> views = new ArrayList<PostListView>(posts.size());
        for (SystemPost post : posts) {
            PostListView view = new PostListView();
            view.setId(post.getId());
            view.setParentId(post.getParentId());
            view.setParentName(resolveParentName(post.getParentId(), parentNameMap));
            view.setCode(post.getCode());
            view.setName(post.getName());
            view.setSortOrder(post.getSortOrder());
            view.setStatus(post.getStatus());
            view.setRemark(post.getRemark());
            view.setCreateTime(post.getCreateTime());
            views.add(view);
        }
        return views;
    }

    private Map<Long, String> loadParentNameMap(List<SystemPost> posts) {
        Set<Long> parentIds = new LinkedHashSet<Long>();
        for (SystemPost post : posts) {
            if (post.getParentId() != null && post.getParentId() > 0L) {
                parentIds.add(post.getParentId());
            }
        }
        if (parentIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SystemPost> parents = postMapper.selectList(new LambdaQueryWrapper<SystemPost>().in(SystemPost::getId, parentIds));
        Map<Long, String> parentNameMap = new LinkedHashMap<Long, String>();
        for (SystemPost parent : parents) {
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
}
