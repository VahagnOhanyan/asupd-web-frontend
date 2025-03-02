package motyrev.repo.mview;

import motyrev.domain.mview.IntensityRatio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface IntensityRatioRepository extends JpaRepository<IntensityRatio, Long> {
    @Query("select i from IntensityRatio i where i.taskNumber = ?1")
    Optional<IntensityRatio> findByTaskNumber(String taskNumber);
}