package motyrev.repo;

import motyrev.domain.DailyWorkEntity;
import motyrev.domain.StageDailyEntity;
import motyrev.domain.StageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StageDailyRepository extends JpaRepository<StageDailyEntity, Integer> {
    List<StageDailyEntity> findByDailyWorkId(DailyWorkEntity dailyWorkId);
    List<StageDailyEntity> findByStageId(StageEntity stageId);
}