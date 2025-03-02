package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rra.ResourceReportApproved;
import motyrev.domain.mview.ResourceReportApprovedSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedSuperRepository extends JpaRepository<ResourceReportApprovedSuper, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rra.ResourceReportApprovedSuperDto(r.userFullname, r.workMonthYear,r.sheetMonth, r.sheetYear, r.leadApprove, r.depHeadApprove,r.managerApprove) from ResourceReportApprovedSuper r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportApproved> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}