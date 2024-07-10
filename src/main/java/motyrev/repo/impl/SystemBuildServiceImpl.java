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
package motyrev.repo.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.domain.SystemBuildEntity;
import motyrev.repo.SystemBuildRepository;
import motyrev.repo.SystemBuildService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * todo Document type ContractProjectServiceImpl
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class SystemBuildServiceImpl implements SystemBuildService {

    private final SystemBuildRepository systemBuildRepository;

    @Override
    public String getSystemBuildVersion() {
        Optional<SystemBuildEntity> systemBuild = systemBuildRepository.findById(1);
        return systemBuild.map(SystemBuildEntity::getSystemBuildVersion).orElse("");
    }
}
