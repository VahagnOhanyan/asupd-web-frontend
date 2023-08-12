package motyrev.repo;

import motyrev.domain.TaskEntity;
import motyrev.domain.TaskPlanEntity;
import motyrev.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
@Repository
public interface TaskPlanRepository extends JpaRepository<TaskPlanEntity, Integer> {
    List<TaskPlanEntity> findByTaskIdAndIsCurrentExecutor(TaskEntity taskId, Boolean isCurrentExecutor);
    @Transactional
    @Modifying
    @Query("update TaskPlanEntity t set t.factIntensity = ?1 where t.taskPlanId = ?2")
    int updateFactIntensityByTaskPlanId(Double factIntensity, int taskPlanId);

    @Transactional
    @Modifying
    @Query("update TaskPlanEntity t set t.planIntensity = ?1 where t.taskPlanId = ?2")
    int updatePlanIntensityByTaskPlanId(Double planIntensity, int taskPlanId);

    @Transactional
    @Modifying
    @Query("update TaskPlanEntity t set t.planIntensityOut = ?1 where t.taskPlanId = ?2")
    int updatePlanIntensityOutByTaskPlanId(Double planIntensityOut, int taskPlanId);
    List<TaskPlanEntity> findByTaskId(TaskEntity taskId);
    Optional<TaskPlanEntity> findByTaskIdAndUserId(TaskEntity taskId, UserEntity userId);
}