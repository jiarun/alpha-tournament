package org.alpha.knockout.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.tournament.entity.TournamentCategory;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "knockout_brackets")
@Data
@NoArgsConstructor
public class KnockoutBracket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_category_id", nullable = false, unique = true)
    private TournamentCategory tournamentCategory;

    private int totalRounds;
    private boolean thirdPlaceMatch;

    @OneToMany(mappedBy = "bracket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<KnockoutMatch> matches = new ArrayList<>();
}
