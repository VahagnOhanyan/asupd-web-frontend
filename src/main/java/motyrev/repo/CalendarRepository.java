package motyrev.repo;

import motyrev.domain.CalendarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CalendarRepository extends JpaRepository<CalendarEntity, Integer> {
    @Transactional
    @Modifying
    @Query("update CalendarEntity c set c.type = ?1 where c.year = ?2 and c.month = ?3 and c.day = ?4")
    int updateTypeByYearAndMonthAndDay(String type, int year, int month, int day);
    Optional<CalendarEntity> findByYearAndMonthAndDayAndType(int year, int month, int day, String type);
    List<CalendarEntity> findByYearAndMonth(int year, int month);



}