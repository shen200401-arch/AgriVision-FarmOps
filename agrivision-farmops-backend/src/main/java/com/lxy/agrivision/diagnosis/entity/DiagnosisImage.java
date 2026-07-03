package com.lxy.agrivision.diagnosis.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName("diagnosis_image")
public class DiagnosisImage {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recordId;
    private String originalName;
    private String fileName;
    private String filePath;
    private String fileUrl;
    private Long fileSize;
    private String contentType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
