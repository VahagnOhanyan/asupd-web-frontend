package motyrev.repo;

import motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensity;
import motyrev.domain.CollectionWorkBookSumIntensityL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionWorkBookSumIntensityLRepository extends JpaRepository<CollectionWorkBookSumIntensityL, Long> {

    @Query("select distinct new motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensityLDto(c.totalIntensity) from CollectionWorkBookSumIntensityL c " +
            "where c.taskNumber = ?1 and c.stageTypeName in ?2 and c.userId = ?3 and c.dailyWorkDate between ?4 and ?5 or c.taskNumber = ?6 and c.stageTypeName in ?7 and c.usUserId = ?8 and c.dailyWorkDate between ?9 and ?10")
    List<CollectionWorkBookSumIntensity> findDistinctByTaskNumberAndStageTypeNameInAndUserIdAndDailyWorkDateBetweenOrTaskNumberAndStageTypeNameInAndUsUserIdAndDailyWorkDateBetween(String taskNumber, Collection<String> stageTypeNames, Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, String taskNumber1, Collection<String> stageTypeNames1, Integer usUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}