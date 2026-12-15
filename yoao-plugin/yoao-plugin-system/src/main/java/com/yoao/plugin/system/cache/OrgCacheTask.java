package com.yoao.plugin.system.cache;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.cache.AbstractCacheWarmupTask;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.SystemCacheCommon;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.plugin.system.entity.SystemOrg;
import com.yoao.plugin.system.mapper.SystemOrgMapper;
import com.yoao.plugin.system.vo.OrgListView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: admin
 * @Date: 2026/7/16 20:01
 * @Description: OrgCacheTask
 */
@Component
@Slf4j
public class OrgCacheTask extends AbstractCacheWarmupTask {

    private static final String ORG_TREE_NODE_MODULE = "system:org:tree-node";

    @Autowired
    private SystemOrgMapper orgMapper;

    @Autowired
    private RedisCacheService redisCacheService;

    @Override
    public String name() {
        return "system-org-cache-warmup-task";
    }

    @Override
    public void warmup() {
        log.info("开始缓存组织结构信息...");
        orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>()
                .eq(SystemOrg::getStatus, GlobalConstant.Number.ONE_INT)
                .eq(SystemOrg::getDeleted, GlobalConstant.Number.ZERO_INT)).forEach(this::cache);
        log.info("结束缓存组织结构信息...");
    }

    public void cache(SystemOrg org) {
        if (org == null) {
            return;
        }
        List<String> orgCodes = loadSelfAndChildOrgCodes(org);
        cacheById(org, orgCodes);
        cacheByCode(org, orgCodes);
    }

    public void cacheById(SystemOrg org) {
        if (org == null) {
            return;
        }
        cacheById(org, loadSelfAndChildOrgCodes(org));
    }

    private void cacheById(SystemOrg org, List<String> orgCodes) {
        if (org.getId() == null) {
            return;
        }
        redisCacheService.put(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.idKey(org.getId()), org);
        redisCacheService.put(SystemCacheCommon.ORG_NAME_MODULE, SystemCacheCommon.idKey(org.getId()), org.getName());
        redisCacheService.put(ORG_TREE_NODE_MODULE, SystemCacheCommon.idKey(org.getId()), org.getTreeNode());
        redisCacheService.put(SystemCacheCommon.ORG_CHILDREN_MODULE, SystemCacheCommon.idKey(org.getId()), orgCodes);
    }

    public void cacheByCode(SystemOrg org) {
        if (org == null) {
            return;
        }
        cacheByCode(org, loadSelfAndChildOrgCodes(org));
    }

    private void cacheByCode(SystemOrg org, List<String> orgCodes) {
        if (!hasText(org.getCode())) {
            return;
        }
        redisCacheService.put(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.codeKey(org.getCode()), org);
        redisCacheService.put(SystemCacheCommon.ORG_NAME_MODULE, SystemCacheCommon.codeKey(org.getCode()), org.getName());
        redisCacheService.put(ORG_TREE_NODE_MODULE, SystemCacheCommon.codeKey(org.getCode()), org.getTreeNode());
        redisCacheService.put(SystemCacheCommon.ORG_CHILDREN_MODULE, SystemCacheCommon.codeKey(org.getCode()), orgCodes);
    }

    private List<String> loadSelfAndChildOrgCodes(SystemOrg org) {
        List<String> codes = new ArrayList<String>();
        if (org == null || org.getId() == null) {
            return codes;
        }
        if (hasText(org.getCode())) {
            codes.add(org.getCode());
        }
        List<SystemOrg> orgs = orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>()
            .select(SystemOrg::getId, SystemOrg::getParentId, SystemOrg::getCode)
            .eq(SystemOrg::getStatus, GlobalConstant.Number.ONE_INT)
            .eq(SystemOrg::getDeleted, GlobalConstant.Number.ZERO_INT));
        Map<Long, List<SystemOrg>> childrenByParent = new LinkedHashMap<Long, List<SystemOrg>>();
        for (SystemOrg item : orgs) {
            if (item.getId() == null) {
                continue;
            }
            Long parentId = item.getParentId() == null ? 0L : item.getParentId();
            childrenByParent.computeIfAbsent(parentId, key -> new ArrayList<SystemOrg>()).add(item);
        }
        Set<Long> visitedIds = new LinkedHashSet<Long>();
        visitedIds.add(org.getId());
        addChildOrgCodes(org.getId(), childrenByParent, codes, visitedIds);
        return codes;
    }

    private void addChildOrgCodes(Long parentId, Map<Long, List<SystemOrg>> childrenByParent, List<String> codes,
                                  Set<Long> visitedIds) {
        List<SystemOrg> children = childrenByParent.get(parentId);
        if (children == null || children.isEmpty()) {
            return;
        }
        for (SystemOrg child : children) {
            if (child.getId() == null || !visitedIds.add(child.getId())) {
                continue;
            }
            if (hasText(child.getCode())) {
                codes.add(child.getCode());
            }
            addChildOrgCodes(child.getId(), childrenByParent, codes, visitedIds);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public void cacheOrgDetail(OrgListView view) {
        if (view == null) {
            return;
        }
        redisCacheService.put(SystemCacheCommon.ORG_DETAIL_MODULE, view.getCode(), view);
    }

    public void delCacheById(Long id) {
        redisCacheService.delete(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.idKey(id));
        redisCacheService.delete(SystemCacheCommon.ORG_CHILDREN_MODULE, SystemCacheCommon.idKey(id));
        redisCacheService.delete(ORG_TREE_NODE_MODULE, SystemCacheCommon.idKey(id));
    }

    public void delCacheByCode(String code) {
        redisCacheService.delete(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.codeKey(code));
        redisCacheService.delete(SystemCacheCommon.ORG_CHILDREN_MODULE, SystemCacheCommon.codeKey(code));
        redisCacheService.delete(ORG_TREE_NODE_MODULE, SystemCacheCommon.codeKey(code));
    }

    public SystemOrg getById(Long id) {
        return redisCacheService.get(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.idKey(id), SystemOrg.class);
    }

    public SystemOrg getByCode(String code) {
        return redisCacheService.get(SystemCacheCommon.ORG_MODULE, SystemCacheCommon.codeKey(code), SystemOrg.class);
    }

    public String getOrgTreeNodeById(Long id) {
        return redisCacheService.get(ORG_TREE_NODE_MODULE, SystemCacheCommon.idKey(id), String.class);
    }

    public String getOrgTreeNodeByCode(String code) {
        return redisCacheService.get(ORG_TREE_NODE_MODULE, SystemCacheCommon.codeKey(code), String.class);
    }

    @SuppressWarnings("unchecked")
    public List<String> getOrgCodesById(Long id) {
        Object value = redisCacheService.get(SystemCacheCommon.ORG_CHILDREN_MODULE, SystemCacheCommon.idKey(id));
        return value instanceof List ? (List<String>) value : Collections.emptyList();
    }


    @SuppressWarnings("unchecked")
    public List<String> getOrgCodesByCode(String code) {
        Object value = redisCacheService.get(SystemCacheCommon.ORG_CHILDREN_MODULE, SystemCacheCommon.codeKey(code));
        return value instanceof List ? (List<String>) value : Collections.emptyList();
    }

    public OrgListView getOrgDetail(String code) {
        return redisCacheService.get(SystemCacheCommon.ORG_DETAIL_MODULE, code, OrgListView.class);
    }
}
