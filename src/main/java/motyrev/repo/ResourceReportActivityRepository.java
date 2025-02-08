package motyrev.repo;

import motyrev.code.dto.resource_report.rract.ResourceReportActivityAbstract;
import motyrev.domain.ResourceReportActivityEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportActivityRepository extends JpaRepository<ResourceReportActivityEntity, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rract.ResourceReportActivityDto(r.userIdNumber, r.projectId, r.totalIntensity) from ResourceReportActivityEntity r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportActivityAbstract> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}