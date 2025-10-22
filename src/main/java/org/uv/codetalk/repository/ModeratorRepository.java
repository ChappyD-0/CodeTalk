package org.uv.codetalk.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.uv.codetalk.entity.Moderator;

@Repository
public interface ModeratorRepository extends JpaRepository<Moderator, Long> {
    boolean existsByUsername(String username);
}