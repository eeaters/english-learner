package com.englishlearner.support.feedback;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.support.feedback.dto.FeedbackReplyRequest;
import com.englishlearner.support.feedback.dto.FeedbackRequest;
import com.englishlearner.support.feedback.dto.FeedbackResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {
    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ApiResponse<FeedbackResponse> submit(@Valid @RequestBody FeedbackRequest request, Principal principal) {
        Feedback feedback = feedbackService.submit(principal.getName(), request);
        return ApiResponse.success(toResponse(feedback));
    }

    @GetMapping
    public ApiResponse<List<FeedbackResponse>> list(Principal principal) {
        List<FeedbackResponse> items = feedbackService.list(principal.getName()).stream()
            .map(this::toResponse)
            .toList();
        return ApiResponse.success(items);
    }

    @GetMapping("/{id}")
    public ApiResponse<FeedbackResponse> detail(@PathVariable("id") String id, Principal principal) {
        Feedback feedback = feedbackService.detail(id, principal.getName());
        return ApiResponse.success(toResponse(feedback));
    }

    @PostMapping("/{id}/reply")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<FeedbackResponse> reply(@PathVariable("id") String id, @Valid @RequestBody FeedbackReplyRequest request) {
        Feedback feedback = feedbackService.reply(id, request.reply());
        return ApiResponse.success(toResponse(feedback));
    }

    private FeedbackResponse toResponse(Feedback feedback) {
        return new FeedbackResponse(
            feedback.getId(),
            feedback.getTitle(),
            feedback.getType(),
            feedback.getContent(),
            feedback.getStatus(),
            feedback.getNotebookId(),
            feedback.getReply(),
            feedback.getCreatedAt()
        );
    }
}
