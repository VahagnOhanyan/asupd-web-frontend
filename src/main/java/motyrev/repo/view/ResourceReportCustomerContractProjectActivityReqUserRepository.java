package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrccpar.ResourceReportCustomerContractProjectActivityReq;
import motyrev.domain.view.ResourceReportCustomerContractProjectActivityReqUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityReqUserRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityReqUser, Long> {
    @Query("select new motyrev.code.dto.resource_report.rrccpar.ResourceReportCustomerContractProjectActivityReqLDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityReqUser r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3")
    List<ResourceReportCustomerContractProjectActivityReq> findByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}