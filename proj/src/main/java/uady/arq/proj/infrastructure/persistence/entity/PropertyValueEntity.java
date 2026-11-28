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
 * Represents the persistence entity for a property value.
 *
 * <p>
 * Maps individual property values to the PROPERTY_VALUE database table.
 * Each property value belongs to a tuple and references the property
 * descriptor that defines its type and validation requirements.
 * </p>
 *
 * <p>
 * The entity stores the associated table identifier, tuple, descriptor,
 * and property value. UUID identifiers are persisted as CHAR values,
 * while property values are stored as LONGTEXT to accommodate the
 * textual representation of different supported types.
 * </p>
 *
 * <p>
 * Relationships with tuple and descriptor entities are configured
 * for lazy loading.
 * </p>
 */
@Entity
@Table(name = "PROPERTY_VALUE")
public class PropertyValueEntity {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "table_id", nullable = false, length = 36)
    private UUID tableId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tuple_id", nullable = false)
    private TupleEntity tuple;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "descriptor_id", nullable = false)
    private PropertyDescriptorEntity descriptor;

    @Column(name = "value", columnDefinition = "LONGTEXT")
    private String value;

    /**
     * Creates an empty property value entity.
     *
     * <p>
     * This constructor is protected to allow JPA to instantiate the
     * entity during persistence operations.
     * </p>
     */
    protected PropertyValueEntity() {
    }

    /**
     * Creates a property value entity with the specified attributes.
     *
     * @param id         the unique identifier of the property value
     * @param tableId    the identifier of the associated table
     * @param tuple      the tuple containing this property value
     * @param descriptor the descriptor defining this property
     * @param value      the textual representation of the property value
     */
    public PropertyValueEntity(UUID id, UUID tableId, TupleEntity tuple,
            PropertyDescriptorEntity descriptor, String value) {
        this.id = id;
        this.tableId = tableId;
        this.tuple = tuple;
        this.descriptor = descriptor;
        this.value = value;
    }

    /**
     * Returns the unique identifier of the property value.
     *
     * @return the property value's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Changes the property value's identifier.
     *
     * @param id the new property value UUID
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Returns the identifier of the table associated with this property value.
     *
     * @return the table's UUID
     */
    public UUID getTableId() {
        return tableId;
    }

    /**
     * Changes the identifier of the associated table.
     *
     * @param tableId the new table UUID
     */
    public void setTableId(UUID tableId) {
        this.tableId = tableId;
    }

    /**
     * Returns the tuple containing this property value.
     *
     * @return the associated tuple entity
     */
    public TupleEntity getTuple() {
        return tuple;
    }

    /**
     * Changes the tuple associated with this property value.
     *
     * @param tuple the new associated tuple entity
     */
    public void setTuple(TupleEntity tuple) {
        this.tuple = tuple;
    }

    /**
     * Returns the descriptor defining this property value.
     *
     * @return the associated property descriptor entity
     */
    public PropertyDescriptorEntity getDescriptor() {
        return descriptor;
    }

    /**
     * Changes the descriptor associated with this property value.
     *
     * @param descriptor the new property descriptor entity
     */
    public void setDescriptor(PropertyDescriptorEntity descriptor) {
        this.descriptor = descriptor;
    }

    /**
     * Returns the textual representation of the property value.
     *
     * @return the property value, or null if no value is assigned
     */
    public String getValue() {
        return value;
    }

    /**
     * Changes the property value.
     *
     * @param value the new textual representation of the property value,
     *              or null if no value is assigned
     */
    public void setValue(String value) {
        this.value = value;
    }
}