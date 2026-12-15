package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.cache.DictCacheService;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.system.cache.DictCacheTask;
import com.yoao.plugin.system.cache.RoleCacheTask;
import com.yoao.plugin.system.config.SystemRuntimeProperties;
import com.yoao.plugin.system.constants.Constants;
import com.yoao.plugin.system.dto.DictSaveRequest;
import com.yoao.plugin.system.entity.SystemDict;
import com.yoao.plugin.system.mapper.SystemDictMapper;
import com.yoao.plugin.system.vo.DictOptionView;
import com.yoao.plugin.system.vo.DictView;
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
public class DictDomainService {

    @Autowired
    private SystemDictMapper dictMapper;

    @Autowired
    private DictCacheService dictCacheService;

    @Autowired
    private SystemRuntimeProperties runtimeProperties;

    @Autowired
    private DictCacheTask dictCacheTask;

    public PageResult<DictView> page(long pageNum, long pageSize, String code, String name, Integer status) {
        List<DictView> roots = listTrees(status);
        List<DictView> filteredRoots = filterDictTrees(roots, code, name);
        return pageRootTrees(filteredRoots, pageNum, pageSize);
    }

    public List<DictView> listTrees(Integer status) {
        return buildForest(dictMapper.selectList(new LambdaQueryWrapper<SystemDict>()
            .eq(status != null, SystemDict::getStatus, status)
            .orderByAsc(SystemDict::getSortOrder, SystemDict::getId)));
    }

    public DictView getTree(Long id) {
        return buildTree(requireById(id).getCode(), null);
    }

    public List<DictView> listChildren(String parentCode, Integer status) {
        if (parentCode == null || parentCode.trim().isEmpty()) {
            return Collections.emptyList();
        }
        requireByCode(parentCode);
        return buildViews(queryByParentCode(parentCode, status));
    }

    public Map<String, List<DictView>> listChildrenByCodes(List<String> parentCodes, Integer status) {
        Map<String, List<DictView>> result = new LinkedHashMap<String, List<DictView>>();
        if (parentCodes == null || parentCodes.isEmpty()) {
            return result;
        }
        List<String> codes = new ArrayList<String>();
        for (String parentCode : parentCodes) {
            String code = blankToNull(parentCode);
            if (code == null || result.containsKey(code)) {
                continue;
            }
            codes.add(code);
            result.put(code, new ArrayList<DictView>());
        }
        if (codes.isEmpty()) {
            return result;
        }
        List<SystemDict> children = dictMapper.selectList(new LambdaQueryWrapper<SystemDict>()
            .in(SystemDict::getParentCode, codes)
            .eq(status != null, SystemDict::getStatus, status)
            .orderByAsc(SystemDict::getSortOrder, SystemDict::getId));
        for (SystemDict child : children) {
            List<DictView> views = result.get(child.getParentCode());
            if (views != null) {
                views.add(toView(child));
            }
        }
        return result;
    }

    public DictView getTreeByCode(String code) {
        Object cached = dictCacheService.getItems(code);
        if (cached instanceof DictView) {
            return (DictView) cached;
        }
        DictView tree = buildTree(code, 1);
        dictCacheService.cacheItems(code, tree, runtimeProperties.getDictTtlMinutes());
        return tree;
    }

    public List<DictView> getTreeByCodes(List<String> codes) {
        List<DictView> result = new ArrayList<>();
        if (codes != null) {
            for (String code : codes) {
                result.add(getTreeByCode(code));
            }
        }
        return result;
    }

    /**
     * 字典数据下拉框（带缓存）。
     *
     * <p>返回结构：key 为父级字典编码，value 为该父级下所有启用子项的 code -&gt; 下拉项映射；
     * 若父级字典自身配置了 value，则额外放入 {@link Constants#DICT_SELECT_DEFAULT_VALUE_KEY} 项。
     *
     * @param code   父级字典编码，英文逗号分割
     * @param status 状态过滤，为空时默认只取启用项
     * @return 父级编码 -&gt; (子项编码 -&gt; 下拉项)
     */
    public Map<String, Map<String, DictOptionView>> selectDictEntity(String code, Integer status) {
        Map<String, Map<String, DictOptionView>> result = new LinkedHashMap<String, Map<String, DictOptionView>>();
        for (String parentCode : splitCodes(code)) {
            result.put(parentCode, loadSelectOptions(parentCode, status, true));
        }
        return result;
    }

    /**
     * 字典数据下拉框（不走缓存）。
     *
     * @param code   父级字典编码，英文逗号分割
     * @param status 状态过滤，为空时默认只取启用项
     * @return 父级编码 -&gt; (子项编码 -&gt; 下拉项)
     */
    public Map<String, Map<String, DictOptionView>> selectDictEntityNoCache(String code, Integer status) {
        Map<String, Map<String, DictOptionView>> result = new LinkedHashMap<String, Map<String, DictOptionView>>();
        for (String parentCode : splitCodes(code)) {
            result.put(parentCode, loadSelectOptions(parentCode, status, false));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, DictOptionView> loadSelectOptions(String parentCode, Integer status, boolean useCache) {
        Integer effectiveStatus = status == null ? Integer.valueOf(GlobalConstant.Number.ONE_INT) : status;
        String cacheKey = selectCacheKey(parentCode, effectiveStatus);
        if (useCache) {
            Object cached = dictCacheService.getItems(cacheKey);
            if (cached instanceof Map) {
                return (Map<String, DictOptionView>) cached;
            }
        }
        Map<String, DictOptionView> options = buildSelectOptions(parentCode, effectiveStatus);
        if (useCache) {
            dictCacheService.cacheItems(cacheKey, options, runtimeProperties.getDictTtlMinutes());
        }
        return options;
    }

    private Map<String, DictOptionView> buildSelectOptions(String parentCode, Integer status) {
        Map<String, DictOptionView> options = new LinkedHashMap<String, DictOptionView>();
        for (SystemDict child : queryByParentCode(parentCode, status)) {
            options.put(child.getCode(), toOptionView(child));
        }
        return options;
    }

    private String selectCacheKey(String parentCode, Integer status) {
        return Constants.DICT_SELECT_CACHE_PREFIX + parentCode + ":" + status;
    }

    private Set<String> splitCodes(String code) {
        Set<String> codes = new LinkedHashSet<String>();
        if (code == null || code.trim().isEmpty()) {
            return codes;
        }
        for (String item : code.split(",")) {
            String trimmed = blankToNull(item);
            if (trimmed != null) {
                codes.add(trimmed);
            }
        }
        return codes;
    }

    private String findDictValueByCode(String code) {
        SystemDict dict = dictMapper.selectOne(new LambdaQueryWrapper<SystemDict>()
            .select(SystemDict::getValue)
            .eq(SystemDict::getCode, code)
            .last("limit 1"));
        return dict == null ? null : dict.getValue();
    }

    private DictOptionView toOptionView(SystemDict dict) {
        DictOptionView option = new DictOptionView();
        option.setKey(dict.getCode());
        option.setValue(dict.getName());
        option.setSortKey(dict.getSortOrder());
        return option;
    }

    @Transactional
    public DictView create(DictSaveRequest request) {
        validateParentCode(request.getParentCode(), null);
        SystemDict dict = new SystemDict();
        apply(dict, request);
        dict.setCode(CodeGenerator.DICT.getCode());
        dictMapper.insert(dict);
        refreshRootCache(resolveRootCode(dict));
        dictCacheTask.cache(dict);
        return getTree(dict.getId());
    }

    @Transactional
    public DictView update(Long id, DictSaveRequest request) {
        SystemDict dict = requireById(id);
        String oldRootCode = resolveRootCode(dict);
        validateParentCode(request.getParentCode(), dict.getCode());
        apply(dict, request);
        dictMapper.updateById(dict);
        refreshRootCache(oldRootCode);
        refreshRootCache(resolveRootCode(dict));
        dictCacheTask.cache(dict);
        return getTree(id);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemDict dict = requireById(id);
        dict.setStatus(status);
        dictMapper.updateById(dict);
        refreshRootCache(resolveRootCode(dict));
        dictCacheTask.cache(dict);
    }

    @Transactional
    public void delete(Long id) {
        SystemDict dict = requireById(id);
        List<SystemDict> children = queryByParentCode(dict.getCode(), null);
        if (!children.isEmpty()) {
            throw new BizException("error.plugin.system.delete-child-first");
        }
        String rootCode = resolveRootCode(dict);
        dictMapper.deleteById(id);
        refreshRootCache(rootCode);
    }

    public void refreshCache(String code) {
        if (code == null || code.trim().isEmpty()) {
            return;
        }
        refreshRootCache(resolveRootCode(requireByCode(code)));
    }

    private PageResult<DictView> pageRootTrees(List<DictView> roots, long pageNum, long pageSize) {
        int total = roots.size();
        int fromIndex = (int) Math.max(0L, (pageNum - 1L) * pageSize);
        int toIndex = Math.min(total, fromIndex + (int) pageSize);
        List<DictView> records = fromIndex >= total
            ? Collections.<DictView>emptyList()
            : roots.subList(fromIndex, toIndex);
        return new PageResult<DictView>(pageNum, pageSize, total, records);
    }

    private List<DictView> filterDictTrees(List<DictView> roots, String code, String name) {
        String codeKeyword = normalizeKeyword(code);
        String nameKeyword = normalizeKeyword(name);
        if (codeKeyword == null && nameKeyword == null) {
            return roots;
        }
        List<DictView> filtered = new ArrayList<DictView>();
        collectMatchedNodes(roots, codeKeyword, nameKeyword, filtered);
        return filtered;
    }

    /**
     * 收集所有匹配关键字的节点及其全部子级：匹配节点直接作为顶层结果返回，不保留父级层级；
     * 节点命中后不再深入其子级，避免父子同时命中时重复返回。
     */
    private void collectMatchedNodes(List<DictView> nodes, String codeKeyword, String nameKeyword, List<DictView> result) {
        if (nodes == null) {
            return;
        }
        for (DictView node : nodes) {
            if (matches(node, codeKeyword, nameKeyword)) {
                result.add(deepCopy(node));
            } else {
                collectMatchedNodes(node.getChildren(), codeKeyword, nameKeyword, result);
            }
        }
    }

    private DictView deepCopy(DictView node) {
        DictView copy = copyNode(node);
        List<DictView> children = new ArrayList<DictView>();
        for (DictView child : node.getChildren()) {
            children.add(deepCopy(child));
        }
        copy.setChildren(children);
        return copy;
    }

    private DictView copyNode(DictView node) {
        DictView copy = new DictView();
        copy.setId(node.getId());
        copy.setCode(node.getCode());
        copy.setParentCode(node.getParentCode());
        copy.setName(node.getName());
        copy.setValue(node.getValue());
        copy.setSortOrder(node.getSortOrder());
        copy.setStatus(node.getStatus());
        copy.setDefaultFlag(node.getDefaultFlag());
        copy.setCssClass(node.getCssClass());
        copy.setRemark(node.getRemark());
        copy.setCreateTime(node.getCreateTime());
        copy.setChildren(new ArrayList<DictView>());
        return copy;
    }

    private boolean matches(DictView node, String codeKeyword, String nameKeyword) {
        return containsIgnoreCase(node.getCode(), codeKeyword) && containsIgnoreCase(node.getName(), nameKeyword);
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        if (keyword == null) {
            return true;
        }
        return source != null && source.toLowerCase().contains(keyword);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }
        return keyword.trim().toLowerCase();
    }

    private void refreshRootCache(String rootCode) {
        if (rootCode == null || rootCode.trim().isEmpty()) {
            return;
        }
        evictSelectCacheByRoot(rootCode);
        SystemDict root = dictMapper.selectOne(new LambdaQueryWrapper<SystemDict>()
            .eq(SystemDict::getCode, rootCode)
            .last("limit 1"));
        if (root == null || !Integer.valueOf(1).equals(root.getStatus())) {
            dictCacheService.evictItems(rootCode);
            return;
        }
        DictView tree = buildTree(rootCode, 1);
        dictCacheService.cacheItems(rootCode, tree, runtimeProperties.getDictTtlMinutes());
    }

    /**
     * 清理根节点下所有字典编码对应的下拉框缓存。
     */
    private void evictSelectCacheByRoot(String rootCode) {
        for (String code : listRootTreeCodes(rootCode)) {
            evictSelectCache(code);
        }
    }

    private void evictSelectCache(String code) {
        if (code == null || code.trim().isEmpty()) {
            return;
        }
        dictCacheService.evictItems(selectCacheKey(code, GlobalConstant.Number.ZERO_INT));
        dictCacheService.evictItems(selectCacheKey(code, GlobalConstant.Number.ONE_INT));
    }

    /**
     * 查询根节点及其全部子孙节点的字典编码。
     */
    private List<String> listRootTreeCodes(String rootCode) {
        List<SystemDict> dicts = dictMapper.selectList(new LambdaQueryWrapper<SystemDict>()
            .select(SystemDict::getCode, SystemDict::getParentCode));
        Map<String, List<String>> childrenMap = new LinkedHashMap<String, List<String>>();
        for (SystemDict dict : dicts) {
            String parentCode = blankToNull(dict.getParentCode());
            if (parentCode == null) {
                continue;
            }
            List<String> children = childrenMap.get(parentCode);
            if (children == null) {
                children = new ArrayList<String>();
                childrenMap.put(parentCode, children);
            }
            children.add(dict.getCode());
        }
        List<String> codes = new ArrayList<String>();
        collectTreeCodes(rootCode, childrenMap, codes);
        return codes;
    }

    private void collectTreeCodes(String code, Map<String, List<String>> childrenMap, List<String> codes) {
        if (code == null || codes.contains(code)) {
            return;
        }
        codes.add(code);
        List<String> children = childrenMap.get(code);
        if (children == null) {
            return;
        }
        for (String child : children) {
            collectTreeCodes(child, childrenMap, codes);
        }
    }

    private DictView buildTree(String rootCode, Integer status) {
        SystemDict root = requireByCode(rootCode);
        if (status != null && !status.equals(root.getStatus())) {
            throw new BizException("error.plugin.system.dict-not-found");
        }
        Map<String, DictView> nodeMap = buildNodeMap(dictMapper.selectList(new LambdaQueryWrapper<SystemDict>()
            .eq(status != null, SystemDict::getStatus, status)
            .orderByAsc(SystemDict::getSortOrder, SystemDict::getId)));
        DictView result = nodeMap.get(rootCode);
        if (result == null) {
            throw new BizException("error.plugin.system.dict-not-found");
        }
        return result;
    }

    private List<DictView> buildForest(List<SystemDict> dicts) {
        if (dicts.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, DictView> nodeMap = buildNodeMap(dicts);
        List<DictView> roots = new ArrayList<DictView>();
        for (DictView view : nodeMap.values()) {
            if (view.getParentCode() == null || view.getParentCode().trim().isEmpty()) {
                roots.add(view);
            }
        }
        return roots;
    }

    private Map<String, DictView> buildNodeMap(List<SystemDict> dicts) {
        Map<String, DictView> nodeMap = new LinkedHashMap<String, DictView>();
        for (SystemDict dict : dicts) {
            nodeMap.put(dict.getCode(), toView(dict));
        }
        for (DictView view : nodeMap.values()) {
            if (view.getParentCode() == null || view.getParentCode().trim().isEmpty()) {
                continue;
            }
            DictView parent = nodeMap.get(view.getParentCode());
            if (parent != null) {
                parent.getChildren().add(view);
            }
        }
        return nodeMap;
    }

    private void validateParentCode(String parentCode, String currentCode) {
        if (parentCode == null || parentCode.trim().isEmpty()) {
            return;
        }
        if (parentCode.equals(currentCode)) {
            throw new BizException("error.plugin.system.parent-code-same");
        }
        SystemDict parent = requireByCode(parentCode);
        if (currentCode != null) {
            SystemDict cursor = parent;
            while (cursor.getParentCode() != null && !cursor.getParentCode().trim().isEmpty()) {
                if (currentCode.equals(cursor.getParentCode())) {
                    throw new BizException("error.plugin.system.parent-dict-cannot-choose-child");
                }
                cursor = requireByCode(cursor.getParentCode());
            }
        }
    }

    private List<SystemDict> queryByParentCode(String parentCode, Integer status) {
        return dictMapper.selectList(new LambdaQueryWrapper<SystemDict>()
            .eq(SystemDict::getParentCode, parentCode)
            .eq(status != null, SystemDict::getStatus, status)
            .orderByAsc(SystemDict::getSortOrder, SystemDict::getId));
    }

    private String resolveRootCode(SystemDict dict) {
        SystemDict current = dict;
        while (current.getParentCode() != null && !current.getParentCode().trim().isEmpty()) {
            current = requireByCode(current.getParentCode());
        }
        return current.getCode();
    }

    private SystemDict requireById(Long id) {
        SystemDict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new BizException("error.plugin.system.dict-not-found");
        }
        return dict;
    }

    private SystemDict requireByCode(String code) {
        SystemDict dict = dictMapper.selectOne(new LambdaQueryWrapper<SystemDict>()
            .eq(SystemDict::getCode, code)
            .last("limit 1"));
        if (dict == null) {
            throw new BizException("error.plugin.system.dict-not-found");
        }
        return dict;
    }

    private void apply(SystemDict dict, DictSaveRequest request) {
        dict.setParentCode(blankToNull(request.getParentCode()));
        dict.setName(request.getName());
        dict.setValue(request.getValue());
        dict.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        dict.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        dict.setDefaultFlag(request.getDefaultFlag() == null ? 0 : request.getDefaultFlag());
        dict.setCssClass(request.getCssClass());
        dict.setRemark(request.getRemark());
    }

    private String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value;
    }

    private List<DictView> buildViews(List<SystemDict> dicts) {
        List<DictView> views = new ArrayList<DictView>();
        for (SystemDict dict : dicts) {
            views.add(toView(dict));
        }
        return views;
    }

    private DictView toView(SystemDict dict) {
        DictView view = new DictView();
        view.setId(dict.getId());
        view.setCode(dict.getCode());
        view.setParentCode(dict.getParentCode());
        view.setName(dict.getName());
        view.setValue(dict.getValue());
        view.setSortOrder(dict.getSortOrder());
        view.setStatus(dict.getStatus());
        view.setDefaultFlag(dict.getDefaultFlag());
        view.setCssClass(dict.getCssClass());
        view.setRemark(dict.getRemark());
        view.setCreateTime(dict.getCreateTime());
        return view;
    }
}
