package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.yoao.plugin.hl.dto.enrollment.GetEnrollmentSchoolPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentSchoolEntity;
import com.yoao.plugin.hl.vo.enrollment.GetEnrollmentSchoolPageResp;

/**
 * <p>
 * 招生院校 Service 接口
 * </p>
 *
 * @author system
 * @since 2026-11-01
 */
public interface IEnrollmentSchoolService extends IService<EnrollmentSchoolEntity> {

    /**
     * 分页查询招生院校列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    IPage<GetEnrollmentSchoolPageResp> getSchoolPage(GetEnrollmentSchoolPageReq req);

    /**
     * 查询招生院校详情
     *
     * @param id 记录ID
     * @return 院校详情
     */
    EnrollmentSchoolEntity getSchoolDetail(Long id);

    /**
     * 新增院校年度快照，同一 (院校代码, 年度) 只允许一条
     *
     * @param entity 院校信息
     * @return 是否成功
     */
    Boolean addSchool(EnrollmentSchoolEntity entity);

    /**
     * 修改院校信息（院校类别/所在地/招生网站等），同一 (院校代码, 年度) 不允许撞到其他记录
     *
     * @param entity 院校信息；entity.syncAllYears 为 true 时，把院校名称/类别/所在地/网址
     *               一并刷给该院校的其他年度快照（null 与 false 都只改当前这一行）
     * @return 是否成功
     */
    Boolean updateSchool(EnrollmentSchoolEntity entity);
}
