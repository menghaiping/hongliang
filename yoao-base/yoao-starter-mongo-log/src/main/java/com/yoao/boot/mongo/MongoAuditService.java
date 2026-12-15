package com.yoao.boot.mongo;

import java.time.LocalDateTime;
import java.util.List;

import com.yoao.boot.common.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Mongo审计服务。
 */
@Service
public class MongoAuditService {

    private final ObjectProvider<MongoTemplate> mongoTemplateProvider;
    private final MongoProperties mongoProperties;

    public MongoAuditService(ObjectProvider<MongoTemplate> mongoTemplateProvider, MongoProperties mongoProperties) {
        this.mongoTemplateProvider = mongoTemplateProvider;
        this.mongoProperties = mongoProperties;
    }

    /**
     * 保存operationlog。
     */
    public void saveOperationLog(OperationAuditRecord log) {
        if (!mongoProperties.isEnabled()) {
            return;
        }
        MongoTemplate mongoTemplate = mongoTemplateProvider.getIfAvailable();
        if (mongoTemplate == null) {
            return;
        }
        MongoAuditDocument document = new MongoAuditDocument();
        document.setUserId(log.getUserId());
        document.setUsername(log.getUsername());
        document.setModule(log.getModule());
        document.setAction(log.getAction());
        document.setBusinessKey(log.getBusinessKey());
        document.setDetail(log.getDetail());
        document.setCreateTime(log.getCreateTime() == null ? LocalDateTime.now() : log.getCreateTime());
        mongoTemplate.save(document, mongoProperties.getAuditCollection());
    }

    /**
     * 保存足迹
     *
     * @param document
     * @return
     */
    public String saveFootprint(FootprintDocument document) {
        if (!mongoProperties.isEnabled()) {
            return null;
        }
        MongoTemplate mongoTemplate = mongoTemplateProvider.getIfAvailable();
        if (mongoTemplate == null) {
            return null;
        }
        FootprintDocument saved = mongoTemplate.save(document, mongoProperties.getFootprintCollection());

        return saved.getId();
    }

    /**
     * 更新足迹的停留时间
     *
     * @param id
     * @param stayTime
     * @return
     */
    public void updateStayTime(String id, Integer stayTime) {
        if (!mongoProperties.isEnabled()) {
            return;
        }
        MongoTemplate mongoTemplate = mongoTemplateProvider.getIfAvailable();
        if (mongoTemplate == null) {
            return;
        }
        // 构建查询条件
        Query query = new Query(Criteria.where("_id").is(id));
        // 构建更新操作
        Update update = new Update();
        update.set("stayTime", stayTime);
        update.set("updateTime", LocalDateTime.now());

        mongoTemplate.updateFirst(query, update, FootprintDocument.class, mongoProperties.getFootprintCollection());

    }

    public String saveOrUpdateFootprint(FootprintDocument req) {
        if (!mongoProperties.isEnabled()) {
            return null;
        }
        MongoTemplate mongoTemplate = mongoTemplateProvider.getIfAvailable();
        if (mongoTemplate == null) {
            return null;
        }
        if (StringUtils.hasText(req.getId())) {
            // 更新停留时间
            Query query = new Query(Criteria.where("_id").is(req.getId()));
            Update update = new Update();
            if (req.getStayTime() != null) {
                update.set("stayTime", req.getStayTime());
            }
            update.set("updateTime", LocalDateTime.now());
            mongoTemplate.updateFirst(query, update, mongoProperties.getFootprintCollection());
            return req.getId();
        } else {
            // 新增足迹
            req.setCreateTime(LocalDateTime.now());
            FootprintDocument saved = mongoTemplate.save(req, mongoProperties.getFootprintCollection());
            return saved.getId();
        }
    }

    /**
     * 分页查询足迹。
     *
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @param customerCode 用户code
     * @param module       模块（可选）
     * @param businessCode 业务编码（可选）
     * @param belongCampus 校区编码（可选）
     * @return 分页结果
     */
    public PageResult<FootprintDocument> pageFootprints(long pageNum, long pageSize,
                                                        String customerCode, String module,
                                                        String businessCode, String belongCampus) {
        if (!mongoProperties.isEnabled()) {
            return new PageResult<>(pageNum, pageSize, 0, java.util.Collections.emptyList());
        }
        MongoTemplate mongoTemplate = mongoTemplateProvider.getIfAvailable();
        if (mongoTemplate == null) {
            return new PageResult<>(pageNum, pageSize, 0, java.util.Collections.emptyList());
        }

        // 构建查询条件
        Query query = new Query();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(customerCode)) {
            query.addCriteria(Criteria.where("customerCode").is(customerCode));
        }
        if (StringUtils.hasText(module)) {
            query.addCriteria(Criteria.where("module").is(module));
        }
        if (StringUtils.hasText(businessCode)) {
            query.addCriteria(Criteria.where("businessCode").is(businessCode));
        }
        if (StringUtils.hasText(belongCampus)) {
            query.addCriteria(Criteria.where("belongCampus").is(belongCampus));
        }

        // 查询总记录数
        long total = mongoTemplate.count(query, FootprintDocument.class, mongoProperties.getFootprintCollection());

        // 分页 + 按创建时间倒序
        query.with(Sort.by(Sort.Direction.DESC, "createTime"));
        query.skip((pageNum - 1) * pageSize);
        query.limit((int) pageSize);

        List<FootprintDocument> records = mongoTemplate.find(query, FootprintDocument.class, mongoProperties.getFootprintCollection());

        return new PageResult<>(pageNum, pageSize, total, records);
    }


    public String saveThirdPartyCallBackLog(ThirdPartyCallBackLogDocument document) {
        if (!mongoProperties.isEnabled()) {
            return null;
        }
        MongoTemplate mongoTemplate = mongoTemplateProvider.getIfAvailable();
        if (mongoTemplate == null) {
            return null;
        }
        ThirdPartyCallBackLogDocument saved = mongoTemplate.save(document, mongoProperties.getThirdPartyCallBackLogCollection());

        return saved.getId();
    }
}
