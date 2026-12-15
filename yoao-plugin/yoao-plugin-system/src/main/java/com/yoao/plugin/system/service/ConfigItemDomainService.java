package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.system.config.RuntimeConfigRegistry;
import com.yoao.boot.cache.RuntimeConfigStore;
import com.yoao.plugin.system.dto.ConfigItemSaveRequest;
import com.yoao.plugin.system.entity.SystemConfigItem;
import com.yoao.plugin.system.mapper.SystemConfigItemMapper;
import com.yoao.plugin.system.vo.ConfigItemView;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统配置项领域服务。
 * 负责配置项的增删改查，以及热刷新配置到 Redis 的同步与回收。
 */
@Service
public class ConfigItemDomainService {

    /**
     * 运行日志。
     */
    private static final Logger log = LoggerFactory.getLogger(ConfigItemDomainService.class);

    /**
     * 系统配置项 Mapper。
     */
    @Autowired
    private SystemConfigItemMapper configItemMapper;

    /**
     * 运行时配置刷新器注册表。
     */
    @Autowired
    private RuntimeConfigRegistry runtimeConfigRegistry;

    /**
     * Redis 运行时配置存储。
     */
    @Autowired
    private RuntimeConfigStore runtimeConfigStore;

    /**
     * 分页查询系统配置项。
     */
    public PageResult<ConfigItemView> pageConfigs(long pageNum, long pageSize, String configKey, String configName, Integer status) {
        Page<SystemConfigItem> page = new Page<SystemConfigItem>(pageNum, pageSize);
        Page<SystemConfigItem> result = configItemMapper.selectPage(page, new LambdaQueryWrapper<SystemConfigItem>()
            .like(configKey != null && !configKey.trim().isEmpty(), SystemConfigItem::getConfigKey, configKey)
            .like(configName != null && !configName.trim().isEmpty(), SystemConfigItem::getConfigName, configName)
            .eq(status != null, SystemConfigItem::getStatus, status)
            .orderByDesc(SystemConfigItem::getId));
        return new PageResult<ConfigItemView>(result.getCurrent(), result.getSize(), result.getTotal(), buildViews(result.getRecords()));
    }

    /**
     * 按主键获取配置项视图。
     */
    public ConfigItemView getView(Long id) {
        return buildViews(java.util.Collections.singletonList(requireById(id))).get(0);
    }

    /**
     * 返回当前系统支持热刷新的配置键。
     */
    public Map<String, String> supportedHotRefreshKeys() {
        return runtimeConfigRegistry.supportedKeys();
    }

    /**
     * 创建配置项，并在需要时同步刷新到 Redis。
     */
    @Transactional
    public ConfigItemView create(ConfigItemSaveRequest request) {
        ensureKeyUnique(request.getConfigKey(), null);
        SystemConfigItem item = new SystemConfigItem();
        apply(item, request);
        item.setCode(CodeGenerator.CONFIG.getCode());
        configItemMapper.insert(item);
        refreshCreatedConfig(request, item);
        return getView(item.getId());
    }

    /**
     * 更新配置项，并处理旧配置键的回收与新配置键的刷新。
     */
    @Transactional
    public ConfigItemView update(Long id, ConfigItemSaveRequest request) {
        SystemConfigItem item = requireById(id);
        String oldConfigKey = item.getConfigKey();
        Integer oldHotRefresh = item.getHotRefresh();
        Integer oldStatus = item.getStatus();
        ensureKeyUnique(request.getConfigKey(), id);
        apply(item, request);
        configItemMapper.updateById(item);
        resetIfNeeded(oldConfigKey, oldStatus, oldHotRefresh, item);
        refreshIfNeeded(item);
        return getView(id);
    }

    /**
     * 修改配置项状态，并根据是否仍然生效决定刷新或回收 Redis 配置。
     */
    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemConfigItem item = requireById(id);
        Integer oldStatus = item.getStatus();
        item.setStatus(status);
        configItemMapper.updateById(item);
        resetIfNeeded(item.getConfigKey(), oldStatus, item.getHotRefresh(), item);
        refreshIfNeeded(item);
    }

    /**
     * 手动刷新指定配置项到运行时环境。
     */
    @Transactional
    public void refresh(Long id) {
        refreshConfig(requireById(id));
    }

    /**
     * 删除配置项，并根据归一化后的配置键决定是否回收 Redis 值。
     */
    @Transactional
    public void delete(Long id) {
        SystemConfigItem item = requireById(id);
        configItemMapper.deleteById(id);
        reconcileByKey(item.getConfigKey());
    }

    /**
     * 启动时加载全部已启用且支持热刷新的配置到 Redis。
     * 同时清理 Redis 中已经失效的旧运行时配置，保证集群读取一致。
     */
    public void loadHotRefreshConfigs() {
        List<SystemConfigItem> items = listActiveHotRefreshConfigsAsc();
        Set<String> activeStorageKeys = new LinkedHashSet<String>();
        for (SystemConfigItem item : items) {
            try {
                activeStorageKeys.add(runtimeConfigRegistry.storageKey(item.getConfigKey()));
                refreshConfig(item);
            } catch (Exception ex) {
                log.warn("Skip invalid runtime config during startup, configKey={}, configValue={}",
                    item.getConfigKey(),
                    item.getConfigValue(),
                    ex);
            }
        }
        runtimeConfigStore.retainAll(activeStorageKeys);
    }

    /**
     * 在配置项处于启用且热刷新状态时，将其同步到运行时环境。
     */
    private void refreshCreatedConfig(ConfigItemSaveRequest request, SystemConfigItem item) {
        if (Integer.valueOf(1).equals(request.getStatus())
            && Integer.valueOf(1).equals(request.getHotRefresh())) {
            refreshConfig(item);
        }
    }
    private void refreshIfNeeded(SystemConfigItem item) {
        if (Integer.valueOf(1).equals(item.getStatus()) && Integer.valueOf(1).equals(item.getHotRefresh())) {
            refreshConfig(item);
        }
    }

    /**
     * 当旧配置不再生效时，尝试回收旧配置键对应的 Redis 值。
     */
    private void resetIfNeeded(String oldConfigKey, Integer oldStatus, Integer oldHotRefresh, SystemConfigItem newItem) {
        boolean oldActive = Integer.valueOf(1).equals(oldStatus) && Integer.valueOf(1).equals(oldHotRefresh);
        boolean newActive = Integer.valueOf(1).equals(newItem.getStatus()) && Integer.valueOf(1).equals(newItem.getHotRefresh());
        if (oldActive && (!oldConfigKey.equals(newItem.getConfigKey()) || !newActive)) {
            reconcileByKey(oldConfigKey);
        }
    }

    /**
     * 按归一化后的存储键重新对齐 Redis 中的运行时配置。
     * 如果数据库里还有新的生效配置，则刷新为最新值；否则从运行时环境中移除。
     */
    private void reconcileByKey(String configKey) {
        if (!runtimeConfigRegistry.supports(configKey)) {
            return;
        }
        String storageKey = runtimeConfigRegistry.storageKey(configKey);
        SystemConfigItem activeItem = findLatestActiveByStorageKey(storageKey);
        if (activeItem == null) {
            runtimeConfigRegistry.reset(configKey);
            return;
        }
        refreshConfig(activeItem);
    }

    /**
     * 刷新单个配置项到运行时环境。
     */
    private void refreshConfig(SystemConfigItem item) {
        runtimeConfigRegistry.refresh(item.getConfigKey(), item.getConfigValue());
    }

    /**
     * 校验配置键唯一性。
     */
    private void ensureKeyUnique(String configKey, Long currentId) {
        SystemConfigItem exists = configItemMapper.selectOne(new LambdaQueryWrapper<SystemConfigItem>()
            .eq(SystemConfigItem::getConfigKey, configKey)
            .last("limit 1"));
        if (exists != null && (currentId == null || !exists.getId().equals(currentId))) {
            throw new BizException("error.plugin.system.config-key-exists");
        }
    }

    /**
     * 按主键获取必需的配置项，不存在则抛出异常。
     */
    private SystemConfigItem requireById(Long id) {
        SystemConfigItem item = configItemMapper.selectById(id);
        if (item == null) {
            throw new BizException("error.plugin.system.config-not-found");
        }
        return item;
    }

    /**
     * 将请求参数写入配置项实体。
     */
    private void apply(SystemConfigItem item, ConfigItemSaveRequest request) {
        item.setConfigKey(request.getConfigKey());
        item.setConfigName(request.getConfigName());
        item.setConfigValue(request.getConfigValue());
        item.setValueType(request.getValueType() == null || request.getValueType().trim().isEmpty() ? "string" : request.getValueType());
        item.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        item.setHotRefresh(request.getHotRefresh() == null ? 0 : request.getHotRefresh());
        item.setRemark(request.getRemark());
    }

    /**
     * 构建配置项视图列表。
     */
    private List<ConfigItemView> buildViews(List<SystemConfigItem> items) {
        List<ConfigItemView> views = new ArrayList<ConfigItemView>();
        for (SystemConfigItem item : items) {
            ConfigItemView view = new ConfigItemView();
            view.setId(item.getId());
            view.setConfigKey(item.getConfigKey());
            view.setConfigName(item.getConfigName());
            view.setConfigValue(item.getConfigValue());
            view.setValueType(item.getValueType());
            view.setStatus(item.getStatus());
            view.setHotRefresh(item.getHotRefresh());
            view.setRemark(item.getRemark());
            view.setCreateTime(item.getCreateTime());
            views.add(view);
        }
        return views;
    }

    /**
     * 查询全部启用且允许热刷新的配置项，并按创建顺序返回。
     */
    private List<SystemConfigItem> listActiveHotRefreshConfigsAsc() {
        return configItemMapper.selectList(new LambdaQueryWrapper<SystemConfigItem>()
            .eq(SystemConfigItem::getStatus, 1)
            .eq(SystemConfigItem::getHotRefresh, 1)
            .orderByAsc(SystemConfigItem::getId));
    }

    /**
     * 按归一化后的存储键，查找当前仍然生效的最新配置项。
     */
    private SystemConfigItem findLatestActiveByStorageKey(String storageKey) {
        if (storageKey == null || storageKey.trim().isEmpty()) {
            return null;
        }
        List<SystemConfigItem> items = configItemMapper.selectList(new LambdaQueryWrapper<SystemConfigItem>()
            .eq(SystemConfigItem::getStatus, 1)
            .eq(SystemConfigItem::getHotRefresh, 1)
            .orderByDesc(SystemConfigItem::getId));
        for (SystemConfigItem item : items) {
            if (!runtimeConfigRegistry.supports(item.getConfigKey())) {
                continue;
            }
            if (storageKey.equals(runtimeConfigRegistry.storageKey(item.getConfigKey()))) {
                return item;
            }
        }
        return null;
    }
}
