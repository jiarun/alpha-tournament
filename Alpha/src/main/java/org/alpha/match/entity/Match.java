package org.alpha.match.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.court.entity.Court;
import org.alpha.group.entity.Group;
import org.alpha.player.entity.Player;
import org.alpha.registration.entity.Team;

import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "court_id")
    private Court court;

    private LocalDateTime scheduledTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.SCHEDULED;

    private int matchNumber; // match order within the group

    public enum Status {
        SCHEDULED, IN_PROGRESS, COMPLETED
        // extensible: WALKOVER, RETIRED, POSTPONED can be added here
    }
}
