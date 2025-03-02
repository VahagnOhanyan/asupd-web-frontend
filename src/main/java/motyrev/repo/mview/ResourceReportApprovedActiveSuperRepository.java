package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActive;
import motyrev.domain.mview.ResourceReportApprovedActiveSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedActiveSuperRepository extends JpaRepository<ResourceReportApprovedActiveSuper, Long> {
  @Query("select distinct new motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActiveSuperDto(r.userFullname, r.workMonth, r.workYear) from ResourceReportApprovedActiveSuper r where r.dailyWorkDate between ?1 and ?2")
  List<ResourceReportApprovedActive> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}