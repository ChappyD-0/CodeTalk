package org.uv.codetalk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.codetalk.entity.ModeratedComment;

public interface ModeratedCommentRepository extends JpaRepository<ModeratedComment, Long> {
}