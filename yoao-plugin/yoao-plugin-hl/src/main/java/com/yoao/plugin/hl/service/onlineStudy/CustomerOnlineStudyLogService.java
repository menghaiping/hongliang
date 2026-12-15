package com.yoao.plugin.hl.service.onlineStudy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.onlineStudy.GetCustomerOnlineStudyLogPageReq;
import com.yoao.plugin.hl.dto.onlineStudy.ManualOpenOnlineStudyEquityReq;
import com.yoao.plugin.hl.dto.onlineStudy.UpdateCustomerOnlineStudyLogRemarkReq;
import com.yoao.plugin.hl.entity.onlineStudy.CustomerOnlineStudyEntity;
import com.yoao.plugin.hl.entity.onlineStudy.CustomerOnlineStudyLogEntity;
import com.yoao.plugin.hl.entity.onlineStudy.OnlineStudyEntity;
import com.yoao.plugin.hl.mapper.customer.CustomerExtendMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.CustomerOnlineStudyLogMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.CustomerOnlineStudyMapper;
import com.yoao.plugin.hl.mapper.onlineStudy.OnlineStudyMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.customer.CustomerInfoView;
import com.yoao.plugin.hl.vo.onlineStudy.ExportCustomerOnlineStudyLogResp;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyLogPageDTO;
import com.yoao.plugin.hl.dto.onlineStudy.ManualCloseOnlineStudyEquityReq;
import com.yoao.plugin.hl.vo.onlineStudy.GetCustomerOnlineStudyLogPageResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 客户线上学习操作日志
 * </p>
 *
 * @since 2026-10-12
 */
@Slf4j
@Service
public class CustomerOnlineStudyLogService {

    @Autowired
    private CustomerOnlineStudyLogMapper customerOnlineStudyLogMapper;
    @Autowired
    private CustomerOnlineStudyMapper customerOnlineStudyMapper;
    @Autowired
    private OnlineStudyMapper onlineStudyMapper;
    @Autowired
    private CustomerExtendMapper customerExtendMapper;
    @Autowired
    private SystemCacheService systemCacheService;


    /**
     * 查询操作日志（按权益人客户编号/线上学习编号，时间倒序）
     */
    public List<CustomerOnlineStudyLogEntity> listLog(String equityCustomerCode, String onlineStudyCode) {
        LambdaQueryWrapper<CustomerOnlineStudyLogEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(equityCustomerCode), CustomerOnlineStudyLogEntity::getEquityCustomerCode, equityCustomerCode)
                .eq(StringUtils.isNotBlank(onlineStudyCode), CustomerOnlineStudyLogEntity::getOnlineStudyCode, onlineStudyCode)
                .orderByDesc(CustomerOnlineStudyLogEntity::getCreateTime);
        return customerOnlineStudyLogMapper.selectList(wrapper);
    }

    /**
     * 手动操作线上课程权限列表（分页，含开通/关闭操作日志）
     *
     * @param req 查询条件：权限ID、操作类型、客户编号、客户姓名、专栏编码
     * @return 分页结果
     */
    public IPage<GetCustomerOnlineStudyLogPageResp> getManualOperationPage(GetCustomerOnlineStudyLogPageReq req) {
        IPage<GetCustomerOnlineStudyLogPageDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        page = customerOnlineStudyLogMapper.getManualOperationPage(page, params);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        //补全操作类型名称（开通权限/关闭权限）与操作人名称
        return page.convert(e -> {
            GetCustomerOnlineStudyLogPageResp resp = CopierCopyUtils.convertTo(e, GetCustomerOnlineStudyLogPageResp.class);
            resp.setOperationTypeName(systemCacheService.getDictNameByCode(e.getOperationType()));
            resp.setOperatorName(systemCacheService.getUserNameById(e.getCreateBy()));
            return resp;
        });
    }

    /**
     * 导出线上课程权限操作日志（复用列表查询条件，不分页）
     * @return 导出数据
     */
    public List<ExportCustomerOnlineStudyLogResp> exportCustomerOnlineStudyLogList(GetCustomerOnlineStudyLogPageReq req) {
        //导出取全量，限制单次最多导出的条数
        req.setPageNum(1L);
        req.setPageSize(10000L);
        List<GetCustomerOnlineStudyLogPageResp> records = this.getManualOperationPage(req).getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        return records.stream().map(e -> {
            ExportCustomerOnlineStudyLogResp exportDTO = CopierCopyUtils.convertTo(e, ExportCustomerOnlineStudyLogResp.class);
            //操作时间格式化
            if (Objects.nonNull(e.getCreateTime())) {
                exportDTO.setCreateTime(e.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            return exportDTO;
        }).collect(Collectors.toList());
    }

    /**
     * 手动开通线上课程权限
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean manualOpenEquity(ManualOpenOnlineStudyEquityReq req) {
        //线上课程
        OnlineStudyEntity onlineStudy = onlineStudyMapper.selectByCode(req.getOnlineStudyCode());
        if (Objects.isNull(onlineStudy)) {
            throw new BizException("线上课程不存在：" + req.getOnlineStudyCode());
        }
        //开通前校验：客户对该线上课程已有权限（激活中且仍在有效期内）则禁止重复开通，前端 toast 提示
        CustomerOnlineStudyEntity equity = customerOnlineStudyMapper.lambdaQuery()
                .eq(CustomerOnlineStudyEntity::getEquityCustomerCode, req.getEquityCustomerCode())
                .eq(CustomerOnlineStudyEntity::getOnlineStudyCode, req.getOnlineStudyCode())
                .one();
        if (this.hasValidEquity(equity)) {
            throw new BizException("客户已有权限，不能重复开通");
        }
        //客户
        List<CustomerInfoView> customerList = customerExtendMapper.getCustomerInfoByCodes(Collections.singletonList(req.getEquityCustomerCode()));
        //无已有权限，新增一条手动开通的权益记录
        CustomerOnlineStudyEntity entity = new CustomerOnlineStudyEntity();
        entity.setCode(CodeGenerator.CUSTOMER_ONLINE_STUDY_CODE.getCode());
        entity.setEquityCustomerCode(req.getEquityCustomerCode());
        entity.setBuyerCustomerCode(req.getEquityCustomerCode());
        if (CollectionUtils.isNotEmpty(customerList)) {
            entity.setEquityCustomerUserId(customerList.get(0).getId());
        }
        entity.setOnlineStudyCode(onlineStudy.getCode());
        entity.setOnlineStudyTitle(onlineStudy.getTitle());
        entity.setOnlineStudyName(onlineStudy.getName());
        //手动开通默认永久有效
        entity.setIsEquityExpire(CommonConstant.NO);
        entity.setStatus(CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_ACTIVATED);
        entity.setEquitySourceType(CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_EQUITY_SOURCE_MANUAL);
        entity.setRemark("后台手动操作");
        entity.setCreateBy(req.getUserId());
        entity.setUpdateBy(req.getUserId());
        customerOnlineStudyMapper.insert(entity);
        //操作日志
        CustomerOnlineStudyLogEntity logEntity = new CustomerOnlineStudyLogEntity();
        logEntity.setCode(CodeGenerator.CUSTOMER_ONLINE_STUDY_LOG_CODE.getShortCode());
        logEntity.setEquityCustomerCode(req.getEquityCustomerCode());
        if (CollectionUtils.isNotEmpty(customerList)) {
            logEntity.setEquityCustomerUserId(customerList.get(0).getId());
        }
        logEntity.setOnlineStudyCode(onlineStudy.getCode());
        logEntity.setOperationType(CommonConstant.DICT_MANUAL_OPERATION_TYPE_OPEN);
        logEntity.setRemark(req.getRemark());
        logEntity.setCreateBy(req.getUserId());
        logEntity.setCreateTime(LocalDateTime.now());
        customerOnlineStudyLogMapper.insert(logEntity);

        log.info("手动开通线上课程权限完成，客户：{}，线上课程：{}，操作人：{}", req.getEquityCustomerCode(), req.getOnlineStudyCode(), req.getUserId());
        return Boolean.TRUE;
    }

    /**
     * 手动关闭线上课程权限（更新 t_customer_online_study 权益状态 + 写 t_customer_online_study_log 操作日志）
     *
     * @param req 权益人客户编号、线上学习编号、备注
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean manualCloseEquity(ManualCloseOnlineStudyEquityReq req) {
        //线上课程
        OnlineStudyEntity onlineStudy = onlineStudyMapper.selectByCode(req.getOnlineStudyCode());
        if (Objects.isNull(onlineStudy)) {
            throw new BizException("线上课程不存在：" + req.getOnlineStudyCode());
        }
        //关闭前校验：客户对该线上课程没有有效权限则禁止关闭，前端 toast 提示
        List<CustomerOnlineStudyEntity> equityList = customerOnlineStudyMapper.lambdaQuery()
                .eq(CustomerOnlineStudyEntity::getEquityCustomerCode, req.getEquityCustomerCode())
                .eq(CustomerOnlineStudyEntity::getOnlineStudyCode, req.getOnlineStudyCode())
                .orderByDesc(CustomerOnlineStudyEntity::getCreateTime)
                .list();
        CustomerOnlineStudyEntity equity = equityList.stream()
                .filter(this::hasValidEquity)
                .findFirst()
                .orElse(null);
        if (Objects.isNull(equity)) {
            throw new BizException("该客户无专栏权限，不能关闭");
        }
        //有权限：将该权益记录状态置为已取消
        customerOnlineStudyMapper.lambdaUpdate()
                .eq(CustomerOnlineStudyEntity::getId, equity.getId())
                .set(CustomerOnlineStudyEntity::getStatus, CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_CLOSED)
                .set(CustomerOnlineStudyEntity::getUpdateBy, req.getUserId())
                .set(CustomerOnlineStudyEntity::getUpdateTime, LocalDateTime.now())
                .update();
        //操作日志
        CustomerOnlineStudyLogEntity logEntity = new CustomerOnlineStudyLogEntity();
        logEntity.setCode(CodeGenerator.CUSTOMER_ONLINE_STUDY_LOG_CODE.getShortCode());
        logEntity.setEquityCustomerCode(req.getEquityCustomerCode());
        logEntity.setEquityCustomerUserId(equity.getEquityCustomerUserId());
        logEntity.setOnlineStudyCode(onlineStudy.getCode());
        logEntity.setOperationType(CommonConstant.DICT_MANUAL_OPERATION_TYPE_CLOSE);
        logEntity.setRemark(req.getRemark());
        logEntity.setCreateBy(req.getUserId());
        logEntity.setCreateTime(LocalDateTime.now());
        customerOnlineStudyLogMapper.insert(logEntity);

        log.info("手动关闭线上课程权限完成，客户：{}，线上课程：{}，操作人：{}", req.getEquityCustomerCode(), req.getOnlineStudyCode(), req.getUserId());
        return Boolean.TRUE;
    }

    /**
     * 编辑操作日志备注（更新 t_customer_online_study_log.remark）
     *
     * @param req 操作日志ID、备注说明
     * @return true
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRemark(UpdateCustomerOnlineStudyLogRemarkReq req) {
        CustomerOnlineStudyLogEntity logEntity = customerOnlineStudyLogMapper.selectByCode(req.getCode());
        if (Objects.isNull(logEntity)) {
            throw new BizException("操作日志不存在：" + req.getCode());
        }
        customerOnlineStudyLogMapper.lambdaUpdate()
                .eq(CustomerOnlineStudyLogEntity::getCode, req.getCode())
                .set(CustomerOnlineStudyLogEntity::getRemark, req.getRemark())
                .set(CustomerOnlineStudyLogEntity::getUpdateBy, req.getUserId())
                .set(CustomerOnlineStudyLogEntity::getUpdateTime, LocalDateTime.now())
                .update();

        log.info("编辑线上课程权限操作日志备注完成，日志ID：{}，操作人：{}", req.getCode(), req.getUserId());
        return Boolean.TRUE;
    }

    /**
     * 判断权益记录当前是否有效：状态为"激活"，且永久有效或当前时间处于权益有效期内
     *
     * @param equity 权益记录
     * @return true-已有权限，不允许重复开通
     */
    private boolean hasValidEquity(CustomerOnlineStudyEntity equity) {
        if (Objects.isNull(equity) || !CommonConstant.DICT_CUSTOMER_ONLINE_STUDY_ACTIVATED.equals(equity.getStatus())) {
            return Boolean.FALSE;
        }
        //永久有效
        if (CommonConstant.NO.equals(equity.getIsEquityExpire())) {
            return Boolean.TRUE;
        }
        //限时有效：当前时间在有效期内
        return DateUtil.isWithinPeriod(LocalDateTime.now(), equity.getEquityStartDate(), equity.getEquityEndDate());
    }
}
