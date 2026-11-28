
package uady.arq.proj.domain.tuple;

import uady.arq.proj.domain.property.Property;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Represents a record within the dynamic table.
 *
 * <p>
 * A tuple contains a unique identifier, a name, a rank, and a collection
 * of {@link Property} instances associated with property descriptor
 * identifiers.
 * </p>
 *
 * <p>
 * Each descriptor can be associated with at most one property within a tuple.
 * The tuple also enforces constraints on its name and rank.
 * </p>
 */
public class Tuple {

    private final UUID id;
    private String name;
    private int rank;
    private final Map<UUID, Property> properties;

    /**
     * Creates a tuple with the specified identifier, name, and rank.
     *
     * @param id   the unique identifier of the tuple
     * @param name the name of the tuple
     * @param rank the rank of the tuple, between 0 and 9 inclusive
     * @throws NullPointerException     if the identifier is null
     * @throws IllegalArgumentException if the name is null or blank, or the
     *                                  rank is outside the permitted range
     */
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

    /**
     * Creates a tuple with a randomly generated identifier.
     *
     * @param name the name of the tuple
     * @param rank the rank of the tuple, between 0 and 9 inclusive
     * @throws IllegalArgumentException if the name is null or blank, or the
     *                                  rank is outside the permitted range
     */
    public Tuple(String name, int rank) {
        this(UUID.randomUUID(), name, rank);
    }

    /**
     * Adds a property to this tuple.
     *
     * <p>
     * The property is indexed by the identifier of its associated descriptor.
     * A tuple cannot contain multiple properties associated with the same
     * descriptor.
     * </p>
     *
     * @param property the property to add
     * @throws NullPointerException     if the property is null
     * @throws IllegalArgumentException if a property associated with the same
     *                                  descriptor identifier already exists
     */
    public void addProperty(Property property) {
        Objects.requireNonNull(property, "La propiedad no puede ser nula.");
        UUID descriptorId = property.getDescriptor().getId();
        if (properties.containsKey(descriptorId)) {
            throw new IllegalArgumentException("El registro ya contiene una propiedad con este descriptor.");
        }

        properties.put(descriptorId, property);
    }

    /**
     * Retrieves a property associated with the specified descriptor identifier.
     *
     * @param descriptorId the identifier of the property descriptor
     * @return an {@link Optional} containing the property if found,
     *         or an empty optional otherwise
     * @throws NullPointerException if the descriptor identifier is null
     */
    public Optional<Property> getProperty(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");

        return Optional.ofNullable(properties.get(descriptorId));
    }

    /**
     * Updates the value of a property associated with the specified descriptor.
     *
     * <p>
     * The new value is validated by the property against its associated
     * descriptor before being assigned.
     * </p>
     *
     * @param descriptorId the identifier of the property descriptor
     * @param newValue     the new value to assign
     * @throws IllegalArgumentException if the property does not exist or the
     *                                  new value violates its descriptor's
     *                                  validation rules
     */
    public void updateProperty(UUID descriptorId, Object newValue) {
        Property property = properties.get(descriptorId);
        if (property == null) {
            throw new IllegalArgumentException("La propiedad solicitada no existe en el registro.");
        }

        property.updateValue(newValue);
    }

    /**
     * Removes a property associated with the specified descriptor identifier.
     *
     * @param descriptorId the identifier of the property descriptor
     * @throws NullPointerException     if the descriptor identifier is null
     * @throws IllegalArgumentException if no property associated with the
     *                                  specified descriptor exists
     */
    public void removeProperty(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");
        if (properties.remove(descriptorId) == null) {
            throw new IllegalArgumentException("La propiedad solicitada no existe en el registro.");
        }
    }

    /**
     * Changes the rank of this tuple.
     *
     * @param newRank the new rank, between 0 and 9 inclusive
     * @throws IllegalArgumentException if the new rank is outside the permitted
     *                                  range
     */
    public void changeRank(int newRank) {
        validateRank(newRank);
        this.rank = newRank;
    }

    /**
     * Validates that a rank is within the permitted range.
     *
     * @param rank the rank to validate
     * @throws IllegalArgumentException if the rank is less than 0 or greater than 9
     */
    private void validateRank(int rank) {
        if (rank < 0 || rank > 9) {
            throw new IllegalArgumentException("El rango de la tupla debe estar entre 0 y 9.");
        }
    }

    /**
     * Changes the name of this tuple.
     *
     * @param newName the new tuple name
     * @throws IllegalArgumentException if the new name is null or blank
     */
    public void changeName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("El nombre del registro no puede estar vacío.");
        }

        this.name = newName;
    }

    /**
     * Returns the unique identifier of this tuple.
     *
     * @return the tuple's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the name of this tuple.
     *
     * @return the tuple's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the current rank of this tuple.
     *
     * @return the tuple's rank, between 0 and 9 inclusive
     */
    public int getRank() {
        return rank;
    }

    /**
     * Retrieves a property by its associated descriptor identifier.
     *
     * <p>
     * This method delegates to {@link #getProperty(UUID)}.
     * </p>
     *
     * @param descriptorId the identifier of the property descriptor
     * @return an {@link Optional} containing the property if found,
     *         or an empty optional otherwise
     * @throws NullPointerException if the descriptor identifier is null
     */
    public Optional<Property> getPropertyByDescriptorId(UUID descriptorId) {
        return getProperty(descriptorId);
    }

    /**
     * Returns an unmodifiable view of the properties contained in this tuple.
     *
     * <p>
     * Properties are indexed by their associated descriptor identifiers.
     * The returned map cannot be used to add or remove entries.
     * </p>
     *
     * @return an unmodifiable map of descriptor identifiers and their
     *         corresponding properties
     */
    public Map<UUID, Property> getProperties() {
        return Collections.unmodifiableMap(properties);
    }
}
