package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomer;
import motyrev.domain.mview.ResourceReportContractCustomerSuper;
import motyrev.domain.view.ResourceReportContractCustomerLatestSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportContractCustomerLatestSuperRepository extends JpaRepository<ResourceReportContractCustomerLatestSuper, Long> {
        @Query("select distinct new motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomerSuperDto(r.contractNumber, r.customerName) from ResourceReportContractCustomerSuper r where r.dailyWorkDate between ?1 and ?2")
        List<ResourceReportContractCustomer> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

    }