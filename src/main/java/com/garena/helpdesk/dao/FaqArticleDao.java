package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.FaqArticle;
import java.util.List;

public interface FaqArticleDao extends BaseDao<FaqArticle, Long> {
    List<FaqArticle> search(String keyword, String category);
    void incrementViewCount(Long id);
}
