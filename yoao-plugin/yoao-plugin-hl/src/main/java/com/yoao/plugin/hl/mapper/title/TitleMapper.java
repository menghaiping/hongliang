package com.yoao.plugin.hl.mapper.title;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yoao.boot.datasource.mapper.YoaoBaseMapper;
import com.yoao.plugin.hl.dto.title.dto.TitleDTO;
import com.yoao.plugin.hl.entity.title.TitleDO;
import com.yoao.plugin.hl.vo.title.GetCustomerKeyInfoFeignResp;
import com.yoao.plugin.hl.vo.title.ListUsernamesResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author tdd
 * @since 2023-12-19
 */
@Mapper
public interface TitleMapper extends YoaoBaseMapper<TitleDO> {

    IPage<TitleDTO> titlePage(@Param("page") IPage<TitleDTO> page, @Param("params") Map<String, Object> params);

    List<ListUsernamesResp> listUsernames(@Param("allUserIds")List<Long> allUserIds);

    List<GetCustomerKeyInfoFeignResp> getCustomerInfo(@Param("customerCodes")List<String> customerCodes);

    List<String> getCustomerCodeByIdList(@Param("customerUserIdList")List<Long> customerUserIdList);

    List<String> getCustomerCodeListByName(@Param("customerName")String customerName);

    List<String> getCustomerCodesByMobiles(@Param("mobile")String mobile);

    /**
     * 根据父字典编码查询子字典（name -> code 兜底用）
     */
    List<Map<String, Object>> getDictNameCodeByParentCode(@Param("parentCode") String parentCode);
}
