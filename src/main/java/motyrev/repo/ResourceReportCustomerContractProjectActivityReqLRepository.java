package motyrev.repo;

import motyrev.code.dto.rrccpa.ResourceReportCustomerContractProjectActivity;
import motyrev.code.dto.rrccpar.ResourceReportCustomerContractProjectActivityReq;
import motyrev.domain.ResourceReportCustomerContractProjectActivityReqL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityReqLRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityReqL, Long> {
    @Query("select distinct new motyrev.code.dto.rrccpar.ResourceReportCustomerContractProjectActivityReqLDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityReqL r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3 or r.userIdUs = ?4 and r.dailyWorkDate between ?5 and ?6")
    List<ResourceReportCustomerContractProjectActivityReq> findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userIdUs, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}