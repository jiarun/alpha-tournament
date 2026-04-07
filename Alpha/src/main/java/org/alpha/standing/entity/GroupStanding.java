package org.alpha.standing.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.group.entity.Group;
import org.alpha.player.entity.Player;
import org.alpha.registration.entity.Team;

@Entity
@Table(name = "group_standings")
@Data
@NoArgsConstructor
public class GroupStanding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    // singles
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;

    // doubles
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    private int matchesPlayed;
    private int wins;
    private int losses;
    private int gamesWon;
    private int gamesLost;
    private int pointsScored;
    private int pointsConceded;
    private boolean advanced = false; // marks if this entry advances to knockout
}
