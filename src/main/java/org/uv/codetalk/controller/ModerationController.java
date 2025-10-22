package org.uv.codetalk.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uv.codetalk.dto.CommentDTO;
import org.uv.codetalk.dto.ModerationRequestDTO;
import org.uv.codetalk.dto.ModeratorCreateDTO;
import org.uv.codetalk.entity.Comment;
import org.uv.codetalk.entity.ModeratedComment;
import org.uv.codetalk.entity.Moderator;
import org.uv.codetalk.service.ModerationService;

import java.util.List;

@RestController
@RequestMapping("/api/moderation")
@RequiredArgsConstructor
public class ModerationController {

    private final ModerationService moderationService;

    @PostMapping("/comments")
    public ResponseEntity<Comment> createComment(@RequestBody CommentDTO commentDTO) {
        return ResponseEntity.ok(moderationService.createComment(commentDTO));
    }

    @PostMapping("/moderate")
    public ResponseEntity<ModeratedComment> moderateComment(@RequestBody ModerationRequestDTO request) {
        return ResponseEntity.ok(moderationService.moderateComment(request));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        moderationService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }
    @PostMapping
    public ResponseEntity<Moderator> createModerator(@RequestBody ModeratorCreateDTO createDTO) {
        return ResponseEntity.ok(moderationService.createModerator(createDTO));
    }

    @GetMapping
    public ResponseEntity<List<Moderator>> getAllModerators() {
        return ResponseEntity.ok(moderationService.getAllModerators());
    }
}