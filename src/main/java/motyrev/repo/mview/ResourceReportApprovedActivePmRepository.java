package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActive;
import motyrev.domain.mview.ResourceReportApprovedActivePm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedActivePmRepository extends JpaRepository<ResourceReportApprovedActivePm, Long> {

    @Query("select distinct new motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActivePmDto(r.userFullname, r.workMonth, r.workYear)  from ResourceReportApprovedActivePm r where r.dailyWorkDate = ?1 and r.userId = ?2")
    List<ResourceReportApprovedActive> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}