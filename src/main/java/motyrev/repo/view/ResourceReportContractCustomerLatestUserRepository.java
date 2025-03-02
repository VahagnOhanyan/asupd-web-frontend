package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomer;
import motyrev.domain.view.ResourceReportContractCustomerLatestUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportContractCustomerLatestUserRepository extends JpaRepository<ResourceReportContractCustomerLatestUser, Long> {
  @Query("select distinct new motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomerUserDto(r.contractNumber, r.customerName) from ResourceReportContractCustomerUser r " +
          "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3")
  List<ResourceReportContractCustomer> findDistinctByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}