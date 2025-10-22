package org.uv.codetalk.service;


import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.uv.codetalk.dto.PostCreateDTO;
import org.uv.codetalk.dto.PostResponseDTO;
import org.uv.codetalk.entity.Post;
import org.uv.codetalk.entity.User;
import org.uv.codetalk.repository.PostRepository;
import org.uv.codetalk.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public Post createPost(PostCreateDTO createDTO) {
        User user = userRepository.findById(createDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.isBlocked()) {
            throw new RuntimeException("User is blocked and cannot create posts");
        }

        Post post = new Post();
        post.setTitle(createDTO.getTitle());
        post.setContent(createDTO.getContent());
        post.setUser(user);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        post.setFlaggedForModeration(containsInappropriateContent(createDTO.getContent()));

        return postRepository.save(post);
    }

    public Page<PostResponseDTO> getAllPosts(
            boolean includeFlagged,
            boolean includeDeleted,
            Pageable pageable) {

        Specification<Post> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!includeFlagged) {
                predicates.add(cb.isFalse(root.get("flaggedForModeration")));
            }

            if (!includeDeleted) {
                predicates.add(cb.isFalse(root.get("deleted")));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return postRepository.findAll(spec, pageable)
                .map(this::convertToDTO);
    }

    @Transactional
    public void deletePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        post.setDeleted(true);
        postRepository.save(post);
    }

    private PostResponseDTO convertToDTO(Post post) {
        PostResponseDTO dto = new PostResponseDTO();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setUsername(post.getUser() != null ? post.getUser().getUsername() : "Anonymous");
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());
        dto.setFlaggedForModeration(post.isFlaggedForModeration());
        dto.setDeleted(post.isDeleted());
        dto.setCommentCount(post.getComments() != null ? post.getComments().size() : 0);
        return dto;
    }

    private boolean containsInappropriateContent(String content) {
        // Implementar lógica de detección de contenido inapropiado
        return false;
    }
}
