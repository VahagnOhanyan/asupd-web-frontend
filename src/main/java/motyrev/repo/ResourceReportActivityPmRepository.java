package motyrev.repo;

import motyrev.code.dto.resource_report.rract.ResourceReportActivityAbstract;
import motyrev.domain.ResourceReportActivityPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportActivityPmRepository extends JpaRepository<ResourceReportActivityPm, Long> {

    @Query("select distinct new motyrev.code.dto.resource_report.rract.ResourceReportActivityPmDto(r.userIdNumber, r.projectId, r.totalIntensity) from ResourceReportActivityPm r where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3")
    List<ResourceReportActivityAbstract> findDistinctByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}