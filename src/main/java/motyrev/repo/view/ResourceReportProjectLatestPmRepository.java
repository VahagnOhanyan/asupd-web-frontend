package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrp.ResourceReportProject;
import motyrev.domain.view.ResourceReportProjectLatestPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportProjectLatestPmRepository extends JpaRepository<ResourceReportProjectLatestPm, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrp.ResourceReportProjectPmDto(r.contractNumber, r.customerName, r.projectName, r.projectId) from ResourceReportProjectPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3 " +
            "order by r.contractNumber, r.customerName, r.projectName, r.projectId")
    List<ResourceReportProject> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}