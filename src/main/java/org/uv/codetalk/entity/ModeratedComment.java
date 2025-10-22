package org.uv.codetalk.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "moderated_comments")
public class ModeratedComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "original_comment_id")
    private Comment originalComment;

    @ManyToOne
    @JoinColumn(name = "moderator_id")
    private Moderator moderator;

    @Column(columnDefinition = "TEXT")
    private String moderationReason;

    private LocalDateTime moderationDate;

    @Enumerated(EnumType.STRING)
    private ModerationType moderationType;

    private boolean actionTaken;

    @Column(columnDefinition = "TEXT")
    private String moderatorNotes;

    @PrePersist
    protected void onCreate() {
        moderationDate = LocalDateTime.now();
        if (moderationType == null) {
            moderationType = ModerationType.MANUAL;
        }
    }
}