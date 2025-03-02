package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rra.ResourceReportApproved;
import motyrev.domain.mview.ResourceReportApprovedPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedPmRepository extends JpaRepository<ResourceReportApprovedPm, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rra.ResourceReportApprovedPmDto(r.userFullname, r.workMonthYear,r.sheetMonth, r.sheetYear, r.leadApprove, r.depHeadApprove,r.managerApprove) from ResourceReportApprovedPm r where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3")
    List<ResourceReportApproved> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}

