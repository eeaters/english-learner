package com.englishlearner.support.moderation;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.common.dto.PageResponse;
import com.englishlearner.notebook.Notebook;
import com.englishlearner.notebook.NotebookService;
import com.englishlearner.notebook.dto.NotebookDetailResponse;
import com.englishlearner.notebook.dto.NotebookSummaryResponse;
import com.englishlearner.notebook.mapper.NotebookMapper;
import com.englishlearner.support.moderation.dto.ModerationDecisionRequest;
import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/moderation")
public class ModerationController {
    private final NotebookService notebookService;
    private final NotebookMapper notebookMapper;

    public ModerationController(NotebookService notebookService, NotebookMapper notebookMapper) {
        this.notebookService = notebookService;
        this.notebookMapper = notebookMapper;
    }

    @DeleteMapping("/notebooks/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteNotebook(@PathVariable("id") String id) {
        notebookService.adminDelete(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/notebooks/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<NotebookSummaryResponse>> pending(
        @RequestParam(name = "page", defaultValue = "1") int page,
        @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        PageRequest pageable = PageRequest.of(Math.max(page - 1, 0), size);
        Page<Notebook> result = notebookService.listPendingPublic(pageable);
        var items = result.getContent().stream()
            .map(notebookMapper::toSummary)
            .toList();
        return ApiResponse.success(PageResponse.of(result.getTotalElements(), page, size, items));
    }

    @PostMapping("/notebooks/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<NotebookDetailResponse> approve(@PathVariable("id") String id,
                                                       @RequestBody(required = false) ModerationDecisionRequest request,
                                                       Principal principal) {
        String note = request == null ? null : request.note();
        Notebook notebook = notebookService.approvePublic(id, principal.getName(), note);
        return ApiResponse.success(notebookMapper.toDetail(notebook));
    }

    @PostMapping("/notebooks/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<NotebookDetailResponse> reject(@PathVariable("id") String id,
                                                      @RequestBody(required = false) ModerationDecisionRequest request,
                                                      Principal principal) {
        String note = request == null ? null : request.note();
        Notebook notebook = notebookService.rejectPublic(id, principal.getName(), note);
        return ApiResponse.success(notebookMapper.toDetail(notebook));
    }
}
