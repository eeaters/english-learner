package com.englishlearner.analysis;

import com.englishlearner.analysis.model.AnalysisResult;
import com.englishlearner.analysis.model.AnalysisResultRepository;
import com.englishlearner.analysis.model.AnalysisStatus;
import com.englishlearner.analysis.model.AnalysisTask;
import com.englishlearner.analysis.model.AnalysisTaskRepository;
import com.englishlearner.analysis.model.Chapter;
import com.englishlearner.analysis.model.ChapterRepository;
import com.englishlearner.analysis.model.QuizQuestion;
import com.englishlearner.analysis.model.QuizQuestionRepository;
import com.englishlearner.analysis.model.StudySentence;
import com.englishlearner.analysis.model.StudySentenceRepository;
import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import com.englishlearner.notebook.Notebook;
import com.englishlearner.notebook.NotebookRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AnalysisService {
    private final AnalysisTaskRepository taskRepository;
    private final AnalysisResultRepository resultRepository;
    private final ChapterRepository chapterRepository;
    private final StudySentenceRepository sentenceRepository;
    private final QuizQuestionRepository quizRepository;
    private final NotebookRepository notebookRepository;

    public AnalysisService(AnalysisTaskRepository taskRepository,
                           AnalysisResultRepository resultRepository,
                           ChapterRepository chapterRepository,
                           StudySentenceRepository sentenceRepository,
                           QuizQuestionRepository quizRepository,
                           NotebookRepository notebookRepository) {
        this.taskRepository = taskRepository;
        this.resultRepository = resultRepository;
        this.chapterRepository = chapterRepository;
        this.sentenceRepository = sentenceRepository;
        this.quizRepository = quizRepository;
        this.notebookRepository = notebookRepository;
    }

    public AnalysisTask submit(String notebookId, String owner) {
        Notebook notebook = notebookRepository.findById(notebookId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!owner.equals(notebook.getOwner())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权分析该笔记本");
        }

        AnalysisTask task = new AnalysisTask();
        task.setNotebookId(notebookId);
        task.setStatus(AnalysisStatus.PROCESSING);
        task.setProgress(10);
        task.setCurrentStep("解析文件");
        task.setStartedAt(LocalDateTime.now());
        taskRepository.save(task);

        // Mock: 直接生成分析结果
        generateMockResult(task, notebook);
        return taskRepository.findById(task.getId()).orElse(task);
    }

    public AnalysisTask progress(String taskId, String owner) {
        AnalysisTask task = taskRepository.findById(taskId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "任务不存在"));
        Notebook notebook = notebookRepository.findById(task.getNotebookId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!owner.equals(notebook.getOwner())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该任务");
        }
        return task;
    }

    public AnalysisResult result(String taskId, String owner) {
        AnalysisTask task = taskRepository.findById(taskId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "任务不存在"));
        Notebook notebook = notebookRepository.findById(task.getNotebookId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!owner.equals(notebook.getOwner())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该任务");
        }
        return resultRepository.findByTaskId(taskId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "分析结果不存在"));
    }

    public List<Chapter> chapters(String notebookId, String owner) {
        Notebook notebook = notebookRepository.findById(notebookId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!owner.equals(notebook.getOwner())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该笔记本");
        }
        return chapterRepository.findByNotebookIdOrderByOrderAsc(notebookId);
    }

    public Chapter chapter(String chapterId, String owner) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "章节不存在"));
        Notebook notebook = notebookRepository.findById(chapter.getNotebookId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!owner.equals(notebook.getOwner())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该章节");
        }
        return chapter;
    }

    public List<StudySentence> sentences(String chapterId) {
        return sentenceRepository.findByChapterIdOrderByOrderAsc(chapterId);
    }

    public List<QuizQuestion> quizzes(String chapterId) {
        return quizRepository.findByChapterId(chapterId);
    }

    private void generateMockResult(AnalysisTask task, Notebook notebook) {
        AnalysisResult result = new AnalysisResult();
        result.setTaskId(task.getId());
        result.setSummary("这是一份示例分析结果");
        result.setKeyTopics(List.of("主题1", "主题2"));
        result.setDifficultyLevel(2);
        resultRepository.save(result);

        Chapter chapter = new Chapter();
        chapter.setNotebookId(task.getNotebookId());
        chapter.setOrder(1);
        chapter.setTitle("第一章");
        chapter.setSummary("章节摘要");
        chapter.setSentenceCount(2);
        chapter.setQuizCount(1);
        chapter.setDifficultyLevel(2);
        chapter.setCompleted(false);
        chapter.setCreatedAt(LocalDateTime.now());
        chapterRepository.save(chapter);

        StudySentence sentence1 = new StudySentence();
        sentence1.setChapterId(chapter.getId());
        sentence1.setSentenceEn("Learning English opens new doors.");
        sentence1.setSentenceCn("学习英语会打开新的大门。");
        sentence1.setDifficulty(2);
        sentence1.setVocabulary(List.of("learning", "opens", "doors"));
        sentence1.setOrder(1);

        StudySentence sentence2 = new StudySentence();
        sentence2.setChapterId(chapter.getId());
        sentence2.setSentenceEn("Practice makes perfect.");
        sentence2.setSentenceCn("熟能生巧。");
        sentence2.setDifficulty(1);
        sentence2.setVocabulary(List.of("practice", "perfect"));
        sentence2.setOrder(2);

        sentenceRepository.saveAll(List.of(sentence1, sentence2));

        QuizQuestion quiz = new QuizQuestion();
        quiz.setChapterId(chapter.getId());
        quiz.setQuestion("Learning a new language opens ____ to new cultures.");
        quiz.setAnswer("doors");
        quizRepository.save(quiz);

        notebook.setAnalyzed(true);
        notebook.setChapterCount(1);
        notebook.setSentenceCount(2);
        notebook.setQuizCount(1);
        notebook.setDifficultyLevel(2);
        notebook.setUpdatedAt(LocalDateTime.now());
        notebookRepository.save(notebook);

        task.setStatus(AnalysisStatus.COMPLETED);
        task.setProgress(100);
        task.setCurrentStep("完成");
        task.setFinishedAt(LocalDateTime.now());
        taskRepository.save(task);
    }
}
