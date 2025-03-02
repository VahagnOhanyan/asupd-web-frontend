package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rrr.ResourceReportRequest;
import motyrev.domain.mview.ResourceReportRequestSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportRequestSuperRepository extends JpaRepository<ResourceReportRequestSuper, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrr.ResourceReportRequestSuperDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId) from ResourceReportRequestSuper r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportRequest> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}