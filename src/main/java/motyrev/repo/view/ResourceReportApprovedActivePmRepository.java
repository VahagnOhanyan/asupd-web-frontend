package motyrev.repo.view;

import motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActive;
import motyrev.domain.view.ResourceReportApprovedActivePm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedActivePmRepository extends JpaRepository<ResourceReportApprovedActivePm, Long> {

    @Query("select distinct new motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActivePmDto(r.userFullname, r.workMonth, r.workYear)  from ResourceReportApprovedActivePm r where (r.dailyWorkDate between ?1 and ?2) and r.userId = ?3")
    List<ResourceReportApprovedActive> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}