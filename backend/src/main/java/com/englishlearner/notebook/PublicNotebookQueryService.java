package com.englishlearner.notebook;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Service
public class PublicNotebookQueryService {
    private final MongoTemplate mongoTemplate;

    public PublicNotebookQueryService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Page<Notebook> search(String keyword, String category, Integer difficulty, Pageable pageable, Sort sort) {
        Query query = new Query();
        List<Criteria> criteriaList = new ArrayList<>();
        criteriaList.add(Criteria.where("isPublic").is(true));
        criteriaList.add(Criteria.where("publicApproved").is(true));

        if (keyword != null && !keyword.isBlank()) {
            String escaped = Pattern.quote(keyword.trim());
            Criteria title = Criteria.where("title").regex(escaped, "i");
            Criteria description = Criteria.where("description").regex(escaped, "i");
            criteriaList.add(new Criteria().orOperator(title, description));
        }

        if (category != null && !category.isBlank()) {
            criteriaList.add(Criteria.where("categories").is(category));
        }

        if (difficulty != null) {
            criteriaList.add(Criteria.where("difficultyLevel").is(difficulty));
        }

        query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        long total = mongoTemplate.count(query, Notebook.class);
        query.with(pageable);
        query.with(sort);
        List<Notebook> items = mongoTemplate.find(query, Notebook.class);
        return new PageImpl<>(items, pageable, total);
    }

    public List<Notebook> featured(int limit) {
        Query query = new Query();
        query.addCriteria(Criteria.where("isPublic").is(true));
        query.addCriteria(Criteria.where("publicApproved").is(true));
        query.limit(limit);
        query.with(Sort.by(Sort.Order.desc("hotScore")));
        return mongoTemplate.find(query, Notebook.class);
    }
}
