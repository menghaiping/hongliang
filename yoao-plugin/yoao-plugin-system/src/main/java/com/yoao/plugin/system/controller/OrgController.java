package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.web.BaseController;
import com.yoao.plugin.system.dto.OrgPageRequest;
import com.yoao.plugin.system.dto.OrgSaveRequest;
import com.yoao.plugin.system.dto.OrgTreeQueryRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.service.OrgDomainService;
import com.yoao.plugin.system.vo.OrgListView;
import com.yoao.plugin.system.vo.OrgSelectView;
import com.yoao.plugin.system.vo.OrgTreeNode;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/orgs")
@AuthSystem
public class OrgController extends BaseController {

    @Autowired
    private OrgDomainService orgDomainService;

    @GetMapping
    @Operation(summary = "分页查询组织")
    public ApiResponse<PageResult<OrgListView>> page(@Valid OrgPageRequest request) {
        return ApiResponse.ok(orgDomainService.pageOrgs(
            request.getPageNum(),
            request.getPageSize(),
            request.getStatus(),
            request.getName()
        ));
    }

    @GetMapping("/tree")
    @Operation(summary = "查询组织树")
    public ApiResponse<List<OrgTreeNode>> tree(@Valid OrgTreeQueryRequest request) {
        return ApiResponse.ok(orgDomainService.listTree(request.getStatus(), request.getName()));
    }

    @GetMapping("/current/tree")
    @Operation(summary = "查询当前登录人组织树")
    public ApiResponse<List<OrgTreeNode>> currentUserTree(@Valid OrgTreeQueryRequest request) {
        return ApiResponse.ok(orgDomainService.listTreeByUser(getCurrentAdminUserId(), request.getStatus(), request.getName()));
    }
    @GetMapping("/current/campuses")
    @Operation(summary = "查询当前登录人可用校区")
    public ApiResponse<List<OrgSelectView>> currentUserCampuses(@Valid OrgTreeQueryRequest request) {
        return ApiResponse.ok(orgDomainService.listCampusSelectByUser(
            getCurrentAdminUserId(), request.getStatus(), request.getName()));
    }
    @PostMapping
    @Operation(summary = "新增组织")
    public ApiResponse<Object> create(@Valid @RequestBody OrgSaveRequest request) {
        return ApiResponse.ok(orgDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改组织")
    public ApiResponse<Object> update(@Valid @RequestBody OrgSaveRequest request) {
        return ApiResponse.ok(orgDomainService.update(request.getId(), request));
    }

    @PutMapping("/status")
    @Operation(summary = "修改组织状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        orgDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除组织")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        orgDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/treeAll")
    @Operation(summary = "查询组织树")
    @AuthSystem(system = AuthSystemType.MOBILE)
    public ApiResponse<List<OrgTreeNode>> treeAll(@Valid OrgTreeQueryRequest request) {
        return ApiResponse.ok(orgDomainService.listTree(request.getStatus(), request.getName()));
    }
    @GetMapping("/getAllCampuses")
    @Operation(summary = "查询所有校区")
    @AuthSystem(system = AuthSystemType.MOBILE)
    public ApiResponse<List<OrgSelectView>> getAllCampuses(@Valid OrgTreeQueryRequest request) {
        return ApiResponse.ok(orgDomainService.getAllCampuses(request.getStatus(), request.getName()));
    }
}




