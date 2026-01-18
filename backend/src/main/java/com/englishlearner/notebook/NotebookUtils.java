package com.englishlearner.notebook;

import java.time.LocalDateTime;

/**
 * 笔记本工具类
 */
public final class NotebookUtils {

    private NotebookUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 初始化新笔记本的默认值
     */
    public static void initializeNewNotebook(Notebook notebook, String owner) {
        notebook.setOwner(owner);
        notebook.setPublic(false);
        notebook.setPublicApproved(false);
        notebook.setPublicRequestedAt(null);
        notebook.setPublicReviewedAt(null);
        notebook.setPublicReviewedBy(null);
        notebook.setPublicReviewNote(null);
        notebook.setPublishedAt(null);
        notebook.setFileExists(false);
        notebook.setAnalyzed(false);
        notebook.setViewCount(0L);
        notebook.setLikeCount(0L);
        notebook.setFavoriteCount(0L);
        notebook.setCloneCount(0L);
        notebook.setAverageRating(0.0);
        notebook.setRatingCount(0);
        notebook.setCompletionRate(0.0);
        notebook.setChapterCount(0);
        notebook.setSentenceCount(0);
        notebook.setQuizCount(0);
        notebook.setHotScore(0.0);
        notebook.setHotScoreUpdatedAt(LocalDateTime.now());
        notebook.setCreatedAt(LocalDateTime.now());
        notebook.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * 重置笔记本的公开审核状态
     */
    public static void resetPublicReviewStatus(Notebook notebook) {
        notebook.setPublic(false);
        notebook.setPublicApproved(false);
        notebook.setPublicRequestedAt(null);
        notebook.setPublicReviewedAt(null);
        notebook.setPublicReviewedBy(null);
        notebook.setPublicReviewNote(null);
        notebook.setPublishedAt(null);
    }

    /**
     * 提交笔记本公开审核
     */
    public static void submitForPublicReview(Notebook notebook) {
        if (!notebook.isPublic() || !Boolean.TRUE.equals(notebook.getPublicApproved())) {
            notebook.setPublic(true);
            notebook.setPublicApproved(false);
            notebook.setPublicRequestedAt(LocalDateTime.now());
            notebook.setPublicReviewedAt(null);
            notebook.setPublicReviewedBy(null);
            notebook.setPublicReviewNote(null);
            notebook.setPublishedAt(null);
        }
    }

    /**
     * 复制笔记本的元数据（用于克隆）
     */
    public static void copyMetadata(Notebook source, Notebook target) {
        target.setDescription(source.getDescription());
        target.setTags(source.getTags());
        target.setCategories(source.getCategories());
        target.setCoverImageUrl(source.getCoverImageUrl());
        target.setDifficultyLevel(source.getDifficultyLevel());
        target.setHasChapterStructure(source.getHasChapterStructure());
        target.setHasQuizBank(source.getHasQuizBank());
        target.setHasAudioResources(source.getHasAudioResources());
    }

    /**
     * 重置笔记本的文件状态
     */
    public static void resetFileStatus(Notebook notebook) {
        notebook.setFileExists(false);
        notebook.setAnalyzed(false);
        notebook.setFilePath(null);
        notebook.setOriginalFilename(null);
        notebook.setFileSize(null);
    }
}
