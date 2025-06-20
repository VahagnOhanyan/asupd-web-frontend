package motyrev.repo;

import motyrev.domain.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Integer> {
    boolean existsByCustomerName(String customerName);
}