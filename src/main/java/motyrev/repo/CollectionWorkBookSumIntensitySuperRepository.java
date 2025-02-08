package motyrev.repo;

import motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensity;
import motyrev.domain.CollectionWorkBookSumIntensitySuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionWorkBookSumIntensitySuperRepository extends JpaRepository<CollectionWorkBookSumIntensitySuper, Long> {

  @Query("select distinct new motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensitySuperDto(c.totalIntensity) from CollectionWorkBookSumIntensitySuper c " +
          "where c.taskNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4")
  List<CollectionWorkBookSumIntensity> findDistinctByTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(String taskNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}