
package uady.arq.proj.domain.property;

import java.util.Objects;
import java.util.UUID;

/**
 * Defines the structure and validation rules of a dynamic table property.
 *
 * <p>
 * A property descriptor specifies the property's identifier, name, value
 * type, required status, and optional default value. It also maintains its
 * association with a {@link TableSchema} through its schema identifier.
 * </p>
 *
 * <p>
 * Descriptors are responsible for validating property values and ensuring
 * that default values conform to their declared type.
 * </p>
 */
public class PropertyDescriptor {

    private final UUID id;
    private String name;
    private ValueType valueType;
    private boolean required;
    private Object defaultValue;
    private UUID schemaId;

    /**
     * Creates a property descriptor with the specified attributes.
     *
     * @param id           the unique identifier of the descriptor
     * @param name         the name of the property
     * @param valueType    the type of values accepted by the property
     * @param required     whether the property must have a non-null value
     * @param defaultValue the optional default value assigned to the property
     * @throws NullPointerException     if the identifier, name, or value type is
     *                                  null
     * @throws IllegalArgumentException if the name is blank or the default value
     *                                  does not match the declared value type
     */
    public PropertyDescriptor(
            UUID id,
            String name,
            ValueType valueType,
            boolean required,
            Object defaultValue) {
        this.id = Objects.requireNonNull(id, "El identificador del descriptor no puede ser nulo.");
        this.name = Objects.requireNonNull(name, "El nombre no puede ser nulo.");
        if (name.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }

        this.valueType = Objects.requireNonNull(valueType, "El tipo de datos no puede ser nulo.");
        validateDefaultValue(valueType, defaultValue);

        this.required = required;
        this.defaultValue = defaultValue;
    }

    /**
     * Creates a property descriptor with a randomly generated identifier.
     *
     * @param name         the name of the property
     * @param valueType    the type of values accepted by the property
     * @param required     whether the property must have a non-null value
     * @param defaultValue the optional default value assigned to the property
     * @throws NullPointerException     if the name or value type is null
     * @throws IllegalArgumentException if the name is blank or the default value
     *                                  does not match the declared value type
     */
    public PropertyDescriptor(
            String name,
            ValueType valueType,
            boolean required,
            Object defaultValue) {
        this(
                UUID.randomUUID(),
                name,
                valueType,
                required,
                defaultValue);
    }

    /**
     * Validates a value against this descriptor's type and required constraint.
     *
     * <p>
     * Null values are rejected when the property is required. Non-null values
     * must match the descriptor's declared {@link ValueType}.
     * </p>
     *
     * @param value the value to validate
     * @throws IllegalArgumentException if the value is null and the property
     *                                  is required, or if its type does not match
     *                                  the declared value type
     */
    public void validate(Object value) {
        if (value == null) {
            if (required) {
                throw new IllegalArgumentException("La propiedad '" + name + "' es obligatoria.");
            }
        } else if (!valueType.accepts(value)) {
            throw new IllegalArgumentException(
                    "Tipo invalido para la propiedad '" + name + "'. Esperado: " + valueType + ".");
        }
    }

    /**
     * Validates that a default value is compatible with the specified value type.
     *
     * <p>
     * Null default values are allowed regardless of the required status.
     * Required-value constraints are enforced separately during value validation.
     * </p>
     *
     * @param type         the value type against which the default value is
     *                     validated
     * @param defaultValue the default value to validate
     * @throws IllegalArgumentException if the default value does not match
     *                                  the specified type
     */
    private void validateDefaultValue(ValueType type, Object defaultValue) {
        if (defaultValue == null) {
            return;
        }
        if (!type.accepts(defaultValue)) {
            throw new IllegalArgumentException("El valor por defecto no concuerda con el tipo: " + type + ".");
        }
    }

    /**
     * Changes the name of this property descriptor.
     *
     * @param newName the new property name
     */
    void changeName(String newName) {
        this.name = newName;
    }

    /**
     * Updates the definition of this property descriptor.
     *
     * <p>
     * The new type and default value are validated before the descriptor's
     * definition is modified.
     * </p>
     *
     * @param newType         the new value type
     * @param newRequired     whether the property must have a non-null value
     * @param newDefaultValue the new optional default value
     * @throws NullPointerException     if the new value type is null
     * @throws IllegalArgumentException if the new default value does not match
     *                                  the specified type
     */
    void changeDefinition(ValueType newType, boolean newRequired, Object newDefaultValue) {
        Objects.requireNonNull(newType, "El tipo de propiedad no puede ser nulo.");
        validateDefaultValue(newType, newDefaultValue);

        this.valueType = newType;
        this.required = newRequired;
        this.defaultValue = newDefaultValue;
    }

    /**
     * Associates this descriptor with a schema.
     *
     * @param schemaId the identifier of the schema claiming this descriptor
     * @throws IllegalStateException if the descriptor already belongs to a schema
     */
    void claim(UUID schemaId) {
        if (this.schemaId != null) {
            throw new IllegalStateException("El descriptor ya pertenece a un esquema.");
        }
        this.schemaId = schemaId;
    }

    /**
     * Removes this descriptor's association with the specified schema.
     *
     * @param schemaId the identifier of the schema releasing this descriptor
     * @throws IllegalStateException if the descriptor does not belong to the
     *                               specified schema
     */
    void release(UUID schemaId) {
        if (!Objects.equals(this.schemaId, schemaId)) {
            throw new IllegalStateException("El descriptor no pertenece a este esquema.");
        }
        this.schemaId = null;
    }

    /**
     * Returns the unique identifier of this descriptor.
     *
     * @return the descriptor's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the name of this property.
     *
     * @return the property name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the declared value type of this property.
     *
     * @return the property's value type
     */
    public ValueType getValueType() {
        return valueType;
    }

    /**
     * Indicates whether this property requires a non-null value.
     *
     * @return {@code true} if the property is required; {@code false} otherwise
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * Returns the default value defined for this property.
     *
     * @return the default value, or {@code null} if no default value is defined
     */
    public Object getDefaultValue() {
        return defaultValue;
    }
}
