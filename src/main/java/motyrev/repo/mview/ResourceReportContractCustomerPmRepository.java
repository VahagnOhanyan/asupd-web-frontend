package motyrev.repo.mview;

import motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomer;
import motyrev.domain.mview.ResourceReportContractCustomerPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportContractCustomerPmRepository extends JpaRepository<ResourceReportContractCustomerPm, Long> {

    @Query("select distinct new motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomerPmDto(r.customerName, r.contractNumber) from ResourceReportContractCustomerPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3 " +
            "order by r.customerName, r.contractNumber")
    List<ResourceReportContractCustomer> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}