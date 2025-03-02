package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rra.ResourceReportApproved;
import motyrev.domain.mview.ResourceReportApprovedL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedLRepository extends JpaRepository<ResourceReportApprovedL, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rra.ResourceReportApprovedLDto(r.userFullname, r.workMonthYear,r.sheetMonth, r.sheetYear, r.leadApprove, r.depHeadApprove,r.managerApprove) from ResourceReportApprovedL r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3 or r.usUserId = ?4 and r.dailyWorkDate between ?5 and ?6")
    List<ResourceReportApproved> findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer usUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}