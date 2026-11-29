
package uady.arq.proj.application;

import uady.arq.proj.domain.table.Table;

import java.util.Optional;

/**
 * Defines the persistence contract for the dynamic table aggregate.
 *
 * <p>
 * This interface abstracts database operations from the application layer,
 * allowing the domain model to remain independent of persistence
 * implementations.
 * </p>
 */
public interface TableRepository {

    /**
     * Retrieves the table aggregate from the repository.
     *
     * @return an {@link Optional} containing the table if it exists,
     *         or an empty optional otherwise
     */
    Optional<Table> find();

    /**
     * Persists the current state of the table aggregate.
     *
     * @param table the table aggregate to save
     */
    void save(Table table);
}
