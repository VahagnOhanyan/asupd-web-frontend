package motyrev.repo;

import motyrev.domain.TaskEntity;
import motyrev.domain.TaskExecutorEntity;
import motyrev.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskExecutorRepository extends JpaRepository<TaskExecutorEntity, Integer> {
    List<TaskExecutorEntity> findByUserId(UserEntity userId);
    long deleteByTaskIdAndUserId(TaskEntity taskId, UserEntity userId);
    Optional<TaskExecutorEntity> findByTaskIdAndUserId(TaskEntity taskId, UserEntity userId);
    List<TaskExecutorEntity> findByTaskId(TaskEntity taskId);
}