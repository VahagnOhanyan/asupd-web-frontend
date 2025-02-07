package motyrev.repo;

import motyrev.code.dto.workbook.CollectionWorkBookTaskSuperDto;
import motyrev.domain.CollectionWorkBookTaskSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionWorkBookTaskSuperRepository extends JpaRepository<CollectionWorkBookTaskSuper, Long> {

  @Query("select distinct " +
          "new motyrev.code.dto.workbook.CollectionWorkBookTaskSuperDto(c.customerName,c.requestNumber,c.techActNumber, c.taskNumber,c.taskPaIntensity,c.taskTzIntensity,c.taskUomName,c.taskUnitPlan,c.taskUnitFact,c.statusName,c.taskOut,c.projectName, c.contractNumber) from CollectionWorkBookTaskSuper c " +
          "where c.contractNumber = ?1 and c.dailyWorkDate between ?2 and ?3")
  List<CollectionWorkBookTaskSuperDto> findDistinctByContractNumberAndDailyWorkDateBetween(String contractNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}