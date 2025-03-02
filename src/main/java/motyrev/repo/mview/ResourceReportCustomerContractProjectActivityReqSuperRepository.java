package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rrccpar.ResourceReportCustomerContractProjectActivityReq;
import motyrev.domain.mview.ResourceReportCustomerContractProjectActivityReqSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityReqSuperRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityReqSuper, Long> {
    @Query("select new motyrev.code.dto.resource_report.rrccpar.ResourceReportCustomerContractProjectActivityReqSuperDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityReqSuper r " +
            "where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportCustomerContractProjectActivityReq> findByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}