package motyrev.repo;

import motyrev.domain.DailyWorkEntity;
import motyrev.domain.StageDailyEntity;
import motyrev.domain.StageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface StageDailyRepository extends JpaRepository<StageDailyEntity, Integer> {
    List<StageDailyEntity> findByDailyWorkId(DailyWorkEntity dailyWorkId);
    List<StageDailyEntity> findByStageId(StageEntity stageId);

    @Transactional
    @Modifying
    @Query("update StageDailyEntity s set s.dailyWorkId = ?1 where s.stageId = ?2")
    int updateDailyWorkIdByStageId(DailyWorkEntity dailyWorkId, StageEntity stageId);

    @Transactional
    @Modifying
    @Query("update StageDailyEntity s set s.stageId = ?1 where s.stageId = ?2")
    int updateStageIdByStageId(StageEntity stageId, StageEntity stageId1);

    @Transactional
    @Modifying
    @Query("update StageDailyEntity s set s.stageId = ?1 where s.dailyWorkId = ?2")
    int updateStageIdByDailyWorkId(StageEntity stageId, DailyWorkEntity dailyWorkId);

    @Transactional
    @Modifying
    @Query("update StageDailyEntity s set s.stageId = ?1 where s.stageDailyId = ?2")
    int updateStageIdByStageDailyId(StageEntity stageId, int stageDailyId);

    long deleteByStageId(StageEntity stageId);
}