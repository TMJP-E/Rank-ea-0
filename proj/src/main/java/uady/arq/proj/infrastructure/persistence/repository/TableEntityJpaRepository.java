
package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.TableEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TableEntityJpaRepository extends JpaRepository<TableEntity, UUID> {
}
