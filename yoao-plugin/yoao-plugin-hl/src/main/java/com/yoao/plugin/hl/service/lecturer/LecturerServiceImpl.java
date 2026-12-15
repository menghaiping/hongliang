package com.yoao.plugin.hl.service.lecturer;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.common.PageRequest;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.lecturer.AddLecturerReq;
import com.yoao.plugin.hl.dto.lecturer.EditLecturerReq;
import com.yoao.plugin.hl.dto.lecturer.FreezeLecturerReq;
import com.yoao.plugin.hl.dto.lecturer.GetLecturerPageReq;
import com.yoao.plugin.hl.entity.lecturer.LecturerDO;
import com.yoao.plugin.hl.mapper.lecturer.LecturerMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.lecturer.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 讲师基础信息 Service 实现类
 * </p>
 *
 * @author yqp
 * @since 2020-08-06
 */
@Slf4j
@Service
public class LecturerServiceImpl {

    @Autowired
    private LecturerMapper lecturerMapper;

    @Autowired
    private SystemCacheService systemCacheService;

    /**
     * 新增讲师
     *
     * @param req 新增请求
     * @return 新增结果（含讲师ID与编号）
     */
    @Transactional
    public Boolean addLecturer(AddLecturerReq req) {
        //判断入参的手机号不能重复
        req.setMobile(req.getMobile().trim());
        Long count = lecturerMapper.countByMobile(req.getMobile(), null);
        if (count != null && count > 0) {
            throw new BizException("手机号已存在，请勿重复添加");
        }

        LecturerDO entity = CopierCopyUtils.convertTo(req, LecturerDO.class);
        entity.setCode(CodeGenerator.LECTURER_CODE.getShortCode());
        entity.setBirthday(DateUtil.timestampToLocalDate(req.getBirthdayTime()));
        entity.setCreateBy(req.getUserId());
        entity.setCreateTime(LocalDateTime.now());
        //赋值合作中
        entity.setStatus(CommonConstant.DICT_LECTURER_STATUS_COOPERATING);
        return lecturerMapper.insert(entity) > 0;
    }

    /**
     * 查询讲师列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    public IPage<GetLecturerPageResp> getLecturerPage(GetLecturerPageReq req) {
        IPage<GetLecturerPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap(GetLecturerPageResp.class, "t.create_time");
        IPage<GetLecturerPageDTO> result = lecturerMapper.getLecturerPage(page, params);
        return result.convert(e -> {
            GetLecturerPageResp resp = CopierCopyUtils.convertTo(e, GetLecturerPageResp.class);
            resp.setStatusName(systemCacheService.getDictNameByCode(e.getStatus()));
            return resp;
        });
    }

    /**
     * 讲师编辑详情
     *
     * @param code
     */
    public EditLecturerDetailsResp getLecturerDetails(String code) {
        EditLecturerDTO dto = lecturerMapper.editLecturerDetails(code);
        EditLecturerDetailsResp resp = CopierCopyUtils.convertTo(dto, EditLecturerDetailsResp.class);
        resp.setSexName(systemCacheService.getDictNameByCode(dto.getSex()));
        resp.setStatusName(systemCacheService.getDictNameByCode(dto.getStatus()));
        return resp;
    }

    /**
     * 编辑讲师
     *
     * @param req 编辑请求
     * @return 更新结果
     */
    @Transactional
    public Boolean updateLecturer(EditLecturerReq req) {
        //修改校验手机号是否重复
        req.setMobile(req.getMobile().trim());
        Long count = lecturerMapper.countByMobile(req.getMobile(), req.getId());
        if (count != null && count > 0) {
            throw new BizException("手机号已存在，请勿重复添加");
        }
        LecturerDO entity = CopierCopyUtils.convertTo(req, LecturerDO.class);
        entity.setBirthday(DateUtil.timestampToLocalDate(req.getBirthdayTime()));
        entity.setUpdateTime(LocalDateTime.now());
        entity.setUpdateBy(req.getUserId());
        return lecturerMapper.updateById(entity) > 0;
    }

    /**
     * 查询讲师详情
     *
     * @param code 讲师编码
     * @return 讲师详情
     */
    public GetLecturerInfoResp getLecturerInfo(String code) {
        LecturerDO byCode = lecturerMapper.getByCode(code);
        GetLecturerInfoResp resp = CopierCopyUtils.convertTo(byCode, GetLecturerInfoResp.class);
        resp.setSexName(systemCacheService.getDictNameByCode(byCode.getSex()));
        resp.setStatusName(systemCacheService.getDictNameByCode(byCode.getStatus()));
        return resp;
    }

    /**
     * 查询讲师头部信息
     *
     * @param code 讲师编码
     * @return 讲师头部信息
     */
    public GetHeadLecturerResp getHeadLecturer(String code) {
        LecturerDO byCode = lecturerMapper.getByCode(code);
        GetHeadLecturerResp resp = CopierCopyUtils.convertTo(byCode, GetHeadLecturerResp.class);
        resp.setStatusName(systemCacheService.getDictNameByCode(byCode.getStatus()));
        return resp;
    }

    /**
     * 查询讲师基本信息
     *
     * @param code 讲师编码
     * @return 讲师基本信息
     */
    public GetBasicLecturerResp getBasicLecturer(String code) {
        LecturerDO byCode = lecturerMapper.getByCode(code);
        GetBasicLecturerResp resp = CopierCopyUtils.convertTo(byCode, GetBasicLecturerResp.class);
        resp.setSex(systemCacheService.getDictNameByCode(byCode.getSex()));
        return resp;
    }

    /**
     * 冻结/解冻讲师
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @Transactional
    public Boolean freezeLecturer(FreezeLecturerReq req) {
        List<String> codeList = req.getCodeList();
        
        String targetStatus;
        if (CommonConstant.YES.equals(req.getOperationType())) {
            targetStatus = CommonConstant.DICT_LECTURER_STATUS_FREEZING;
        } else if (CommonConstant.NO.equals(req.getOperationType())) {
            targetStatus = CommonConstant.DICT_LECTURER_STATUS_COOPERATING;
        } else {
            throw new BizException("操作类型错误");
        }

        return lecturerMapper.lambdaUpdate()
                .set(LecturerDO::getStatus, targetStatus)
                .set(LecturerDO::getUpdateTime, LocalDateTime.now())
                .set(LecturerDO::getUpdateBy, req.getUserId())
                .in(LecturerDO::getCode, codeList)
                .update();
    }

    /**
     * 教师风采
     *
     * @param req 请求参数
     * @return 教师风采列表
     */
    public IPage<LecturerStyleResp> getLecturerStyle(PageRequest req) {
        IPage<LecturerStyleResp> page = new Page<>(req.getPageNum(), req.getPageSize());
        return lecturerMapper.getLecturerStyle(page);
    }

}
