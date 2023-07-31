package motyrev.repo;

import motyrev.domain.StatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;

public interface StatusRepository extends JpaRepository<StatusEntity, Integer> {
    StatusEntity findByStatusName(String statusName);
    StatusEntity findByStatusHierarchy(Integer statusHierarchy);

}