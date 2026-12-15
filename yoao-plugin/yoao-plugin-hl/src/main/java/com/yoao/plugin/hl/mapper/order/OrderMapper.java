package com.yoao.plugin.hl.mapper.order;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.order.OrderEntity;
import com.yoao.plugin.hl.vo.order.GetMyOrderPageDTO;
import com.yoao.plugin.hl.vo.order.GetOnlineOrderDetailDTO;
import com.yoao.plugin.hl.vo.order.GetOnlineOrderPageDTO;
import com.yoao.plugin.hl.vo.order.GetOnlineOrderTotalDTO;
import com.yoao.plugin.hl.vo.payment.GetVirtualPayOrderPushDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author cc
 * @description:
 * @date 2026/9/10 15:31
 */
public interface OrderMapper extends YoaoBaseMapper<OrderEntity> {

    List<GetVirtualPayOrderPushDTO> getAllVirtualPayOrderPushInfo(@Param("orderCodeList") List<String> orderCodeList);

    IPage<GetOnlineOrderPageDTO> getOnlineOrderPage(@Param("page") IPage<GetOnlineOrderPageDTO> page, @Param("params") Map<String, Object> params);

    GetOnlineOrderDetailDTO getOnlineOrderDetail(@Param("code") String code);

    IPage<GetMyOrderPageDTO> getMyOnlineStudyOrderPage(@Param("page") IPage<GetMyOrderPageDTO> page, @Param("params") Map<String, Object> params);

    GetMyOrderPageDTO getMyOrderDetail(@Param("orderCode") String orderCode, @Param("customerCode") String customerCode);

    GetOnlineOrderTotalDTO getOnlineOrderTotal(@Param("params")Map<String, Object> params);
}


