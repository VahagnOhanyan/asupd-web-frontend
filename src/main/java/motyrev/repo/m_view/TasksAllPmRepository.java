/*
package motyrev.repo.m_view;

import motyrev.code.dto.tasks.all_pm.TasksAllPmDto;
import motyrev.code.dto.tasks.all_pm.TasksAllPmInterface;
import motyrev.domain.m_view.TasksAllPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TasksAllPmRepository extends JpaRepository<TasksAllPm, Long> {


    @Query(value = "SELECT * FROM get_tasks_by_user_id(:userId)", nativeQuery = true)
    List<TasksAllPm> findTasksByUserId(@Param("userId") Integer userId);

}*/
