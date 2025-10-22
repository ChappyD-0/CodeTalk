package org.uv.codetalk.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserBlockStatusDTO {
    private boolean blocked;
    private LocalDateTime blockedAt;
    private String blockReason;
}