package uady.arq.proj.infrastructure.persistence.entity;

import uady.arq.proj.domain.property.ValueType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Represents the persistence entity for a property descriptor.
 *
 * <p>
 * Maps property descriptor definitions to the PROPERTY_DESCRIPTOR
 * database table. Each descriptor belongs to a table and stores its
 * name, value type, required status, and optional default value.
 * </p>
 *
 * <p>
 * This entity uses JPA annotations to define its relational mapping.
 * UUID identifiers are stored as CHAR values, while value types are
 * persisted using their enum names. The associated table is loaded
 * lazily.
 * </p>
 *
 * <p>
 * Default values are stored as LONGTEXT to accommodate the textual
 * representation of different supported property types.
 * </p>
 */
@Entity
@Table(name = "PROPERTY_DESCRIPTOR")
public class PropertyDescriptorEntity {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "table_id", nullable = false)
    private TableEntity table;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type", nullable = false, length = 16)
    private ValueType valueType;

    @Column(name = "required", nullable = false)
    private boolean required;

    @Column(name = "default_value", columnDefinition = "LONGTEXT")
    private String defaultValue;

    /**
     * Creates an empty property descriptor entity.
     *
     * <p>
     * This constructor is protected to allow JPA to instantiate the
     * entity during persistence operations.
     * </p>
     */
    protected PropertyDescriptorEntity() {
    }

    /**
     * Creates a property descriptor entity with the specified attributes.
     *
     * @param id           the unique identifier of the descriptor
     * @param table        the table to which the descriptor belongs
     * @param name         the descriptor name
     * @param valueType    the type of values accepted by the descriptor
     * @param required     whether the property is required
     * @param defaultValue the textual representation of the default value
     */
    public PropertyDescriptorEntity(UUID id, TableEntity table, String name,
            ValueType valueType, boolean required, String defaultValue) {
        this.id = id;
        this.table = table;
        this.name = name;
        this.valueType = valueType;
        this.required = required;
        this.defaultValue = defaultValue;
    }

    /**
     * Returns the unique identifier of the descriptor.
     *
     * @return the descriptor's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Changes the descriptor's identifier.
     *
     * @param id the new descriptor UUID
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Returns the table associated with this descriptor.
     *
     * @return the owning table entity
     */
    public TableEntity getTable() {
        return table;
    }

    /**
     * Changes the table associated with this descriptor.
     *
     * @param table the new owning table entity
     */
    public void setTable(TableEntity table) {
        this.table = table;
    }

    /**
     * Returns the name of the descriptor.
     *
     * @return the descriptor name
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the descriptor's name.
     *
     * @param name the new descriptor name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the value type associated with the descriptor.
     *
     * @return the descriptor's value type
     */
    public ValueType getValueType() {
        return valueType;
    }

    /**
     * Changes the descriptor's value type.
     *
     * @param valueType the new value type
     */
    public void setValueType(ValueType valueType) {
        this.valueType = valueType;
    }

    /**
     * Indicates whether the property is required.
     *
     * @return true if the property is required, false otherwise
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * Changes the required status of the property.
     *
     * @param required true if the property must be required
     */
    public void setRequired(boolean required) {
        this.required = required;
    }

    /**
     * Returns the textual representation of the descriptor's default value.
     *
     * @return the default value, or null if none is defined
     */
    public String getDefaultValue() {
        return defaultValue;
    }

    /**
     * Changes the descriptor's default value.
     *
     * @param defaultValue the new textual representation of the default value,
     *                     or null if no default value is defined
     */
    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
}