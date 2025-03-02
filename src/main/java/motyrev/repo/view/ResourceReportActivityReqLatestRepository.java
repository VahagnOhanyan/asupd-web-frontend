package motyrev.repo.view;

import motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqAbstract;
import motyrev.domain.view.ResourceReportActivityReqLatest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportActivityReqLatestRepository extends JpaRepository<ResourceReportActivityReqLatest, Long> {
    @Query("select new motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqDto(r.userIdNumber, r.requestId, r.totalIntensity)  from ResourceReportActivityReq r where r.dailyWorkDate between ?1 and ?2")
    List<ResourceReportActivityReqAbstract> findByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}