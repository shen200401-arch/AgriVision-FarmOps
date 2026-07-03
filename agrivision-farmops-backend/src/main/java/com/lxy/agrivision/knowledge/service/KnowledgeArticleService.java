package com.lxy.agrivision.knowledge.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticlePageQuery;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticlePublishStatusRequest;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticleSaveRequest;
import com.lxy.agrivision.knowledge.vo.KnowledgeArticleOptionsVO;
import com.lxy.agrivision.knowledge.vo.KnowledgeArticleVO;

public interface KnowledgeArticleService {

    PageResult<KnowledgeArticleVO> page(KnowledgeArticlePageQuery query);

    KnowledgeArticleVO getDetail(Long id);

    Long create(KnowledgeArticleSaveRequest request);

    void update(Long id, KnowledgeArticleSaveRequest request);

    void delete(Long id);

    void updatePublishStatus(Long id, KnowledgeArticlePublishStatusRequest request);

    KnowledgeArticleOptionsVO options();
}
