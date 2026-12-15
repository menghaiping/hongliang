package com.yoao.plugin.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yoao.boot.auth.CurrentUserUtils;
import com.yoao.boot.common.CodeGenerator;
import com.yoao.boot.common.CopierCopyUtils;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.common.SnowflakeIdGenerator;
import com.yoao.boot.constant.GlobalConstant;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.poster.common.PosterCommonConstant;
import com.yoao.boot.poster.utils.PosterUtil;
import com.yoao.boot.poster.vo.CreatePosterDataReq;
import com.yoao.boot.poster.vo.CreatePosterReq;
import com.yoao.boot.poster.vo.CreatePosterResp;
import com.yoao.boot.poster.vo.CreatePosterTextInfoReq;
import com.yoao.boot.security.SecurityUtils;
import com.yoao.boot.utils.DateUtil;
import com.yoao.plugin.api.system.ApiUserService;
import com.yoao.plugin.api.system.SystemUserDTO;
import com.yoao.plugin.api.system.user.SyncUserRequest;
import com.yoao.plugin.api.system.user.UserService;
import com.yoao.plugin.system.cache.DictCacheTask;
import com.yoao.plugin.system.cache.UserCacheTask;
import com.yoao.plugin.system.dto.*;
import com.yoao.plugin.system.entity.*;
import com.yoao.plugin.system.mapper.*;
import com.yoao.plugin.system.vo.FileUploadView;
import com.yoao.plugin.system.vo.UserExportView;
import com.yoao.plugin.system.vo.UserView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserDomainService implements UserService, ApiUserService {

    private static final String TREE_NODE_SEPARATOR = ".";


    @Autowired
    private SystemUserMapper userMapper;

    @Autowired
    private SystemOrgMapper orgMapper;

    @Autowired
    private SystemPostMapper postMapper;

    @Autowired
    private SystemUserOrgMapper userOrgMapper;

    @Autowired
    private SystemUserPostMapper userPostMapper;

    @Autowired
    private SystemRoleMapper roleMapper;

    @Autowired
    private AuthorizationService authorizationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FileStorageDomainService fileStorageDomainService;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    private UserCacheTask userCacheTask;

    @Autowired
    private DataRoleDomainService dataRoleDomainService;

    @Autowired
    private DictCacheTask dictCacheTask;

    public static final String SHARE_POSTER_TYPE_CONTACT_TEACHER = "17847138637070001107956";//联系老师海报


    public SystemUser getByAccount(String account) {
        return userMapper.selectOne(new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getAccount, account)
            .last("limit 1"));
    }

    public SystemUser getByPhone(String phone) {
        return userMapper.selectOne(new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getPhone, phone)
            .last("limit 1"));
    }

    public SystemUser getByEmail(String email) {
        return userMapper.selectOne(new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getEmail, email)
            .last("limit 1"));
    }

    public SystemUser getById(Long id) {
        SystemUser cached = userCacheTask.getById(id);
        if (cached != null) {
            return cached;
        }
        SystemUser user = userMapper.selectById(id);
        userCacheTask.cache(user);
        return user;
    }

    /**
     * Reads the user directly from the database for security-sensitive
     * authorization decisions. The regular getById method is cache-first and
     * may otherwise return a stale data permission type after an out-of-band
     * database update.
     */
    public SystemUser getByIdForDataPermission(Long id) {
        if (id == null) {
            return null;
        }
        return userMapper.selectOne(new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getId, id)
            .eq(SystemUser::getDeleted, GlobalConstant.Number.ZERO_INT)
            .last("limit 1"));
    }

    public SystemUser getByCode(String code) {
        SystemUser cached = userCacheTask.getByCode(code);
        if (cached != null) {
            return cached;
        }
        SystemUser user = userMapper.selectOne(new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getCode, code)
            .last("limit 1"));
        userCacheTask.cache(user);
        return user;
    }

    @Override
    public List<SystemUserDTO> getUserInfo(List<String> userCodes) {
        if (CollectionUtils.isEmpty(userCodes)) {
            return Collections.emptyList();
        }
        List<SystemUser> users = userMapper.selectList(new LambdaQueryWrapper<SystemUser>()
            .select(SystemUser::getId, SystemUser::getCode, SystemUser::getUsername, SystemUser::getUserType)
            .in(SystemUser::getCode, userCodes));
        if (CollectionUtils.isEmpty(users)) {
            return Collections.emptyList();
        }
        return users.stream().map(user -> {
            SystemUserDTO dto = new SystemUserDTO();
            dto.setUserId(user.getId());
            dto.setUserCode(user.getCode());
            dto.setUserName(user.getUsername());
            dto.setUserType(user.getUserType());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SystemUserDTO> listEnabledUsers() {
        List<SystemUser> users = userMapper.selectList(new LambdaQueryWrapper<SystemUser>()
            .select(SystemUser::getCode, SystemUser::getUsername, SystemUser::getUserType)
            .eq(SystemUser::getStatus, GlobalConstant.Number.ONE_INT)
            .eq(SystemUser::getDeleted, GlobalConstant.Number.ZERO_INT));
        if (CollectionUtils.isEmpty(users)) {
            return Collections.emptyList();
        }
        return users.stream().map(user -> {
            SystemUserDTO dto = new SystemUserDTO();
            dto.setUserCode(user.getCode());
            dto.setUserName(user.getUsername());
            dto.setUserType(user.getUserType());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SystemUserDTO> getUserInfoByUserIds(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        List<SystemUser> users = userMapper.selectList(new LambdaQueryWrapper<SystemUser>()
            .select(SystemUser::getId, SystemUser::getCode, SystemUser::getUsername, SystemUser::getUserType)
            .in(SystemUser::getId, userIds));
        if (CollectionUtils.isEmpty(users)) {
            return Collections.emptyList();
        }
        return users.stream().map(user -> {
            SystemUserDTO dto = new SystemUserDTO();
            dto.setUserId(user.getId());
            dto.setUserCode(user.getCode());
            dto.setUserName(user.getUsername());
            dto.setUserType(user.getUserType());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<SystemOrg> listOrgsByUserId(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        Map<Long, List<SystemOrg>> userOrgMap = buildUserOrgMap(Collections.singletonList(userId));
        List<SystemOrg> orgs = userOrgMap.get(userId);
        return orgs == null ? Collections.<SystemOrg>emptyList() : orgs;
    }

    public PageResult<UserView> pageUsers(long pageNum,
                                          long pageSize,
                                          String account,
                                          String username,
                                          String phone,
                                          Long orgId,
                                          Boolean includeChildren,
                                          Integer status) {
        UserPageRequest request = new UserPageRequest();
        request.setPageNum(pageNum);
        request.setPageSize(pageSize);
        request.setAccount(account);
        request.setUsername(username);
        request.setPhone(phone);
        request.setOrgId(orgId);
        request.setIncludeChildren(includeChildren);
        request.setStatus(status);
        return pageUsers(request);
    }

    public PageResult<UserView> pageUsers(UserPageRequest request) {
        request.setCreateTimeStart(DateUtil.startOfDay(DateUtil.timestampToLocalDateTime(request.getCreateTimeStartTimeStamp())));
        request.setCreateTimeEnd(DateUtil.endOfDay(DateUtil.timestampToLocalDateTime(request.getCreateTimeEndTimeStamp())));

        if (Objects.nonNull(request.getIsLimitOrg()) && request.getIsLimitOrg()) {
            List<SystemUserOrg> userOrgList = userOrgMapper.selectList(new LambdaQueryWrapper<SystemUserOrg>()
                    .eq(SystemUserOrg::getUserId, CurrentUserUtils.currentAdminUser().getUserId())
                    .eq(SystemUserOrg::getDeleted, GlobalConstant.Number.ZERO_INT));
            if (!CollectionUtils.isEmpty(userOrgList)) {
                request.setOrgIdList(userOrgList.stream().map(SystemUserOrg::getOrgId).toList());
                request.setIncludeChildren(Boolean.TRUE);
            }
        }

        Page<SystemUser> page = new Page<SystemUser>(request.getPageNum(), request.getPageSize());
        Page<SystemUser> result = userMapper.selectUserPage(page, request);
        List<UserView> views = buildUserViews(result.getRecords());
        return new PageResult<UserView>(result.getCurrent(), result.getSize(), result.getTotal(), views);
    }

    public UserView getView(Long id) {
        SystemUser user = requireById(id);
        UserView view = buildUserView(user);
        userCacheTask.cacheUserDetail(view);
        return view;
    }

    @Transactional
    public UserView create(UserSaveRequest request) {
//        validateOrgIds(request.getOrgIds());
        validatePostIds(request.getPostIds());
        validateRoleIds(request.getRoleIds());
        validateSuperUser(request.getSuperUser(), null);
        validatePhoneUnique(request.getPhone(), null);
        SystemUser user = new SystemUser();
        apply(user, request, true);
        userMapper.insert(user);
//        bindUserOrgs(user.getId(), request.getOrgIds());
//        bindUserPosts(user.getId(), request.getPostIds());
        authorizationService.bindUserRoles(user.getId(), request.getRoleIds());
        UserView view = getView(user.getId());
        userCacheTask.cache(user);
        return view;
    }

    @Transactional
    public UserView update(Long id, UserSaveRequest request) {
        SystemUser user = requireById(id);
        String oldTreeNode = user.getTreeNode();
//        validateOrgIds(request.getOrgIds());
        validatePostIds(request.getPostIds());
        validateRoleIds(request.getRoleIds());
        validateSuperUser(request.getSuperUser(), id);
        validatePhoneUnique(request.getPhone(), id);
        apply(user, request, false);
        userMapper.updateById(user);
        if (!Objects.equals(oldTreeNode, user.getTreeNode())) {
            refreshChildTreeNodes(user);
        }
//        bindUserOrgs(id, request.getOrgIds());
//        bindUserPosts(id, request.getPostIds());
        authorizationService.bindUserRoles(id, request.getRoleIds());
        UserView view = getView(id);
        userCacheTask.cache(user);
        return view;
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SystemUser user = requireById(id);
        user.setStatus(status);
        userMapper.updateById(user);
        userCacheTask.cache(user);
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        SystemUser user = requireById(id);
        updatePassword(user, newPassword);
    }

    @Transactional
    public void resetPasswordByPhone(String phone, String newPassword) {
        SystemUser user = getByPhone(phone);
        if (user == null) {
            throw new BizException("error.plugin.system.user-not-found");
        }
        updatePassword(user, newPassword);
    }

    @Transactional
    public void resetPasswordByEmail(String email, String newPassword) {
        SystemUser user = getByEmail(email);
        if (user == null) {
            throw new BizException("error.plugin.system.user-not-found");
        }
        updatePassword(user, newPassword);
    }

    @Transactional
    public void delete(Long id) {
        SystemUser user = requireById(id);
        bindUserOrgs(id, Collections.<Long>emptyList());
        bindUserPosts(id, Collections.<Long>emptyList());
        authorizationService.bindUserRoles(id, Collections.<Long>emptyList());
        userMapper.deleteById(id);
        userCacheTask.delUserCache(user);
    }

    @Transactional
    public UserView updateProfile(ProfileUpdateRequest request) {
        Long userId = SecurityUtils.currentUserId();
        SystemUser user = requireById(userId);
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setAvatar(request.getAvatar());
        userMapper.updateById(user);
        UserView view = getView(userId);
        userCacheTask.cache(user);
        return view;
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        Long userId = SecurityUtils.currentUserId();
        SystemUser user = requireById(userId);
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new BizException("error.plugin.system.old-password-incorrect");
        }
        updatePassword(user, request.getNewPassword());
    }

    public com.yoao.plugin.system.vo.FileUploadView uploadAvatar(MultipartFile file) {
        return fileStorageDomainService.uploadAvatar(file);
    }

    public List<UserExportView> exportUserList(UserPageRequest request) {
        Page<SystemUser> page = new Page<>(request.getPageNum(), -1);
        Page<SystemUser> result = userMapper.selectUserPage(page, request);
        List<SystemUser> records = result.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        return records.stream().map(user -> {
            UserExportView view = CopierCopyUtils.convertTo(user, UserExportView.class);
            view.setStatus(1 == user.getStatus()  ? "启用" :  "禁用");
            view.setCreateTime(user.getCreateTime() != null ? DateUtil.formatDateTime(user.getCreateTime()) : "");
            return view;
        }).collect(Collectors.toList());
    }

    private SystemUser requireById(Long id) {
        SystemUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("error.plugin.system.user-not-found");
        }
        return user;
    }

    private void validateOrgIds(List<Long> orgIds) {
        if (CollectionUtils.isEmpty(orgIds)) {
            throw new BizException("error.plugin.system.organization-not-found");
        }
        List<Long> uniqueOrgIds = new ArrayList<Long>(new LinkedHashSet<Long>(orgIds));
        List<SystemOrg> orgs = orgMapper.selectList(new LambdaQueryWrapper<SystemOrg>().in(SystemOrg::getId, uniqueOrgIds));
        if (orgs.size() != uniqueOrgIds.size()) {
            throw new BizException("error.plugin.system.organization-not-found");
        }
    }

    private void validatePostIds(List<Long> postIds) {
        if (CollectionUtils.isEmpty(postIds)) {
            return;
        }
        List<SystemPost> posts = postMapper.selectList(new LambdaQueryWrapper<SystemPost>().in(SystemPost::getId, postIds));
        if (posts.size() != new LinkedHashSet<Long>(postIds).size()) {
            throw new BizException("error.plugin.system.post-not-found");
        }
    }

    private void validateRoleIds(List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        List<SystemRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SystemRole>()
            .in(SystemRole::getId, roleIds));
        if (roles.size() != roleIds.size()) {
            throw new BizException("error.plugin.system.role-not-found");
        }
    }

    private void validatePhoneUnique(String phone, Long currentUserId) {
        if (!StringUtils.hasText(phone)) {
            return;
        }
        LambdaQueryWrapper<SystemUser> query = new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getPhone, phone);
        if (currentUserId != null) {
            query.ne(SystemUser::getId, currentUserId);
        }
        if (userMapper.selectOne(query.last("limit 1")) != null) {
            throw new BizException("error.plugin.system.phone-number-exists");
        }
    }

    private void apply(SystemUser user, UserSaveRequest request, boolean creating) {
        if (creating || user.getCode() == null || user.getCode().trim().isEmpty()) {
            user.setCode(CodeGenerator.USER.getSeqShortCode());
        }
        user.setUsername(request.getUsername());
        user.setUserType("15984104963278888731906");//默认公司员工
        user.setAccount(request.getAccount());
        user.setSuperUser(request.getSuperUser() == null ? 0L : request.getSuperUser());
        user.setTreeNode(buildTreeNode(user.getSuperUser(), user.getCode()));
        user.setDataRoleId(request.getDataRoleId());
        if (request.getDataRoleId() != null && !dataRoleDomainService.exists(request.getDataRoleId())) {
            throw new BizException("error.plugin.system.data-role-not-found");
        }
        user.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setAvatar(request.getAvatar());
        user.setWechatQrCode(request.getWechatQrCode());
        user.setTokenTtlMinutes(request.getTokenTtlMinutes());
        if (request.getTokenTtlMinutes() != null && request.getTokenTtlMinutes() < 0) {
            throw new BizException("error.plugin.system.token-ttl-negative");
        }
        if (creating) {
            String initialPassword = StringUtils.hasText(request.getPassword()) ? request.getPassword() : request.getPhone();
            if (!StringUtils.hasText(initialPassword)) {
                throw new BizException("error.plugin.system.password-required");
            }
            user.setPasswordHash(passwordEncoder.encode(initialPassword.trim()));
        } else if (StringUtils.hasText(request.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword().trim()));
        }
//        user.setVisitingCard(createPoster(user.getWechatQrCode(), user.getUsername(), user.getAvatar()));
    }

    private void bindUserOrgs(Long userId, List<Long> orgIds) {
        Set<Long> targetOrgIds = CollectionUtils.isEmpty(orgIds)
            ? Collections.<Long>emptySet()
            : new LinkedHashSet<Long>(orgIds);
        List<SystemUserOrg> existingRelations = userOrgMapper.selectList(new LambdaQueryWrapper<SystemUserOrg>()
            .eq(SystemUserOrg::getUserId, userId)
            .orderByAsc(SystemUserOrg::getId));
        Map<Long, SystemUserOrg> existingOrgMap = new HashMap<Long, SystemUserOrg>();
        for (SystemUserOrg relation : existingRelations) {
            existingOrgMap.putIfAbsent(relation.getOrgId(), relation);
        }

        for (SystemUserOrg relation : existingRelations) {
            if (!targetOrgIds.contains(relation.getOrgId())) {
                userOrgMapper.deleteById(relation.getId());
            }
        }

        for (Long orgId : targetOrgIds) {
            if (existingOrgMap.containsKey(orgId)) {
                continue;
            }
            SystemUserOrg relation = new SystemUserOrg();
            relation.setUserId(userId);
            relation.setOrgId(orgId);
            userOrgMapper.insert(relation);
        }
    }

    private void bindUserPosts(Long userId, List<Long> postIds) {
        Set<Long> targetPostIds = CollectionUtils.isEmpty(postIds)
            ? Collections.<Long>emptySet()
            : new LinkedHashSet<Long>(postIds);
        List<SystemUserPost> existingRelations = userPostMapper.selectList(new LambdaQueryWrapper<SystemUserPost>()
            .eq(SystemUserPost::getUserId, userId)
            .orderByAsc(SystemUserPost::getId));
        Map<Long, SystemUserPost> existingPostMap = new HashMap<Long, SystemUserPost>();
        for (SystemUserPost relation : existingRelations) {
            existingPostMap.putIfAbsent(relation.getPostId(), relation);
        }

        for (SystemUserPost relation : existingRelations) {
            if (!targetPostIds.contains(relation.getPostId())) {
                userPostMapper.deleteById(relation.getId());
            }
        }

        for (Long postId : targetPostIds) {
            if (existingPostMap.containsKey(postId)) {
                continue;
            }
            SystemUserPost relation = new SystemUserPost();
            relation.setUserId(userId);
            relation.setPostId(postId);
            userPostMapper.insert(relation);
        }
    }

    private Map<Long, List<SystemOrg>> buildUserOrgMap(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<SystemUserOrg> relations = userOrgMapper.selectList(new LambdaQueryWrapper<SystemUserOrg>()
            .in(SystemUserOrg::getUserId, userIds)
            .orderByAsc(SystemUserOrg::getId));
        Map<Long, List<Long>> userOrgIdsMap = new HashMap<Long, List<Long>>();
        Set<Long> orgIdSet = new LinkedHashSet<Long>();
        for (SystemUserOrg relation : relations) {
            userOrgIdsMap.computeIfAbsent(relation.getUserId(), key -> new ArrayList<Long>()).add(relation.getOrgId());
            orgIdSet.add(relation.getOrgId());
        }

        Map<Long, SystemOrg> orgMap = new HashMap<Long, SystemOrg>();
        if (!orgIdSet.isEmpty()) {
            List<SystemOrg> orgs = orgMapper.selectBatchIds(new ArrayList<Long>(orgIdSet));
            for (SystemOrg org : orgs) {
                orgMap.put(org.getId(), org);
            }
        }

        Map<Long, List<SystemOrg>> userOrgMap = new HashMap<Long, List<SystemOrg>>();
        for (Map.Entry<Long, List<Long>> entry : userOrgIdsMap.entrySet()) {
            List<SystemOrg> orgs = new ArrayList<SystemOrg>();
            for (Long orgId : entry.getValue()) {
                SystemOrg org = orgMap.get(orgId);
                if (org != null) {
                    orgs.add(org);
                }
            }
            userOrgMap.put(entry.getKey(), orgs);
        }
        return userOrgMap;
    }


    private void validateSuperUser(Long superUser, Long currentId) {
        if (superUser == null || superUser == 0L) {
            return;
        }
        if (currentId != null && currentId.equals(superUser)) {
            throw new BizException("error.plugin.system.parent-user-same");
        }
        SystemUser parent = userMapper.selectById(superUser);
        if (parent == null) {
            throw new BizException("error.plugin.system.parent-user-not-found");
        }
        if (currentId != null && isChildOf(parent, currentId)) {
            throw new BizException("error.plugin.system.parent-user-cannot-choose-child");
        }
    }

    private boolean isChildOf(SystemUser user, Long ancestorId) {
        Long parentId = user.getSuperUser();
        while (parentId != null && parentId > 0L) {
            if (parentId.equals(ancestorId)) {
                return true;
            }
            SystemUser parent = userMapper.selectById(parentId);
            if (parent == null) {
                return false;
            }
            parentId = parent.getSuperUser();
        }
        return false;
    }

    private String buildTreeNode(Long superUser, String code) {
        String currentNode = formatTreeCode(code) + TREE_NODE_SEPARATOR;
        if (superUser == null || superUser == 0L) {
            return currentNode;
        }
        SystemUser parent = requireById(superUser);
        return normalizeTreeNode(parent) + currentNode;
    }

    private String normalizeTreeNode(SystemUser user) {
        if (user == null) {
            return "";
        }
        if (StringUtils.hasText(user.getTreeNode())) {
            return user.getTreeNode().endsWith(TREE_NODE_SEPARATOR) ? user.getTreeNode() : user.getTreeNode() + TREE_NODE_SEPARATOR;
        }
        return buildTreeNode(user.getSuperUser(), user.getCode());
    }

    private String formatTreeCode(String code) {
        if (!StringUtils.hasText(code)) {
            throw new BizException("User code must not be blank");
        }
        String trimmed = code.trim();
        if (trimmed.contains(TREE_NODE_SEPARATOR)) {
            throw new BizException("User code must not contain dot");
        }
        return trimmed;
    }

    private void refreshChildTreeNodes(SystemUser parent) {
        List<SystemUser> children = userMapper.selectList(new LambdaQueryWrapper<SystemUser>()
            .eq(SystemUser::getSuperUser, parent.getId()));
        for (SystemUser child : children) {
            child.setTreeNode(normalizeTreeNode(parent) + formatTreeCode(child.getCode()) + TREE_NODE_SEPARATOR);
            userMapper.updateById(child);
            refreshUserCache(child);
            refreshChildTreeNodes(child);
        }
    }

    private void refreshUserCache(SystemUser user) {
        userCacheTask.cache(user);
        userCacheTask.cacheUserDetail(buildUserView(user));
    }

    private Map<Long, String> loadSuperUserNameMap(List<SystemUser> users) {
        Set<Long> superUserIds = new LinkedHashSet<Long>();
        for (SystemUser user : users) {
            Long superUser = user.getSuperUser();
            if (superUser != null && superUser > 0L) {
                superUserIds.add(superUser);
            }
        }
        if (superUserIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SystemUser> parents = userMapper.selectBatchIds(new ArrayList<Long>(superUserIds));
        Map<Long, String> superUserNameMap = new HashMap<Long, String>();
        for (SystemUser parent : parents) {
            superUserNameMap.put(parent.getId(), parent.getUsername());
        }
        return superUserNameMap;
    }

    private String resolveSuperUserName(Long superUser, Map<Long, String> superUserNameMap) {
        if (superUser == null || superUser == 0L) {
            return null;
        }
        return superUserNameMap.get(superUser);
    }

    private UserView buildUserView(SystemUser user) {
        List<UserView> views = buildUserViews(Collections.singletonList(user));
        return views.get(0);
    }

    private List<UserView> buildUserViews(List<SystemUser> users) {
        if (CollectionUtils.isEmpty(users)) {
            return Collections.emptyList();
        }

        List<Long> userIds = users.stream().map(SystemUser::getId).collect(Collectors.toList());
        Map<Long, List<SystemOrg>> userOrgMap = buildUserOrgMap(userIds);
        Map<Long, String> superUserNameMap = loadSuperUserNameMap(users);

        List<SystemUserPost> relations = userPostMapper.selectList(new LambdaQueryWrapper<SystemUserPost>()
            .in(SystemUserPost::getUserId, userIds)
            .orderByAsc(SystemUserPost::getId));
        Map<Long, List<Long>> userPostIdsMap = new HashMap<Long, List<Long>>();
        Set<Long> postIdSet = new LinkedHashSet<Long>();
        for (SystemUserPost relation : relations) {
            userPostIdsMap.computeIfAbsent(relation.getUserId(), key -> new ArrayList<Long>()).add(relation.getPostId());
            postIdSet.add(relation.getPostId());
        }

        Map<Long, String> postNameMap = new HashMap<Long, String>();
        if (!postIdSet.isEmpty()) {
            List<SystemPost> posts = postMapper.selectBatchIds(new ArrayList<Long>(postIdSet));
            for (SystemPost post : posts) {
                postNameMap.put(post.getId(), post.getName());
            }
        }

        List<UserView> views = new ArrayList<UserView>();
        for (SystemUser user : users) {
            List<SystemRole> roles = authorizationService.listRolesByUserId(user.getId());
            List<SystemOrg> boundOrgs = userOrgMap.get(user.getId());
            if (boundOrgs == null) {
                boundOrgs = Collections.emptyList();
            }
            List<Long> boundOrgIds = new ArrayList<Long>();
            List<String> boundOrgNames = new ArrayList<String>();
            for (SystemOrg org : boundOrgs) {
                boundOrgIds.add(org.getId());
                if (org.getName() != null && !org.getName().trim().isEmpty()) {
                    boundOrgNames.add(org.getName());
                }
            }

            List<Long> boundPostIds = userPostIdsMap.get(user.getId());
            if (boundPostIds == null) {
                boundPostIds = Collections.emptyList();
            }
            List<String> boundPostNames = new ArrayList<String>();
            for (Long postId : boundPostIds) {
                String postName = postNameMap.get(postId);
                if (postName != null && !postName.trim().isEmpty()) {
                    boundPostNames.add(postName);
                }
            }

            UserView view = new UserView();
            view.setId(user.getId());
            view.setCode(user.getCode());
            view.setSuperUser(user.getSuperUser() == null || user.getSuperUser() == 0L ? null : user.getSuperUser());
            view.setSuperUserName(resolveSuperUserName(user.getSuperUser(), superUserNameMap));
            view.setTreeNode(user.getTreeNode());
            view.setDataRoleId(user.getDataRoleId());
            view.setDataRoleName(dataRoleDomainService.getName(user.getDataRoleId()));
            view.setUsername(user.getUsername());
            view.setUserType(user.getUserType());
            view.setAccount(user.getAccount());
            view.setOrgId(boundOrgIds.isEmpty() ? null : boundOrgIds.get(0));
            view.setOrgName(boundOrgNames.isEmpty() ? null : boundOrgNames.get(0));
            view.setOrgIds(boundOrgIds);
            view.setOrgNames(boundOrgNames);
            view.setPostIds(new ArrayList<Long>(boundPostIds));
            view.setPostNames(boundPostNames);
            view.setStatus(user.getStatus());
            view.setPhone(user.getPhone());
            view.setEmail(user.getEmail());
            view.setAvatar(user.getAvatar());
            view.setWechatQrCode(user.getWechatQrCode());
            view.setTokenTtlMinutes(user.getTokenTtlMinutes());
            view.setCreateTime(user.getCreateTime());
            view.setRoleIds(roles.stream().map(SystemRole::getId).collect(Collectors.toList()));
            view.setRoleNames(roles.stream().map(SystemRole::getName).collect(Collectors.toList()));
            views.add(view);
        }
        return views;
    }

    private void updatePassword(SystemUser user, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new BizException("error.plugin.system.password-required");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        userCacheTask.cache(user);
    }

    
    public String createPoster(String qrImgUrl, String name, String headUrl) {
        SystemDict byCode = dictCacheTask.getByCode(SHARE_POSTER_TYPE_CONTACT_TEACHER);
        List<CreatePosterDataReq> createPosterDataReqs = new ArrayList<>();
        //背景
        createPosterDataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_BACKGROUND, byCode.getValue(),
                0,
                0,
                315,
                509,
                null));
        //头像
        createPosterDataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_IMAGE,
                headUrl,
                0,
                0,
                315,
                316,
                null));
        //姓名
        createPosterDataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_TEXT,
                name,
                175,
                337,
                null,
                null,
                new CreatePosterTextInfoReq(PosterUtil.PING_FANG_BOLD_BOLD,"#000000",18)));
        //二维码图片
        createPosterDataReqs.add(new CreatePosterDataReq(
                PosterCommonConstant.POSTER_TYPE_IMAGE,
                qrImgUrl,
                13,
                328,
                150,
                150,
                null));
        CreatePosterResp createPosterResp = PosterUtil.createPoster(new CreatePosterReq(315, 509, createPosterDataReqs));
        Base64FileUploadRequest base64FileUploadRequest = new Base64FileUploadRequest();
        base64FileUploadRequest.setBase64(createPosterResp.getBase64());
        base64FileUploadRequest.setOriginalName(createPosterResp.getFileName());
        FileUploadView fileUploadView = fileStorageDomainService.uploadCommonBase64(base64FileUploadRequest);
        return fileUploadView.getUrl();
    }

    @Override
    public String syncUser(SyncUserRequest request) {
        validateOrgIds(request.getOrgIds());
        SystemUser user;
        if(StringUtils.hasText(request.getUserCode())) {
            //修改
            user = userMapper.selectOne(new LambdaQueryWrapper<SystemUser>()
                    .eq(SystemUser::getCode, request.getUserCode())
                    .last("limit 1"));
            user.setUpdateTime(LocalDateTime.now());
        } else {
            //新增
            LambdaQueryWrapper<SystemUser> query = new LambdaQueryWrapper<SystemUser>()
                    .eq(SystemUser::getPhone, request.getPhone());

            SystemUser existsUser = userMapper.selectOne(query.last("limit 1"));
            if(Objects.nonNull(existsUser)) {
                user = existsUser;
                user.setUpdateTime(LocalDateTime.now());
                request.setUserCode(user.getCode());
            } else {
                user = new SystemUser();
                user.setCode(CodeGenerator.TEACHER_USER.getSeqShortCode());
            }
        }

        validatePhoneUnique(request.getPhone(), user.getId());

        user.setUsername(request.getName());
        user.setUserType("teacher");
        user.setAccount(request.getCode());
        user.setTreeNode(buildTreeNode(user.getSuperUser(), user.getCode()));
        user.setStatus(GlobalConstant.Number.ONE_INT);
        user.setPhone(request.getPhone());
        user.setAvatar(request.getAvatar());
        if (!StringUtils.hasText(request.getUserCode())) {
            user.setPasswordHash(passwordEncoder.encode(request.getPhone().trim()));
        }
        if(StringUtils.hasText(request.getUserCode())) {
            userMapper.updateById(user);
        } else {
            userMapper.insert(user);
        }

        bindUserOrgs(user.getId(), request.getOrgIds());
        UserView view = getView(user.getId());
        userCacheTask.cache(user);
        return view.getCode();
    }

    @Override
    @Transactional
    public void updateUserStatus(String userCode, Integer status) {
        SystemUser user = userCacheTask.getByCode(userCode);
        if(Objects.nonNull(user)) {
            updateStatus(user.getId(), status);
        }
    }

    @Override
    public void delUser(String userCode) {
        LambdaUpdateWrapper<SystemUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SystemUser::getCode, userCode)
                .set(SystemUser::getDeleted, GlobalConstant.Number.ONE_INT)
                .set(SystemUser::getUpdateTime, LocalDateTime.now());
        userMapper.update(updateWrapper);
    }
}
