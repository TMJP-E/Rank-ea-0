package uady.arq.proj.domain.property;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class TableSchema {

    private final UUID id;
    private final Map<UUID, PropertyDescriptor> descriptors;

    public TableSchema() {
        this(UUID.randomUUID());
    }

    public TableSchema(UUID id) {
        this.id = Objects.requireNonNull(id, "El identificador del esquema no puede ser nulo.");
        this.descriptors = new LinkedHashMap<>();
    }

    public void addDescriptor(PropertyDescriptor descriptor) {
        Objects.requireNonNull(descriptor, "El descriptor no puede ser nulo.");
        if (descriptors.containsKey(descriptor.getId())) {
            throw new IllegalArgumentException("Ya existe un descriptor con ese identificador.");
        }
        ensureNameIsAvailable(descriptor.getName());
        descriptor.claim(id);

        descriptors.put(descriptor.getId(), descriptor);
    }

    public PropertyDescriptor removeDescriptor(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");
        PropertyDescriptor removed = descriptors.remove(descriptorId);
        if (removed == null) {
            throw new IllegalArgumentException("No existe un descriptor con ese identificador.");
        }
        removed.release(id);

        return removed;
    }

    public void renameDescriptor(UUID descriptorId, String newName) {
        PropertyDescriptor descriptor = getDescriptorOrThrow(descriptorId);
        validateName(newName);

        if (!descriptor.getName().equals(newName)) {
            ensureNameIsAvailable(newName);
            descriptor.changeName(newName);
        }
    }

    public void changeDescriptorDefinition(
            UUID descriptorId,
            ValueType newType,
            boolean newRequired,
            Object newDefaultValue) {
        PropertyDescriptor descriptor = getDescriptorOrThrow(descriptorId);
        descriptor.changeDefinition(newType, newRequired, newDefaultValue);
    }

    public Optional<PropertyDescriptor> getDescriptor(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");
        return Optional.ofNullable(descriptors.get(descriptorId));
    }

    public Map<UUID, PropertyDescriptor> getDescriptors() {
        return Collections.unmodifiableMap(descriptors);
    }

    public Optional<PropertyDescriptor> getDescriptorByName(String name) {
        Objects.requireNonNull(name, "El nombre del descriptor no puede ser nulo.");

        return descriptors.values()
                .stream()
                .filter(d -> d.getName().equals(name))
                .findFirst();
    }

    public PropertyDescriptor getDescriptorOrThrow(UUID descriptorId) {
        return getDescriptor(descriptorId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un descriptor con ese identificador."));
    }

    private void ensureNameIsAvailable(String name) {
        validateName(name);
        boolean exists = descriptors.values()
                .stream()
                .anyMatch(d -> d.getName().equals(name));

        if (exists) {
            throw new IllegalArgumentException("Ya existe un descriptor con ese nombre.");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del descriptor no puede estar vacío.");
        }
    }

    public UUID getId() {
        return id;
    }

}
