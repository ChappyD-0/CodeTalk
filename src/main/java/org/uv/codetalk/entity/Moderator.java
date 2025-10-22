package org.uv.codetalk.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "moderators")
public class Moderator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String name;
    private String position;
}
