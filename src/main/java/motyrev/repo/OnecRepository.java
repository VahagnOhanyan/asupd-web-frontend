package motyrev.repo;

import motyrev.domain.OnecEntity;
import motyrev.domain.OnecEntityPK;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OnecRepository extends JpaRepository<OnecEntity, OnecEntityPK> {
    List<OnecEntity> findByMonthyear(String monthyear);
}