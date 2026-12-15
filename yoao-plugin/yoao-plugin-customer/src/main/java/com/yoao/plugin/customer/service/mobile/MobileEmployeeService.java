package com.yoao.plugin.customer.service.mobile;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.auth.CurrentLoginUser;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.customer.constant.CommonConstant;
import com.yoao.plugin.customer.dto.mobile.MobileMyCustomersRequest;
import com.yoao.plugin.customer.dto.mobile.MobilePromotionOrdersRequest;
import com.yoao.plugin.customer.mapper.CustomerMapper;
import com.yoao.plugin.customer.service.cache.CacheService;
import com.yoao.plugin.customer.vo.mobile.MobileMyCustomerView;
import com.yoao.plugin.customer.vo.mobile.MobilePromotionOrderView;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端-我的客户服务。
 */
@Service
public class MobileEmployeeService {

    private static final Map<String, String> STAGE_NAME_MAP = new LinkedHashMap<>();

    static {
        STAGE_NAME_MAP.put(CommonConstant.CUSTOMER_STAGE_FANS, "粉丝");
        STAGE_NAME_MAP.put(CommonConstant.CUSTOMER_STAGE_CLUE, "线索客户");
        STAGE_NAME_MAP.put(CommonConstant.CUSTOMER_STAGE_OPPORTUNITY, "商机客户");
        STAGE_NAME_MAP.put(CommonConstant.CUSTOMER_STAGE_DEAL, "成交客户");
        STAGE_NAME_MAP.put(CommonConstant.CUSTOMER_STAGE_REPURCHASE, "复购客户");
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

    @Autowired
    private CacheService cacheService;

    /**
     * 根据当前移动端登录用户获取对应的员工编码(sys_user.code)。
     * <p>
     * 移动端 token 中存储的是客户身份(customerCode)，
     * 通过客户手机号反查 sys_user 缓存获取员工编码。
     * </p>
     */
    public String resolveEmployeeCode(CurrentLoginUser mobileUser) {
        // 优先尝试通过手机号反查 sys_user.code
        String phone = mobileUser.getAccount();
        if (StringUtils.isNotBlank(phone)) {
            String userCode = cacheService.getUserCodeByMobile(phone);
            if (StringUtils.isNotBlank(userCode)) {
                return userCode;
            }
        }
        // 兜底：使用 customerCode（适用于 customerCode == sys_user.code 的场景）
        return mobileUser.getCustomerCode();
    }

    /**
     * 我的客户-分页列表。
     */
    public PageResult<MobileMyCustomerView> pageMyCustomers(MobileMyCustomersRequest request,
                                                             CurrentLoginUser mobileUser) {
        String employeeCode = resolveEmployeeCode(mobileUser);
        Map<String, Object> params = buildQueryParams(request);
        params.put("employeeCode", employeeCode);

        Page<MobileMyCustomerView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<MobileMyCustomerView> result = customerMapper.pageMyCustomers(page, params);

        List<MobileMyCustomerView> records = result.getRecords();
        // 脱敏手机号 & 填充阶段名称
        for (MobileMyCustomerView view : records) {
            view.setPhone(maskPhone(view.getPhone()));
            view.setStageName(STAGE_NAME_MAP.getOrDefault(view.getStage(), view.getStage()));
        }
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    /**
     * 我的客户-各阶段数量统计。
     * <p>返回 Map：key 为阶段短名(all/fans/clue/opportunity/deal/repurchase)，value 为数量。</p>
     */
    public Map<String, Long> countByStage(MobileMyCustomersRequest request, CurrentLoginUser mobileUser) {
        String employeeCode = resolveEmployeeCode(mobileUser);
        Map<String, Object> baseParams = buildQueryParams(request);
        baseParams.put("employeeCode", employeeCode);

        List<Map<String, Object>> rows = customerMapper.countMyCustomersByStage(baseParams);
        Map<String, Long> stageCountMap = new LinkedHashMap<>();
        // 初始化所有阶段为 0
        stageCountMap.put("all", 0L);
        for (String shortName : STAGE_SHORT_TO_FULL.keySet()) {
            stageCountMap.put(shortName, 0L);
        }
        // 填充实际统计值
        long allCount = 0L;
        for (Map<String, Object> row : rows) {
            String stage = (String) row.get("stage");
            Object cnt = row.get("cnt");
            long count = cnt instanceof Number ? ((Number) cnt).longValue() : 0L;
            if (stage != null) {
                String shortName = stageToShortName(stage);
                if (shortName != null) {
                    stageCountMap.put(shortName, count);
                }
                allCount += count;
            }
        }
        stageCountMap.put("all", allCount);
        return stageCountMap;
    }




    // ==================== private ====================

    /**
     * 构建查询参数。
     */
    private Map<String, Object> buildQueryParams(MobileMyCustomersRequest request) {
        Map<String, Object> params = new HashMap<>();
        // 阶段过滤：将前端短名转为数据库值
        if (StringUtils.isNotBlank(request.getStage()) && !"all".equalsIgnoreCase(request.getStage())) {
            String fullStage = STAGE_SHORT_TO_FULL.get(request.getStage().toLowerCase());
            if (fullStage != null) {
                params.put("stage", fullStage);
            }
        }
        // 时间过滤
        resolveTimeRange(request, params);
        // 关键词搜索
        if (StringUtils.isNotBlank(request.getKeyword())) {
            params.put("keyword", request.getKeyword().trim());
        }
        return params;
    }

    /**
     * 解析时间范围，写入 params(startTime / endTime)。
     */
    private void resolveTimeRange(MobileMyCustomersRequest request, Map<String, Object> params) {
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
     * 数据库阶段值 → 前端短名。
     */
    private String stageToShortName(String fullStage) {
        for (Map.Entry<String, String> entry : STAGE_SHORT_TO_FULL.entrySet()) {
            if (entry.getValue().equals(fullStage)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * 构建推广订单查询参数。
     */
    private Map<String, Object> buildPromotionOrderQueryParams(MobilePromotionOrdersRequest request) {
        Map<String, Object> params = new HashMap<>();
        // 时间过滤
        resolvePromotionOrderTimeRange(request, params);
        // 关键词搜索
        if (StringUtils.isNotBlank(request.getKeyword())) {
            params.put("keyword", request.getKeyword().trim());
        }
        return params;
    }

    /**
     * 解析推广订单时间范围。
     */
    private void resolvePromotionOrderTimeRange(MobilePromotionOrdersRequest request, Map<String, Object> params) {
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
     * 解析订单状态名称（与数据字典「订单状态」编码保持一致）。
     */
    private String resolveOrderStatusName(String orderStatus) {
        if ("17841656587930001293126".equals(orderStatus)) {
            return "待确认";
        }
        if ("17841656661610001674719".equals(orderStatus)) {
            return "已确认";
        }
        if ("178416565721030001161360".equals(orderStatus)) {
            return "已取消";
        }
        if ("17841656839060001772826".equals(orderStatus)) {
            return "已退课";
        }
        return orderStatus;
    }
}
