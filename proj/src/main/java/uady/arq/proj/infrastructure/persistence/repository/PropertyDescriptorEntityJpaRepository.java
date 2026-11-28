
package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.PropertyDescriptorEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PropertyDescriptorEntityJpaRepository
        extends JpaRepository<PropertyDescriptorEntity, UUID> {

    List<PropertyDescriptorEntity> findAllByTableId(UUID tableId);
}
