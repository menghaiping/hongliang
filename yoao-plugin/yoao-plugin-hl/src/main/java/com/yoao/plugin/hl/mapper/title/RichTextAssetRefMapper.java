package com.yoao.plugin.hl.mapper.title;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.title.RichTextAssetRefDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 富文本图片引用关系 Mapper。
 */
@Mapper
public interface RichTextAssetRefMapper extends YoaoBaseMapper<RichTextAssetRefDO> {
}
