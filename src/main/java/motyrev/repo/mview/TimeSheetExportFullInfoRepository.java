package motyrev.repo.mview;

import motyrev.code.dto.time_sheet_report.TimeSheetExportFullInfoDto;
import motyrev.domain.mview.TimeSheetExportFullInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface TimeSheetExportFullInfoRepository extends JpaRepository<TimeSheetExportFullInfo, Long> {
    @Query("select new motyrev.code.dto.time_sheet_report.TimeSheetExportFullInfoDto(t.requestNumber, t.taskNumber, t.totalIntensity, t.statusName, t.fullInfo) from TimeSheetExportFullInfo t where t.userIdNumber = ?1 and t.dailyWorkDate between ?2 and ?3")
    List<TimeSheetExportFullInfoDto> findByUserIdNumberAndDailyWorkDateBetween(String userIdNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}