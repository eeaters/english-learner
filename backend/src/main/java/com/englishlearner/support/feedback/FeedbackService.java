package com.englishlearner.support.feedback;

import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import com.englishlearner.support.feedback.dto.FeedbackRequest;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService {
    private final FeedbackRepository repository;

    public FeedbackService(FeedbackRepository repository) {
        this.repository = repository;
    }

    public Feedback submit(String userId, FeedbackRequest request) {
        long recent = repository.countByUserIdAndCreatedAtAfter(userId, LocalDateTime.now().minusMinutes(1));
        if (recent >= 3) {
            throw new BusinessException(ErrorCode.CONFLICT, "提交过于频繁");
        }
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setTitle(request.title());
        feedback.setType(request.type());
        feedback.setContent(request.content());
        feedback.setNotebookId(request.notebookId());
        feedback.setStatus("PENDING");
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setUpdatedAt(LocalDateTime.now());
        return repository.save(feedback);
    }

    public List<Feedback> list(String userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Feedback detail(String id, String userId) {
        Feedback feedback = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "反馈不存在"));
        if (!userId.equals(feedback.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该反馈");
        }
        return feedback;
    }

    public Feedback reply(String id, String reply) {
        Feedback feedback = repository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "反馈不存在"));
        feedback.setReply(reply);
        feedback.setStatus("RESOLVED");
        feedback.setUpdatedAt(LocalDateTime.now());
        return repository.save(feedback);
    }
}
