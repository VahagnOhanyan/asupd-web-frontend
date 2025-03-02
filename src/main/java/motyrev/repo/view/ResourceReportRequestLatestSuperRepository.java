package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrr.ResourceReportRequest;
import motyrev.domain.view.ResourceReportRequestLatestSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportRequestLatestSuperRepository extends JpaRepository<ResourceReportRequestLatestSuper, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrr.ResourceReportRequestSuperDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId) from ResourceReportRequestSuper r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportRequest> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}