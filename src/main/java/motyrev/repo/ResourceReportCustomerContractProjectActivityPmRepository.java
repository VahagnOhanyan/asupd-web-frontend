package motyrev.repo;

import motyrev.code.dto.rrccpa.ResourceReportCustomerContractProjectActivity;
import motyrev.code.dto.rrccpa.ResourceReportCustomerContractProjectActivityPmDto;
import motyrev.domain.ResourceReportCustomerContractProjectActivityPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityPmRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityPm, Long> {

  @Query("select distinct new motyrev.code.dto.rrccpa.ResourceReportCustomerContractProjectActivityPmDto(r.customerName, r.contractNumber, r.projectName, r.projectId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityPm r " +
          "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3")
  List<ResourceReportCustomerContractProjectActivity> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}