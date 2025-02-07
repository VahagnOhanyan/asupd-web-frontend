package motyrev.repo;

import motyrev.code.dto.rrcc.ResourceReportContractCustomer;
import motyrev.code.dto.rrcc.ResourceReportContractCustomerPmDto;
import motyrev.domain.ResourceReportContractCustomerPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportContractCustomerPmRepository extends JpaRepository<ResourceReportContractCustomerPm, Long> {

    @Query("select distinct new motyrev.code.dto.rrcc.ResourceReportContractCustomerPmDto(r.customerName, r.contractNumber) from ResourceReportContractCustomerPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3 " +
            "order by r.customerName, r.contractNumber")
    List<ResourceReportContractCustomer> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}