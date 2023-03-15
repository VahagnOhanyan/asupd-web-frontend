package motyrev.repo;


import motyrev.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PrivilegeRepository extends JpaRepository<PrivilegeEntity, Integer> {
    Optional<PrivilegeEntity> findByPrivilegeNameAndAccessTypeId(String privilegeName, AccessTypeEntity accessTypeId);
    PrivilegeEntity findFirstByModuleID(ModuleEntity moduleID);
    PrivilegeEntity findByPrivilegeId(int privilegeId);

    List<PrivilegeEntity> findByModuleID(ModuleEntity moduleID);




}