
package uady.arq.proj.domain.tuple;

import uady.arq.proj.domain.property.Property;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Tuple {

    private final UUID id;
    private String name;
    private int rank;
    private final Map<UUID, Property> properties;

    public Tuple(UUID id, String name, int rank) {
        this.id = Objects.requireNonNull(id, "El identificador del registro no puede ser nulo.");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del registro no puede estar vacío.");
        }
        validateRank(rank);

        this.name = name;
        this.rank = rank;
        this.properties = new HashMap<>();
    }

    public Tuple(String name, int rank) {
        this(UUID.randomUUID(), name, rank);
    }

    public void addProperty(Property property) {
        Objects.requireNonNull(property, "La propiedad no puede ser nula.");
        UUID descriptorId = property.getDescriptor().getId();
        if (properties.containsKey(descriptorId)) {
            throw new IllegalArgumentException("El registro ya contiene una propiedad con este descriptor.");
        }

        properties.put(descriptorId, property);
    }

    public Optional<Property> getProperty(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");

        return Optional.ofNullable(properties.get(descriptorId));
    }

    public void updateProperty(UUID descriptorId, Object newValue) {
        Property property = properties.get(descriptorId);
        if (property == null) {
            throw new IllegalArgumentException("La propiedad solicitada no existe en el registro.");
        }

        property.updateValue(newValue);
    }

    public void removeProperty(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");
        if (properties.remove(descriptorId) == null) {
            throw new IllegalArgumentException("La propiedad solicitada no existe en el registro.");
        }
    }

    public void changeRank(int newRank) {
        validateRank(newRank);
        this.rank = newRank;
    }

    private void validateRank(int rank) {
        if (rank < 0 || rank > 9) {
            throw new IllegalArgumentException("El rango de la tupla debe estar entre 0 y 9.");
        }
    }

    public void changeName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("El nombre del registro no puede estar vacío.");
        }

        this.name = newName;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getRank() {
        return rank;
    }

    public Optional<Property> getPropertyByDescriptorId(UUID descriptorId) {
        return getProperty(descriptorId);
    }

    public Map<UUID, Property> getProperties() {
        return Collections.unmodifiableMap(properties);
    }
}
