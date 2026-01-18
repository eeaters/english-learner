package com.englishlearner.notebook;

import com.englishlearner.analysis.model.Chapter;
import com.englishlearner.analysis.model.ChapterRepository;
import com.englishlearner.analysis.model.QuizQuestion;
import com.englishlearner.analysis.model.QuizQuestionRepository;
import com.englishlearner.analysis.model.StudySentence;
import com.englishlearner.analysis.model.StudySentenceRepository;
import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import com.englishlearner.common.storage.FileStorageService;
import com.englishlearner.common.util.SecurityUtils;
import com.englishlearner.notebook.dto.CreateNotebookRequest;
import com.englishlearner.notebook.dto.UpdateNotebookRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@Transactional
public class NotebookService {

    private final NotebookRepository repository;
    private final FileStorageService fileStorageService;
    private final ChapterRepository chapterRepository;
    private final StudySentenceRepository sentenceRepository;
    private final QuizQuestionRepository quizRepository;
    private final NotebookProperties properties;

    public NotebookService(NotebookRepository repository,
                           FileStorageService fileStorageService,
                           ChapterRepository chapterRepository,
                           StudySentenceRepository sentenceRepository,
                           QuizQuestionRepository quizRepository,
                           NotebookProperties properties) {
        this.repository = repository;
        this.fileStorageService = fileStorageService;
        this.chapterRepository = chapterRepository;
        this.sentenceRepository = sentenceRepository;
        this.quizRepository = quizRepository;
        this.properties = properties;
    }

    public Notebook create(String owner, CreateNotebookRequest request) {
        if (repository.countByOwner(owner) >= properties.getMaxNotebooks()) {
            throw new BusinessException(ErrorCode.CONFLICT, "笔记本数量已达上限");
        }
        Notebook notebook = new Notebook();
        notebook.setTitle(request.title());
        notebook.setDescription(request.description());
        notebook.setTags(request.tags());
        notebook.setCategories(request.categories());
        NotebookUtils.initializeNewNotebook(notebook, owner);
        return repository.save(notebook);
    }

    public Notebook update(String id, String owner, UpdateNotebookRequest request) {
        Notebook notebook = getOwned(id, owner);
        updateNotebookFields(notebook, request);
        notebook.setUpdatedAt(LocalDateTime.now());
        return repository.save(notebook);
    }

    public Notebook getOwned(String id, String owner) {
        Notebook notebook = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!owner.equals(notebook.getOwner())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该笔记本");
        }
        return notebook;
    }

    public void delete(String id, String owner) {
        Notebook notebook = getOwned(id, owner);
        fileStorageService.deleteIfExists(notebook.getFilePath());
        repository.deleteById(id);
    }

    public void adminDelete(String id) {
        Notebook notebook = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        fileStorageService.deleteIfExists(notebook.getFilePath());
        repository.deleteById(id);
    }

    public Notebook uploadFile(String id, String owner, MultipartFile file) {
        Notebook notebook = getOwned(id, owner);
        validateFile(file);
        FileStorageService.StoredFile stored = fileStorageService.store(owner, file);
        if (notebook.getFilePath() != null && !notebook.getFilePath().isBlank()) {
            fileStorageService.deleteIfExists(notebook.getFilePath());
        }
        notebook.setFilePath(stored.path());
        notebook.setOriginalFilename(stored.originalFilename());
        notebook.setFileSize(stored.size());
        notebook.setFileExists(true);
        notebook.setAnalyzed(false);
        notebook.setUpdatedAt(LocalDateTime.now());
        return repository.save(notebook);
    }

    public Notebook cloneNotebook(String id, String owner, String newTitle) {
        if (repository.countByOwner(owner) >= properties.getMaxNotebooks()) {
            throw new BusinessException(ErrorCode.CONFLICT, "笔记本数量已达上限");
        }
        Notebook source = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));

        Notebook clone = createCloneNotebook(source, owner, newTitle);
        cloneFileIfNeeded(source, clone, owner);
        incrementSourceCloneCount(source);

        Notebook saved = repository.save(clone);
        cloneNotebookContent(source, saved);
        return repository.save(saved);
    }

    public Notebook clonePublicNotebook(String id, String owner, String newTitle) {
        Notebook source = repository.findByIdAndIsPublicTrueAndPublicApprovedTrue(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "公开笔记本不存在"));
        return cloneNotebook(source.getId(), owner, newTitle);
    }

    public Page<Notebook> listPendingPublic(Pageable pageable) {
        return repository.findByIsPublicTrueAndPublicApprovedFalse(pageable);
    }

    public Notebook approvePublic(String id, String reviewer, String note) {
        Notebook notebook = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!notebook.isPublic()) {
            throw new BusinessException(ErrorCode.CONFLICT, "笔记本未提交公开审核");
        }
        notebook.setPublicApproved(true);
        notebook.setPublishedAt(LocalDateTime.now());
        notebook.setPublicReviewedAt(LocalDateTime.now());
        notebook.setPublicReviewedBy(reviewer);
        notebook.setPublicReviewNote(note);
        return repository.save(notebook);
    }

    public Notebook rejectPublic(String id, String reviewer, String note) {
        Notebook notebook = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "笔记本不存在"));
        if (!notebook.isPublic()) {
            throw new BusinessException(ErrorCode.CONFLICT, "笔记本未提交公开审核");
        }
        NotebookUtils.resetPublicReviewStatus(notebook);
        notebook.setPublicReviewedAt(LocalDateTime.now());
        notebook.setPublicReviewedBy(reviewer);
        notebook.setPublicReviewNote(note);
        return repository.save(notebook);
    }

    // ==================== 私有方法 ====================

    private void updateNotebookFields(Notebook notebook, UpdateNotebookRequest request) {
        if (request.title() != null) {
            notebook.setTitle(request.title());
        }
        if (request.description() != null) {
            notebook.setDescription(request.description());
        }
        if (request.tags() != null) {
            notebook.setTags(request.tags());
        }
        if (request.categories() != null) {
            notebook.setCategories(request.categories());
        }
        if (request.coverImageUrl() != null) {
            notebook.setCoverImageUrl(request.coverImageUrl());
        }
        if (request.isPublic() != null) {
            if (request.isPublic()) {
                NotebookUtils.submitForPublicReview(notebook);
            } else {
                NotebookUtils.resetPublicReviewStatus(notebook);
            }
        }
    }

    private Notebook createCloneNotebook(Notebook source, String owner, String newTitle) {
        Notebook clone = new Notebook();
        clone.setTitle(newTitle == null || newTitle.isBlank() ? source.getTitle() : newTitle);
        clone.setClonedFrom(source.getId());
        NotebookUtils.initializeNewNotebook(clone, owner);
        NotebookUtils.copyMetadata(source, clone);
        return clone;
    }

    private void cloneFileIfNeeded(Notebook source, Notebook clone, String owner) {
        if (source.getFilePath() != null && !source.getFilePath().isBlank()) {
            FileStorageService.StoredFile stored = fileStorageService.copyToOwner(owner, source.getFilePath());
            clone.setFilePath(stored.path());
            clone.setOriginalFilename(stored.originalFilename());
            clone.setFileSize(stored.size());
            clone.setFileExists(true);
            clone.setAnalyzed(source.isAnalyzed());
        }
    }

    private void incrementSourceCloneCount(Notebook source) {
        source.setCloneCount(source.getCloneCount() == null ? 1L : source.getCloneCount() + 1);
        repository.save(source);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "文件不能为空");
        }
        String filename = file.getOriginalFilename();
        if (!SecurityUtils.isAllowedFileType(filename, properties.getAllowedExtensions())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                "仅支持" + String.join("、", properties.getAllowedExtensions()) + "文件");
        }
        if (file.getSize() > properties.getMaxFileSize()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                "文件大小超过" + SecurityUtils.formatFileSize(properties.getMaxFileSize()));
        }
    }

    private void cloneNotebookContent(Notebook source, Notebook target) {
        var sourceChapters = chapterRepository.findByNotebookIdOrderByOrderAsc(source.getId());
        if (sourceChapters.isEmpty()) {
            return;
        }

        int sentenceTotal = 0;
        int quizTotal = 0;

        for (Chapter chapter : sourceChapters) {
            Chapter savedChapter = cloneChapter(chapter, target.getId());
            sentenceTotal += cloneSentences(chapter.getId(), savedChapter.getId());
            quizTotal += cloneQuizzes(chapter.getId(), savedChapter.getId());
        }

        target.setChapterCount(sourceChapters.size());
        target.setSentenceCount(sentenceTotal);
        target.setQuizCount(quizTotal);
        target.setAnalyzed(true);
        target.setUpdatedAt(LocalDateTime.now());
    }

    private Chapter cloneChapter(Chapter source, String targetNotebookId) {
        Chapter clone = new Chapter();
        clone.setNotebookId(targetNotebookId);
        clone.setOrder(source.getOrder());
        clone.setTitle(source.getTitle());
        clone.setSummary(source.getSummary());
        clone.setSentenceCount(source.getSentenceCount());
        clone.setQuizCount(source.getQuizCount());
        clone.setDifficultyLevel(source.getDifficultyLevel());
        clone.setCompleted(false);
        clone.setCreatedAt(LocalDateTime.now());
        return chapterRepository.save(clone);
    }

    private int cloneSentences(String sourceChapterId, String targetChapterId) {
        var sentences = sentenceRepository.findByChapterIdOrderByOrderAsc(sourceChapterId);
        for (StudySentence sentence : sentences) {
            StudySentence clone = new StudySentence();
            clone.setChapterId(targetChapterId);
            clone.setSentenceEn(sentence.getSentenceEn());
            clone.setSentenceCn(sentence.getSentenceCn());
            clone.setDifficulty(sentence.getDifficulty());
            clone.setVocabulary(sentence.getVocabulary());
            clone.setOrder(sentence.getOrder());
            sentenceRepository.save(clone);
        }
        return sentences.size();
    }

    private int cloneQuizzes(String sourceChapterId, String targetChapterId) {
        var quizzes = quizRepository.findByChapterId(sourceChapterId);
        for (QuizQuestion quiz : quizzes) {
            QuizQuestion clone = new QuizQuestion();
            clone.setChapterId(targetChapterId);
            clone.setQuestion(quiz.getQuestion());
            clone.setAnswer(quiz.getAnswer());
            quizRepository.save(clone);
        }
        return quizzes.size();
    }
}
