package com.yoao.plugin.hl.mapper.onlineStudy;

import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.entity.onlineStudy.OrderSellerRemarksDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单备注 Mapper 接口
 * </p>
 *
 * @author xl
 * @since 2020-11-25
 */
public interface OrderSellerRemarksMapper extends YoaoBaseMapper<OrderSellerRemarksDO> {
    /**
     * 批量获取订单备注
     **/
    List<OrderSellerRemarksDO> batchSelectOrderRemarks(@Param("orderCodeList") List<String> orderCodeList, @Param("userId") Long userId, @Param("isMyRemarks") Boolean isMyRemarks);

}
