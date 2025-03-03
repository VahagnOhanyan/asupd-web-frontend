package motyrev.repo.view;

import motyrev.domain.view.TimesheetTaskViewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimesheetTaskViewRepository extends JpaRepository<TimesheetTaskViewEntity, Long> {

    List<TimesheetTaskViewEntity> findByUserIdNumberAndStatusName(String userIdNumber, String statusName);

    List<TimesheetTaskViewEntity> findByUserIdNumberAndStatusNameNotIgnoreCase(String userIdNumber, String statusName);
}