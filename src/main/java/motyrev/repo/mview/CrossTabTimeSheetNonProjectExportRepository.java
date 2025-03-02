package motyrev.repo.mview;

import motyrev.code.dto.time_sheet_report.CrossTabTimeSheetNonProjectExportDto;
import motyrev.domain.mview.CrossTabTimeSheetNonProjectExport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CrossTabTimeSheetNonProjectExportRepository extends JpaRepository<CrossTabTimeSheetNonProjectExport, Long> {
    @Query("select new motyrev.code.dto.time_sheet_report.CrossTabTimeSheetNonProjectExportDto(c.id, c.userTask, c.stageTypeName," +
            " c.day1, c.day2, c.day3, c.day4, c.day5, c.day6, c.day7, c.day8, c.day9, c.day10," +
            " c.day11, c.day12, c.day13, c.day14, c.day15, c.day16, c.day17, c.day18, c.day19, c.day20," +
            " c.day21, c.day22, c.day23, c.day24, c.day25, c.day26, c.day27, c.day28, c.day29, c.day30, c.day31) from CrossTabTimeSheetNonProjectExport c " +
            "where c.userIdNumber = ?1 and c.dailyWorkDate between ?2 and ?3")
    List<CrossTabTimeSheetNonProjectExportDto> findByUserIdNumberAndDailyWorkDateBetween(String userIdNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}