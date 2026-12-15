package com.yoao.plugin.customer.service.mobile;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.auth.CurrentLoginUser;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.customer.constant.CommonConstant;
import com.yoao.plugin.customer.dto.mobile.MobileCustomerPromotionOrderRequest;
import com.yoao.plugin.customer.dto.mobile.MobileCustomerReferralRequest;
import com.yoao.plugin.customer.mapper.CustomerMapper;
import com.yoao.plugin.customer.vo.mobile.MobileCustomerPromotionOrderView;
import com.yoao.plugin.customer.vo.mobile.MobileCustomerReferralView;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端-客户（学员）身份服务。
 * <p>提供推广拉新、推广收益等接口。</p>
 */
@Service
public class MobileCustomerService {


    /** 分享渠道编码 → 中文名称 */
    private static final Map<String, String> SHARE_CHANNEL_NAME_MAP = new LinkedHashMap<>();

    static {
        SHARE_CHANNEL_NAME_MAP.put("mini_program", "小程序分享");
        SHARE_CHANNEL_NAME_MAP.put("link", "链接分享");
        SHARE_CHANNEL_NAME_MAP.put("poster", "海报分享");
        SHARE_CHANNEL_NAME_MAP.put("qrcode", "二维码分享");
        SHARE_CHANNEL_NAME_MAP.put("backend", "后台录入");
    }

    /** 前端短阶段名 → 数据库阶段值 */
    private static final Map<String, String> STAGE_SHORT_TO_FULL = new LinkedHashMap<>();

    static {
        STAGE_SHORT_TO_FULL.put("fans", CommonConstant.CUSTOMER_STAGE_FANS);
        STAGE_SHORT_TO_FULL.put("clue", CommonConstant.CUSTOMER_STAGE_CLUE);
        STAGE_SHORT_TO_FULL.put("opportunity", CommonConstant.CUSTOMER_STAGE_OPPORTUNITY);
        STAGE_SHORT_TO_FULL.put("deal", CommonConstant.CUSTOMER_STAGE_DEAL);
        STAGE_SHORT_TO_FULL.put("repurchase", CommonConstant.CUSTOMER_STAGE_REPURCHASE);
    }

    @Autowired
    private CustomerMapper customerMapper;

    // ==================== 我的客户（推广拉新） ====================

    /**
     * 我的客户（推广拉新）- 分页列表。
     * <p>查询当前客户直接推荐的客户列表。</p>
     */
    public PageResult<MobileCustomerReferralView> pageMyReferrals(MobileCustomerReferralRequest request,
                                                                    CurrentLoginUser mobileUser) {
        String customerCode = mobileUser.getCustomerCode();
        Map<String, Object> params = buildReferralQueryParams(request);
        params.put("customerCode", customerCode);

        Page<MobileCustomerReferralView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<MobileCustomerReferralView> result = customerMapper.pageMyReferrals(page, params);

        List<MobileCustomerReferralView> records = result.getRecords();
        for (MobileCustomerReferralView view : records) {
            // 脱敏手机号
            view.setPhone(maskPhone(view.getPhone()));
            // 填充拉新方式名称
            view.setPromotionTypeName(resolveShareChannelName(view.getPromotionType()));
            // 金额从分转元
            if (view.getActualConsumeAmount() != null) {
                view.setActualConsumeAmount(
                        view.getActualConsumeAmount().divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP));
            }
        }
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    /**
     * 我的客户（推广拉新）- 总数统计。
     */
    public Long countMyReferrals(MobileCustomerReferralRequest request, CurrentLoginUser mobileUser) {
        String customerCode = mobileUser.getCustomerCode();
        Map<String, Object> params = buildReferralQueryParams(request);
        params.put("customerCode", customerCode);

        Long count = customerMapper.countMyReferrals(params);
        return count != null ? count : 0L;
    }



    // ==================== private ====================

    /**
     * 构建推广拉新查询参数。
     */
    private Map<String, Object> buildReferralQueryParams(MobileCustomerReferralRequest request) {
        Map<String, Object> params = new HashMap<>();
        // 阶段过滤：将前端短名转为数据库值
        if (StringUtils.isNotBlank(request.getStage()) && !"all".equalsIgnoreCase(request.getStage())) {
            String fullStage = STAGE_SHORT_TO_FULL.get(request.getStage().toLowerCase());
            if (fullStage != null) {
                params.put("stage", fullStage);
            }
        }
        // 时间过滤
        resolveReferralTimeRange(request, params);
        // 关键词搜索
        if (StringUtils.isNotBlank(request.getKeyword())) {
            params.put("keyword", request.getKeyword().trim());
        }
        return params;
    }



    /**
     * 解析推广拉新的时间范围。
     */
    private void resolveReferralTimeRange(MobileCustomerReferralRequest request, Map<String, Object> params) {
        String timeRange = StringUtils.defaultIfBlank(request.getTimeRange(), "all");
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;

        switch (timeRange.toLowerCase()) {
            case "today":
                startTime = today.atStartOfDay();
                endTime = today.atTime(LocalTime.MAX);
                break;
            case "yesterday":
                LocalDate yesterday = today.minusDays(1);
                startTime = yesterday.atStartOfDay();
                endTime = yesterday.atTime(LocalTime.MAX);
                break;
            case "last7days":
                startTime = today.minusDays(6).atStartOfDay();
                endTime = today.atTime(LocalTime.MAX);
                break;
            case "custom":
                startTime = DateUtil.timestampToLocalDateTime(request.getStartTimeStamp());
                endTime = DateUtil.timestampToLocalDateTime(request.getEndTimeStamp());
                break;
            default:
                // all: 不设置时间过滤
                break;
        }
        if (startTime != null) {
            params.put("startTime", startTime);
        }
        if (endTime != null) {
            params.put("endTime", endTime);
        }
    }

    /**
     * 解析推广订单时间范围。
     */
    private void resolveTimeRange(MobileCustomerPromotionOrderRequest request, Map<String, Object> params) {
        String timeRange = StringUtils.defaultIfBlank(request.getTimeRange(), "all");
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;

        switch (timeRange.toLowerCase()) {
            case "today":
                startTime = today.atStartOfDay();
                endTime = today.atTime(LocalTime.MAX);
                break;
            case "yesterday":
                LocalDate yesterday = today.minusDays(1);
                startTime = yesterday.atStartOfDay();
                endTime = yesterday.atTime(LocalTime.MAX);
                break;
            case "last7days":
                startTime = today.minusDays(6).atStartOfDay();
                endTime = today.atTime(LocalTime.MAX);
                break;
            case "custom":
                startTime = DateUtil.timestampToLocalDateTime(request.getStartTimeStamp());
                endTime = DateUtil.timestampToLocalDateTime(request.getEndTimeStamp());
                break;
            default:
                // all: 不设置时间过滤
                break;
        }
        if (startTime != null) {
            params.put("startTime", startTime);
        }
        if (endTime != null) {
            params.put("endTime", endTime);
        }
    }

    /**
     * 手机号脱敏：138****0000。
     */
    private String maskPhone(String phone) {
        if (StringUtils.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 分享渠道编码 → 中文名称。
     */
    private String resolveShareChannelName(String channel) {
        if (StringUtils.isBlank(channel)) return null;
        return SHARE_CHANNEL_NAME_MAP.getOrDefault(channel, channel);
    }


}
