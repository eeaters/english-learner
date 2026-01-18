package com.englishlearner.notebook;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.common.dto.PageResponse;
import com.englishlearner.notebook.dto.CloneNotebookRequest;
import com.englishlearner.notebook.dto.PublicNotebookDetailResponse;
import com.englishlearner.notebook.dto.PublicNotebookSummaryResponse;
import com.englishlearner.notebook.mapper.NotebookMapper;
import java.security.Principal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notebooks/public")
public class PublicNotebookController {
    private final PublicNotebookQueryService queryService;
    private final NotebookRepository repository;
    private final NotebookService notebookService;
    private final NotebookMapper notebookMapper;

    public PublicNotebookController(PublicNotebookQueryService queryService,
                                    NotebookRepository repository,
                                    NotebookService notebookService,
                                    NotebookMapper notebookMapper) {
        this.queryService = queryService;
        this.repository = repository;
        this.notebookService = notebookService;
        this.notebookMapper = notebookMapper;
    }

    @GetMapping("/featured")
    public ApiResponse<List<PublicNotebookSummaryResponse>> featured(
        @RequestParam(name = "limit", defaultValue = "4") int limit
    ) {
        List<PublicNotebookSummaryResponse> items = queryService.featured(limit).stream()
            .map(notebookMapper::toPublicSummary)
            .toList();
        return ApiResponse.success(items);
    }

    @GetMapping
    public ApiResponse<PageResponse<PublicNotebookSummaryResponse>> list(
        @RequestParam(name = "page", defaultValue = "1") int page,
        @RequestParam(name = "size", defaultValue = "12") int size,
        @RequestParam(name = "keyword", required = false) String keyword,
        @RequestParam(name = "category", required = false) String category,
        @RequestParam(name = "difficulty", required = false) Integer difficulty,
        @RequestParam(name = "sort", defaultValue = "latest") String sort
    ) {
        Sort sortSpec = switch (sort) {
            case "hot" -> Sort.by(Sort.Order.desc("hotScore"));
            case "mostCloned" -> Sort.by(Sort.Order.desc("cloneCount"));
            case "highestRated" -> Sort.by(Sort.Order.desc("averageRating"));
            default -> Sort.by(Sort.Order.desc("createdAt"));
        };
        PageRequest pageable = PageRequest.of(Math.max(page - 1, 0), size);
        Page<Notebook> result = queryService.search(keyword, category, difficulty, pageable, sortSpec);
        List<PublicNotebookSummaryResponse> items = result.getContent().stream()
            .map(notebookMapper::toPublicSummary)
            .toList();
        PageResponse<PublicNotebookSummaryResponse> response = PageResponse.of(result.getTotalElements(), page, size, items);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}")
    public ApiResponse<PublicNotebookDetailResponse> detail(@PathVariable("id") String id, Principal principal) {
        Notebook notebook = repository.findByIdAndIsPublicTrueAndPublicApprovedTrue(id)
            .orElseThrow(() -> new com.englishlearner.common.exception.BusinessException(
                com.englishlearner.common.exception.ErrorCode.NOT_FOUND, "公开笔记本不存在"));
        PublicNotebookDetailResponse base = notebookMapper.toPublicDetail(notebook);
        boolean isOwner = principal != null && principal.getName().equals(notebook.getOwner());
        PublicNotebookDetailResponse response = new PublicNotebookDetailResponse(
            base.id(),
            base.title(),
            base.description(),
            base.coverImageUrl(),
            base.owner(),
            base.difficultyLevel(),
            base.categories(),
            base.tags(),
            base.viewCount(),
            base.cloneCount(),
            base.likeCount(),
            base.favoriteCount(),
            base.averageRating(),
            base.ratingCount(),
            base.chapterCount(),
            base.hotScore(),
            base.isPublic(),
            base.createdAt(),
            isOwner,
            base.isCloned(),
            base.isLiked(),
            base.isFavorited(),
            base.userRating()
        );
        return ApiResponse.success(response);
    }

    @PostMapping("/{id}/clone")
    public ApiResponse<PublicNotebookDetailResponse> clone(@PathVariable("id") String id,
                                                           @RequestBody(required = false) CloneNotebookRequest request,
                                                           Principal principal) {
        if (principal == null) {
            throw new com.englishlearner.common.exception.BusinessException(
                com.englishlearner.common.exception.ErrorCode.UNAUTHORIZED, "请先登录");
        }
        String newTitle = request == null ? null : request.newTitle();
        Notebook cloned = notebookService.clonePublicNotebook(id, principal.getName(), newTitle);
        return ApiResponse.created("克隆成功", notebookMapper.toPublicDetail(cloned));
    }
}
