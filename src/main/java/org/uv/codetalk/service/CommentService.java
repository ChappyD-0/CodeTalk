package org.uv.codetalk.service;


import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.uv.codetalk.dto.CommentCreateDTO;
import org.uv.codetalk.dto.CommentResponseDTO;
import org.uv.codetalk.entity.Comment;
import org.uv.codetalk.entity.ModeratedComment;
import org.uv.codetalk.entity.Post;
import org.uv.codetalk.entity.User;
import org.uv.codetalk.exception.PostNotFoundException;
import org.uv.codetalk.exception.UserNotFoundException;
import org.uv.codetalk.repository.CommentRepository;
import org.uv.codetalk.repository.ModeratedCommentRepository;
import org.uv.codetalk.repository.PostRepository;
import org.uv.codetalk.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ModeratedCommentRepository moderatedCommentRepository;
    private final UserService userService;
    private final ModerationService moderationService;
    @Transactional
    public Comment createComment(CommentCreateDTO createDTO) {

        User user = userRepository.findById(createDTO.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (user.isBlocked()) {
            throw new RuntimeException("User is blocked and cannot comment");
        }


        Post post = postRepository.findById(createDTO.getPostId())
                .orElseThrow(() -> new PostNotFoundException("Post not found"));

        Comment comment = new Comment();
        comment.setContent(createDTO.getContent());
        comment.setUser(user);
        comment.setPost(post);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setFlaggedForModeration(containsInappropriateContent(createDTO.getContent()));
        comment.setDeleted(false);

        return commentRepository.save(comment);
    }

    public Page<CommentResponseDTO> getAllComments(boolean includeFlagged,
                                                   boolean includeDeleted,
                                                   Pageable pageable) {
        Page<Comment> comments = commentRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!includeFlagged) {
                predicates.add(cb.isFalse(root.get("flaggedForModeration")));
            }

            if (!includeDeleted) {
                predicates.add(cb.isFalse(root.get("deleted")));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);

        return comments.map(this::convertToDTO);
    }

    public Page<CommentResponseDTO> getCommentsByPostId(Long postId,
                                                        boolean includeFlagged,
                                                        boolean includeDeleted,
                                                        Pageable pageable) {
        Page<Comment> comments = commentRepository.findByPostId(postId, pageable);
        return comments.map(this::convertToDTO);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        comment.setDeleted(true);
        commentRepository.save(comment);
    }

    @Transactional
    public ModeratedComment moderateComment(Long commentId, Long moderatorId, String reason) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        ModeratedComment moderatedComment = new ModeratedComment();
        moderatedComment.setOriginalComment(comment);
        moderatedComment.setModerator(moderationService.getModeratorById(moderatorId));
        moderatedComment.setModerationDate(LocalDateTime.now());
        moderatedComment.setModerationReason(reason);

        comment.setDeleted(true);
        commentRepository.save(comment);

        return moderatedCommentRepository.save(moderatedComment);
    }

    @Transactional
    public Comment flagCommentForModeration(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        comment.setFlaggedForModeration(true);
        return commentRepository.save(comment);
    }

    private CommentResponseDTO convertToDTO(Comment comment) {
        CommentResponseDTO dto = new CommentResponseDTO();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setUsername(comment.getUser() != null ? comment.getUser().getUsername() : "Anonymous");
        dto.setPostId(comment.getPost() != null ? comment.getPost().getId() : null);
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setFlaggedForModeration(comment.isFlaggedForModeration());
        dto.setDeleted(comment.isDeleted());
        return dto;
    }

    private boolean containsInappropriateContent(String content) {

        List<String> inappropriateWords = Arrays.asList("badword1", "badword2", "badword3");
        String contentLower = content.toLowerCase();
        return inappropriateWords.stream().anyMatch(contentLower::contains);
    }
}