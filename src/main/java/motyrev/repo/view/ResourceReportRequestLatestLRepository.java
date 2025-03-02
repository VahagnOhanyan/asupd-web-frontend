package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrr.ResourceReportRequest;
import motyrev.domain.view.ResourceReportRequestLatestL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportRequestLatestLRepository extends JpaRepository<ResourceReportRequestLatestL, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrr.ResourceReportRequestLDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId) from ResourceReportRequestL r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3 or r.userIdUs = ?4 and r.dailyWorkDate between ?5 and ?6")
    List<ResourceReportRequest> findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userIdUs, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);

}