package org.alpha.court.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.tournament.entity.TournamentCategory;

@Entity
@Table(name = "category_court_allocations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tournament_category_id"})
})
@Data
@NoArgsConstructor
public class CategoryCourtAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_category_id", nullable = false)
    private TournamentCategory tournamentCategory;

    private int courtsAllocated;   // number of courts for this category
    private int hoursPerDay;       // hours per day allocated for this category
    private int matchDurationMins; // estimated duration per match in minutes
}
