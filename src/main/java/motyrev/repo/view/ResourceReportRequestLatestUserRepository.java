package motyrev.repo.view;

import motyrev.code.dto.resource_report.rrr.ResourceReportRequest;
import motyrev.domain.view.ResourceReportRequestLatestUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportRequestLatestUserRepository extends JpaRepository<ResourceReportRequestLatestUser, Long> {
  @Query("select distinct new motyrev.code.dto.resource_report.rrr.ResourceReportRequestUserDto(r.customerName, r.contractNumber, r.requestNumber, r.requestId) from ResourceReportRequestUser r where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3")
  List<ResourceReportRequest> findDistinctByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}