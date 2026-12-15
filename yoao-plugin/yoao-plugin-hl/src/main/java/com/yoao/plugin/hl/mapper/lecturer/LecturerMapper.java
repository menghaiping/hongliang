package com.yoao.plugin.hl.mapper.lecturer;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.common.BaseRequest;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.lecturer.LecturerDO;
import com.yoao.plugin.hl.vo.lecturer.EditLecturerDTO;
import com.yoao.plugin.hl.vo.lecturer.GetLecturerPageDTO;
import com.yoao.plugin.hl.vo.lecturer.LecturerStyleResp;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 讲师基础信息 Mapper 接口
 * </p>
 *
 * @author yqp
 * @since 2021-07-13
 */
public interface LecturerMapper extends YoaoBaseMapper<LecturerDO> {

    /**
     * 查询讲师列表
     * @param page
     * @param params
     * @return
     */
    IPage<GetLecturerPageDTO> getLecturerPage(@Param("page") IPage<GetLecturerPageDTO> page, @Param("params") Map<String, Object> params);

    EditLecturerDTO editLecturerDetails(@Param("code") String code);

    /**
     * 根据手机号查询讲师数量
     * @param mobile 手机号
     * @param id 排除的ID（可为null）
     * @return 数量
     */
    Long countByMobile(@Param("mobile") String mobile, @Param("id") Long id);

    /**
     * 教师风采列表
     * @param page 分页参数
     * @return 教师风采列表
     */
    IPage<LecturerStyleResp> getLecturerStyle(IPage<LecturerStyleResp> page);

}
