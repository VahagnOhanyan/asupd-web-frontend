package motyrev.repo;

import motyrev.code.dto.resource_report.rract.ResourceReportActivityAbstract;
import motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqAbstract;
import motyrev.domain.ResourceReportActivityReqPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportActivityReqPmRepository extends JpaRepository<ResourceReportActivityReqPm, Long> {
  @Query("select distinct new motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqPmDto(r.userIdNumber, r.requestId, r.totalIntensity) from ResourceReportActivityReqPm r " +
          "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3")
  List<ResourceReportActivityReqAbstract> findDistinctByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}