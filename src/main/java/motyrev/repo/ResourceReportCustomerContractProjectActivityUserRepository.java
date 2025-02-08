package motyrev.repo;

import motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivity;
import motyrev.domain.ResourceReportCustomerContractProjectActivityUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityUserRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityUser, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivityUserDto(r.customerName, r.contractNumber, r.projectName, r.projectId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityUser r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3")
    List<ResourceReportCustomerContractProjectActivity> findDistinctByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}