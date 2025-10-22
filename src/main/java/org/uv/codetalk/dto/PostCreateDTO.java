package org.uv.codetalk.dto;

import lombok.Data;

@Data
public class PostCreateDTO {
    private String title;
    private String content;
    private Long userId;
}