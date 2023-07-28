package motyrev.repo;

import motyrev.domain.YearsRangeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface YearsRangeRepository extends JpaRepository<YearsRangeEntity, Integer> {
    @Transactional
    @Modifying
    @Query("update YearsRangeEntity y set y.startYear = ?1, y.year = ?2")
    int updateStartYearAndYearBy(String startYear, String year);
}