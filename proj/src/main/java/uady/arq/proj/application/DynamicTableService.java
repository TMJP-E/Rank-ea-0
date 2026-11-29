
package uady.arq.proj.application;

import uady.arq.proj.domain.property.PropertyDescriptor;
import uady.arq.proj.domain.property.ValueType;
import uady.arq.proj.domain.table.Table;
import uady.arq.proj.domain.tuple.Tuple;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Coordinates application use cases for managing the dynamic table,
 * its property descriptors, and its tuples.
 *
 * <p>
 * The service retrieves the table aggregate through {@link TableRepository},
 * delegates business operations to the domain model, and persists the
 * resulting state.
 * </p>
 *
 * <p>
 * If no table exists in the repository, the service creates one using
 * the configured table name before executing the requested operation.
 * </p>
 */
@Service
public class DynamicTableService {

    private final TableRepository repository;
    private final String tableName;

    /**
     * Creates the service with the required repository and configured table name.
     *
     * @param repository the repository used to retrieve and persist the table
     * @param tableName  the configured name of the dynamic table
     * @throws NullPointerException     if the repository is null
     * @throws IllegalArgumentException if the table name is null or blank
     */
    public DynamicTableService(TableRepository repository, @Value("${app.table-name}") String tableName) {
        this.repository = Objects.requireNonNull(repository, "El repositorio no puede ser nulo.");
        if (tableName == null || tableName.isBlank()) {
            throw new IllegalArgumentException("El nombre de la tabla no puede estar vacío.");
        }

        this.tableName = tableName;
    }

    /**
     * Creates a tuple using the current table schema and persists the updated
     * table.
     *
     * <p>
     * Missing property values are handled by the domain model according to
     * their descriptor default values.
     * </p>
     *
     * @param name   the name of the tuple
     * @param rank   the tuple rank, between 0 and 9 inclusive
     * @param values the supplied property values, indexed by descriptor UUID
     * @return the newly created tuple
     * @throws IllegalArgumentException if tuple creation or validation fails
     */
    public Tuple createTuple(String name, int rank, Map<UUID, Object> values) {
        Table table = getTable();
        Tuple tuple = table.createTuple(name, rank, values);
        repository.save(table);
        return tuple;
    }

    /**
     * Retrieves all tuples contained in the table.
     *
     * <p>
     * The returned list is an unmodifiable copy of the table's tuple collection.
     * </p>
     *
     * @return an immutable list containing all tuples
     */
    public List<Tuple> getAllTuples() {
        return List.copyOf(getTable().getTuples().values());
    }

    /**
     * Updates an existing tuple's name, rank, and supplied property values.
     *
     * <p>
     * All supplied property values are validated against their corresponding
     * descriptors before any tuple modifications are applied.
     * Properties omitted from the supplied map retain their current values.
     * </p>
     *
     * @param tupleId the identifier of the tuple to update
     * @param newName the new tuple name
     * @param rank    the new tuple rank, between 0 and 9 inclusive
     * @param values  the property values to update, indexed by descriptor UUID
     * @throws NullPointerException     if the tuple identifier or values map is
     *                                  null
     * @throws IllegalArgumentException if the tuple or a referenced descriptor
     *                                  does not exist, a property value is invalid,
     *                                  or the new name violates domain constraints
     */
    public void updateTuple(UUID tupleId, String newName, int rank, Map<UUID, Object> values) {
        Objects.requireNonNull(tupleId, "El identificador del registro no puede ser nulo.");
        Objects.requireNonNull(values, "Los valores del registro no pueden ser nulos.");

        Table table = getTable();
        Tuple tuple = table.getTuple(tupleId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un registro con ese identificador."));

        for (Map.Entry<UUID, Object> entry : values.entrySet()) {
            PropertyDescriptor descriptor = table.getSchema()
                    .getDescriptorOrThrow(entry.getKey());
            descriptor.validate(entry.getValue());
        }

        table.renameTuple(tupleId, newName);
        tuple.changeRank(rank);

        for (Map.Entry<UUID, Object> entry : values.entrySet()) {
            tuple.updateProperty(entry.getKey(), entry.getValue());
        }

        repository.save(table);
    }

    /**
     * Deletes multiple tuples from the table and persists the updated state.
     *
     * <p>
     * Duplicate identifiers are removed while preserving their insertion order.
     * All identifiers are checked for null values and existence before any
     * tuple is removed, preventing partial deletion when an identifier is invalid.
     * </p>
     *
     * <p>
     * If the collection is empty, no repository operation is performed.
     * </p>
     *
     * @param tupleIds the identifiers of the tuples to delete
     * @throws NullPointerException     if the collection or any identifier is null
     * @throws IllegalArgumentException if any specified tuple does not exist
     */
    public void deleteTuples(Collection<UUID> tupleIds) {
        Objects.requireNonNull(tupleIds, "Los identificadores no pueden ser nulos.");

        LinkedHashSet<UUID> uniqueIds = new LinkedHashSet<>(tupleIds);
        if (uniqueIds.isEmpty()) {
            return;
        }

        Table table = getTable();

        for (UUID tupleId : uniqueIds) {
            Objects.requireNonNull(tupleId, "El identificador del registro no puede ser nulo.");

            if (table.getTuple(tupleId).isEmpty()) {
                throw new IllegalArgumentException(
                        "No existe un registro con ese identificador.");
            }
        }

        for (UUID tupleId : uniqueIds) {
            table.removeTuple(tupleId);
        }

        repository.save(table);
    }

    /**
     * Creates and adds a property descriptor to the table schema.
     *
     * <p>
     * The domain model validates the descriptor and initializes its
     * corresponding property in existing tuples when applicable.
     * </p>
     *
     * @param name         the property name
     * @param type         the property's value type
     * @param required     whether the property requires a non-null value
     * @param defaultValue the default value assigned when no value is supplied
     * @return the newly created property descriptor
     * @throws IllegalArgumentException if the descriptor violates domain
     *                                  validation or schema constraints
     * @throws NullPointerException     if a required descriptor argument is null
     */
    public PropertyDescriptor addProperty(String name, ValueType type,
            boolean required, Object defaultValue) {
        PropertyDescriptor descriptor = new PropertyDescriptor(name, type, required, defaultValue);

        Table table = getTable();
        table.addDescriptor(descriptor);
        repository.save(table);

        return descriptor;
    }

    /**
     * Retrieves all property descriptors defined in the table schema.
     *
     * <p>
     * The returned list is an immutable copy of the schema's descriptor collection.
     * </p>
     *
     * @return an immutable list containing all property descriptors
     */
    public List<PropertyDescriptor> getProperties() {
        return List.copyOf(getTable().getSchema().getDescriptors().values());
    }

    /**
     * Updates the definition of an existing property descriptor.
     *
     * <p>
     * The method verifies that the new name is not already assigned to
     * another descriptor. It then updates the descriptor's type,
     * required status, and default value, allowing the domain model to
     * migrate existing tuple values when necessary.
     * </p>
     *
     * @param descriptorId the identifier of the descriptor to update
     * @param name         the new descriptor name
     * @param type         the new property value type
     * @param required     whether the property requires a non-null value
     * @param defaultValue the new default value
     * @throws NullPointerException     if the descriptor identifier or type is null
     * @throws IllegalArgumentException if the name is null or blank, the descriptor
     *                                  does not exist, the name is already in use,
     *                                  or the new definition violates domain rules
     * @throws IllegalStateException    if the existing tuple values cannot be
     *                                  migrated according to the new definition
     */
    public void updateProperty(UUID descriptorId, String name, ValueType type,
            boolean required, Object defaultValue) {
        Objects.requireNonNull(descriptorId, "El identificador de la propiedad no puede ser nulo.");
        Objects.requireNonNull(type, "El tipo de propiedad no puede ser nulo.");

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de la propiedad no puede estar vacío.");
        }

        Table table = getTable();

        PropertyDescriptor descriptor = table.getSchema()
                .getDescriptorOrThrow(descriptorId);

        Optional<PropertyDescriptor> existingDescriptor = table.getSchema().getDescriptorByName(name);

        if (existingDescriptor.isPresent()
                && !existingDescriptor.get().getId().equals(descriptorId)) {
            throw new IllegalArgumentException(
                    "Ya existe una propiedad con ese nombre.");
        }

        table.changeDescriptorDefinition(
                descriptorId, type, required, defaultValue);

        if (!descriptor.getName().equals(name)) {
            table.renameDescriptor(descriptorId, name);
        }

        repository.save(table);
    }

    /**
     * Removes a property descriptor from the table schema and persists
     * the updated table.
     *
     * <p>
     * The domain model also removes the corresponding property from
     * every existing tuple.
     * </p>
     *
     * @param descriptorId the identifier of the descriptor to delete
     * @throws NullPointerException     if the descriptor identifier is null
     * @throws IllegalArgumentException if no descriptor with the specified
     *                                  identifier exists
     */
    public void deleteProperty(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador de la propiedad no puede ser nulo.");

        Table table = getTable();
        table.removeDescriptor(descriptorId);
        repository.save(table);
    }

    /**
     * Retrieves the table aggregate from the repository or creates it
     * if it does not exist.
     *
     * <p>
     * A newly created table uses the name configured when the service
     * was initialized and is immediately persisted.
     * </p>
     *
     * @return the existing or newly created table aggregate
     */
    private Table getTable() {
        return repository.find().orElseGet(() -> {
            Table table = new Table(tableName);
            repository.save(table);
            return table;
        });
    }
}
