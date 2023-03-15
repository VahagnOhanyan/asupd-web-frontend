package motyrev.repo;

import motyrev.domain.PrivilegeEntity;
import motyrev.domain.RolePrivilegeEntity;
import motyrev.domain.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface RolePrivilegeRepository extends JpaRepository<RolePrivilegeEntity, Integer> {
    List<RolePrivilegeEntity> findByUserRoleId(UserRoleEntity userRoleId);
    long deleteByPrivilegeId(PrivilegeEntity privilegeId);
    Optional<RolePrivilegeEntity> findByPrivilegeId(PrivilegeEntity privilegeId);
    long deleteByRolePrivilegeId(int rolePrivilegeId);


}