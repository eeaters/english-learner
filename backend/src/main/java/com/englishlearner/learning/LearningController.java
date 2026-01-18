package com.englishlearner.learning;

import com.englishlearner.common.dto.ApiResponse;
import com.englishlearner.learning.dto.CheckAnswerRequest;
import com.englishlearner.learning.dto.CheckAnswerResponse;
import com.englishlearner.learning.dto.LearningProgressResponse;
import com.englishlearner.learning.dto.StartLearningResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/learning")
public class LearningController {
    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/{notebookId}/start")
    public ApiResponse<StartLearningResponse> start(
        @PathVariable("notebookId") String notebookId,
        @RequestParam(name = "mode") String mode,
        @RequestParam(name = "chapter", required = false) String chapter,
        @RequestParam(name = "difficulty", required = false) Integer difficulty,
        @RequestParam(name = "count", required = false) Integer count,
        Principal principal
    ) {
        StartLearningResponse response = learningService.start(
            notebookId,
            principal.getName(),
            mode,
            chapter,
            difficulty,
            count
        );
        return ApiResponse.success(response);
    }

    @PostMapping("/{sessionId}/check")
    public ApiResponse<CheckAnswerResponse> check(@PathVariable("sessionId") String sessionId,
                                                  @Valid @RequestBody CheckAnswerRequest request,
                                                  Principal principal) {
        CheckAnswerResponse response = learningService.checkAnswer(sessionId, principal.getName(), request);
        return ApiResponse.success(response);
    }

    @GetMapping("/{notebookId}/progress")
    public ApiResponse<LearningProgressResponse> progress(@PathVariable("notebookId") String notebookId, Principal principal) {
        LearningProgressResponse response = learningService.progress(notebookId, principal.getName());
        return ApiResponse.success(response);
    }

    @PostMapping("/{sessionId}/complete")
    public ApiResponse<LearningProgressResponse> complete(@PathVariable("sessionId") String sessionId, Principal principal) {
        LearningProgressResponse response = learningService.complete(sessionId, principal.getName());
        return ApiResponse.success(response);
    }
}
