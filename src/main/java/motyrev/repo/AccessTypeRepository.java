package motyrev.repo;

import motyrev.domain.AccessTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessTypeRepository extends JpaRepository<AccessTypeEntity, Integer> {
}