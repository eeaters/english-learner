package com.englishlearner.learning;

import com.englishlearner.analysis.model.Chapter;
import com.englishlearner.analysis.model.ChapterRepository;
import com.englishlearner.analysis.model.StudySentence;
import com.englishlearner.analysis.model.StudySentenceRepository;
import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import com.englishlearner.learning.dto.CheckAnswerRequest;
import com.englishlearner.learning.dto.CheckAnswerResponse;
import com.englishlearner.learning.dto.LearningProgressResponse;
import com.englishlearner.learning.dto.LearningQuestionResponse;
import com.englishlearner.learning.dto.StartLearningResponse;
import com.englishlearner.learning.model.LearningMode;
import com.englishlearner.learning.model.LearningProgress;
import com.englishlearner.learning.model.LearningProgressRepository;
import com.englishlearner.learning.model.LearningSession;
import com.englishlearner.learning.model.LearningSessionRepository;
import com.englishlearner.notebook.Notebook;
import com.englishlearner.notebook.NotebookRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class LearningService {
    private final ChapterRepository chapterRepository;
    private final StudySentenceRepository sentenceRepository;
    private final LearningSessionRepository sessionRepository;
    private final LearningProgressRepository progressRepository;
    private final NotebookRepository notebookRepository;

    public LearningService(ChapterRepository chapterRepository,
                           StudySentenceRepository sentenceRepository,
                           LearningSessionRepository sessionRepository,
                           LearningProgressRepository progressRepository,
                           NotebookRepository notebookRepository) {
        this.chapterRepository = chapterRepository;
        this.sentenceRepository = sentenceRepository;
        this.sessionRepository = sessionRepository;
        this.progressRepository = progressRepository;
        this.notebookRepository = notebookRepository;
    }

    public StartLearningResponse start(String notebookId, String username, String mode, String chapterId,
                                       Integer difficulty, Integer count) {
        Notebook notebook = notebookRepository.findById(notebookId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!username.equals(notebook.getOwner())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权学习该笔记本");
        }
        LearningMode learningMode = parseMode(mode);
        List<StudySentence> sentences = loadSentences(notebookId, chapterId, difficulty);
        if (sentences.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "未找到可学习内容");
        }

        int total = count == null ? 10 : count;
        total = Math.max(10, Math.min(20, total));

        Collections.shuffle(sentences);
        List<StudySentence> selected = sentences.stream().limit(total).toList();
        List<String> sentenceIds = selected.stream().map(StudySentence::getId).toList();

        LearningSession session = new LearningSession();
        session.setNotebookId(notebookId);
        session.setUsername(username);
        session.setMode(learningMode);
        session.setSentenceIds(sentenceIds);
        session.setTotalCount(selected.size());
        session.setCorrectCount(0);
        session.setCompleted(false);
        session.setStartedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        sessionRepository.save(session);

        List<LearningQuestionResponse> questions = selected.stream()
            .map(sentence -> toQuestion(sentence, learningMode))
            .toList();

        return new StartLearningResponse(session.getId(), learningMode, selected.size(), questions);
    }

    public CheckAnswerResponse checkAnswer(String sessionId, String username, CheckAnswerRequest request) {
        LearningSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "学习会话不存在"));
        if (!username.equals(session.getUsername())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该会话");
        }
        if (session.isCompleted()) {
            throw new BusinessException(ErrorCode.CONFLICT, "学习已完成");
        }
        StudySentence sentence = sentenceRepository.findById(request.sentenceId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "句子不存在"));

        boolean correct;
        String correctAnswer;
        if (session.getMode() == LearningMode.CN2EN) {
            correctAnswer = sentence.getSentenceEn();
            correct = matchCn2En(request.answer(), correctAnswer);
        } else {
            correctAnswer = firstWord(sentence.getSentenceEn());
            correct = correctAnswer.equals(request.answer());
        }

        if (correct) {
            session.setCorrectCount(session.getCorrectCount() + 1);
        }
        session.setUpdatedAt(LocalDateTime.now());
        sessionRepository.save(session);

        return new CheckAnswerResponse(correct, correctAnswer);
    }

    public LearningProgressResponse complete(String sessionId, String username) {
        LearningSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "学习会话不存在"));
        if (!username.equals(session.getUsername())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该会话");
        }
        session.setCompleted(true);
        session.setUpdatedAt(LocalDateTime.now());
        sessionRepository.save(session);

        LearningProgress progress = progressRepository.findByNotebookIdAndUsername(
            session.getNotebookId(), username).orElse(new LearningProgress());
        progress.setNotebookId(session.getNotebookId());
        progress.setUsername(username);
        progress.setCompletedSentences(progress.getCompletedSentences() + session.getTotalCount());
        progress.setTotalSessions(progress.getTotalSessions() + 1);
        double score = session.getTotalCount() == 0 ? 0.0 : ((double) session.getCorrectCount() / session.getTotalCount()) * 100.0;
        double avg = progress.getAverageScore();
        int sessions = progress.getTotalSessions();
        progress.setAverageScore(((avg * (sessions - 1)) + score) / sessions);
        long studySeconds = Duration.between(session.getStartedAt(), session.getUpdatedAt()).getSeconds();
        progress.setTotalStudySeconds(progress.getTotalStudySeconds() + Math.max(0, studySeconds));
        progress.setLastStudyAt(LocalDateTime.now());
        progressRepository.save(progress);

        return new LearningProgressResponse(
            progress.getCompletedSentences(),
            progress.getTotalSessions(),
            progress.getAverageScore(),
            progress.getTotalStudySeconds(),
            progress.getLastStudyAt()
        );
    }

    public LearningProgressResponse progress(String notebookId, String username) {
        LearningProgress progress = progressRepository.findByNotebookIdAndUsername(notebookId, username)
            .orElse(new LearningProgress());
        return new LearningProgressResponse(
            progress.getCompletedSentences(),
            progress.getTotalSessions(),
            progress.getAverageScore(),
            progress.getTotalStudySeconds(),
            progress.getLastStudyAt()
        );
    }

    private LearningMode parseMode(String mode) {
        if (mode == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "学习模式不能为空");
        }
        return switch (mode.toLowerCase(Locale.ROOT)) {
            case "cn2en" -> LearningMode.CN2EN;
            case "listening" -> LearningMode.LISTENING;
            default -> throw new BusinessException(ErrorCode.BAD_REQUEST, "不支持的学习模式");
        };
    }

    private List<StudySentence> loadSentences(String notebookId, String chapterId, Integer difficulty) {
        List<Chapter> chapters;
        if (chapterId != null && !chapterId.isBlank()) {
            Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "章节不存在"));
            chapters = List.of(chapter);
        } else {
            chapters = chapterRepository.findByNotebookIdOrderByOrderAsc(notebookId);
        }
        if (chapters.isEmpty()) {
            return List.of();
        }
        List<String> chapterIds = chapters.stream().map(Chapter::getId).toList();
        List<StudySentence> sentences = new ArrayList<>();
        for (String id : chapterIds) {
            sentences.addAll(sentenceRepository.findByChapterIdOrderByOrderAsc(id));
        }
        if (difficulty != null) {
            return sentences.stream().filter(item -> item.getDifficulty() == difficulty).toList();
        }
        return sentences;
    }

    private LearningQuestionResponse toQuestion(StudySentence sentence, LearningMode mode) {
        String cloze = mode == LearningMode.LISTENING ? toCloze(sentence.getSentenceEn()) : null;
        return new LearningQuestionResponse(sentence.getId(), sentence.getSentenceCn(), sentence.getSentenceEn(), cloze);
    }

    private boolean matchCn2En(String answer, String correct) {
        return normalize(answer).equals(normalize(correct));
    }

    private String normalize(String input) {
        if (input == null) {
            return "";
        }
        return input.replaceAll("[\\p{Punct}]", "");
    }

    private String toCloze(String sentence) {
        String first = firstWord(sentence);
        if (first.isBlank()) {
            return sentence;
        }
        return sentence.replaceFirst("\\b" + java.util.regex.Pattern.quote(first) + "\\b", "____");
    }

    private String firstWord(String sentence) {
        if (sentence == null) {
            return "";
        }
        String[] parts = sentence.trim().split("\\s+");
        return parts.length == 0 ? "" : parts[0];
    }
}
