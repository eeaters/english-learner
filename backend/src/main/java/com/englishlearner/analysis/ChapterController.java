package com.englishlearner.analysis;

import com.englishlearner.analysis.dto.ChapterDetailResponse;
import com.englishlearner.analysis.dto.ChapterSummaryResponse;
import com.englishlearner.analysis.dto.QuizResponse;
import com.englishlearner.analysis.dto.SentenceResponse;
import com.englishlearner.analysis.model.Chapter;
import com.englishlearner.analysis.model.QuizQuestion;
import com.englishlearner.analysis.model.StudySentence;
import com.englishlearner.common.dto.ApiResponse;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChapterController {
    private final AnalysisService analysisService;

    public ChapterController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/notebooks/{notebookId}/chapters")
    public ApiResponse<List<ChapterSummaryResponse>> chapters(@PathVariable("notebookId") String notebookId, Principal principal) {
        List<ChapterSummaryResponse> chapters = analysisService.chapters(notebookId, principal.getName()).stream()
            .map(this::toSummary)
            .toList();
        return ApiResponse.success(chapters);
    }

    @GetMapping("/chapters/{chapterId}")
    public ApiResponse<ChapterDetailResponse> chapter(@PathVariable("chapterId") String chapterId, Principal principal) {
        Chapter chapter = analysisService.chapter(chapterId, principal.getName());
        List<SentenceResponse> sentences = analysisService.sentences(chapterId).stream()
            .map(this::toSentence)
            .toList();
        List<QuizResponse> quizzes = analysisService.quizzes(chapterId).stream()
            .map(this::toQuiz)
            .toList();
        ChapterDetailResponse response = new ChapterDetailResponse(
            chapter.getId(),
            chapter.getTitle(),
            chapter.getSummary(),
            sentences,
            quizzes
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
