package motyrev.repo.view;

import motyrev.domain.view.IntensityRatio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface IntensityRatioRepository extends JpaRepository<IntensityRatio, Long> {
    @Query("select i from IntensityRatio i where i.taskNumber = ?1")
    Optional<IntensityRatio> findByTaskNumber(String taskNumber);
}