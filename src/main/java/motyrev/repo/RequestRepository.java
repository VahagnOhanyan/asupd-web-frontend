package motyrev.repo;

import motyrev.domain.ContractEntity;
import motyrev.domain.RequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequestRepository extends JpaRepository<RequestEntity, Integer> {
    Optional<RequestEntity> findByRequestId(int requestId);

    boolean existsByRequestNumberIgnoreCaseAndContractId(String requestNumber, ContractEntity contractId);
}