package com.englishlearner.notebook;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Service
public class NotebookQueryService {
    private final MongoTemplate mongoTemplate;

    public NotebookQueryService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Page<Notebook> searchOwned(String owner, String keyword, String tag, Pageable pageable) {
        Query query = new Query();
        List<Criteria> criteriaList = new ArrayList<>();
        criteriaList.add(Criteria.where("owner").is(owner));

        if (keyword != null && !keyword.isBlank()) {
            String escaped = Pattern.quote(keyword.trim());
            Criteria title = Criteria.where("title").regex(escaped, "i");
            Criteria description = Criteria.where("description").regex(escaped, "i");
            criteriaList.add(new Criteria().orOperator(title, description));
        }

        if (tag != null && !tag.isBlank()) {
            criteriaList.add(Criteria.where("tags").is(tag));
        }

        query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        long total = mongoTemplate.count(query, Notebook.class);
        query.with(pageable);
        List<Notebook> items = mongoTemplate.find(query, Notebook.class);
        return new PageImpl<>(items, pageable, total);
    }
}
