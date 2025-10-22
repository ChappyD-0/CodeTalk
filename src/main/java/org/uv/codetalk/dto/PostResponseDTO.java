package org.uv.codetalk.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostResponseDTO {
    private Long id;
    private String title;
    private String content;
    private String username;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean flaggedForModeration;
    private boolean deleted;
    private int commentCount;
}