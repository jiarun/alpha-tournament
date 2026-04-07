package org.alpha.tournament.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tournament_categories")
@Data
@NoArgsConstructor
public class TournamentCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(nullable = false)
    private int maxPlayers;

    public enum Category {
        MENS_SINGLES,
        WOMENS_SINGLES,
        MENS_DOUBLES,
        WOMENS_DOUBLES,
        MIXED_DOUBLES
    }
}
