package org.uv.codetalk.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentResponseDTO {
    private Long id;
    private String content;
    private String username;
    private Long postId;
    private LocalDateTime createdAt;
    private boolean flaggedForModeration;
    private boolean deleted;
}
