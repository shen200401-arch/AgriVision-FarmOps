package com.lxy.agrivision.knowledge.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticlePageQuery;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticlePublishStatusRequest;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticleSaveRequest;
import com.lxy.agrivision.knowledge.service.KnowledgeArticleService;
import com.lxy.agrivision.knowledge.vo.KnowledgeArticleOptionsVO;
import com.lxy.agrivision.knowledge.vo.KnowledgeArticleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "病害知识库管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/knowledge/articles")
@RequiredArgsConstructor
public class KnowledgeArticleController {

    private final KnowledgeArticleService knowledgeArticleService;

    @Operation(summary = "分页查询知识库文章")
    @PreAuthorize("hasAuthority('knowledge:article:list')")
    @GetMapping("/page")
    public Result<PageResult<KnowledgeArticleVO>> page(@Valid KnowledgeArticlePageQuery query) {
        return Result.success(knowledgeArticleService.page(query));
    }

    @Operation(summary = "查询知识库文章详情")
    @PreAuthorize("hasAuthority('knowledge:article:list')")
    @GetMapping("/{id}")
    public Result<KnowledgeArticleVO> detail(@PathVariable Long id) {
        return Result.success(knowledgeArticleService.getDetail(id));
    }

    @Operation(summary = "查询知识库表单选项")
    @PreAuthorize("hasAuthority('knowledge:article:list')")
    @GetMapping("/options")
    public Result<KnowledgeArticleOptionsVO> options() {
        return Result.success(knowledgeArticleService.options());
    }

    @Operation(summary = "新增知识库文章")
    @OperationLogRecord(module = "病害知识库管理", operation = "新增知识库文章")
    @PreAuthorize("hasAuthority('knowledge:article:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody KnowledgeArticleSaveRequest request) {
        return Result.success(knowledgeArticleService.create(request));
    }

    @Operation(summary = "修改知识库文章")
    @OperationLogRecord(module = "病害知识库管理", operation = "修改知识库文章")
    @PreAuthorize("hasAuthority('knowledge:article:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody KnowledgeArticleSaveRequest request) {
        knowledgeArticleService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除知识库文章")
    @OperationLogRecord(module = "病害知识库管理", operation = "删除知识库文章")
    @PreAuthorize("hasAuthority('knowledge:article:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        knowledgeArticleService.delete(id);
        return Result.success();
    }

    @Operation(summary = "修改知识库文章发布状态")
    @OperationLogRecord(module = "病害知识库管理", operation = "修改知识库文章发布状态")
    @PreAuthorize("hasAuthority('knowledge:article:publish')")
    @PutMapping("/{id}/publish-status")
    public Result<Void> updatePublishStatus(@PathVariable Long id,
                                            @Valid @RequestBody KnowledgeArticlePublishStatusRequest request) {
        knowledgeArticleService.updatePublishStatus(id, request);
        return Result.success();
    }
}
