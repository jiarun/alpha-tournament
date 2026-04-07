package org.alpha.scoring.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.match.entity.Match;

@Entity
@Table(name = "game_scores", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"match_id", "game_number"})
})
@Data
@NoArgsConstructor
public class GameScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    private int gameNumber;       // 1, 2, 3
    private int scoreParticipantOne;
    private int scoreParticipantTwo;
}
