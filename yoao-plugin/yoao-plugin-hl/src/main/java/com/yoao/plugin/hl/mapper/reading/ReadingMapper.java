package com.yoao.plugin.hl.mapper.reading;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.PageRequest;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.reading.MiniMyReadingRequest;
import com.yoao.plugin.hl.dto.reading.ReadingDetailPageRequest;
import com.yoao.plugin.hl.dto.reading.ReadingPageRequest;
import com.yoao.plugin.hl.entity.reading.Reading;
import com.yoao.plugin.hl.vo.reading.MiniMyReadingView;
import com.yoao.plugin.hl.vo.reading.MiniReadingView;
import com.yoao.plugin.hl.vo.reading.ReadingDetailView;
import com.yoao.plugin.hl.vo.reading.ReadingLastReadingUserView;
import com.yoao.plugin.hl.vo.reading.ReadingStatisticsView;
import com.yoao.plugin.hl.vo.reading.ReadingView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReadingMapper extends YoaoBaseMapper<Reading> {
    Page<ReadingView> page(@Param("page") Page<ReadingView> page, @Param("req") ReadingPageRequest readingPageRequest);

    Page<MiniReadingView> miniPage(@Param("page") Page<MiniReadingView> page, @Param("req") PageRequest request);

    List<ReadingLastReadingUserView> getLastReadingUser(@Param("codeList") List<String> codeList);

    Page<MiniMyReadingView> miniMyReading(@Param("page") Page<MiniMyReadingView> page, @Param("req") MiniMyReadingRequest request);

    List<ReadingStatisticsView> readingStatistics(@Param("startTime") LocalDateTime startTime);

    /**
     * 朗读明细分页查询
     */
    Page<ReadingDetailView> readingDetailPage(@Param("page") Page<ReadingDetailView> page, @Param("req") ReadingDetailPageRequest request);

    /**
     * 朗读明细导出查询（不分页）
     */
    List<ReadingDetailView> readingDetailList(@Param("req") ReadingDetailPageRequest request);
}
