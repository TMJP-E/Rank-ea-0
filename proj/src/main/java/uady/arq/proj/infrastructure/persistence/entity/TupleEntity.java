package uady.arq.proj.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Represents the persistence entity for a tuple.
 *
 * <p>
 * Maps tuple records to the TUPLE database table. Each tuple belongs
 * to a dynamic table and stores its unique identifier, name, and rank.
 * </p>
 *
 * <p>
 * The relationship with the owning table is configured for lazy loading.
 * UUID identifiers are stored as CHAR values, while the tuple's rank
 * is persisted as an integer.
 * </p>
 *
 * <p>
 * This entity serves as the persistence representation of the domain
 * {@link uady.arq.proj.domain.tuple.Tuple} class and is used by the
 * persistence layer to reconstruct and store tuple data.
 * </p>
 */
@Entity
@Table(name = "TUPLE")
public class TupleEntity {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "table_id", nullable = false)
    private TableEntity table;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "rank", nullable = false)
    private int rank;

    /**
     * Creates an empty tuple entity.
     *
     * <p>
     * This constructor is protected to allow JPA to instantiate the
     * entity during persistence operations.
     * </p>
     */
    protected TupleEntity() {
    }

    /**
     * Creates a tuple entity with the specified attributes.
     *
     * @param id    the unique identifier of the tuple
     * @param table the table to which the tuple belongs
     * @param name  the tuple name
     * @param rank  the tuple rank
     */
    public TupleEntity(UUID id, TableEntity table, String name, int rank) {
        this.id = id;
        this.table = table;
        this.name = name;
        this.rank = rank;
    }

    /**
     * Returns the unique identifier of the tuple.
     *
     * @return the tuple's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Changes the tuple's identifier.
     *
     * @param id the new tuple UUID
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Returns the table associated with this tuple.
     *
     * @return the owning table entity
     */
    public TableEntity getTable() {
        return table;
    }

    /**
     * Changes the table associated with this tuple.
     *
     * @param table the new owning table entity
     */
    public void setTable(TableEntity table) {
        this.table = table;
    }

    /**
     * Returns the name of the tuple.
     *
     * @return the tuple name
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the tuple's name.
     *
     * @param name the new tuple name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the rank of the tuple.
     *
     * @return the tuple rank
     */
    public int getRank() {
        return rank;
    }

    /**
     * Changes the tuple's rank.
     *
     * @param rank the new tuple rank
     */
    public void setRank(int rank) {
        this.rank = rank;
    }
}