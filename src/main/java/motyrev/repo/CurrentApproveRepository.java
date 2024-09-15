package motyrev.repo;

import motyrev.domain.CurrentApproveEntity;
import motyrev.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CurrentApproveRepository extends JpaRepository<CurrentApproveEntity, Integer> {
    Optional<CurrentApproveEntity> findByUserIdAndSheetMonthAndSheetYear(UserEntity userId, String sheetMonth, String sheetYear);

    @Transactional
    @Modifying
    @Query("update CurrentApproveEntity c set c.depHeadApprove = ?1 " +
            "where c.sheetYear = ?2 and c.sheetMonth = ?3 and c.userId = ?4")
    int updateDepHeadApproveBySheetYearAndSheetMonthAndUserId(boolean depHeadApprove, String sheetYear, String sheetMonth, UserEntity userId);

    @Transactional
    @Modifying
    @Query("update CurrentApproveEntity c set c.managerApprove = ?1 " +
            "where c.sheetYear = ?2 and c.sheetMonth = ?3 and c.userId = ?4")
    int updateManagerApproveBySheetYearAndSheetMonthAndUserId(boolean managerApprove, String sheetYear, String sheetMonth, UserEntity userId);

    @Transactional
    @Modifying
    @Query("update CurrentApproveEntity c set c.leadApprove = ?1 " +
            "where c.sheetMonth = ?2 and c.sheetYear = ?3 and c.userId = ?4")
    int updateLeadApproveBySheetMonthAndSheetYearAndUserId(boolean leadApprove, String sheetMonth, String sheetYear, UserEntity userId);
}