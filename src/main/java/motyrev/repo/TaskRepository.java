package motyrev.repo;

import motyrev.domain.StatusEntity;
import motyrev.domain.TaskEntity;
import motyrev.domain.TaskUomEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<TaskEntity, Integer> {
    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskIncomeDate = ?1 where t.taskNumber = ?2")
    int updateTaskIncomeDateByTaskNumber(Date taskIncomeDate, String taskNumber);
    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.statusId = ?1 where t.taskNumber = ?2")
    int updateStatusIdByTaskNumber(StatusEntity statusId, String taskNumber);
    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskTzIntensity = ?1 where t.taskNumber = ?2")
    int updateTaskTzIntensityByTaskNumber(Double taskTzIntensity, String taskNumber);
    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskPaIntensity = ?1 where t.taskNumber = ?2")
    int updateTaskPaIntensityByTaskNumber(Double taskPaIntensity, String taskNumber);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.migrated = ?1 where t.taskId = ?2")
    int updateMigratedByTaskId(Boolean migrated, int taskId);
    Optional<TaskEntity> findByTaskNumber(String taskNumber);
    List<TaskEntity> findByTaskNumberStartsWith(String taskNumber);


}