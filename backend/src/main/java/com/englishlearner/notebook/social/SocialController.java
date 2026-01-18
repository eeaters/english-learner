package com.englishlearner.notebook.social;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.notebook.Notebook;
import com.englishlearner.notebook.dto.FavoriteResponse;
import com.englishlearner.notebook.dto.LikeResponse;
import com.englishlearner.notebook.dto.PublicNotebookSummaryResponse;
import com.englishlearner.notebook.dto.RateNotebookRequest;
import com.englishlearner.notebook.dto.RatingResponse;
import com.englishlearner.notebook.dto.ViewResponse;
import com.englishlearner.notebook.mapper.NotebookMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notebooks")
public class SocialController {
    private final SocialService socialService;
    private final NotebookMapper notebookMapper;

    public SocialController(SocialService socialService, NotebookMapper notebookMapper) {
        this.socialService = socialService;
        this.notebookMapper = notebookMapper;
    }

    @PostMapping("/{id}/like")
    public ApiResponse<LikeResponse> like(@PathVariable("id") String id, Principal principal) {
        Notebook notebook = socialService.like(id, principal.getName());
        LikeResponse response = new LikeResponse(id, notebook.getLikeCount(), true, notebook.getHotScore());
        return ApiResponse.success(response);
    }

    @PostMapping("/{id}/favorite")
    public ApiResponse<FavoriteResponse> favorite(@PathVariable("id") String id, Principal principal) {
        Notebook notebook = socialService.favorite(id, principal.getName());
        FavoriteResponse response = new FavoriteResponse(id, notebook.getFavoriteCount(), true, notebook.getHotScore());
        return ApiResponse.success(response);
    }

    @PostMapping("/{id}/rating")
    public ApiResponse<RatingResponse> rating(@PathVariable("id") String id,
                                              @Valid @RequestBody RateNotebookRequest request,
                                              Principal principal) {
        Notebook notebook = socialService.rate(id, principal.getName(), request.rating(), request.comment());
        RatingResponse response = new RatingResponse(id, notebook.getAverageRating(), notebook.getRatingCount(), request.rating());
        return ApiResponse.success(response);
    }

    @PostMapping("/{id}/view")
    public ApiResponse<ViewResponse> view(@PathVariable("id") String id, HttpServletRequest request, Principal principal) {
        String viewer = principal != null ? principal.getName() : request.getRemoteAddr();
        Notebook notebook = socialService.view(id, viewer);
        return ApiResponse.success(new ViewResponse(notebook.getViewCount()));
    }

    @GetMapping("/public/hot")
    public ApiResponse<List<PublicNotebookSummaryResponse>> hot(
        @RequestParam(name = "limit", defaultValue = "20") int limit
    ) {
        List<PublicNotebookSummaryResponse> items = socialService.hotList(limit).stream()
            .map(notebookMapper::toPublicSummary)
            .toList();
        return ApiResponse.success(items);
    }
}
