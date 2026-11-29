
package uady.arq.proj.domain.table;

import uady.arq.proj.domain.property.PropertyDescriptor;
import uady.arq.proj.domain.property.TableSchema;
import uady.arq.proj.domain.property.Property;
import uady.arq.proj.domain.property.ValueType;
import uady.arq.proj.domain.tuple.Tuple;
import uady.arq.proj.domain.tuple.TupleFactory;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Collections;
import java.util.Optional;

/**
 * Represents the dynamic table aggregate and serves as the aggregate root
 * of the domain model.
 *
 * <p>
 * A table maintains its identity, name, schema, and collection of tuples.
 * It coordinates operations involving property descriptors and tuples to
 * ensure consistency between the table schema and its records.
 * </p>
 *
 * <p>
 * Schema modifications are propagated to existing tuples. When a
 * descriptor's definition changes, the table coordinates the migration
 * of existing property values to maintain compatibility with the new
 * definition.
 * </p>
 *
 * <p>
 * The table also enforces tuple identity, schema consistency, and
 * uniqueness of tuple names.
 * </p>
 */
public class Table {
    private final UUID id;
    private final String name;
    private final TableSchema schema;
    private final Map<UUID, Tuple> tuples;

    /**
     * Creates a table with the specified identifier, name, and schema.
     *
     * @param id     the unique identifier of the table
     * @param name   the name of the table
     * @param schema the schema defining the table's property descriptors
     * @throws NullPointerException     if the identifier or schema is null
     * @throws IllegalArgumentException if the name is null or blank
     */
    public Table(UUID id, String name, TableSchema schema) {
        this.id = Objects.requireNonNull(id, "El identificador de la tabla no puede ser nulo.");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de la tabla no puede estar vacío.");
        }
        this.name = name;
        this.schema = Objects.requireNonNull(schema, "El esquema no puede ser nulo.");
        this.tuples = new LinkedHashMap<>();
    }

    /**
     * Creates a table with a randomly generated identifier and an empty schema.
     *
     * @param name the name of the table
     * @throws IllegalArgumentException if the name is null or blank
     */
    public Table(String name) {
        this(UUID.randomUUID(), name, new TableSchema());
    }

    /**
     * Adds a property descriptor to the table schema and initializes the
     * corresponding property in every existing tuple.
     *
     * <p>
     * The default value of the descriptor is assigned to the newly
     * initialized properties. A required descriptor without a default value
     * cannot be added when the table already contains tuples.
     * </p>
     *
     * @param descriptor the descriptor to add
     * @throws NullPointerException     if the descriptor is null
     * @throws IllegalStateException    if the table contains tuples and the
     *                                  descriptor is required without a default
     *                                  value
     * @throws IllegalArgumentException if the descriptor violates schema
     *                                  constraints, such as having a duplicate
     *                                  identifier or name
     */
    public void addDescriptor(PropertyDescriptor descriptor) {
        Objects.requireNonNull(descriptor, "El descriptor no puede ser nulo.");
        if (!tuples.isEmpty() && descriptor.isRequired() && descriptor.getDefaultValue() == null) {
            throw new IllegalStateException(
                    "No se puede agregar una propiedad obligatoria sin valor por defecto a una tabla con registros.");
        }

        schema.addDescriptor(descriptor);
        for (Tuple tuple : tuples.values()) {
            tuple.addProperty(new Property(descriptor, descriptor.getDefaultValue()));
        }
    }

    /**
     * Removes a property descriptor from the schema and removes its
     * corresponding property from every existing tuple.
     *
     * @param descriptorId the identifier of the descriptor to remove
     * @throws IllegalArgumentException if no descriptor with the specified
     *                                  identifier exists
     */
    public void removeDescriptor(UUID descriptorId) {
        PropertyDescriptor descriptor = schema.getDescriptor(descriptorId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un descriptor con ese identificador."));

        schema.removeDescriptor(descriptorId);

        for (Tuple tuple : tuples.values()) {
            tuple.removeProperty(descriptor.getId());
        }
    }

    /**
     * Changes the name of an existing property descriptor.
     *
     * @param descriptorId the identifier of the descriptor to rename
     * @param newName      the new descriptor name
     * @throws IllegalArgumentException if the descriptor does not exist or
     *                                  the new name is invalid or already in use
     */
    public void renameDescriptor(UUID descriptorId, String newName) {
        schema.renameDescriptor(descriptorId, newName);
    }

    /**
     * Changes the definition of an existing property descriptor and migrates
     * the corresponding values in all existing tuples.
     *
     * <p>
     * Values that are already compatible with the new type are preserved.
     * Otherwise, the table attempts to convert them between supported types.
     * If conversion is unsuccessful, the new default value is used.
     * </p>
     *
     * <p>
     * Migration values are prepared and validated before the schema
     * definition and tuple properties are updated.
     * </p>
     *
     * @param descriptorId    the identifier of the descriptor to modify
     * @param newType         the new property value type
     * @param newRequired     whether the property must have a non-null value
     * @param newDefaultValue the new default value
     * @throws NullPointerException     if the new type is null
     * @throws IllegalArgumentException if the descriptor does not exist,
     *                                  the default value is incompatible with the
     *                                  new type, or a
     *                                  required property is assigned a null default
     *                                  value
     * @throws IllegalStateException    if an existing tuple does not contain
     *                                  the property being migrated or migration
     *                                  cannot produce a
     *                                  non-null value for a required property
     */
    public void changeDescriptorDefinition(
            UUID descriptorId,
            ValueType newType,
            boolean newRequired,
            Object newDefaultValue) {
        Objects.requireNonNull(newType, "El tipo de propiedad no puede ser nulo.");
        if (newRequired && newDefaultValue == null) {
            throw new IllegalArgumentException(
                    "Una propiedad obligatoria debe tener un valor por defecto al modificar su definición.");
        }

        if (!newType.accepts(newDefaultValue)) {
            throw new IllegalArgumentException("El valor por defecto no concuerda con el nuevo tipo de propiedad.");
        }

        // Prepare migration before modifying the schema or tuples.
        Map<UUID, Object> migratedValues = new HashMap<>();
        for (Tuple tuple : tuples.values()) {
            Property property = tuple.getProperty(descriptorId)
                    .orElseThrow(() -> new IllegalStateException(
                            "El registro" + tuple.getName() + " no contiene la propiedad definida."));

            Object currentValue = property.getValue();
            Object migratedValue = migrateValue(currentValue, newType, newDefaultValue);

            if (migratedValue == null && newRequired) {
                throw new IllegalStateException("No se puede completar la migración de una propiedad obligatoria.");
            }

            migratedValues.put(tuple.getId(), migratedValue);
        }

        // Apply the new definition.
        schema.changeDescriptorDefinition(
                descriptorId,
                newType,
                newRequired,
                newDefaultValue);

        // Apply migrated values.
        for (Tuple tuple : tuples.values()) {
            tuple.updateProperty(descriptorId, migratedValues.get(tuple.getId()));
        }
    }

    /**
     * Determines the value to assign during a property type migration.
     *
     * <p>
     * Existing null values are replaced with the default value. Compatible
     * values are preserved, while incompatible values are converted when
     * possible or replaced with the default value.
     * </p>
     *
     * @param value        the current property value
     * @param newType      the target value type
     * @param defaultValue the fallback value when migration is unsuccessful
     * @return the migrated value or the default value
     */
    private Object migrateValue(Object value, ValueType newType, Object defaultValue) {
        if (value == null) {
            return defaultValue;
        }

        if (newType.accepts(value)) {
            return value;
        }

        Object convertedValue = convertValue(value, newType);
        if (convertedValue != null && newType.accepts(convertedValue)) {
            return convertedValue;
        }

        return defaultValue;
    }

    /**
     * Attempts to convert a property value to the specified target type.
     *
     * <p>
     * The supported conversions are from {@link String} to
     * {@link BigDecimal} and from {@link BigDecimal} to {@link String}.
     * </p>
     *
     * @param value      the value to convert
     * @param targetType the target value type
     * @return the converted value if the conversion succeeds, or null if
     *         the value cannot be converted
     */
    private Object convertValue(Object value, ValueType targetType) {
        if (value == null) {
            return null;
        }

        try {
            if (targetType == ValueType.NUMERICO && value instanceof String text) {
                return new BigDecimal(text);
            }

            if (targetType == ValueType.TEXTO && value instanceof BigDecimal number) {
                return number.toPlainString();
            }
        } catch (NumberFormatException exception) {
            return null;
        }

        return null;
    }

    /**
     * Creates a tuple using the table's current schema and the supplied values,
     * then adds it to the table.
     *
     * <p>
     * Missing property values are initialized using their corresponding
     * descriptor default values. The resulting tuple is validated before
     * being added.
     * </p>
     *
     * @param name           the name of the tuple
     * @param rank           the rank of the tuple, between 0 and 9 inclusive
     * @param suppliedValues a map associating descriptor identifiers with
     *                       their explicitly supplied values
     * @return the newly created and added tuple
     * @throws NullPointerException     if the supplied values or any required
     *                                  factory argument is null
     * @throws IllegalArgumentException if tuple creation or validation fails,
     *                                  or if a tuple with the same identifier
     *                                  already exists
     */
    public Tuple createTuple(String name, int rank, Map<UUID, Object> suppliedValues) {
        TupleFactory factory = new TupleFactory();
        Tuple tuple = factory.create(
                name,
                rank,
                schema.getDescriptors().values(),
                suppliedValues);
        addTuple(tuple);

        return tuple;
    }

    /**
     * Adds an existing tuple to the table.
     *
     * <p>
     * The tuple must contain exactly the properties defined by the table
     * schema. Each property must reference the same descriptor instance
     * registered in the schema, and its value must satisfy the descriptor's
     * validation rules.
     * </p>
     *
     * @param tuple the tuple to add
     * @throws NullPointerException     if the tuple is null
     * @throws IllegalArgumentException if a tuple with the same identifier
     *                                  already exists, its properties do not match
     *                                  the schema, or
     *                                  any property value violates its descriptor's
     *                                  validation rules
     */
    public void addTuple(Tuple tuple) {
        Objects.requireNonNull(tuple, "El registro no puede ser nulo.");

        if (tuples.containsKey(tuple.getId())) {
            throw new IllegalArgumentException("La tabla ya contiene un registro con ese identificador.");
        }

        Map<UUID, Property> properties = tuple.getProperties();
        Map<UUID, PropertyDescriptor> descriptors = schema.getDescriptors();

        if (!properties.keySet().equals(descriptors.keySet())) {
            throw new IllegalArgumentException(
                    "El registro no contiene exactamente las propiedades definidas en el esquema.");
        }

        for (Map.Entry<UUID, PropertyDescriptor> entry : descriptors.entrySet()) {
            Property property = properties.get(entry.getKey());

            if (property.getDescriptor() != entry.getValue()) {
                throw new IllegalArgumentException(
                        "El registro contiene un descriptor que no pertenece al esquema de la tabla.");
            }

            entry.getValue().validate(property.getValue());
        }

        tuples.put(tuple.getId(), tuple);
    }

    /**
     * Removes a tuple from the table.
     *
     * @param tupleId the identifier of the tuple to remove
     * @throws NullPointerException     if the tuple identifier is null
     * @throws IllegalArgumentException if no tuple with the specified
     *                                  identifier exists
     */
    public void removeTuple(UUID tupleId) {
        Objects.requireNonNull(tupleId, "El identificador del registro no puede ser nulo.");

        if (tuples.remove(tupleId) == null) {
            throw new IllegalArgumentException("No existe un registro con ese identificador.");
        }
    }

    /**
     * Changes the name of an existing tuple.
     *
     * <p>
     * Tuple names must be unique within the table.
     * </p>
     *
     * @param tupleId the identifier of the tuple to rename
     * @param newName the new tuple name
     * @throws NullPointerException     if the tuple identifier is null
     * @throws IllegalArgumentException if the tuple does not exist or another
     *                                  tuple already uses the specified name
     */
    public void renameTuple(UUID tupleId, String newName) {
        Objects.requireNonNull(tupleId, "El identificador del registro no puede ser nulo.");
        Tuple tuple = getTuple(tupleId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un registro con ese identificador."));
        for (Tuple existingTuple : tuples.values()) {
            if (!existingTuple.getId().equals(tupleId) && existingTuple.getName().equals(newName)) {
                throw new IllegalArgumentException("Ya existe un registro con ese nombre.");
            }
        }

        tuple.changeName(newName);
    }

    /**
     * Retrieves a tuple by its identifier.
     *
     * @param tupleId the identifier of the tuple to retrieve
     * @return an {@link Optional} containing the tuple if found,
     *         or an empty optional otherwise
     * @throws NullPointerException if the tuple identifier is null
     */
    public Optional<Tuple> getTuple(UUID tupleId) {
        Objects.requireNonNull(tupleId, "El identificador del registro no puede ser nulo.");

        return Optional.ofNullable(tuples.get(tupleId));
    }

    /**
     * Returns the unique identifier of this table.
     *
     * @return the table's UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the name of this table.
     *
     * @return the table's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the schema defining this table's property descriptors.
     *
     * @return the table's schema
     */
    public TableSchema getSchema() {
        return schema;
    }

    /**
     * Returns an unmodifiable view of the tuples contained in this table.
     *
     * <p>
     * The returned map associates tuple identifiers with their corresponding
     * tuples and preserves insertion order.
     * </p>
     *
     * @return an unmodifiable map of tuple identifiers and tuples
     */
    public Map<UUID, Tuple> getTuples() {
        return Collections.unmodifiableMap(tuples);
    }
}
