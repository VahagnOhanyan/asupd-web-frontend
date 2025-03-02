package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rrccpar.ResourceReportCustomerContractProjectActivityReq;
import motyrev.domain.mview.ResourceReportCustomerContractProjectActivityReqPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityReqPmRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityReqPm, Long> {
    @Query("select new motyrev.code.dto.resource_report.rrccpar.ResourceReportCustomerContractProjectActivityReqPmDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityReqPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3")
    List<ResourceReportCustomerContractProjectActivityReq> findByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}