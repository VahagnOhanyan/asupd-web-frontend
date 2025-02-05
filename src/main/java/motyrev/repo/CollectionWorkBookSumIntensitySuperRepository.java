package motyrev.repo;

import motyrev.code.dto.CollectionWorkBookSumIntensitySuperDto;
import motyrev.domain.CollectionWorkBookSumIntensitySuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CollectionWorkBookSumIntensitySuperRepository extends JpaRepository<CollectionWorkBookSumIntensitySuper, Long> {

  @Query("select distinct new motyrev.code.dto.CollectionWorkBookSumIntensitySuperDto(c.totalIntensity) from CollectionWorkBookSumIntensitySuper c " +
          "where c.taskNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4")
  List<CollectionWorkBookSumIntensitySuperDto> findDistinctByTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(String taskNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}