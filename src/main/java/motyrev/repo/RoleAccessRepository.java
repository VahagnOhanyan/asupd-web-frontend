package motyrev.repo;


import motyrev.domain.ModuleEntity;
import motyrev.domain.RoleAccessEntity;
import motyrev.domain.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleAccessRepository extends JpaRepository<RoleAccessEntity, Integer> {
    Optional<RoleAccessEntity> findByModuleIdAndUserRoleId(ModuleEntity moduleId, UserRoleEntity userRoleId);
    List<RoleAccessEntity> findByUserRoleId(UserRoleEntity userRoleId);


}