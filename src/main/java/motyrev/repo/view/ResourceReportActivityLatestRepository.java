package motyrev.repo.view;

import motyrev.code.dto.resource_report.rract.ResourceReportActivityAbstract;
import motyrev.domain.view.ResourceReportActivityLatest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportActivityLatestRepository extends JpaRepository<ResourceReportActivityLatest, Long> {
    @Query("select new motyrev.code.dto.resource_report.rract.ResourceReportActivityDto(r.userIdNumber, r.projectId, r.totalIntensity) from ResourceReportActivityEntity r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportActivityAbstract> findByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}