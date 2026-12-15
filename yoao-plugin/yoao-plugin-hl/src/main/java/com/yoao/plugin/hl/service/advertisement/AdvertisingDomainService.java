package com.yoao.plugin.hl.service.advertisement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.*;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.advertisement.*;
import com.yoao.plugin.hl.entity.advertisement.Advertising;
import com.yoao.plugin.hl.entity.advertisement.AdvertisingDtl;
import com.yoao.plugin.hl.mapper.advertisement.AdvertisingDtlMapper;
import com.yoao.plugin.hl.mapper.advertisement.AdvertisingMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.advertisement.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdvertisingDomainService {

    @Autowired
    private AdvertisingMapper advertisingMapper;

    @Autowired
    private AdvertisingDtlMapper advertisingDtlMapper;

    @Autowired
    private SystemCacheService systemCacheService;


    public PageResult<GetAdvertisingInfoPageView> page(GetAdvertisingInfoRequest req) {
        Page<GetAdvertisingInfoPageView> page = new Page<>(req.getPageNum(), req.getPageSize());
        Map<String, Object> params = req.toBeanMap();
        params.put(PageRequest.ORDER_BY_COLUMN, req.getOrderByColumn(GetAdvertisingInfoPageView.class, "create_time"));
        Page<GetAdvertisingInfoPageView> result = advertisingMapper.page(page, params);
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), getView(result.getRecords()));
    }

    private List<GetAdvertisingInfoPageView> getView(List<GetAdvertisingInfoPageView> records) {
        if (CollectionUtils.isEmpty(records)) {
            return records;
        }
        return records.stream()
                .peek(record -> {
                    record.setStartTimeLong(DateUtil.localDateTimeToTimestamp(record.getStartTime()));
                    record.setEndTimeLong(DateUtil.localDateTimeToTimestamp(record.getEndTime()));
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public String create(AddAdvertisingInfoRequest req, Long userId) {
        //check 该时段是否存在广告
        checkAdvertExists(req);
        String advertisingInfoCode = CodeGenerator.ADVERTISING_CODE.getCode();
        Advertising entity = new Advertising();
        BeanUtils.copyProperties(req, entity);
        entity.setCode(advertisingInfoCode);
        entity.setStatus(req.getStatus() == null ? CommonConstant.ADVERTISING_STATUS_DRAFT : req.getStatus());
        entity.setStartTime(DateUtil.timestampToLocalDateTime(req.getStartTimeLong()));
        entity.setEndTime(DateUtil.timestampToLocalDateTime(req.getEndTimeLong()));
        List<AddAdvertisingDtlRequest> advertisingDtlList = req.getAdvertisingDtlList();
        List<AdvertisingDtl> list = new ArrayList<>();
        if (!CollectionUtils.isEmpty(advertisingDtlList)) {
            advertisingDtlList.forEach(item -> {
                AdvertisingDtl advertisingDtlDO = new AdvertisingDtl();
                BeanUtils.copyProperties(item, advertisingDtlDO);
                String advertisingDtlCodeCode = CodeGenerator.ADVERTISING_DTL_CODE.getCode();
                advertisingDtlDO.setStartTime(DateUtil.timestampToLocalDateTime(item.getStartTimeLong()));
                advertisingDtlDO.setEndTime(DateUtil.timestampToLocalDateTime(item.getEndTimeLong()));
                advertisingDtlDO.setCode(advertisingDtlCodeCode);
                advertisingDtlDO.setPriority(item.getPriority() == null ? 0 : item.getPriority());
                advertisingDtlDO.setCreateBy(userId);
                advertisingDtlDO.setAdvertisingCode(advertisingInfoCode);
                advertisingDtlDO.setAdvertisingImg(item.getAdvertisingImg());
                advertisingDtlDO.setAdvertisingVideo(item.getAdvertisingVideo());
                list.add(advertisingDtlDO);
            });
        }
        advertisingMapper.insert(entity);
        advertisingDtlMapper.insertBatch(list);
        return advertisingInfoCode;
    }

    private void checkAdvertExists(AddAdvertisingInfoRequest req) {
        req.setStartTime(DateUtil.timestampToLocalDateTime(req.getStartTimeLong()));
        req.setEndTime(DateUtil.timestampToLocalDateTime(req.getEndTimeLong()));
        Map<String, Object> stringObjectMap = req.toBeanMap();
        List<GetAdvertisingInfoPageView> getAdvertisingInfoDTO = advertisingMapper.checkAdvertExists(stringObjectMap);
        if (!CollectionUtils.isEmpty(getAdvertisingInfoDTO)) {
            throw new BizException("该时间段已有广告位占用");
        }
    }


    @Transactional
    public Boolean update(UpdateAdvertisingInfoRequest req, Long userId) {
        //check 该时段是否存在广告
        AddAdvertisingInfoRequest addAdvertisingInfoReq = new AddAdvertisingInfoRequest();
        BeanUtils.copyProperties(req, addAdvertisingInfoReq);
        checkAdvertExists(addAdvertisingInfoReq);
        Advertising entity = new Advertising();
        BeanUtils.copyProperties(req, entity);
        entity.setStartTime(DateUtil.timestampToLocalDateTime(req.getStartTimeLong()));
        entity.setEndTime(DateUtil.timestampToLocalDateTime(req.getEndTimeLong()));
        entity.setUpdateBy(userId);
        entity.setStatus(req.getStatus() == null ? CommonConstant.ADVERTISING_STATUS_DRAFT : req.getStatus());
        advertisingMapper.updateById(entity);
        //可能包含广告明细的 新增 删除 更新操作
        List<UpdateAdvertisingDtlRequest> advertisingDtlList = req.getAdvertisingDtlList();
        List<AdvertisingDtl> addList = new ArrayList<>();
        //删除原有的明细
        LambdaUpdateWrapper<AdvertisingDtl> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(AdvertisingDtl::getDeleted, GlobalConstant.Number.ONE_INT)
                .set(AdvertisingDtl::getUpdateTime, LocalDateTime.now())
                .set(AdvertisingDtl::getUpdateBy, userId)
                .eq(AdvertisingDtl::getAdvertisingCode, req.getCode());
        advertisingDtlMapper.update(updateWrapper);
        if (!CollectionUtils.isEmpty(advertisingDtlList)) {
            advertisingDtlList.forEach(updateReq -> {
                AdvertisingDtl advertisingDtlDO = new AdvertisingDtl();
                BeanUtils.copyProperties(updateReq, advertisingDtlDO);
                advertisingDtlDO.setUpdateTime(LocalDateTime.now());
                advertisingDtlDO.setCode(CodeGenerator.ADVERTISING_DTL_CODE.getCode());
                advertisingDtlDO.setAdvertisingCode(req.getCode());
                advertisingDtlDO.setUpdateBy(userId);
                advertisingDtlDO.setPriority(updateReq.getPriority());
                advertisingDtlDO.setStartTime(DateUtil.timestampToLocalDateTime(updateReq.getStartTimeLong()));
                advertisingDtlDO.setEndTime(DateUtil.timestampToLocalDateTime(updateReq.getEndTimeLong()));
                advertisingDtlDO.setAdvertisingImg(updateReq.getAdvertisingImg());
                advertisingDtlDO.setAdvertisingVideo(updateReq.getAdvertisingVideo());
                addList.add(advertisingDtlDO);
            });
        }
        advertisingDtlMapper.insertBatch(addList);
        return true;
    }

    @Transactional
    public Boolean publish(CodeListRequest req, Long userId) {
        List<String> codeList = req.getCodes();
        LambdaUpdateWrapper<Advertising> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.in(Advertising::getCode, codeList)
                .set(Advertising::getStatus, CommonConstant.ADVERTISING_STATUS_ONLINE)
                .set(Advertising::getUpdateTime, LocalDateTime.now())
                .set(Advertising::getUpdateBy, userId);
        advertisingMapper.update(lambdaUpdateWrapper);
        return Boolean.TRUE;
    }

    @Transactional
    public Boolean close(CodeListRequest req, Long userId) {
        List<String> codeList = req.getCodes();
        LambdaUpdateWrapper<Advertising> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.in(Advertising::getCode, codeList)
                .set(Advertising::getStatus, CommonConstant.ADVERTISING_STATUS_OFFLINE)
                .set(Advertising::getUpdateTime, LocalDateTime.now())
                .set(Advertising::getUpdateBy, userId);
        advertisingMapper.update(lambdaUpdateWrapper);
        return Boolean.TRUE;
    }

    @Transactional
    public Boolean delete(CodeListRequest req, Long useId) {
        List<String> codeList = req.getCodes();
        LambdaUpdateWrapper<Advertising> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.in(Advertising::getCode, codeList)
                .set(Advertising::getDeleted, GlobalConstant.Number.ONE_INT)
                .set(Advertising::getUpdateTime, LocalDateTime.now())
                .set(Advertising::getUpdateBy, useId);
        advertisingMapper.update(lambdaUpdateWrapper);
        //删除明细
        LambdaUpdateWrapper<AdvertisingDtl> dtlLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        dtlLambdaUpdateWrapper.in(AdvertisingDtl::getAdvertisingCode, codeList)
                .set(AdvertisingDtl::getDeleted, GlobalConstant.Number.ONE_INT)
                .set(AdvertisingDtl::getUpdateTime, LocalDateTime.now())
                .set(AdvertisingDtl::getUpdateBy, useId);
        advertisingDtlMapper.update(dtlLambdaUpdateWrapper);
        return Boolean.TRUE;
    }

    public GetAdvertisingInfoDetailView detail(CodeRequest req) {
        LambdaQueryWrapper<Advertising> lambdaQuery = new LambdaQueryWrapper<>();
        lambdaQuery.eq(Advertising::getCode, req.getCode());
        Advertising advertisingInfo = advertisingMapper.selectOne(lambdaQuery);
        GetAdvertisingInfoDetailView advertisingInfoDetailView = new GetAdvertisingInfoDetailView();
        BeanUtils.copyProperties(advertisingInfo, advertisingInfoDetailView);
        advertisingInfoDetailView.setStartTimeLong(DateUtil.localDateTimeToTimestamp(advertisingInfo.getStartTime()));
        advertisingInfoDetailView.setEndTimeLong(DateUtil.localDateTimeToTimestamp(advertisingInfo.getEndTime()));
        LambdaQueryWrapper<AdvertisingDtl> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<GetAdvertisingDtlView> advertisingDtlList = new ArrayList<>();
        lambdaQueryWrapper.eq(AdvertisingDtl::getAdvertisingCode, req.getCode());
        List<AdvertisingDtl> list = advertisingDtlMapper.selectList(lambdaQueryWrapper);
        list.forEach(advertisingDtlDO -> {
            GetAdvertisingDtlView getAdvertisingDtlResp = new GetAdvertisingDtlView();
            BeanUtils.copyProperties(advertisingDtlDO, getAdvertisingDtlResp);
            getAdvertisingDtlResp.setStartTimeLong(DateUtil.localDateTimeToTimestamp(advertisingDtlDO.getStartTime()));
            getAdvertisingDtlResp.setEndTimeLong(DateUtil.localDateTimeToTimestamp(advertisingDtlDO.getEndTime()));
            advertisingDtlList.add(getAdvertisingDtlResp);
        });
        advertisingInfoDetailView.setAdvertisingDtlList(advertisingDtlList);
        return advertisingInfoDetailView;
    }

    public MiniGetAdvertisingInfoView miniDetail(MiniGetAdvertisingInfoReq req) {
        //获取广告位抬头信息
        LambdaQueryWrapper<Advertising> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Advertising::getLocation, req.getLocation())
                .select(Advertising::getCode, Advertising::getLocation)
                .eq(Advertising::getStatus, CommonConstant.ADVERTISING_STATUS_ONLINE)
                .le(Advertising::getStartTime, LocalDateTime.now())
                .ge(Advertising::getEndTime, LocalDateTime.now())
                .orderByDesc(Advertising::getUpdateTime);
        List<Advertising> advertisingInfoList = advertisingMapper.selectList(lambdaQueryWrapper);
        if (CollectionUtils.isEmpty(advertisingInfoList)) {
            return new MiniGetAdvertisingInfoView();
        }
        //获取首条数据
        Advertising advertisingInfoDO = advertisingInfoList.stream().findFirst().get();
        MiniGetAdvertisingInfoView miniGetAdvertisingInfoView = new MiniGetAdvertisingInfoView();
        BeanUtils.copyProperties(advertisingInfoDO, miniGetAdvertisingInfoView);
        miniGetAdvertisingInfoView.setName(systemCacheService.getDictNameByCode(advertisingInfoDO.getLocation()));
        //组装广告位明细数据
        LambdaQueryWrapper<AdvertisingDtl> dtlLambdaQueryWrapper = new LambdaQueryWrapper<>();
        dtlLambdaQueryWrapper.select(AdvertisingDtl::getAdvertisingImg, AdvertisingDtl::getAdvertisingVideo, AdvertisingDtl::getLinkUrl)
                .le(AdvertisingDtl::getStartTime, LocalDateTime.now())
                .ge(AdvertisingDtl::getEndTime, LocalDateTime.now())
                .eq(AdvertisingDtl::getAdvertisingCode, advertisingInfoDO.getCode())
                .orderByDesc(AdvertisingDtl::getPriority)
                .orderByAsc(AdvertisingDtl::getStartTime);
        List<AdvertisingDtl> advertisingDtls = advertisingDtlMapper.selectList(dtlLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(advertisingDtls)) {
            return new MiniGetAdvertisingInfoView();
        }
        List<MiniGetAdvertisingDtlView> dtlViews = advertisingDtls.stream()
                .map(dtl -> {
                    MiniGetAdvertisingDtlView view = new MiniGetAdvertisingDtlView();
                    BeanUtils.copyProperties(dtl, view);
                    return view;
                })
                .collect(Collectors.toList());
        miniGetAdvertisingInfoView.setAdvertisingDtlList(dtlViews);
        return miniGetAdvertisingInfoView;
    }
}
