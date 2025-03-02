package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActive;
import motyrev.domain.mview.ResourceReportApprovedActiveL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedActiveLRepository extends JpaRepository<ResourceReportApprovedActiveL, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActiveLDto(r.userFullname, r.workMonth, r.workYear) from ResourceReportApprovedActiveL r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3 or r.usUserId = ?4 and r.dailyWorkDate between ?5 and ?6")
    List<ResourceReportApprovedActive> findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer usUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}