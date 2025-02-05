package motyrev.repo;

import motyrev.code.dto.ResourceReportCustomerContractProjectActivityReqPmDto;
import motyrev.domain.ResourceReportCustomerContractProjectActivityReqPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityReqPmRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityReqPm, Long> {
     @Query("select distinct new motyrev.code.dto.ResourceReportCustomerContractProjectActivityReqPmDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityReqPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3")
    List<ResourceReportCustomerContractProjectActivityReqPmDto> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}