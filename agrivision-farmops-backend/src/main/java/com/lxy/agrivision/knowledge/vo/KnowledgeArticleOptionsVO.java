package com.lxy.agrivision.knowledge.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class KnowledgeArticleOptionsVO {

    private List<KnowledgeOptionVO> sourceTypes;
    private List<KnowledgeOptionVO> publishStatuses;
    private List<KnowledgeOptionVO> growthStages;
    private List<KnowledgeOptionVO> severityLevels;
}
