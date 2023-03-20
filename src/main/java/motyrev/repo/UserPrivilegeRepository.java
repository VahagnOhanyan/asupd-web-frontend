package motyrev.repo;


import motyrev.domain.PrivilegeEntity;
import motyrev.domain.UserInfoEntity;
import motyrev.domain.UserPrivilegeEntity;
import motyrev.domain.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UserPrivilegeRepository extends JpaRepository<UserPrivilegeEntity, Integer> {
    long deleteByUserInfoId(UserInfoEntity userInfoId);

    long deleteByPrivilegeId(PrivilegeEntity privilegeId);
    List<UserPrivilegeEntity> findByUserInfoId(UserInfoEntity userInfoId);

    Optional<UserPrivilegeEntity> findByPrivilegeId(PrivilegeEntity privilegeId);
    

}