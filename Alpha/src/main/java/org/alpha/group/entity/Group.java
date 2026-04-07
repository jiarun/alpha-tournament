package org.alpha.group.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.alpha.tournament.entity.TournamentCategory;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "groups")
@Data
@NoArgsConstructor
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // Group A, Group B, etc.

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Format format;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_category_id", nullable = false)
    private TournamentCategory tournamentCategory;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupEntry> entries = new ArrayList<>();

    public enum Format {
        ROUND_ROBIN, KNOCKOUT
    }
}
