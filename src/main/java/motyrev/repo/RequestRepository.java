package motyrev.repo;

import motyrev.domain.RequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequestRepository extends JpaRepository<RequestEntity, Integer> {
    Optional<RequestEntity> findByRequestId(int requestId);
}