package motyrev.repo;

import motyrev.domain.ContractProjectEntity;
import motyrev.domain.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractProjectRepository extends JpaRepository<ContractProjectEntity, Integer> {
    ContractProjectEntity findByProjectId(ProjectEntity projectId);
}