package motyrev.repo;

import motyrev.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public interface TaskRepository extends JpaRepository<TaskEntity, Integer> {
    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.requestId = ?1 where t.taskNumber = ?2")
    int updateRequestIdByTaskNumber(RequestEntity requestId, String taskNumber);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.techActId = ?1 where t.taskNumber = ?2")
    int updateTechActIdByTaskNumber(TechActEntity techActId, String taskNumber);

    List<TaskEntity> findByTechActId(TechActEntity techActId);

    List<TaskEntity> findByRequestId(RequestEntity requestId);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskNumber = ?1 where t.taskNumber = ?2")
    int updateTaskNumberByTaskNumber(String taskNumber, String taskNumber1);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskUnitPlan = ?1 where t.taskNumber = ?2")
    int updateTaskUnitPlanByTaskNumber(Double taskUnitPlan, String taskNumber);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskUnitFact = ?1 where t.taskNumber = ?2")
    int updateTaskUnitFactByTaskNumber(Double taskUnitFact, String taskNumber);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.hasIndPlan = ?1 where t.taskNumber = ?2")
    int updateHasIndPlanByTaskNumber(Boolean hasIndPlan, String taskNumber);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskOut = ?1 where t.taskNumber = ?2")
    int updateTaskOutByTaskNumber(Boolean taskOut, String taskNumber);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskName = ?1 where t.taskNumber = ?2")
    int updateTaskNameByTaskNumber(String taskName, String taskNumber);

    @Transactional
    @Modifying
    @Query("update TaskEntity t set t.taskUomId = ?1 where t.taskNumber = ?2")
    int updateTaskUomIdByTaskNumber(TaskUomEntity taskUomId, String taskNumber);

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

    boolean existsByTaskNumber(String taskNumber);

    List<TaskEntity> findByProjectId(ProjectEntity projectId);

    @Query("select t from TaskEntity t where t.projectId in ?1")
    List<TaskEntity> findByProjectIdIn(Collection<ProjectEntity> projectIds);
}