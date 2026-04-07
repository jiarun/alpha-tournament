package org.alpha.registration.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.player.entity.Player;
import org.alpha.tournament.entity.TournamentCategory;

@Entity
@Table(name = "teams", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"player_one_id", "tournament_category_id"}),
        @UniqueConstraint(columnNames = {"player_two_id", "tournament_category_id"})
})
@Data
@NoArgsConstructor
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String teamName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_one_id", nullable = false)
    private Player playerOne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_two_id", nullable = false)
    private Player playerTwo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_category_id", nullable = false)
    private TournamentCategory tournamentCategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Registration.Status status;
}
