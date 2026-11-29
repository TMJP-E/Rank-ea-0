package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.PropertyValueEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Provides database access operations for property value entities.
 *
 * <p>
 * Extends {@link JpaRepository} to inherit standard persistence operations,
 * including saving, retrieving, updating, and deleting property value
 * entities.
 * </p>
 *
 * <p>
 * Also defines a derived query method to retrieve all property values
 * associated with a specific dynamic table.
 * </p>
 */
public interface PropertyValueEntityJpaRepository
        extends JpaRepository<PropertyValueEntity, UUID> {

    /**
     * Retrieves all property values associated with the specified table.
     *
     * @param tableId the identifier of the table whose property values are
     *                requested
     * @return a list of property value entities belonging to the table
     */
    List<PropertyValueEntity> findAllByTableId(UUID tableId);
}