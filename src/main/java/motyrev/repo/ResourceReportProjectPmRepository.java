package motyrev.repo;

import motyrev.code.dto.ResourceReportProjectPmDto;
import motyrev.domain.ResourceReportProjectPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportProjectPmRepository extends JpaRepository<ResourceReportProjectPm, Long> {

    @Query("select distinct new motyrev.code.dto.ResourceReportProjectPmDto(r.contractNumber, r.customerName, r.projectName, r.projectId) from ResourceReportProjectPm r " +
            "where r.dailyWorkDate between ?1 and ?2 and r.userId = ?3 " +
            "order by r.contractNumber, r.customerName, r.projectName, r.projectId")
    List<ResourceReportProjectPmDto> findDistinctByDailyWorkDateBetweenAndUserIdOrderByContractNumberAscCustomerNameAscProjectNameAscProjectIdAsc(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}