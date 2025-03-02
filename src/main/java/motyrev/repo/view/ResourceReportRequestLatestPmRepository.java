package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrr.ResourceReportRequest;
import motyrev.domain.view.ResourceReportRequestLatestPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportRequestLatestPmRepository extends JpaRepository<ResourceReportRequestLatestPm, Long> {

    @Query("select distinct new motyrev.code.dto.resource_report.rrr.ResourceReportRequestPmDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId) from ResourceReportRequestPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3 " +
            "order by r.customerName, r.contractNumber, r.requestNumber, r.requestId")
    List<ResourceReportRequest> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);

}