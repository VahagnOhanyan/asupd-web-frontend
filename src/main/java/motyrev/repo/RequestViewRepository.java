package motyrev.repo;

import motyrev.domain.RequestViewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestViewRepository extends JpaRepository<RequestViewEntity, Long> {
    List<RequestViewEntity> findByRequestId(Integer requestId);
}