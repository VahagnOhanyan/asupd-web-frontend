package motyrev.repo;

import motyrev.domain.TaskUomEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaskUomRepository extends JpaRepository<TaskUomEntity, Integer> {
    Optional<TaskUomEntity> findByTaskUomName(String taskUomName);

    Optional<TaskUomEntity> getByTaskUomName(String taskUomName);

}