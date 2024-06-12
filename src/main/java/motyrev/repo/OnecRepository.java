package motyrev.repo;

import motyrev.domain.OnecEntity;
import motyrev.domain.OnecIdEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OnecRepository extends JpaRepository<OnecEntity, OnecIdEntity> {
    List<OnecEntity> findByMonthyear(String monthyear);
}