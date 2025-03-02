package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rrp.ResourceReportProject;
import motyrev.domain.mview.ResourceReportProjectSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportProjectSuperRepository extends JpaRepository<ResourceReportProjectSuper, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrp.ResourceReportProjectSuperDto(r.contractNumber, r.customerName, r.projectName, r.projectId) from ResourceReportProjectSuper r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportProject> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}