package motyrev.repo;

import motyrev.code.dto.ResourceReportRequestPmDto;
import motyrev.domain.ResourceReportRequestPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportRequestPmRepository extends JpaRepository<ResourceReportRequestPm, Long> {

    @Query("select distinct new motyrev.code.dto.ResourceReportRequestPmDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId) from ResourceReportRequestPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3 " +
            "order by r.customerName, r.contractNumber, r.requestNumber, r.requestId")
    List<ResourceReportRequestPmDto> findDistinctByDailyWorkDateBetweenAndUserIdOrderByCustomerNameAscContractNumberAscRequestNumberAscRequestIdAsc(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}