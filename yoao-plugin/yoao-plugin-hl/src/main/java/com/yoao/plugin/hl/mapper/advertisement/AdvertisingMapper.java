package com.yoao.plugin.hl.mapper.advertisement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.advertisement.Advertising;
import com.yoao.plugin.hl.vo.advertisement.GetAdvertisingInfoPageView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AdvertisingMapper extends YoaoBaseMapper<Advertising> {
    Page<GetAdvertisingInfoPageView> page(@Param("page") Page<GetAdvertisingInfoPageView> page, @Param("params") Map<String, Object> params);

    List<GetAdvertisingInfoPageView> checkAdvertExists(@Param("params") Map<String, Object> params);
}
