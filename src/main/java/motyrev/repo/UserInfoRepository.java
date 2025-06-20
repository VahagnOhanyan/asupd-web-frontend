/*
 * Copyright (c) 2008-2022
 * LANIT
 * All rights reserved.
 *
 * This product and related documentation are protected by copyright and
 * distributed under licenses restricting its use, copying, distribution, and
 * decompilation. No part of this product or related documentation may be
 * reproduced in any form by any means without prior written authorization of
 * LANIT and its licensors, if any.
 *
 * $
 */
package motyrev.repo;


import motyrev.domain.UserInfoEntity;
import motyrev.domain.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * todo Document type UserRepository
 */
@Repository
public interface UserInfoRepository extends JpaRepository<UserInfoEntity, Integer> {
    @Transactional
    @Modifying
    @Query("update UserInfoEntity u set u.userRoleId = ?1 where u.userLogin = ?2")
    int updateUserRole(UserRoleEntity userRoleId, String userLogin);

    Optional<UserInfoEntity> findByUserLoginAndUserPass(String userLogin, String userPass);

    Optional<UserInfoEntity> findByUserLogin(String userLogin);

    boolean existsByUserLogin(String userLogin);
}


