package com.englishlearner.learning.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "learning_progress")
public class LearningProgress {
    @Id
    private String id;

    private String notebookId;
    private String username;
    private int completedSentences;
    private int totalSessions;
    private double averageScore;
    private long totalStudySeconds;
    private LocalDateTime lastStudyAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNotebookId() {
        return notebookId;
    }

    public void setNotebookId(String notebookId) {
        this.notebookId = notebookId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getCompletedSentences() {
        return completedSentences;
    }

    public void setCompletedSentences(int completedSentences) {
        this.completedSentences = completedSentences;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(int totalSessions) {
        this.totalSessions = totalSessions;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public long getTotalStudySeconds() {
        return totalStudySeconds;
    }

    public void setTotalStudySeconds(long totalStudySeconds) {
        this.totalStudySeconds = totalStudySeconds;
    }

    public LocalDateTime getLastStudyAt() {
        return lastStudyAt;
    }

    public void setLastStudyAt(LocalDateTime lastStudyAt) {
        this.lastStudyAt = lastStudyAt;
    }
}
