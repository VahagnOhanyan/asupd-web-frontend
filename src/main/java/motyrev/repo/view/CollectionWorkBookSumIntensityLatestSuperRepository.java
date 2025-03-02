package motyrev.repo.view;

import motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensity;
import motyrev.domain.view.CollectionWorkBookSumIntensityLatestSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionWorkBookSumIntensityLatestSuperRepository extends JpaRepository<CollectionWorkBookSumIntensityLatestSuper, Long> {
    @Query("select new motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensitySuperDto(c.totalIntensity) from CollectionWorkBookSumIntensitySuper c " +
            "where c.taskNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4")
    List<CollectionWorkBookSumIntensity> findByTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(String taskNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}