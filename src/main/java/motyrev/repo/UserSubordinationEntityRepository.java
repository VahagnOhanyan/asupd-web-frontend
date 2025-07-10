package motyrev.repo;

import motyrev.domain.UserEntity;
import motyrev.domain.UserSubordinationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserSubordinationEntityRepository extends JpaRepository<UserSubordinationEntity, Integer> {
  List<UserSubordinationEntity> findByUserId(UserEntity userId);
}