package com.yoao.plugin.hl.mapper.reading;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.PageRequest;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.reading.ReadingSoundtrackPageRequest;
import com.yoao.plugin.hl.entity.reading.ReadingSoundtrack;
import com.yoao.plugin.hl.vo.reading.MiniReadingSoundtrackView;
import com.yoao.plugin.hl.vo.reading.ReadingSoundtrackView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReadingSoundtrackMapper extends YoaoBaseMapper<ReadingSoundtrack> {
    Page<ReadingSoundtrackView> page(@Param("page") Page<ReadingSoundtrackView> page, @Param("req") ReadingSoundtrackPageRequest req);

    Page<MiniReadingSoundtrackView> miniPage(@Param("page") Page<MiniReadingSoundtrackView> page, @Param("req") PageRequest request);
}
