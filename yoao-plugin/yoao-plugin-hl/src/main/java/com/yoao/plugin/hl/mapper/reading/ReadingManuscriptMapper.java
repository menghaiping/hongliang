package com.yoao.plugin.hl.mapper.reading;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.reading.ReadingManuscriptPageRequest;
import com.yoao.plugin.hl.entity.reading.ReadingManuscript;
import com.yoao.plugin.hl.vo.reading.MiniReadingManuscriptDetailView;
import com.yoao.plugin.hl.vo.reading.ReadingManuscriptView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReadingManuscriptMapper extends YoaoBaseMapper<ReadingManuscript> {
    Page<ReadingManuscriptView> page(@Param("page") Page<ReadingManuscriptView> page, @Param("req") ReadingManuscriptPageRequest readingManuscriptPageRequest);

    MiniReadingManuscriptDetailView miniDetail(@Param("code") String code);
}
