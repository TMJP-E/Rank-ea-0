
package uady.arq.proj.domain.property;

import java.util.Objects;
import java.util.UUID;

public class Property {

    private final UUID id;
    private final PropertyDescriptor descriptor;

    private Object value;

    public Property(
            UUID id,
            PropertyDescriptor descriptor,
            Object value) {
        this.id = Objects.requireNonNull(id, "El identificador de la propiedad no puede ser nulo.");

        this.descriptor = Objects.requireNonNull(descriptor, "El descriptor de la propiedad no puede ser nulo.");

        descriptor.validate(value);
        this.value = value;
    }

    public Property(
            PropertyDescriptor descriptor,
            Object value) {
        this(
                UUID.randomUUID(),
                descriptor,
                value);
    }

    public void updateValue(Object newValue) {
        descriptor.validate(newValue);
        this.value = newValue;
    }

    public UUID getId() {
        return id;
    }

    public PropertyDescriptor getDescriptor() {
        return descriptor;
    }

    public Object getValue() {
        return value;
    }
}