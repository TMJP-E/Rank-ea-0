
package uady.arq.proj.domain.property;

import java.util.Objects;
import java.util.UUID;

public class PropertyDescriptor {

    private final UUID id;
    private String name;
    private ValueType valueType;
    private boolean required;
    private Object defaultValue;
    private UUID schemaId;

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

    private void validateDefaultValue(ValueType type, Object defaultValue) {
        if (defaultValue == null) {
            return;
        }
        if (!type.accepts(defaultValue)) {
            throw new IllegalArgumentException("El valor por defecto no concuerda con el tipo: " + type + ".");
        }
    }

    void changeName(String newName) {
        this.name = newName;
    }

    void changeDefinition(ValueType newType, boolean newRequired, Object newDefaultValue) {
        Objects.requireNonNull(newType, "El tipo de propiedad no puede ser nulo.");
        validateDefaultValue(newType, newDefaultValue);

        this.valueType = newType;
        this.required = newRequired;
        this.defaultValue = newDefaultValue;
    }

    void claim(UUID schemaId) {
        if (this.schemaId != null) {
            throw new IllegalStateException("El descriptor ya pertenece a un esquema.");
        }
        this.schemaId = schemaId;
    }

    void release(UUID schemaId) {
        if (!Objects.equals(this.schemaId, schemaId)) {
            throw new IllegalStateException("El descriptor no pertenece a este esquema.");
        }
        this.schemaId = null;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ValueType getValueType() {
        return valueType;
    }

    public boolean isRequired() {
        return required;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }
}
