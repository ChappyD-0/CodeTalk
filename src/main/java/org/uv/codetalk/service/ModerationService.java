package org.uv.codetalk.service;



import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.uv.codetalk.dto.CommentDTO;
import org.uv.codetalk.dto.ModerationRequestDTO;
import org.uv.codetalk.dto.ModeratorCreateDTO;
import org.uv.codetalk.dto.UserBlockRequestDTO;
import org.uv.codetalk.entity.Comment;
import org.uv.codetalk.entity.ModeratedComment;
import org.uv.codetalk.entity.Moderator;
import org.uv.codetalk.entity.User;
import org.uv.codetalk.repository.CommentRepository;
import org.uv.codetalk.repository.ModeratedCommentRepository;
import org.uv.codetalk.repository.ModeratorRepository;
import org.uv.codetalk.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ModerationService {
    private final ModeratorRepository moderatorRepository;
    private final CommentRepository commentRepository;
    private final ModeratedCommentRepository moderatedCommentRepository;
    private final UserRepository userRepository;

    @Transactional
    public Comment createComment(CommentDTO commentDTO) {
        Comment comment = new Comment();
        comment.setContent(commentDTO.getContent());
        comment.setCreatedAt(LocalDateTime.now());
        comment.setFlaggedForModeration(containsInappropriateContent(commentDTO.getContent()));
        return commentRepository.save(comment);
    }

    @Transactional
    public ModeratedComment moderateComment(ModerationRequestDTO request) {
        Comment comment = commentRepository.findById(request.getCommentId())
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        ModeratedComment moderatedComment = new ModeratedComment();
        moderatedComment.setOriginalComment(comment);
        moderatedComment.setModerationDate(LocalDateTime.now());
        moderatedComment.setModerationReason(request.getModerationReason());

        comment.setDeleted(true);
        commentRepository.save(comment);

        return moderatedCommentRepository.save(moderatedComment);
    }

    private boolean containsInappropriateContent(String content) {
        //  buscar palabras en una lista negra
        return false;
    }


    @Transactional
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));


        if (comment.isDeleted()) {
            throw new RuntimeException("Comment is already deleted");
        }


        comment.setDeleted(true);
        commentRepository.save(comment);
    }
    @Transactional
    public User blockUser(UserBlockRequestDTO blockRequest) {
        User user = userRepository.findById(blockRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));


        if (user.isBlocked()) {
            throw new RuntimeException("User is already blocked");
        }


        user.setBlocked(true);
        user.setBlockedAt(LocalDateTime.now());
        user.setBlockReason(blockRequest.getBlockReason());

        return userRepository.save(user);
    }

    @Transactional
    public User unblockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isBlocked()) {
            throw new RuntimeException("User is not blocked");
        }

        user.setBlocked(false);
        user.setBlockedAt(null);
        user.setBlockReason(null);

        return userRepository.save(user);
    }

    @Transactional
    public Moderator createModerator(ModeratorCreateDTO createDTO) {
        if (moderatorRepository.existsByUsername(createDTO.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        Moderator moderator = new Moderator();
        moderator.setUsername(createDTO.getUsername());
        moderator.setName(createDTO.getName());
        moderator.setPosition(createDTO.getPosition());

        return moderatorRepository.save(moderator);
    }

    public List<Moderator> getAllModerators() {
        return moderatorRepository.findAll();
    }

    public Moderator getModeratorById(Long id) {
        return moderatorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Moderator not found"));
    }

    @Transactional
    public Moderator updateModeratorPosition(Long moderatorId, String newPosition) {
        Moderator moderator = getModeratorById(moderatorId);
        moderator.setPosition(newPosition);
        return moderatorRepository.save(moderator);
    }
}
