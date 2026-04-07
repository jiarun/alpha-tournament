package org.alpha.scoring.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.tournament.entity.TournamentCategory;

@Entity
@Table(name = "scoring_configs")
@Data
@NoArgsConstructor
public class ScoringConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_category_id", nullable = false, unique = true)
    private TournamentCategory tournamentCategory;

    private int bestOf = 3;         // e.g. best of 3 games
    private int pointsToWin = 21;   // points needed to win a game
    private int winByPoints = 2;    // must win by this margin
    private int maxPoints = 30;     // max points in a game (deuce cap)
}
