
package uady.arq.proj.domain.property;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Represents the schema of a dynamic table by maintaining its property
 * descriptors.
 *
 * <p>
 * The schema manages the collection of {@link PropertyDescriptor} instances
 * that define the structure and validation rules of the table's properties.
 * </p>
 *
 * <p>
 * It ensures that descriptor identifiers and names are unique within the
 * schema and maintains ownership associations between descriptors and itself.
 * </p>
 *
 * <p>
 * Descriptors are stored in insertion order.
 * </p>
 */
public class TableSchema {

    private final UUID id;
    private final Map<UUID, PropertyDescriptor> descriptors;

    /**
     * Creates an empty schema with a randomly generated identifier.
     */
    public TableSchema() {
        this(UUID.randomUUID());
    }

    /**
     * Creates an empty schema with the specified identifier.
     *
     * @param id the unique identifier of the schema
     * @throws NullPointerException if the identifier is null
     */
    public TableSchema(UUID id) {
        this.id = Objects.requireNonNull(id, "El identificador del esquema no puede ser nulo.");
        this.descriptors = new LinkedHashMap<>();
    }

    /**
     * Adds a property descriptor to the schema.
     *
     * <p>
     * The descriptor must have a unique identifier and name within the schema.
     * Once added, the schema claims ownership of the descriptor.
     * </p>
     *
     * @param descriptor the descriptor to add
     * @throws NullPointerException     if the descriptor is null
     * @throws IllegalArgumentException if a descriptor with the same identifier
     *                                  or name already exists
     * @throws IllegalStateException    if the descriptor already belongs to another
     *                                  schema
     */
    public void addDescriptor(PropertyDescriptor descriptor) {
        Objects.requireNonNull(descriptor, "El descriptor no puede ser nulo.");
        if (descriptors.containsKey(descriptor.getId())) {
            throw new IllegalArgumentException("Ya existe un descriptor con ese identificador.");
        }
        ensureNameIsAvailable(descriptor.getName());
        descriptor.claim(id);

        descriptors.put(descriptor.getId(), descriptor);
    }

    /**
     * Removes a property descriptor from the schema.
     *
     * <p>
     * The removed descriptor is released from the schema, allowing it to
     * be associated with another schema.
     * </p>
     *
     * @param descriptorId the identifier of the descriptor to remove
     * @return the removed property descriptor
     * @throws NullPointerException     if the descriptor identifier is null
     * @throws IllegalArgumentException if no descriptor with the specified
     *                                  identifier exists
     * @throws IllegalStateException    if the descriptor is not associated with
     *                                  this schema
     */
    public PropertyDescriptor removeDescriptor(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");
        PropertyDescriptor removed = descriptors.remove(descriptorId);
        if (removed == null) {
            throw new IllegalArgumentException("No existe un descriptor con ese identificador.");
        }
        removed.release(id);

        return removed;
    }

    /**
     * Changes the name of an existing property descriptor.
     *
     * <p>
     * The new name must be non-null, non-blank, and unique within the schema.
     * </p>
     *
     * @param descriptorId the identifier of the descriptor to rename
     * @param newName      the new descriptor name
     * @throws IllegalArgumentException if the descriptor does not exist, the new
     *                                  name is invalid, or another descriptor
     *                                  already uses that name
     */
    public void renameDescriptor(UUID descriptorId, String newName) {
        PropertyDescriptor descriptor = getDescriptorOrThrow(descriptorId);
        validateName(newName);

        if (!descriptor.getName().equals(newName)) {
            ensureNameIsAvailable(newName);
            descriptor.changeName(newName);
        }
    }

    /**
     * Updates the definition of an existing property descriptor.
     *
     * @param descriptorId    the identifier of the descriptor to update
     * @param newType         the new value type
     * @param newRequired     whether the property must have a non-null value
     * @param newDefaultValue the new optional default value
     * @throws IllegalArgumentException if the descriptor does not exist or the
     *                                  new default value is incompatible with the
     *                                  specified type
     * @throws NullPointerException     if the new type is null
     */
    public void changeDescriptorDefinition(
            UUID descriptorId,
            ValueType newType,
            boolean newRequired,
            Object newDefaultValue) {
        PropertyDescriptor descriptor = getDescriptorOrThrow(descriptorId);
        descriptor.changeDefinition(newType, newRequired, newDefaultValue);
    }

    /**
     * Retrieves a descriptor by its identifier.
     *
     * @param descriptorId the identifier of the descriptor to retrieve
     * @return an {@link Optional} containing the descriptor if found,
     *         or an empty optional otherwise
     * @throws NullPointerException if the descriptor identifier is null
     */
    public Optional<PropertyDescriptor> getDescriptor(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador del descriptor no puede ser nulo.");
        return Optional.ofNullable(descriptors.get(descriptorId));
    }

    /**
     * Returns an unmodifiable view of the schema's property descriptors.
     *
     * <p>
     * The returned map preserves the insertion order of the descriptors
     * and cannot be used to add or remove entries.
     * </p>
     *
     * @return an unmodifiable map of descriptor identifiers and their
     *         corresponding descriptors
     */
    public Map<UUID, PropertyDescriptor> getDescriptors() {
        return Collections.unmodifiableMap(descriptors);
    }

    /**
     * Searches for a property descriptor by its name.
     *
     * @param name the name of the descriptor to find
     * @return an {@link Optional} containing the matching descriptor if found,
     *         or an empty optional otherwise
     * @throws NullPointerException if the name is null
     */
    public Optional<PropertyDescriptor> getDescriptorByName(String name) {
        Objects.requireNonNull(name, "El nombre del descriptor no puede ser nulo.");

        return descriptors.values()
                .stream()
                .filter(d -> d.getName().equals(name))
                .findFirst();
    }

    /**
     * Retrieves a descriptor by its identifier, throwing an exception if absent.
     *
     * @param descriptorId the identifier of the descriptor to retrieve
     * @return the matching property descriptor
     * @throws IllegalArgumentException if no descriptor with the specified
     *                                  identifier exists
     * @throws NullPointerException     if the descriptor identifier is null
     */
    public PropertyDescriptor getDescriptorOrThrow(UUID descriptorId) {
        return getDescriptor(descriptorId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un descriptor con ese identificador."));
    }

    /**
     * Ensures that a descriptor name is valid and not already used in the schema.
     *
     * @param name the name to check
     * @throws IllegalArgumentException if the name is null, blank, or already
     *                                  assigned to another descriptor
     */
    private void ensureNameIsAvailable(String name) {
        validateName(name);
        boolean exists = descriptors.values()
                .stream()
                .anyMatch(d -> d.getName().equals(name));

        if (exists) {
            throw new IllegalArgumentException("Ya existe un descriptor con ese nombre.");
        }
    }

    /**
     * Validates that a descriptor name is non-null and non-blank.
     *
     * @param name the name to validate
     * @throws IllegalArgumentException if the name is null or blank
     */
    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del descriptor no puede estar vacío.");
        }
    }

    /**
     * Returns the unique identifier of this schema.
     *
     * @return the schema's UUID
     */
    public UUID getId() {
        return id;
    }

}
