package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.PropertyDescriptorEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Provides database access operations for property descriptor entities.
 *
 * <p>
 * Extends {@link JpaRepository} to inherit standard persistence operations,
 * including saving, retrieving, updating, and deleting property descriptor
 * entities.
 * </p>
 *
 * <p>
 * Also defines a derived query method to retrieve all property descriptors
 * associated with a specific dynamic table.
 * </p>
 */
public interface PropertyDescriptorEntityJpaRepository
        extends JpaRepository<PropertyDescriptorEntity, UUID> {

    /**
     * Retrieves all property descriptors associated with the specified table.
     *
     * @param tableId the identifier of the table whose descriptors are requested
     * @return a list of property descriptor entities belonging to the table
     */
    List<PropertyDescriptorEntity> findAllByTableId(UUID tableId);
}