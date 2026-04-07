package org.alpha.knockout.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.court.entity.Court;
import org.alpha.player.entity.Player;
import org.alpha.registration.entity.Team;

import java.time.LocalDateTime;

@Entity
@Table(name = "knockout_matches")
@Data
@NoArgsConstructor
public class KnockoutMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bracket_id", nullable = false)
    private KnockoutBracket bracket;

    private int round;           // 1 = final, 2 = SF, 3 = QF, 4 = R16 etc.
    private int position;        // position within the round (1, 2, 3...)
    private boolean thirdPlace;  // true if this is the 3rd place match

    // singles
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_one_id")
    private Player playerOne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_two_id")
    private Player playerTwo;

    // doubles
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_one_id")
    private Team teamOne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_two_id")
    private Team teamTwo;

    private boolean playerOneBye;  // true if participant one is a BYE
    private boolean playerTwoBye;  // true if participant two is a BYE

    // winner references
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_player_id")
    private Player winnerPlayer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_team_id")
    private Team winnerTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "court_id")
    private Court court;

    private LocalDateTime scheduledTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.SCHEDULED;

    public enum Status {
        SCHEDULED, IN_PROGRESS, COMPLETED, BYE
    }
}
