package com.yoao.plugin.hl.mapper.poster;

import com.yoao.plugin.hl.vo.poster.PosterMobileUserView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName PosterMapper
 * @Author CYS
 * @Date 2026/7/20 8:53
 * @Description
 **/
@Mapper
public interface PosterMapper {

    /**
     * 查询用户信息用于生成海报
     */
    PosterMobileUserView selectUserInfoForPoster(@Param("userId") Long userId);
}
