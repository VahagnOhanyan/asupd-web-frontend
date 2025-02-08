package motyrev.repo;

import motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqAbstract;
import motyrev.domain.ResourceReportActivityReq;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportActivityReqRepository extends JpaRepository<ResourceReportActivityReq, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqDto(r.userIdNumber, r.requestId, r.totalIntensity)  from ResourceReportActivityReq r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportActivityReqAbstract> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}