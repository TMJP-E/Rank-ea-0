package uady.arq.proj.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Represents the persistence entity for the dynamic table.
 *
 * <p>
 * Maps the application's dynamic table to the APP_TABLE database table.
 * Stores the table's unique identifier and name.
 * </p>
 *
 * <p>
 * This entity serves as the persistence representation of the domain
 * {@link uady.arq.proj.domain.table.Table} aggregate. Its UUID identifier
 * is stored as a CHAR value, and its name is stored as a VARCHAR column.
 * </p>
 *
 * <p>
 * The entity is managed by JPA and is used by the persistence layer
 * to reconstruct and store the domain aggregate.
 * </p>
 */
@Entity
@Table(name = "APP_TABLE")
public class TableEntity {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    /**
     * Creates an empty table entity.
     *
     * <p>
     * This constructor is protected to allow JPA to instantiate the
     * entity during persistence operations.
     * </p>
     */
    protected TableEntity() {
    }

    /**
     * Creates a table entity with the specified identifier and name.
     *
     * @param id   the unique identifier of the table
     * @param name the name of the table
     */
    public TableEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Returns the unique identifier of the table.
     *
     * @return the table's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Changes the table's identifier.
     *
     * @param id the new table UUID
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Returns the name of the table.
     *
     * @return the table's name
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the table's name.
     *
     * @param name the new table name
     */
    public void setName(String name) {
        this.name = name;
    }
}