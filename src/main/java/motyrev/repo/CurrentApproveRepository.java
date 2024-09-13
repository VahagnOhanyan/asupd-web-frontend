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
    List<CurrentApproveEntity> findByUserIdAndSheetMonthAndSheetYear(UserEntity userId, String sheetMonth, String sheetYear);

    @Transactional
    @Modifying
    @Query("update CurrentApproveEntity c set c.depHeadApprove = ?1 " +
            "where c.depHeadFullname = ?2 and c.sheetYear = ?3 and c.sheetMonth = ?4 and c.userId = ?5")
    int updateDepHeadApproveByDepHeadFullnameAndSheetYearAndSheetMonthAndUserId(boolean depHeadApprove, String depHeadFullname, String sheetYear, String sheetMonth, UserEntity userId);

    @Transactional
    @Modifying
    @Query("update CurrentApproveEntity c set c.managerApprove = ?1 " +
            "where c.managerFullname = ?2 and c.sheetYear = ?3 and c.sheetMonth = ?4 and c.userId = ?5")
    int updateManagerApproveByManagerFullnameAndSheetYearAndSheetMonthAndUserId(boolean managerApprove, String managerFullname, String sheetYear, String sheetMonth, UserEntity userId);

    @Transactional
    @Modifying
    @Query("update CurrentApproveEntity c set c.leadApprove = ?1 " +
            "where c.leadFullname = ?2 and c.sheetMonth = ?3 and c.sheetYear = ?4 and c.userId = ?5")
    int updateLeadApproveByLeadFullnameAndSheetMonthAndSheetYearAndUserId(boolean leadApprove, String leadFullname, String sheetMonth, String sheetYear, UserEntity userId);
}