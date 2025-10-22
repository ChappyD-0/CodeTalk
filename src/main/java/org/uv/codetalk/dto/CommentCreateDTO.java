package org.uv.codetalk.dto;

import lombok.Data;

@Data
public class CommentCreateDTO {
    private String content;
    private Long userId;
    private Long postId;
}
