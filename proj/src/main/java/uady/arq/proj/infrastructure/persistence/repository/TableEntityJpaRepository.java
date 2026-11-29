package uady.arq.proj.infrastructure.persistence.repository;

import uady.arq.proj.infrastructure.persistence.entity.TableEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Provides database access operations for table entities.
 *
 * <p>
 * Extends {@link JpaRepository} to inherit standard persistence operations,
 * including saving, retrieving, updating, and deleting table entities.
 * </p>
 *
 * <p>
 * Uses {@link UUID} as the entity identifier type and relies entirely on
 * the operations provided by Spring Data JPA.
 * </p>
 */
public interface TableEntityJpaRepository extends JpaRepository<TableEntity, UUID> {
}