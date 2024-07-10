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
package motyrev.code.auth;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.auth.UserAuthDetails;
import motyrev.domain.UserInfoEntity;
import motyrev.repo.UserInfoRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * todo Document type UserDetailsService
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserAuthDetailsService implements UserDetailsService {
    private final UserInfoRepository userInfoRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println(username);
        Optional<UserInfoEntity> userInfo = userInfoRepository.findByUserLogin(username);
        if (userInfo.isPresent()) {
            UserInfoEntity user = userInfo.get();
            System.out.println("UserInfoEntity: " + user.getUserLogin());
            System.out.println("user.getPrivileges():" + user.getPrivileges());

            List<GrantedAuthority> grantedAuthorities = user.getUserRoleId().getPrivileges()
                    .stream()
                    .map(e -> new SimpleGrantedAuthority("role_" + e.getPrivilegeName() + ":" + e.getAccessTypeId().getAccessTypeId()))
                    .collect(Collectors.toList());

            System.out.println(grantedAuthorities);


            grantedAuthorities.addAll(user.getPrivileges()
                    .stream()
                    .map(e -> new SimpleGrantedAuthority(e.getPrivilegeName() + ":" + e.getAccessTypeId().getAccessTypeId()))
                    .collect(Collectors.toList()));
            System.out.println(grantedAuthorities);
            return new UserAuthDetails(user.getUserLogin(), user.getUserPass(), grantedAuthorities);
        } else {
            throw new UsernameNotFoundException("User not found");
        }
    }
}
