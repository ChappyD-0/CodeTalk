package org.uv.codetalk.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uv.codetalk.dto.CommentCreateDTO;
import org.uv.codetalk.dto.CommentResponseDTO;
import org.uv.codetalk.entity.Comment;
import org.uv.codetalk.entity.ModeratedComment;
import org.uv.codetalk.service.CommentService;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<Comment> createComment(@RequestBody CommentCreateDTO createDTO) {
        return ResponseEntity.ok(commentService.createComment(createDTO));
    }

    @GetMapping
    public ResponseEntity<Page<CommentResponseDTO>> getAllComments(
            @RequestParam(defaultValue = "false") boolean includeFlagged,
            @RequestParam(defaultValue = "false") boolean includeDeleted,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(commentService.getAllComments(includeFlagged, includeDeleted, pageable));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<Page<CommentResponseDTO>> getCommentsByPostId(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "false") boolean includeFlagged,
            @RequestParam(defaultValue = "false") boolean includeDeleted,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(commentService.getCommentsByPostId(postId, includeFlagged, includeDeleted, pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/moderate")
    public ResponseEntity<ModeratedComment> moderateComment(
            @PathVariable Long id,
            @RequestParam Long moderatorId,
            @RequestBody String reason) {

        return ResponseEntity.ok(commentService.moderateComment(id, moderatorId, reason));
    }

    @PostMapping("/{id}/flag")
    public ResponseEntity<Comment> flagCommentForModeration(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.flagCommentForModeration(id));
    }
}