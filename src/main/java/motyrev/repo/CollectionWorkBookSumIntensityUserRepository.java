package motyrev.repo;

import motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensity;
import motyrev.domain.CollectionWorkBookSumIntensityUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionWorkBookSumIntensityUserRepository extends JpaRepository<CollectionWorkBookSumIntensityUser, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensityUserDto(c.totalIntensity) from CollectionWorkBookSumIntensityUser c " +
            "where c.taskNumber = ?1 and c.stageTypeName in ?2 and c.userFullname = ?3 and c.dailyWorkDate between ?4 and ?5")
    List<CollectionWorkBookSumIntensity> findDistinctByTaskNumberAndStageTypeNameInAndUserFullnameAndDailyWorkDateBetween(String taskNumber, Collection<String> stageTypeNames, String userFullname, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}