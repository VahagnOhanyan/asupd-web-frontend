package motyrev.repo;

import motyrev.domain.OnecImportedEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OnecImportedRepository extends JpaRepository<OnecImportedEntity, String> {
    Optional<OnecImportedEntity> findByMonthyear(String monthyear);
}