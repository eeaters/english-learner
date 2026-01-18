package com.englishlearner.notebook;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "notebooks")
public class Notebook {
    @Id
    private String id;

    private String title;
    private String description;

    @Indexed
    private String owner;

    private boolean isPublic;
    private LocalDateTime publishedAt;
    private Boolean publicApproved;
    private LocalDateTime publicRequestedAt;
    private LocalDateTime publicReviewedAt;
    private String publicReviewedBy;
    private String publicReviewNote;

    private String filePath;
    private String originalFilename;
    private long fileSize;

    private List<String> tags;
    private List<String> categories;

    private String coverImageUrl;

    private Long viewCount;
    private Long likeCount;
    private Long favoriteCount;
    private Long cloneCount;

    private Double averageRating;
    private Integer ratingCount;

    private Integer difficultyLevel;
    private Double completionRate;
    private Integer chapterCount;
    private Integer sentenceCount;
    private Integer quizCount;

    private Double hotScore;
    private LocalDateTime hotScoreUpdatedAt;

    private Boolean hasChapterStructure;
    private Boolean hasQuizBank;
    private Boolean hasAudioResources;

    private boolean fileExists;
    private boolean analyzed;
    private String clonedFrom;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Boolean getPublicApproved() {
        return publicApproved;
    }

    public void setPublicApproved(Boolean publicApproved) {
        this.publicApproved = publicApproved;
    }

    public LocalDateTime getPublicRequestedAt() {
        return publicRequestedAt;
    }

    public void setPublicRequestedAt(LocalDateTime publicRequestedAt) {
        this.publicRequestedAt = publicRequestedAt;
    }

    public LocalDateTime getPublicReviewedAt() {
        return publicReviewedAt;
    }

    public void setPublicReviewedAt(LocalDateTime publicReviewedAt) {
        this.publicReviewedAt = publicReviewedAt;
    }

    public String getPublicReviewedBy() {
        return publicReviewedBy;
    }

    public void setPublicReviewedBy(String publicReviewedBy) {
        this.publicReviewedBy = publicReviewedBy;
    }

    public String getPublicReviewNote() {
        return publicReviewNote;
    }

    public void setPublicReviewNote(String publicReviewNote) {
        this.publicReviewNote = publicReviewNote;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    public Long getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(Long favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public Long getCloneCount() {
        return cloneCount;
    }

    public void setCloneCount(Long cloneCount) {
        this.cloneCount = cloneCount;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(Integer ratingCount) {
        this.ratingCount = ratingCount;
    }

    public Integer getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(Integer difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public Double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(Double completionRate) {
        this.completionRate = completionRate;
    }

    public Integer getChapterCount() {
        return chapterCount;
    }

    public void setChapterCount(Integer chapterCount) {
        this.chapterCount = chapterCount;
    }

    public Integer getSentenceCount() {
        return sentenceCount;
    }

    public void setSentenceCount(Integer sentenceCount) {
        this.sentenceCount = sentenceCount;
    }

    public Integer getQuizCount() {
        return quizCount;
    }

    public void setQuizCount(Integer quizCount) {
        this.quizCount = quizCount;
    }

    public Double getHotScore() {
        return hotScore;
    }

    public void setHotScore(Double hotScore) {
        this.hotScore = hotScore;
    }

    public LocalDateTime getHotScoreUpdatedAt() {
        return hotScoreUpdatedAt;
    }

    public void setHotScoreUpdatedAt(LocalDateTime hotScoreUpdatedAt) {
        this.hotScoreUpdatedAt = hotScoreUpdatedAt;
    }

    public Boolean getHasChapterStructure() {
        return hasChapterStructure;
    }

    public void setHasChapterStructure(Boolean hasChapterStructure) {
        this.hasChapterStructure = hasChapterStructure;
    }

    public Boolean getHasQuizBank() {
        return hasQuizBank;
    }

    public void setHasQuizBank(Boolean hasQuizBank) {
        this.hasQuizBank = hasQuizBank;
    }

    public Boolean getHasAudioResources() {
        return hasAudioResources;
    }

    public void setHasAudioResources(Boolean hasAudioResources) {
        this.hasAudioResources = hasAudioResources;
    }

    public boolean isFileExists() {
        return fileExists;
    }

    public void setFileExists(boolean fileExists) {
        this.fileExists = fileExists;
    }

    public boolean isAnalyzed() {
        return analyzed;
    }

    public void setAnalyzed(boolean analyzed) {
        this.analyzed = analyzed;
    }

    public String getClonedFrom() {
        return clonedFrom;
    }

    public void setClonedFrom(String clonedFrom) {
        this.clonedFrom = clonedFrom;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
