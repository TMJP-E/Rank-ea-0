
package uady.arq.proj.domain.property;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a property value associated with a property descriptor.
 *
 * <p>
 * A property stores its own identifier, the descriptor that defines its
 * structure and validation rules, and its current value.
 * </p>
 *
 * <p>
 * Values are validated against their associated descriptor whenever the
 * property is created or updated.
 * </p>
 */
public class Property {

    private final UUID id;
    private final PropertyDescriptor descriptor;

    private Object value;

    /**
     * Creates a property with the specified identifier, descriptor, and value.
     *
     * <p>
     * The supplied value is validated against the descriptor before the
     * property is initialized.
     * </p>
     *
     * @param id         the unique identifier of the property
     * @param descriptor the descriptor defining the property's type and constraints
     * @param value      the initial property value
     * @throws NullPointerException     if the identifier or descriptor is null
     * @throws IllegalArgumentException if the value violates the descriptor's
     *                                  validation rules
     */
    public Property(
            UUID id,
            PropertyDescriptor descriptor,
            Object value) {
        this.id = Objects.requireNonNull(id, "El identificador de la propiedad no puede ser nulo.");

        this.descriptor = Objects.requireNonNull(descriptor, "El descriptor de la propiedad no puede ser nulo.");

        descriptor.validate(value);
        this.value = value;
    }

    /**
     * Creates a property with a randomly generated identifier.
     *
     * @param descriptor the descriptor defining the property's type and constraints
     * @param value      the initial property value
     * @throws NullPointerException     if the descriptor is null
     * @throws IllegalArgumentException if the value violates the descriptor's
     *                                  validation rules
     */
    public Property(
            PropertyDescriptor descriptor,
            Object value) {
        this(
                UUID.randomUUID(),
                descriptor,
                value);
    }

    /**
     * Updates the property's current value.
     *
     * <p>
     * The new value is validated against the associated descriptor before
     * replacing the existing value.
     * </p>
     *
     * @param newValue the new value to assign to the property
     * @throws IllegalArgumentException if the new value violates the descriptor's
     *                                  validation rules
     */
    public void updateValue(Object newValue) {
        descriptor.validate(newValue);
        this.value = newValue;
    }

    /**
     * Returns the unique identifier of this property.
     *
     * @return the property's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the descriptor associated with this property.
     *
     * @return the property's descriptor
     */
    public PropertyDescriptor getDescriptor() {
        return descriptor;
    }

    /**
     * Returns the property's current value.
     *
     * @return the current property value, which may be null
     */
    public Object getValue() {
        return value;
    }
}
