package motyrev.repo;

import motyrev.domain.ViewTimesheetViewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViewTimesheetViewRepository extends JpaRepository<ViewTimesheetViewEntity, Long> {
}