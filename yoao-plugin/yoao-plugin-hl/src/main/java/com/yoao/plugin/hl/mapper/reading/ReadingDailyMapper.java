package com.yoao.plugin.hl.mapper.reading;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.reading.MiniDailyManuscriptPageRequest;
import com.yoao.plugin.hl.dto.reading.ReadingDailyPageRequest;
import com.yoao.plugin.hl.entity.reading.ReadingDaily;
import com.yoao.plugin.hl.vo.reading.MiniReadingDailyManuscriptView;
import com.yoao.plugin.hl.vo.reading.ReadingDailyView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReadingDailyMapper extends YoaoBaseMapper<ReadingDaily> {
    Page<ReadingDailyView> page(@Param("page") Page<ReadingDailyView> page, @Param("req") ReadingDailyPageRequest request);

    Page<MiniReadingDailyManuscriptView> miniGetDailyManuscriptPage(@Param("page") Page<MiniReadingDailyManuscriptView> page, @Param("req") MiniDailyManuscriptPageRequest request);
}
