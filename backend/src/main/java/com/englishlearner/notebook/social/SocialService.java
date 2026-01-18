package com.englishlearner.notebook.social;

import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import com.englishlearner.notebook.Notebook;
import com.englishlearner.notebook.NotebookRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Service
public class SocialService {
    private final NotebookRepository notebookRepository;
    private final UserInteractionRepository interactionRepository;
    private final NotebookRatingRepository ratingRepository;
    private final NotebookViewRepository viewRepository;
    private final MongoTemplate mongoTemplate;

    public SocialService(NotebookRepository notebookRepository,
                         UserInteractionRepository interactionRepository,
                         NotebookRatingRepository ratingRepository,
                         NotebookViewRepository viewRepository,
                         MongoTemplate mongoTemplate) {
        this.notebookRepository = notebookRepository;
        this.interactionRepository = interactionRepository;
        this.ratingRepository = ratingRepository;
        this.viewRepository = viewRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public Notebook like(String notebookId, String username) {
        return interact(notebookId, username, InteractionType.LIKE);
    }

    public Notebook favorite(String notebookId, String username) {
        return interact(notebookId, username, InteractionType.FAVORITE);
    }

    public Notebook rate(String notebookId, String username, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评分范围1-5");
        }
        Notebook notebook = getPublicNotebook(notebookId);
        NotebookRating existing = ratingRepository.findByNotebookIdAndUsername(notebookId, username).orElse(null);
        if (existing == null) {
            NotebookRating newRating = new NotebookRating();
            newRating.setNotebookId(notebookId);
            newRating.setUsername(username);
            newRating.setRating(rating);
            newRating.setComment(comment);
            newRating.setCreatedAt(LocalDateTime.now());
            newRating.setUpdatedAt(LocalDateTime.now());
            ratingRepository.save(newRating);

            int count = notebook.getRatingCount() == null ? 0 : notebook.getRatingCount();
            double avg = notebook.getAverageRating() == null ? 0.0 : notebook.getAverageRating();
            double newAvg = (avg * count + rating) / (count + 1);
            notebook.setRatingCount(count + 1);
            notebook.setAverageRating(newAvg);
        } else {
            double avg = notebook.getAverageRating() == null ? 0.0 : notebook.getAverageRating();
            int count = notebook.getRatingCount() == null ? 0 : notebook.getRatingCount();
            double newAvg = count == 0 ? rating : (avg * count - existing.getRating() + rating) / count;
            existing.setRating(rating);
            existing.setComment(comment);
            existing.setUpdatedAt(LocalDateTime.now());
            ratingRepository.save(existing);
            notebook.setAverageRating(newAvg);
        }
        updateHotScore(notebook);
        return notebookRepository.save(notebook);
    }

    public Notebook view(String notebookId, String viewer) {
        Notebook notebook = getPublicNotebook(notebookId);
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(1);
        if (!viewRepository.existsByNotebookIdAndViewerAndCreatedAtAfter(notebookId, viewer, cutoff)) {
            NotebookView view = new NotebookView();
            view.setNotebookId(notebookId);
            view.setViewer(viewer);
            view.setCreatedAt(LocalDateTime.now());
            viewRepository.save(view);
            notebook.setViewCount(notebook.getViewCount() == null ? 1L : notebook.getViewCount() + 1);
            updateHotScore(notebook);
            notebookRepository.save(notebook);
        }
        return notebook;
    }

    public List<Notebook> hotList(int limit) {
        Query query = new Query();
        query.addCriteria(Criteria.where("isPublic").is(true));
        query.addCriteria(Criteria.where("publicApproved").is(true));
        query.with(Sort.by(Sort.Order.desc("hotScore")));
        query.with(Pageable.ofSize(limit));
        return mongoTemplate.find(query, Notebook.class);
    }

    private Notebook interact(String notebookId, String username, InteractionType type) {
        Notebook notebook = getPublicNotebook(notebookId);
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(1);
        boolean exists = interactionRepository.existsByNotebookIdAndUsernameAndTypeAndCreatedAtAfter(
            notebookId, username, type, cutoff);
        if (exists) {
            throw new BusinessException(ErrorCode.CONFLICT, "操作过于频繁");
        }
        UserInteraction interaction = new UserInteraction();
        interaction.setNotebookId(notebookId);
        interaction.setUsername(username);
        interaction.setType(type);
        interaction.setCreatedAt(LocalDateTime.now());
        interactionRepository.save(interaction);

        if (type == InteractionType.LIKE) {
            notebook.setLikeCount(notebook.getLikeCount() == null ? 1L : notebook.getLikeCount() + 1);
        }
        if (type == InteractionType.FAVORITE) {
            notebook.setFavoriteCount(notebook.getFavoriteCount() == null ? 1L : notebook.getFavoriteCount() + 1);
        }
        updateHotScore(notebook);
        return notebookRepository.save(notebook);
    }

    private Notebook getPublicNotebook(String notebookId) {
        return notebookRepository.findByIdAndIsPublicTrueAndPublicApprovedTrue(notebookId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "公开笔记本不存在"));
    }

    private void updateHotScore(Notebook notebook) {
        long like = notebook.getLikeCount() == null ? 0 : notebook.getLikeCount();
        long favorite = notebook.getFavoriteCount() == null ? 0 : notebook.getFavoriteCount();
        long clone = notebook.getCloneCount() == null ? 0 : notebook.getCloneCount();
        long view = notebook.getViewCount() == null ? 0 : notebook.getViewCount();
        double hot = like * 1.0 + favorite * 3.0 + clone * 5.0 + view * 0.1;
        notebook.setHotScore(Math.round(hot * 100.0) / 100.0);
        notebook.setHotScoreUpdatedAt(LocalDateTime.now());
    }
}
