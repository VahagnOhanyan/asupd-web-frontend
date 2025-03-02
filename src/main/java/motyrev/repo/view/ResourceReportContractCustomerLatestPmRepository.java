package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomer;
import motyrev.domain.view.ResourceReportContractCustomerLatestPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportContractCustomerLatestPmRepository extends JpaRepository<ResourceReportContractCustomerLatestPm, Long> {
  @Query("select distinct new motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomerPmDto(r.customerName, r.contractNumber) from ResourceReportContractCustomerLatestPm r " +
          "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3 " +
          "order by r.customerName, r.contractNumber")
  List<ResourceReportContractCustomer> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}