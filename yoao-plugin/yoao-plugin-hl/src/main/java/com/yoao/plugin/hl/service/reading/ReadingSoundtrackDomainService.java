package com.yoao.plugin.hl.service.reading;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.*;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.reading.ReadingSoundtrackPageRequest;
import com.yoao.plugin.hl.dto.reading.ReadingSoundtrackSaveRequest;
import com.yoao.plugin.hl.dto.reading.ReadingSoundtrackUpdateStatusRequest;
import com.yoao.plugin.hl.entity.reading.ReadingSoundtrack;
import com.yoao.plugin.hl.mapper.reading.ReadingSoundtrackMapper;
import com.yoao.plugin.hl.vo.reading.MiniReadingSoundtrackView;
import com.yoao.plugin.hl.vo.reading.ReadingSoundtrackView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReadingSoundtrackDomainService {

    @Autowired
    private ReadingSoundtrackMapper readingsoundtrackmapper;

    public PageResult<ReadingSoundtrackView> page(ReadingSoundtrackPageRequest request) {
        Page<ReadingSoundtrackView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<ReadingSoundtrackView> result = readingsoundtrackmapper.page(page, buildPageWrapper(request));
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Transactional
    public Boolean create(ReadingSoundtrackSaveRequest request, Long userId) {
        ReadingSoundtrack entity = new ReadingSoundtrack();
        BeanUtils.copyProperties(request, entity);
        entity.setStatus(CommonConstant.COMMON_STATUS_DISABLED);
        entity.setCreateBy(userId);
        entity.setCreateTime(LocalDateTime.now());
        entity.setCode(CodeGenerator.READING_SOUNDTRACK_CODE.getCode());
        readingsoundtrackmapper.insert(entity);
        return Boolean.TRUE;
    }

    @Transactional
    public Boolean update(ReadingSoundtrackSaveRequest request, Long userId) {
        if (request.getId() == null) {
            throw new BizException("能量朗读配乐表id不能为空");
        }
        ReadingSoundtrack entity = new ReadingSoundtrack();
        BeanUtils.copyProperties(request, entity);
        entity.setUpdateTime(LocalDateTime.now());
        entity.setUpdateBy(userId);
        entity.setStatus(CommonConstant.COMMON_STATUS_DISABLED);
        readingsoundtrackmapper.updateById(entity);
        return Boolean.TRUE;
    }

    @Transactional
    public Boolean delete(IdListRequest request, Long userId) {
        LambdaUpdateWrapper<ReadingSoundtrack> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ReadingSoundtrack::getDeleted, 1);
        updateWrapper.set(ReadingSoundtrack::getUpdateBy, userId);
        updateWrapper.set(ReadingSoundtrack::getUpdateTime, LocalDateTime.now());
        updateWrapper.in(ReadingSoundtrack::getId, request.getIds());
        readingsoundtrackmapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    private ReadingSoundtrackPageRequest buildPageWrapper(ReadingSoundtrackPageRequest request) {
        request.setCreateTimeStart(DateUtil.startOfDay(DateUtil.timestampToLocalDateTime(request.getCreateTimeStartTimeStamp())));
        request.setCreateTimeEnd(DateUtil.endOfDay(DateUtil.timestampToLocalDateTime(request.getCreateTimeEndTimeStamp())));
        return request;
    }

    public ReadingSoundtrackView detail(IdRequest request) {
        ReadingSoundtrack entity = readingsoundtrackmapper.selectById(request.getId());
        ReadingSoundtrackView view = new ReadingSoundtrackView();
        BeanUtils.copyProperties(entity, view);
        return view;
    }

    public List<MiniReadingSoundtrackView> miniPage(PageRequest request) {
        Page<MiniReadingSoundtrackView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<MiniReadingSoundtrackView> result = readingsoundtrackmapper.miniPage(page, request);
        return result.getRecords();
    }

    @Transactional
    public Boolean updateStatus(ReadingSoundtrackUpdateStatusRequest request, Long userId) {
        LambdaUpdateWrapper<ReadingSoundtrack> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ReadingSoundtrack::getStatus, request.getStatus());
        updateWrapper.set(ReadingSoundtrack::getUpdateBy, userId);
        updateWrapper.set(ReadingSoundtrack::getUpdateTime, LocalDateTime.now());
        updateWrapper.eq(ReadingSoundtrack::getId, request.getId());
        readingsoundtrackmapper.update(updateWrapper);
        return Boolean.TRUE;
    }
}
