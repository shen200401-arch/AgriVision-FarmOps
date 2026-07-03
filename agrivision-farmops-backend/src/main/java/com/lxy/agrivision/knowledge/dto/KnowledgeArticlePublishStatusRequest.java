package com.lxy.agrivision.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KnowledgeArticlePublishStatusRequest {

    @NotBlank(message = "发布状态不能为空")
    private String publishStatus;
}
