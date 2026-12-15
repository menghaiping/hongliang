package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.system.dto.AppClientSaveRequest;
import com.yoao.plugin.system.entity.SystemAppClient;
import com.yoao.plugin.system.entity.SystemAppClientPermission;
import com.yoao.plugin.system.entity.SystemUser;
import com.yoao.plugin.system.mapper.SystemAppClientMapper;
import com.yoao.plugin.system.mapper.SystemAppClientPermissionMapper;
import com.yoao.plugin.system.vo.AppClientCredentialView;
import com.yoao.plugin.system.vo.AppClientView;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service
public class AppClientDomainService {

    private static final String SECRET_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Autowired
    private SystemAppClientMapper appClientMapper;

    @Autowired
    private SystemAppClientPermissionMapper appClientPermissionMapper;

    @Autowired
    private MobilePermissionCatalogService mobilePermissionCatalogService;

    @Autowired
    private UserDomainService userDomainService;

    public PageResult<AppClientView> page(long pageNum, long pageSize, String appId, String appName, Integer status) {
        Page<SystemAppClient> page = new Page<SystemAppClient>(pageNum, pageSize);
        Page<SystemAppClient> result = appClientMapper.selectPage(page, new LambdaQueryWrapper<SystemAppClient>()
            .eq(status != null, SystemAppClient::getStatus, status)
            .like(appId != null && !appId.trim().isEmpty(), SystemAppClient::getAppId, appId)
            .like(appName != null && !appName.trim().isEmpty(), SystemAppClient::getAppName, appName)
            .orderByDesc(SystemAppClient::getId));
        return new PageResult<AppClientView>(result.getCurrent(), result.getSize(), result.getTotal(), buildViews(result.getRecords()));
    }

    public List<AppClientView> listEnabled() {
        LocalDateTime now = LocalDateTime.now();
        return buildViews(appClientMapper.selectList(new LambdaQueryWrapper<SystemAppClient>()
            .eq(SystemAppClient::getStatus, 1)
            .and(wrapper -> wrapper.isNull(SystemAppClient::getExpireAt).or().gt(SystemAppClient::getExpireAt, now))
            .orderByAsc(SystemAppClient::getId)));
    }

    public AppClientView getView(Long id) {
        SystemAppClient client = requireById(id);
        return buildViews(Collections.singletonList(client)).get(0);
    }

    @Transactional
    public AppClientCredentialView create(AppClientSaveRequest request) {
        SystemAppClient client = new SystemAppClient();
        apply(client, request, true);
        client.setCode(CodeGenerator.APP_CLIENT.getCode());
        appClientMapper.insert(client);
        bindPermissions(client.getId(), request.getPermissionCodes());
        return new AppClientCredentialView(client.getId(), client.getAppId(), client.getAppSecret());
    }

    @Transactional
    public AppClientView update(Long id, AppClientSaveRequest request) {
        SystemAppClient client = requireById(id);
        apply(client, request, false);
        appClientMapper.updateById(client);
        bindPermissions(id, request.getPermissionCodes());
        return getView(id);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemAppClient client = requireById(id);
        client.setStatus(status);
        appClientMapper.updateById(client);
    }

    @Transactional
    public void grantPermissions(Long id, List<String> permissionCodes) {
        requireById(id);
        bindPermissions(id, permissionCodes);
    }

    @Transactional
    public void delete(Long id) {
        requireById(id);
        appClientPermissionMapper.delete(new LambdaQueryWrapper<SystemAppClientPermission>()
            .eq(SystemAppClientPermission::getAppClientId, id));
        appClientMapper.deleteById(id);
    }

    public AppClientCredentialView getCredential(Long id) {
        SystemAppClient client = requireById(id);
        return new AppClientCredentialView(client.getId(), client.getAppId(), client.getAppSecret());
    }

    public SystemAppClient getEnabledByAppId(String appId) {
        return appClientMapper.selectOne(new LambdaQueryWrapper<SystemAppClient>()
            .eq(SystemAppClient::getAppId, appId)
            .eq(SystemAppClient::getStatus, 1)
            .last("limit 1"));
    }

    private void bindPermissions(Long appClientId, List<String> permissionCodes) {
        appClientPermissionMapper.delete(new LambdaQueryWrapper<SystemAppClientPermission>()
            .eq(SystemAppClientPermission::getAppClientId, appClientId));
        if (CollectionUtils.isEmpty(permissionCodes)) {
            return;
        }
        for (String permissionCode : permissionCodes.stream().filter(item -> item != null && !item.trim().isEmpty()).distinct().collect(Collectors.toList())) {
            if (!mobilePermissionCatalogService.existsPermissionCode(permissionCode)) {
                throw new BizException("error.plugin.system.invalid-mobile-permission-code", permissionCode);
            }
            SystemAppClientPermission relation = new SystemAppClientPermission();
            relation.setAppClientId(appClientId);
            relation.setPermissionCode(permissionCode);
            appClientPermissionMapper.insert(relation);
        }
    }

    private List<AppClientView> buildViews(List<SystemAppClient> clients) {
        List<AppClientView> views = new ArrayList<AppClientView>();
        for (SystemAppClient client : clients) {
            SystemUser linkedUser = resolveUser(client);
            AppClientView view = new AppClientView();
            view.setId(client.getId());
            view.setAppId(client.getAppId());
            view.setAppName(client.getAppName());
            view.setClientType(client.getClientType());
            view.setUserCode(client.getUserCode());
            view.setAccount(linkedUser == null ? client.getAccount() : linkedUser.getAccount());
            view.setStatus(client.getStatus());
            view.setTokenTtlMinutes(client.getTokenTtlMinutes());
            view.setExpireAt(client.getExpireAt());
            view.setExpired(isExpired(client));
            view.setRemark(client.getRemark());
            view.setCreateTime(client.getCreateTime());
            view.setPermissionCodes(listPermissionCodes(client.getId()));
            views.add(view);
        }
        return views;
    }

    private List<String> listPermissionCodes(Long appClientId) {
        return appClientPermissionMapper.selectList(new LambdaQueryWrapper<SystemAppClientPermission>()
                .eq(SystemAppClientPermission::getAppClientId, appClientId))
            .stream()
            .map(SystemAppClientPermission::getPermissionCode)
            .distinct()
            .collect(Collectors.toList());
    }

    private SystemAppClient requireById(Long id) {
        SystemAppClient client = appClientMapper.selectById(id);
        if (client == null) {
            throw new BizException("error.plugin.system.app-client-not-found");
        }
        return client;
    }

    private void apply(SystemAppClient client, AppClientSaveRequest request, boolean creating) {
        if (creating) {
            client.setAppId(generateUniqueAppId());
            client.setAppSecret(generateSecret(32));
            client.setAccount(client.getAppId());
        }
        if (request.getAppName() == null || request.getAppName().trim().isEmpty()) {
            throw new BizException("error.plugin.system.app-name-required");
        }
        client.setAppName(request.getAppName().trim());
        client.setClientType(request.getClientType() == null || request.getClientType().trim().isEmpty() ? "mobile" : request.getClientType());
        client.setUserCode(normalizeUserCode(request.getUserCode()));
        if (client.getUserCode() != null) {
            SystemUser linkedUser = userDomainService.getByCode(client.getUserCode());
            client.setAccount(linkedUser == null ? client.getAccount() : linkedUser.getAccount());
        } else if (creating) {
            client.setAccount(client.getAppId());
        }
        client.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        if (request.getTokenTtlMinutes() != null && request.getTokenTtlMinutes() < 0) {
            throw new BizException("error.plugin.system.token-ttl-negative");
        }
        client.setTokenTtlMinutes(request.getTokenTtlMinutes() == null ? 0L : request.getTokenTtlMinutes());
        client.setExpireAt(request.getExpireAt());
        client.setRemark(request.getRemark());
    }

    private String normalizeUserCode(String userCode) {
        if (userCode == null || userCode.trim().isEmpty()) {
            return null;
        }
        SystemUser user = userDomainService.getByCode(userCode.trim());
        if (user == null) {
            throw new BizException("error.plugin.system.associated-user-not-found");
        }
        return user.getCode();
    }

    private SystemUser resolveUser(SystemAppClient client) {
        if (client.getUserCode() == null || client.getUserCode().trim().isEmpty()) {
            return null;
        }
        return userDomainService.getByCode(client.getUserCode());
    }

    public boolean isExpired(SystemAppClient client) {
        return client != null && client.getExpireAt() != null && !client.getExpireAt().isAfter(LocalDateTime.now());
    }

    private String generateUniqueAppId() {
        for (int i = 0; i < 10; i++) {
            String appId = "app_" + generateSecret(12).toLowerCase();
            Long count = appClientMapper.selectCount(new LambdaQueryWrapper<SystemAppClient>()
                .eq(SystemAppClient::getAppId, appId));
            if (count == null || count == 0L) {
                return appId;
            }
        }
        throw new BizException("error.plugin.system.failed-generate-app-id");
    }

    private String generateSecret(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(SECRET_CHARS.charAt(SECURE_RANDOM.nextInt(SECRET_CHARS.length())));
        }
        return builder.toString();
    }
}
