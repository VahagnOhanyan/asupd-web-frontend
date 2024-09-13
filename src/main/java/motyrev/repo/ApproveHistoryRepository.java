package motyrev.repo;

import motyrev.domain.ApproveHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApproveHistoryRepository extends JpaRepository<ApproveHistoryEntity, Integer> {
}