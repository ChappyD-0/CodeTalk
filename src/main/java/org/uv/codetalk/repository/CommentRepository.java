package org.uv.codetalk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.codetalk.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

}