package motyrev.repo;

import motyrev.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStageNoteRepository extends JpaRepository<UserStageNoteEntity, Integer> {
    List<UserStageNoteEntity> findByUserId(UserEntity userId);

    List<UserStageNoteEntity> findByUserStageId(UserStageEntity userStageId);
}