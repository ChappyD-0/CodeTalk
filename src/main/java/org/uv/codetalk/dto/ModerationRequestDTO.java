package org.uv.codetalk.dto;

import lombok.Data;

@Data
public class ModerationRequestDTO {
    private Long commentId;
    private Long moderatorId;
    private String moderationReason;
}