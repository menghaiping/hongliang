package com.yoao.plugin.system.controller;

import com.yoao.boot.auth.annotation.AuthSystem;
import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.common.IdRequest;
import com.yoao.boot.common.PageResult;
import com.yoao.plugin.system.dto.PostPageRequest;
import com.yoao.plugin.system.dto.PostSaveRequest;
import com.yoao.plugin.system.dto.PostTreeQueryRequest;
import com.yoao.plugin.system.dto.StatusUpdateRequest;
import com.yoao.plugin.system.service.PostDomainService;
import com.yoao.plugin.system.vo.PostListView;
import com.yoao.plugin.system.vo.PostTreeNode;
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
@RequestMapping("/api/system/posts")
@AuthSystem
public class PostController {

    @Autowired
    private PostDomainService postDomainService;

    @GetMapping
    @Operation(summary = "分页查询岗位")
    public ApiResponse<PageResult<PostListView>> page(@Valid PostPageRequest request) {
        return ApiResponse.ok(postDomainService.pagePosts(
            request.getPageNum(),
            request.getPageSize(),
            request.getStatus(),
            request.getName()
        ));
    }

    @GetMapping("/tree")
    @Operation(summary = "查询岗位树")
    public ApiResponse<List<PostTreeNode>> tree(@Valid PostTreeQueryRequest request) {
        return ApiResponse.ok(postDomainService.listTree(request.getStatus(), request.getName()));
    }

    @PostMapping
    @Operation(summary = "新增岗位")
    public ApiResponse<Object> create(@Valid @RequestBody PostSaveRequest request) {
        return ApiResponse.ok(postDomainService.create(request));
    }

    @PutMapping
    @Operation(summary = "修改岗位")
    public ApiResponse<Object> update(@Valid @RequestBody PostSaveRequest request) {
        return ApiResponse.ok(postDomainService.update(request.getId(), request));
    }

    @PutMapping("/status")
    @Operation(summary = "修改岗位状态")
    public ApiResponse<Void> updateStatus(@Valid @RequestBody StatusUpdateRequest request) {
        postDomainService.updateStatus(request.getId(), request.getStatus());
        return ApiResponse.ok("updated", null);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除岗位")
    public ApiResponse<Void> delete(@Valid @RequestBody IdRequest request) {
        postDomainService.delete(request.getId());
        return ApiResponse.ok("deleted", null);
    }
}
