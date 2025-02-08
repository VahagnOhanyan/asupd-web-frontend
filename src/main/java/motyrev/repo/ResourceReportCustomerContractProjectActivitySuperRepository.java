package motyrev.repo;

import motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivity;
import motyrev.domain.ResourceReportCustomerContractProjectActivitySuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivitySuperRepository extends JpaRepository<ResourceReportCustomerContractProjectActivitySuper, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivitySuperDto(r.customerName, r.contractNumber, r.projectName, r.projectId, r.totalIntensity) from ResourceReportCustomerContractProjectActivitySuper r " +
            "where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportCustomerContractProjectActivity> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}