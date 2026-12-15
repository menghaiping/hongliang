package com.yoao.plugin.hl.service.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.dto.customer.CustomerExtendPageRequest;
import com.yoao.plugin.hl.dto.customer.CustomerExtendSaveRequest;
import com.yoao.plugin.hl.dto.customer.CustomerPageRequest;
import com.yoao.plugin.hl.entity.customer.CustomerExtend;
import com.yoao.plugin.hl.mapper.customer.CustomerExtendMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.customer.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerExtendDomainService {

    @Autowired
    private CustomerExtendMapper customerExtendMapper;
    @Autowired
    private SystemCacheService systemCacheService;

    public PageResult<CustomerExtendView> page(long pageNum, long pageSize, CustomerExtendPageRequest request) {
        Page<CustomerExtend> page = new Page<CustomerExtend>(pageNum, pageSize);
        Page<CustomerExtend> result = customerExtendMapper.selectPage(page, buildPageWrapper(request));
        return new PageResult<CustomerExtendView>(result.getCurrent(), result.getSize(), result.getTotal(), toViews(result.getRecords()));
    }

    public CustomerExtendView getView(Long id) {
        return toView(requireById(id));
    }

    @Transactional
    public CustomerExtendView create(CustomerExtendSaveRequest request) {
        CustomerExtend entity = new CustomerExtend();
        BeanUtils.copyProperties(request, entity);
        customerExtendMapper.insert(entity);
        return getView(entity.getId());
    }

    @Transactional
    public String update(CustomerExtendSaveRequest request,
                         String customerCode,
                         Long userId) {
        CustomerExtend customerExtend = customerExtendMapper.selectOne(new LambdaQueryWrapper<CustomerExtend>()
                .eq(CustomerExtend::getCustomerCode, customerCode));
        if (Objects.isNull(customerExtend)) {
            customerExtend = new CustomerExtend();
            customerExtend.setCode(CodeGenerator.CUSTOMER_EXTEND_CODE.getCode());
            customerExtend.setCreateBy(userId);
            customerExtend.setCustomerCode(customerCode);
        } else {
            customerExtend.setUpdateBy(userId);
            customerExtend.setUpdateTime(LocalDateTime.now());
        }
        customerExtend.setLatestChoiceCampus(request.getLatestChoiceCampus());
        if (Objects.isNull(customerExtend.getId())) {
            customerExtendMapper.insert(customerExtend);
        } else {
            customerExtendMapper.updateById(customerExtend);
        }
        return request.getLatestChoiceCampus();
    }

    public String getCampus(String customerCode) {
        CustomerExtend customerExtend = customerExtendMapper.selectOne(new LambdaQueryWrapper<CustomerExtend>()
                .eq(CustomerExtend::getCustomerCode, customerCode));
        if (Objects.isNull(customerExtend)) {
            return "";
        }
        return customerExtend.getLatestChoiceCampus();
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        customerExtendMapper.deleteById(id);
    }

    private LambdaQueryWrapper<CustomerExtend> buildPageWrapper(CustomerExtendPageRequest request) {
        LambdaQueryWrapper<CustomerExtend> wrapper = new LambdaQueryWrapper<CustomerExtend>();
        wrapper.like(StringUtils.hasText(request.getCode()), CustomerExtend::getCode, request.getCode());
        wrapper.like(StringUtils.hasText(request.getLatestChoiceCampus()), CustomerExtend::getLatestChoiceCampus, request.getLatestChoiceCampus());
        wrapper.like(StringUtils.hasText(request.getCustomerCode()), CustomerExtend::getCustomerCode, request.getCustomerCode());
        wrapper.orderByDesc(CustomerExtend::getId);
        return wrapper;
    }

    private CustomerExtend requireById(Long id) {
        CustomerExtend entity = customerExtendMapper.selectById(id);
        if (entity == null) {
            throw new BizException("客户业务数据拓展表不存在");
        }
        return entity;
    }

    private List<CustomerExtendView> toViews(List<CustomerExtend> entities) {
        List<CustomerExtendView> views = new ArrayList<CustomerExtendView>();
        for (CustomerExtend entity : entities) {
            views.add(toView(entity));
        }
        return views;
    }

    private CustomerExtendView toView(CustomerExtend entity) {
        CustomerExtendView view = new CustomerExtendView();
        BeanUtils.copyProperties(entity, view);
        return view;
    }

    public List<CustomerExportView> exportCustomerList(CustomerPageRequest request) {
        Map<String, Object> paramMap = request.toBeanMap(CustomerPageView.class, "cc.create_time desc,cc.id");
        paramMap.put("createTimeStartTime", DateUtil.timestampToLocalDateTime(request.getCreateTimeStartTimeStamp()));
        paramMap.put("createTimeEndTime", DateUtil.timestampToLocalDateTime(request.getCreateTimeEndTimeStamp()));
        List<CustomerPageView> customers = customerExtendMapper.selectCustomerList(paramMap);
        if (CollectionUtils.isEmpty(customers)) {
            return Collections.emptyList();
        }
        return customers.stream().map(c -> {
            CustomerExportView view = new CustomerExportView();
            BeanUtils.copyProperties(c, view);
            view.setSourceTypeName(systemCacheService.getDictNameByCode(c.getSourceType()));
            view.setCreateTime(
                    DateUtil.localDateTimeToString(c.getCreateTime()));
            if (org.apache.commons.lang3.StringUtils.isNotBlank(c.getBelongEmployeeName())) {
                view.setBelongInfo(c.getBelongEmployeeName() + " " + c.getBelongEmployeePhone());
            }
            view.setIsStudying(systemCacheService.getDictNameByCode(c.getIsStudying()));
            return view;
        }).collect(Collectors.toList());
    }

    public PageResult<CustomerPageView> pageStudents(CustomerPageRequest request, Long userId) {
        Page<CustomerPageView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Map<String, Object> paramMap = request.toBeanMap(CustomerPageView.class, "cc.create_time desc,cc.id");
        if (request.getPageSource() != null && request.getPageSource() == 1) {
            paramMap.put("belongEmployeeCode", systemCacheService.getUserCodeById(userId));
        }
        paramMap.put("createTimeStartTime", DateUtil.timestampToLocalDateTime(request.getCreateTimeStartTimeStamp()));
        paramMap.put("createTimeEndTime", DateUtil.timestampToLocalDateTime(request.getCreateTimeEndTimeStamp()));
        Page<CustomerPageView> customerPage = customerExtendMapper.selectStudentPage(page, paramMap);
        // 根据客户code查询客户归属
        List<CustomerPageView> records = customerPage.getRecords();
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(records)) {
            for (CustomerPageView record : records) {
                record.setSourceTypeName(systemCacheService.getDictNameByCode(record.getSourceType()));
                record.setSourceTerminalName(systemCacheService.getDictNameByCode(record.getSourceTerminal()));
            }
        }
        return new PageResult<>(customerPage.getCurrent(), customerPage.getSize(), customerPage.getTotal(), customerPage.getRecords());
    }

    public CustomerDetailView getDetailView(Long id) {
        CustomerDetailView view = customerExtendMapper.getDetailById(id);
        if (view == null) {
            throw new BizException("error.plugin.customer.customer-not-found");
        }
        // 设置归属锁定状态名称（通过数据字典获取）
        if (view.getCustomerBelongViewList() != null) {
            view.getCustomerBelongViewList().forEach(b -> {
                if (org.apache.commons.lang3.StringUtils.isNotBlank(b.getBelongLockStatus())) {
                    b.setBelongLockStatusName(systemCacheService.getDictNameByCode(b.getBelongLockStatus()));
                }
            });
        }
        // province/city/district 保持原始行政区划代码，供前端表单下拉框回填
        // address 字段仅包含详细地址，省市区名称由前端根据字典树拼接展示
        view.setAddress(view.getDetailAddress());
        return view;
    }

    // buildAddress 已不再使用，address 字段直接取 detailAddress
    // 完整地址（含省市区名称）由前端根据字典树拼接

    public CustomerInfoView getCustomerInfo(String customerCode) {
        CustomerInfoView customerInfoByCustomerCode = customerExtendMapper.getCustomerInfoByCustomerCode(customerCode);
        customerInfoByCustomerCode.setCountryName(systemCacheService.getDictNameByCode(customerInfoByCustomerCode.getCountry()));
        // province/city/district 存储的是行政区划代码，getDictNameByCode 无法直接转换
        // 省市区名称由调用方（前端/移动端）根据字典树自行转换
        customerInfoByCustomerCode.setGenderName(systemCacheService.getDictNameByCode(customerInfoByCustomerCode.getGender()));
        return customerInfoByCustomerCode;
    }
}
