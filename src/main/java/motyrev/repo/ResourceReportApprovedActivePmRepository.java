package motyrev.repo;

import motyrev.code.dto.ResourceReportApprovedActivePmDto;
import motyrev.domain.ResourceReportApprovedActivePm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportApprovedActivePmRepository extends JpaRepository<ResourceReportApprovedActivePm, Long> {

    @Query("select distinct new motyrev.code.dto.ResourceReportApprovedActivePmDto(r.userFullname, r.workMonth, r.workYear)  from ResourceReportApprovedActivePm r where r.dailyWorkDate = ?1 and r.userId = ?2")
    List<ResourceReportApprovedActivePmDto> findDistinctByDailyWorkDateBetweenAndUserId(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}