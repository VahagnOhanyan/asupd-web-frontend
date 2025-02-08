package motyrev.repo;

import motyrev.code.dto.resource_report.TaskWorkDateDto;
import motyrev.domain.TaskWorkDate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskWorkDateRepository extends JpaRepository<TaskWorkDate, Long> {
    List<TaskWorkDateDto> findByTaskId(Integer taskId);
}