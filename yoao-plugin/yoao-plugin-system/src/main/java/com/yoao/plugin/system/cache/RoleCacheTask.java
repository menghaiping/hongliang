package com.yoao.plugin.system.cache;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.cache.AbstractCacheWarmupTask;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.SystemCacheCommon;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.plugin.system.entity.SystemRole;
import com.yoao.plugin.system.mapper.SystemRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: admin
 * @Date: 2026/7/16 20:01
 * @Description: RoleCacheTask
 */
@Component
@Slf4j
public class RoleCacheTask extends AbstractCacheWarmupTask {

    @Autowired
    private SystemRoleMapper roleMapper;

    @Autowired
    private RedisCacheService redisCacheService;

    @Override
    public String name() {
        return "system-role-cache-warmup-task";
    }

    @Override
    public void warmup() {
        log.info("开始缓存角色信息...");
        roleMapper.selectList(new LambdaQueryWrapper<SystemRole>()
                .eq(SystemRole::getStatus, GlobalConstant.Number.ONE_INT)
                .eq(SystemRole::getDeleted, GlobalConstant.Number.ZERO_INT)).forEach(this::cache);
        log.info("结束缓存角色信息...");
    }

    public void cache(SystemRole role) {
        cacheById(role);
        cacheByCode(role);
    }

    public void cacheById(SystemRole role) {
        redisCacheService.put(SystemCacheCommon.ROLE_MODULE, SystemCacheCommon.idKey(role.getId()), role);
        redisCacheService.put(SystemCacheCommon.ROLE_NAME_MODULE, SystemCacheCommon.idKey(role.getId()), role.getName());
    }

    public void cacheByCode(SystemRole role) {
        redisCacheService.put(SystemCacheCommon.ROLE_MODULE, SystemCacheCommon.codeKey(role.getCode()), role);
        redisCacheService.put(SystemCacheCommon.ROLE_NAME_MODULE, SystemCacheCommon.codeKey(role.getCode()), role.getName());
    }

    public void delCacheById(Long id) {
        redisCacheService.delete(SystemCacheCommon.ROLE_MODULE, SystemCacheCommon.idKey(id));
    }

    public void delCacheByCode(String code) {
        redisCacheService.delete(SystemCacheCommon.ROLE_MODULE, SystemCacheCommon.codeKey(code));
    }

    public SystemRole getById(Long id) {
        return redisCacheService.get(SystemCacheCommon.ROLE_MODULE, SystemCacheCommon.idKey(id), SystemRole.class);
    }

    public SystemRole getByCode(String code) {
        return redisCacheService.get(SystemCacheCommon.ROLE_MODULE, SystemCacheCommon.codeKey(code), SystemRole.class);
    }
}
