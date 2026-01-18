package com.englishlearner.analysis;

import com.englishlearner.analysis.dto.AnalysisProgressResponse;
import com.englishlearner.analysis.dto.AnalysisResultResponse;
import com.englishlearner.analysis.dto.ChapterDetailResponse;
import com.englishlearner.analysis.dto.ChapterSummaryResponse;
import com.englishlearner.analysis.dto.QuizResponse;
import com.englishlearner.analysis.dto.SentenceResponse;
import com.englishlearner.analysis.dto.SubmitAnalysisRequest;
import com.englishlearner.analysis.dto.SubmitAnalysisResponse;
import com.englishlearner.analysis.model.AnalysisResult;
import com.englishlearner.analysis.model.AnalysisTask;
import com.englishlearner.analysis.model.Chapter;
import com.englishlearner.analysis.model.QuizQuestion;
import com.englishlearner.analysis.model.StudySentence;
import com.englishlearner.common.dto.ApiResponse;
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
@RequestMapping("/api/analysis")
public class AnalysisController {
    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/submit")
    public ApiResponse<SubmitAnalysisResponse> submit(@Valid @RequestBody SubmitAnalysisRequest request, Principal principal) {
        AnalysisTask task = analysisService.submit(request.notebookId(), principal.getName());
        SubmitAnalysisResponse response = new SubmitAnalysisResponse(task.getId(), task.getStatus(), 0);
        return ApiResponse.success(response);
    }

    @GetMapping("/{taskId}/progress")
    public ApiResponse<AnalysisProgressResponse> progress(@PathVariable("taskId") String taskId, Principal principal) {
        AnalysisTask task = analysisService.progress(taskId, principal.getName());
        AnalysisProgressResponse response = new AnalysisProgressResponse(
            task.getId(),
            task.getStatus(),
            task.getProgress(),
            task.getCurrentStep(),
            task.getStartedAt()
        );
        return ApiResponse.success(response);
    }

    @GetMapping("/{taskId}/result")
    public ApiResponse<AnalysisResultResponse> result(@PathVariable("taskId") String taskId, Principal principal) {
        AnalysisResult result = analysisService.result(taskId, principal.getName());
        AnalysisTask task = analysisService.progress(taskId, principal.getName());
        List<ChapterSummaryResponse> chapters = analysisService.chapters(task.getNotebookId(), principal.getName()).stream()
            .map(this::toSummary)
            .toList();
        AnalysisResultResponse response = new AnalysisResultResponse(
            result.getSummary(),
            result.getKeyTopics(),
            result.getDifficultyLevel(),
            chapters
        );
        return ApiResponse.success(response);
    }

    private ChapterSummaryResponse toSummary(Chapter chapter) {
        return new ChapterSummaryResponse(
            chapter.getId(),
            chapter.getOrder(),
            chapter.getTitle(),
            chapter.getSummary(),
            chapter.getSentenceCount(),
            chapter.getQuizCount(),
            chapter.getDifficultyLevel(),
            chapter.isCompleted()
        );
    }

    private SentenceResponse toSentence(StudySentence sentence) {
        return new SentenceResponse(
            sentence.getSentenceEn(),
            sentence.getSentenceCn(),
            sentence.getDifficulty(),
            sentence.getVocabulary()
        );
    }

    private QuizResponse toQuiz(QuizQuestion quiz) {
        return new QuizResponse(quiz.getQuestion(), quiz.getAnswer());
    }
}
