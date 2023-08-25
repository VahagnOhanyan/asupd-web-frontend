package motyrev.repo;

import motyrev.domain.StatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StatusRepository extends JpaRepository<StatusEntity, Integer> {

    Optional<StatusEntity> findByStatusName(String statusName);

    Optional<StatusEntity> findByStatusHierarchy(Integer statusHierarchy);
}