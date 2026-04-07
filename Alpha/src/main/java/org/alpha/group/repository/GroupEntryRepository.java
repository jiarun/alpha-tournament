package org.alpha.group.repository;

import org.alpha.group.entity.GroupEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupEntryRepository extends JpaRepository<GroupEntry, Long> {
}
