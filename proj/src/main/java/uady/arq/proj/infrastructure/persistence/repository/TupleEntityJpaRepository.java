package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.TupleEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Provides database access operations for tuple entities.
 *
 * <p>
 * Extends {@link JpaRepository} to inherit standard persistence operations,
 * including saving, retrieving, updating, and deleting tuple entities.
 * </p>
 *
 * <p>
 * Also defines a derived query method to retrieve all tuples associated
 * with a specific dynamic table.
 * </p>
 */
public interface TupleEntityJpaRepository extends JpaRepository<TupleEntity, UUID> {

    /**
     * Retrieves all tuples associated with the specified table.
     *
     * @param tableId the identifier of the table whose tuples are requested
     * @return a list of tuple entities belonging to the table
     */
    List<TupleEntity> findAllByTableId(UUID tableId);
}