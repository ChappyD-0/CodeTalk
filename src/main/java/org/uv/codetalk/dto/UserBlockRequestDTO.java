package org.uv.codetalk.dto;

import lombok.Data;

@Data
public class UserBlockRequestDTO {
    private Long userId;
    private Long moderatorId;
    private String blockReason;
}
