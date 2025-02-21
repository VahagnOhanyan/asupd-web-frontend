package motyrev.repo;

import motyrev.domain.MaterializedViewUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaterializedViewUpdateRepository extends JpaRepository<MaterializedViewUpdate, Integer> {
    Optional<MaterializedViewUpdate> findByMaterializedViewName(String materializedViewName);

    long deleteByMaterializedViewName(String materializedViewName);
}