package motyrev.repo.impl;

import motyrev.repo.TaskRepositoryCustom;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component("taskRepositoryImpl")
public class TaskRepositoryImpl implements TaskRepositoryCustom {
    private final EntityManager entityManager;

    public TaskRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Map<String, String> getSumIntensity() {
        List<Object[]> resultList = entityManager.createQuery(
                        "select t.taskId, sum(dw.dailyIntensity) from TaskEntity t " +
                                "join StageEntity st on st.taskId = t.taskId " +
                                "join StageDailyEntity sd on sd.stageId = st.stageId " +
                                "join DailyWorkEntity dw on sd.dailyWorkId = dw.dailyWorkId " +
                                "group by t.taskId order by t.taskNumber", Object[].class)
                .getResultList();
        Map<String, String> sumIntensityMap = new HashMap<>();
        for (Object[] objects : resultList) {
            sumIntensityMap.put(String.valueOf(objects[0]), String.valueOf(objects[1]));
        }

        return sumIntensityMap;
    }
}
