package motyrev.repo;

import motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivity;
import motyrev.domain.ResourceReportCustomerContractProjectActivityL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportCustomerContractProjectActivityLRepository extends JpaRepository<ResourceReportCustomerContractProjectActivityL, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivityLDto(r.customerName, r.contractNumber, r.projectName, r.projectId, r.totalIntensity) from ResourceReportCustomerContractProjectActivityL r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3 or r.userIdUs = ?4 and r.dailyWorkDate between ?5 and ?6")
    List<ResourceReportCustomerContractProjectActivity> findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userIdUs, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}