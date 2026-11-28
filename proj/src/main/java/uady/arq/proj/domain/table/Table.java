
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

public class Table {
    private final UUID id;
    private final String name;
    private final TableSchema schema;
    private final Map<UUID, Tuple> tuples;

    public Table(UUID id, String name, TableSchema schema) {
        this.id = Objects.requireNonNull(id, "El identificador de la tabla no puede ser nulo.");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de la tabla no puede estar vacío.");
        }
        this.name = name;
        this.schema = Objects.requireNonNull(schema, "El esquema no puede ser nulo.");
        this.tuples = new LinkedHashMap<>();
    }

    public Table(String name) {
        this(UUID.randomUUID(), name, new TableSchema());
    }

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

    public void removeDescriptor(UUID descriptorId) {
        PropertyDescriptor descriptor = schema.getDescriptor(descriptorId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un descriptor con ese identificador."));

        schema.removeDescriptor(descriptorId);

        for (Tuple tuple : tuples.values()) {
            tuple.removeProperty(descriptor.getId());
        }
    }

    public void renameDescriptor(UUID descriptorId, String newName) {
        schema.renameDescriptor(descriptorId, newName);
    }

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

    public void removeTuple(UUID tupleId) {
        Objects.requireNonNull(tupleId, "El identificador del registro no puede ser nulo.");

        if (tuples.remove(tupleId) == null) {
            throw new IllegalArgumentException("No existe un registro con ese identificador.");
        }
    }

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

    public Optional<Tuple> getTuple(UUID tupleId) {
        Objects.requireNonNull(tupleId, "El identificador del registro no puede ser nulo.");

        return Optional.ofNullable(tuples.get(tupleId));
    }

    // Getters

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TableSchema getSchema() {
        return schema;
    }

    public Map<UUID, Tuple> getTuples() {
        return Collections.unmodifiableMap(tuples);
    }
}
