package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrp.ResourceReportProject;
import motyrev.domain.view.ResourceReportProjectLatestL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportProjectLatestLRepository extends JpaRepository<ResourceReportProjectLatestL, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrp.ResourceReportProjectLDto(r.customerName, r.contractNumber, r.projectName, r.projectId) from ResourceReportProjectL r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3 or r.userIdUs = ?4 and r.dailyWorkDate between ?5 and ?6")
    List<ResourceReportProject> findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userIdUs, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);

}