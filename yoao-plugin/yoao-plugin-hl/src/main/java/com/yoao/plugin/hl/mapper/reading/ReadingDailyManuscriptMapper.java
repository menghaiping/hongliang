package com.yoao.plugin.hl.mapper.reading;


import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.reading.ReadingDailyManuscript;
import com.yoao.plugin.hl.vo.reading.ReadingDailyManuscriptView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReadingDailyManuscriptMapper extends YoaoBaseMapper<ReadingDailyManuscript> {
    List<ReadingDailyManuscriptView> getReadingDailyManuscript(@Param("codeList") List<String> codeList);
}
