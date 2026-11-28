
package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.TupleEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TupleEntityJpaRepository extends JpaRepository<TupleEntity, UUID> {

    List<TupleEntity> findAllByTableId(UUID tableId);
}
