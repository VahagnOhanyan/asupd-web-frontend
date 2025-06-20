package motyrev.repo;

import motyrev.domain.ContractEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContractRepository extends JpaRepository<ContractEntity, Integer> {
    Optional<ContractEntity> findByContractNumber(String contractNumber);

    boolean existsByContractNumber(String contractNumber);
}