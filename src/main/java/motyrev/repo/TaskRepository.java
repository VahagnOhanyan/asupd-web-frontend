package motyrev.repo;

import motyrev.domain.RequestEntity;
import motyrev.domain.TaskEntity;
import motyrev.domain.TechActEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, Integer> {
    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.techActId = ?1 where t.taskNumber = ?2")
    int updateTechActIdByTaskNumber(TechActEntity techActId, String taskNumber);
    List<TaskEntity> findByTechActId(TechActEntity techActId);
    List<TaskEntity> findByRequestId(RequestEntity requestId);
}