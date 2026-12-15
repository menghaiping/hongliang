package com.yoao.plugin.hl.service.reading;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CodeRequest;
import com.yoao.boot.common.IdListRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.hl.constant.CommonConstant;
import com.yoao.plugin.hl.dto.reading.ReadingManuscriptPageRequest;
import com.yoao.plugin.hl.dto.reading.ReadingManuscriptSaveRequest;
import com.yoao.plugin.hl.dto.reading.ReadingManuscriptUpdateStatusRequest;
import com.yoao.plugin.hl.entity.reading.ReadingManuscript;
import com.yoao.plugin.hl.mapper.reading.ReadingManuscriptMapper;
import com.yoao.plugin.hl.service.cache.SystemCacheService;
import com.yoao.plugin.hl.vo.reading.MiniReadingManuscriptDetailView;
import com.yoao.plugin.hl.vo.reading.ReadingManuscriptView;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReadingManuscriptDomainService {

    @Autowired
    private ReadingManuscriptMapper readingmanuscriptmapper;

    @Autowired
    private SystemCacheService systemCacheService;

    public PageResult<ReadingManuscriptView> page(ReadingManuscriptPageRequest request) {
        Page<ReadingManuscriptView> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<ReadingManuscriptView> result = readingmanuscriptmapper.page(page, buildPageWrapper(request));
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    public ReadingManuscriptView detail(Long id) {
        ReadingManuscript entity = readingmanuscriptmapper.selectById(id);
        ReadingManuscriptView view = new ReadingManuscriptView();
        BeanUtils.copyProperties(entity, view);
        return view;
    }

    @Transactional
    public Boolean create(ReadingManuscriptSaveRequest request, Long userId) {
        ReadingManuscript entity = new ReadingManuscript();
        BeanUtils.copyProperties(request, entity);
        entity.setCode(CodeGenerator.READING_MANUSCRIPT_CODE.getCode());
        entity.setReadingTimes(0L);
        entity.setCreateTime(LocalDateTime.now());
        entity.setCreateBy(userId);
        //前端没传的话，赋值默认的朗读稿件背景图
        if (StringUtils.isBlank(request.getCoverPath())) {
            entity.setCoverPath(systemCacheService.getDictValueByCode(CommonConstant.DEFAULT_BACKGROUND_IMAGE));
        }
        readingmanuscriptmapper.insert(entity);
        return Boolean.TRUE;
    }

    @Transactional
    public Boolean update(ReadingManuscriptSaveRequest request, Long userId) {
        if (request.getId() == null) {
            throw new BizException("能量朗读稿件表id不能为空");
        }
        ReadingManuscript entity = new ReadingManuscript();
        BeanUtils.copyProperties(request, entity);
        entity.setUpdateTime(LocalDateTime.now());
        //前端没传的话，赋值默认的朗读稿件背景图
        if (StringUtils.isBlank(request.getCoverPath())) {
            entity.setCoverPath(systemCacheService.getDictValueByCode(CommonConstant.DEFAULT_BACKGROUND_IMAGE));
        }
        entity.setUpdateBy(userId);
        readingmanuscriptmapper.updateById(entity);
        return Boolean.TRUE;
    }

    @Transactional
    public Boolean delete(IdListRequest request, Long userId) {
        LambdaUpdateWrapper<ReadingManuscript> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ReadingManuscript::getDeleted, 1);
        updateWrapper.set(ReadingManuscript::getUpdateBy, userId);
        updateWrapper.set(ReadingManuscript::getUpdateTime, LocalDateTime.now());
        updateWrapper.in(ReadingManuscript::getId, request.getIds());
        readingmanuscriptmapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    private ReadingManuscriptPageRequest buildPageWrapper(ReadingManuscriptPageRequest request) {
        request.setCreateTimeStart(DateUtil.timestampToLocalDateTime(request.getCreateTimeStartTimeStamp()));
        request.setCreateTimeEnd(DateUtil.timestampToLocalDateTime(request.getCreateTimeEndTimeStamp()));
        return request;
    }

    @Transactional
    public Boolean updateStatus(ReadingManuscriptUpdateStatusRequest request, Long userId) {
        LambdaUpdateWrapper<ReadingManuscript> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ReadingManuscript::getStatus, request.getStatus());
        updateWrapper.set(ReadingManuscript::getUpdateBy, userId);
        updateWrapper.set(ReadingManuscript::getUpdateTime, LocalDateTime.now());
        updateWrapper.eq(ReadingManuscript::getId, request.getId());
        readingmanuscriptmapper.update(updateWrapper);
        return Boolean.TRUE;
    }

    public MiniReadingManuscriptDetailView miniDetail(CodeRequest request) {
        return readingmanuscriptmapper.miniDetail(request.getCode());
    }
}
