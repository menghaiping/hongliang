package com.yoao.plugin.system.cache;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.cache.AbstractCacheWarmupTask;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.SystemCacheCommon;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.mapper.SystemUserMapper;
import com.yoao.plugin.system.vo.UserView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: admin
 * @Date: 2026/7/16 20:01
 * @Description: UserCacheTask
 */
@Component
@Slf4j
public class UserCacheTask extends AbstractCacheWarmupTask {

    @Autowired
    private SystemUserMapper userMapper;

    @Autowired
    private RedisCacheService redisCacheService;

    @Override
    public String name() {
        return "system-user-cache-warmup-task";
    }

    @Override
    public void warmup() {
        log.info("开始缓存用户信息...");
        userMapper.selectList(new LambdaQueryWrapper<SystemUser>()
                .eq(SystemUser::getStatus, GlobalConstant.Number.ONE_INT)
                .eq(SystemUser::getDeleted, GlobalConstant.Number.ZERO_INT)).forEach(this::cache);
        log.info("结束缓存用户信息...");
    }

    public void cache(SystemUser user) {
        cacheById(user);
        cacheByCode(user);
        cacheByMobile(user);
    }

    public void cacheById(SystemUser user) {
        redisCacheService.put(SystemCacheCommon.USER_MODULE, SystemCacheCommon.idKey(user.getId()), user);
        redisCacheService.put(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.idKey(user.getId()), user.getUsername());
    }

    public void cacheByCode(SystemUser user) {
        redisCacheService.put(SystemCacheCommon.USER_MODULE, SystemCacheCommon.codeKey(user.getCode()), user);
        redisCacheService.put(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.codeKey(user.getCode()), user.getUsername());
    }

    public void cacheByMobile(SystemUser user) {
        redisCacheService.put(SystemCacheCommon.USER_MODULE, SystemCacheCommon.mobileKey(user.getPhone()), user);
        redisCacheService.put(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.mobileKey(user.getPhone()), user.getUsername());
    }

    public void cacheUserDetail(UserView view) {
        if (view == null) {
            return;
        }
        redisCacheService.put(SystemCacheCommon.USER_DETAIL_MODULE, view.getCode(), view);
    }

    public void delUserCache(SystemUser user) {
        delCacheById(user.getId());
        delCacheByCode(user.getCode());
        delCacheByMobile(user.getPhone());
    }

    public void delCacheById(Long id) {
        redisCacheService.delete(SystemCacheCommon.USER_MODULE, SystemCacheCommon.idKey(id));
        redisCacheService.delete(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.idKey(id));
    }

    public void delCacheByCode(String code) {
        redisCacheService.delete(SystemCacheCommon.USER_MODULE, SystemCacheCommon.codeKey(code));
        redisCacheService.delete(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.codeKey(code));
    }

    public void delCacheByMobile(String mobile) {
        redisCacheService.delete(SystemCacheCommon.USER_MODULE, SystemCacheCommon.mobileKey(mobile));
        redisCacheService.delete(SystemCacheCommon.USER_NAME_MODULE, SystemCacheCommon.mobileKey(mobile));
    }

    public SystemUser getById(Long id) {
        return redisCacheService.get(SystemCacheCommon.USER_MODULE, SystemCacheCommon.idKey(id), SystemUser.class);
    }

    public SystemUser getByCode(String code) {
        return redisCacheService.get(SystemCacheCommon.USER_MODULE, SystemCacheCommon.codeKey(code), SystemUser.class);
    }
}
