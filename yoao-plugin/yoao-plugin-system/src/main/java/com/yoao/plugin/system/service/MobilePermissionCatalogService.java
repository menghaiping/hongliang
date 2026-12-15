package com.yoao.plugin.system.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.exception.BizException;
import com.yoao.plugin.system.config.MobileServiceProperties;
import com.yoao.plugin.system.vo.MobilePermissionGroupView;
import com.yoao.plugin.system.vo.MobilePermissionMethodView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Service
public class MobilePermissionCatalogService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private MobileServiceProperties mobileServiceProperties;

    @Autowired
    private ObjectMapper objectMapper;

    public List<MobilePermissionGroupView> listCatalog() {
        String baseUrl = normalizeBaseUrl(mobileServiceProperties.getBaseUrl());
        if (!StringUtils.hasText(baseUrl)) {
            return Collections.emptyList();
        }
        try {
            String responseBody = restTemplate.getForObject(baseUrl + "/api/mobile/open/permission-catalog", String.class);
            JsonNode root = objectMapper.readTree(responseBody == null ? "{}" : responseBody);
            if (root.path("returnCode").asInt(1) != 0) {
                throw new BizException("error.plugin.system.mobile-permission-catalog-load-failed", root.path("returnMsg").asText("Failed to load mobile permission catalog"));
            }
            JsonNode data = root.path("data");
            if (!data.isArray()) {
                return Collections.emptyList();
            }
            List<MobilePermissionGroupView> results = new ArrayList<MobilePermissionGroupView>();
            for (JsonNode groupNode : data) {
                MobilePermissionGroupView group = new MobilePermissionGroupView();
                group.setCode(groupNode.path("code").asText(null));
                group.setName(groupNode.path("name").asText(null));
                JsonNode children = groupNode.path("children");
                if (children.isArray()) {
                    for (JsonNode childNode : children) {
                        MobilePermissionMethodView child = new MobilePermissionMethodView();
                        child.setCode(childNode.path("code").asText(null));
                        child.setName(childNode.path("name").asText(null));
                        child.setPath(childNode.path("path").asText(null));
                        child.setHttpMethod(childNode.path("httpMethod").asText(null));
                        group.getChildren().add(child);
                    }
                }
                results.add(group);
            }
            return results;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException("error.plugin.system.mobile-permission-catalog-load-failed");
        }
    }

    public boolean existsPermissionCode(String code) {
        if (!StringUtils.hasText(code)) {
            return false;
        }
        for (MobilePermissionGroupView group : listCatalog()) {
            for (MobilePermissionMethodView child : group.getChildren()) {
                if (code.equals(child.getCode())) {
                    return true;
                }
            }
        }
        return false;
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (!StringUtils.hasText(baseUrl)) {
            return null;
        }
        String value = baseUrl.trim();
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
