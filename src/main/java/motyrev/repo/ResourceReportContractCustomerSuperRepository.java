package motyrev.repo;

import motyrev.code.dto.rrcc.ResourceReportContractCustomer;
import motyrev.code.dto.rrcc.ResourceReportContractCustomerSuperDto;
import motyrev.domain.ResourceReportContractCustomerSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportContractCustomerSuperRepository extends JpaRepository<ResourceReportContractCustomerSuper, Long> {
    @Query("select distinct new motyrev.code.dto.rrcc.ResourceReportContractCustomerSuperDto(r.contractNumber, r.customerName) from ResourceReportContractCustomerSuper r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportContractCustomer> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}