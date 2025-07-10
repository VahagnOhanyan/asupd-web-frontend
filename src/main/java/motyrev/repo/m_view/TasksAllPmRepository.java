package motyrev.repo.m_view;

import motyrev.code.dto.tasks.all_pm.TasksAllPmDto;
import motyrev.domain.m_view.TasksAllPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TasksAllPmRepository extends JpaRepository<TasksAllPm, Long> {


    @Query("select new motyrev.code.dto.tasks.all_pm.TasksAllPmDto(t.userId, t.taskUserId, t.uteUserId, t.taskId" +
            ",t.customerName" +
            ",t.contractNumber" +
            ",t.projectName" +
            ",t.requestNumber" +
            ",t.techActNumber" +
            ",t.taskNumber" +
            ",t.taskName" +
            ",t.taskIncomeDate" +
            ",t.intensity" +
            ",t.outsource" +
            ",t.startDate" +
            ",t.endDate" +
            ",t.taskPaIntensity" +
            ",t.taskTzIntensity" +
            ",t.taskUomName" +
            ",t.taskUnitPlan" +
            ",t.taskUnitFact" +
            ",t.taskOut" +
            ",t.statusName" +
            ",t.hasIndPlan ) from TasksAllPm t where t.userId = ?1 or t.uteUserId = ?2 or t.taskUserId = ?3")
    List<TasksAllPmDto> findByUserIdOrUteUserIdOrTaskUserId(Integer userId, Integer uteUserId, Integer taskUserId);
}