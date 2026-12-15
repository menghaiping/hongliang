package com.yoao.plugin.hl.service.enrollment;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yoao.plugin.hl.dto.enrollment.GetMajorFilterPageReq;
import com.yoao.plugin.hl.entity.enrollment.EnrollmentJuniorMajorMappingEntity;
import com.yoao.plugin.hl.mapper.enrollment.EnrollmentMajorFilterMapper;
import com.yoao.plugin.hl.vo.enrollment.GetMajorFilterPageResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 报考专业筛选 Service 实现类
 * </p>
 *
 * @author system
 * @since 2026-10-07
 */
@Service
@Slf4j
public class EnrollmentMajorFilterServiceImpl extends ServiceImpl<EnrollmentMajorFilterMapper, EnrollmentJuniorMajorMappingEntity> implements IEnrollmentMajorFilterService {

    /**
     * 分页查询报考专业筛选列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @Override
    public IPage<GetMajorFilterPageResp> getMajorFilterPage(GetMajorFilterPageReq req) {
        IPage<GetMajorFilterPageResp> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = buildQueryParams(req);
        return baseMapper.getMajorFilterPage(page, params);
    }

    /**
     * 查询考试科目列表（用于筛选）
     *
     * @param year 年份
     * @return 考试科目列表
     */
    @Override
    public List<String> getExamSubjectList(Integer year) {
        return baseMapper.getExamSubjectList(year);
    }

    /**
     * 查询就读城市列表（用于筛选）
     *
     * @param year 年份
     * @return 就读城市列表
     */
    @Override
    public List<String> getStudyCityList(Integer year) {
        return baseMapper.getStudyCityList(year);
    }

    /**
     * 查询办学性质列表（用于筛选）
     *
     * @param year 年份
     * @return 办学性质列表
     */
    @Override
    public List<String> getSchoolTypeList(Integer year) {
        return baseMapper.getSchoolTypeList(year);
    }

    /**
     * 查询专科专业名称列表（用于自动补全）
     *
     * @param juniorName 专科专业名称
     * @return 专科专业名称列表
     */
    @Override
    public List<String> getJuniorNameList(String juniorName) {
        return baseMapper.getJuniorNameList(juniorName);
    }

    /**
     * 构建查询参数
     *
     * @param req 查询请求
     * @return 查询参数Map
     */
    private Map<String, Object> buildQueryParams(GetMajorFilterPageReq req) {
        Map<String, Object> params = new HashMap<>();

        if (req.getYear() != null) {
            params.put("year", req.getYear());
        }
        if (StringUtils.isNotBlank(req.getJuniorName())) {
            params.put("juniorName", req.getJuniorName());
        }
        if (StringUtils.isNotBlank(req.getJuniorCode())) {
            params.put("juniorCode", req.getJuniorCode());
        }
        if (StringUtils.isNotBlank(req.getExamSubject())) {
            params.put("examSubject", req.getExamSubject());
        }
        if (StringUtils.isNotBlank(req.getStudyCity())) {
            params.put("studyCity", req.getStudyCity());
        }
        if (StringUtils.isNotBlank(req.getSchoolType())) {
            params.put("schoolType", req.getSchoolType());
        }
        if (StringUtils.isNotBlank(req.getMajorName())) {
            params.put("majorName", req.getMajorName());
        }

        return params;
    }
}
