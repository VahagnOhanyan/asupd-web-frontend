package motyrev.repo;

import motyrev.domain.CurrentApproveEntity;
import motyrev.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CurrentApproveRepository extends JpaRepository<CurrentApproveEntity, Integer> {
    Optional<CurrentApproveEntity> findByUserIdAndSheetMonthAndSheetYear(UserEntity userId, String sheetMonth, String sheetYear);

}