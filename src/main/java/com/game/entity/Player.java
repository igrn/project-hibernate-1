package com.game.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@NamedQuery(
        name = "Player.getCount",
        query = "SELECT count(*) FROM Player"
)
@Entity
@Table(name = "player")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 12, nullable = false)
    private String name;

    @Column(length = 30, nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private Race race;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private Profession profession;

    @Column(nullable = false)
    private Date birthday;

    @Column(nullable = false)
    private Boolean banned;

    @Column(nullable = false)
    private Integer level;
}
