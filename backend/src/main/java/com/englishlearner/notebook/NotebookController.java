package com.englishlearner.notebook;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.common.dto.PageResponse;
import com.englishlearner.notebook.dto.CreateNotebookRequest;
import com.englishlearner.notebook.dto.CloneNotebookRequest;
import com.englishlearner.notebook.dto.NotebookDetailResponse;
import com.englishlearner.notebook.dto.NotebookSummaryResponse;
import com.englishlearner.notebook.dto.UpdateNotebookRequest;
import com.englishlearner.notebook.mapper.NotebookMapper;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/notebooks")
public class NotebookController {
    private final NotebookService notebookService;
    private final NotebookQueryService notebookQueryService;
    private final NotebookMapper notebookMapper;

    public NotebookController(NotebookService notebookService,
                              NotebookQueryService notebookQueryService,
                              NotebookMapper notebookMapper) {
        this.notebookService = notebookService;
        this.notebookQueryService = notebookQueryService;
        this.notebookMapper = notebookMapper;
    }

    @GetMapping
    public ApiResponse<PageResponse<NotebookSummaryResponse>> list(
        @RequestParam(name = "page", defaultValue = "1") int page,
        @RequestParam(name = "size", defaultValue = "10") int size,
        @RequestParam(name = "keyword", required = false) String keyword,
        @RequestParam(name = "tag", required = false) String tag,
        @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
        @RequestParam(name = "sortOrder", defaultValue = "desc") String sortOrder,
        Principal principal
    ) {
        Sort sort = "asc".equalsIgnoreCase(sortOrder)
            ? Sort.by(sortBy).ascending()
            : Sort.by(sortBy).descending();
        PageRequest pageable = PageRequest.of(Math.max(page - 1, 0), size, sort);
        Page<Notebook> result = notebookQueryService.searchOwned(principal.getName(), keyword, tag, pageable);
        var items = result.getContent().stream()
            .map(notebookMapper::toSummary)
            .toList();
        PageResponse<NotebookSummaryResponse> response = PageResponse.of(result.getTotalElements(), page, size, items);
        return ApiResponse.success(response);
    }

    @PostMapping
    public ApiResponse<NotebookDetailResponse> create(@Valid @RequestBody CreateNotebookRequest request, Principal principal) {
        Notebook created = notebookService.create(principal.getName(), request);
        return ApiResponse.created("笔记本创建成功", notebookMapper.toDetail(created));
    }

    @GetMapping("/{id}")
    public ApiResponse<NotebookDetailResponse> detail(@PathVariable("id") String id, Principal principal) {
        Notebook notebook = notebookService.getOwned(id, principal.getName());
        return ApiResponse.success(notebookMapper.toDetail(notebook));
    }

    @PutMapping("/{id}")
    public ApiResponse<NotebookDetailResponse> update(@PathVariable("id") String id,
                                                      @Valid @RequestBody UpdateNotebookRequest request,
                                                      Principal principal) {
        Notebook notebook = notebookService.update(id, principal.getName(), request);
        return ApiResponse.success(notebookMapper.toDetail(notebook));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") String id, Principal principal) {
        notebookService.delete(id, principal.getName());
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/upload")
    public ApiResponse<NotebookDetailResponse> upload(@PathVariable("id") String id,
                                                      @RequestPart("file") MultipartFile file,
                                                      Principal principal) {
        Notebook notebook = notebookService.uploadFile(id, principal.getName(), file);
        return ApiResponse.success(notebookMapper.toDetail(notebook));
    }

    @PostMapping("/{id}/clone")
    public ApiResponse<NotebookDetailResponse> clone(@PathVariable("id") String id,
                                                     @RequestBody(required = false) CloneNotebookRequest request,
                                                     Principal principal) {
        String newTitle = request == null ? null : request.newTitle();
        Notebook notebook = notebookService.cloneNotebook(id, principal.getName(), newTitle);
        return ApiResponse.created("克隆成功", notebookMapper.toDetail(notebook));
    }
}
