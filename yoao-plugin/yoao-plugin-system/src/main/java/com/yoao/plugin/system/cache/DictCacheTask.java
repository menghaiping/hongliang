package com.yoao.plugin.system.cache;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoao.boot.cache.AbstractCacheWarmupTask;
import com.yoao.boot.cache.RedisCacheService;
import com.yoao.boot.cache.SystemCacheCommon;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.plugin.system.entity.SystemDict;
import com.yoao.plugin.system.mapper.SystemDictMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auther: admin
 * @Date: 2026/7/16 20:01
 * @Description: DictCacheTask
 */
@Component
@Slf4j
public class DictCacheTask extends AbstractCacheWarmupTask {

    @Autowired
    private SystemDictMapper dictMapper;

    @Autowired
    private RedisCacheService redisCacheService;

    @Override
    public String name() {
        return "system-dict-cache-warmup-task";
    }

    @Override
    public void warmup() {
        log.info("开始缓存字典信息...");
        dictMapper.selectList(new LambdaQueryWrapper<SystemDict>()
                .eq(SystemDict::getStatus, GlobalConstant.Number.ONE_INT)
                .eq(SystemDict::getDeleted, GlobalConstant.Number.ZERO_INT)).forEach(this::cache);
        log.info("结束缓存字典信息...");
    }

    public void cache(SystemDict dict) {
        cacheById(dict);
        cacheByCode(dict);
    }

    public void cacheById(SystemDict dict) {
        redisCacheService.put(SystemCacheCommon.DICT_MODULE, SystemCacheCommon.idKey(dict.getId()), dict);
        redisCacheService.put(SystemCacheCommon.DICT_NAME_MODULE, SystemCacheCommon.idKey(dict.getId()), dict.getName());
    }

    public void cacheByCode(SystemDict dict) {
        redisCacheService.put(SystemCacheCommon.DICT_MODULE, SystemCacheCommon.codeKey(dict.getCode()), dict);
        redisCacheService.put(SystemCacheCommon.DICT_NAME_MODULE, SystemCacheCommon.codeKey(dict.getCode()), dict.getName());
    }

    public void delCacheById(Long id) {
        redisCacheService.delete(SystemCacheCommon.DICT_MODULE, SystemCacheCommon.idKey(id));
    }

    public void delCacheByCode(String code) {
        redisCacheService.delete(SystemCacheCommon.DICT_MODULE, SystemCacheCommon.codeKey(code));
    }

    public SystemDict getById(Long id) {
        return redisCacheService.get(SystemCacheCommon.DICT_MODULE, SystemCacheCommon.idKey(id), SystemDict.class);
    }

    public SystemDict getByCode(String code) {
        return redisCacheService.get(SystemCacheCommon.DICT_MODULE, SystemCacheCommon.codeKey(code), SystemDict.class);
    }
}
