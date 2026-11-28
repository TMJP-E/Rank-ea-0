
package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.PropertyValueEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PropertyValueEntityJpaRepository
        extends JpaRepository<PropertyValueEntity, UUID> {

    List<PropertyValueEntity> findAllByTableId(UUID tableId);
}
