package motyrev.repo;

import motyrev.domain.MaterializedViewUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;

import javax.persistence.LockModeType;
import javax.persistence.QueryHint;
import java.util.List;
import java.util.Optional;

public interface MaterializedViewUpdateRepository extends JpaRepository<MaterializedViewUpdate, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MaterializedViewUpdate> findByMaterializedViews(String materializedViews);
}