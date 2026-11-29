package uady.arq.proj.infrastructure.persistence.mapper;

import uady.arq.proj.domain.property.Property;
import uady.arq.proj.domain.property.PropertyDescriptor;
import uady.arq.proj.domain.property.TableSchema;
import uady.arq.proj.domain.property.ValueType;
import uady.arq.proj.domain.table.Table;
import uady.arq.proj.domain.tuple.Tuple;
import uady.arq.proj.infrastructure.persistence.entity.PropertyDescriptorEntity;
import uady.arq.proj.infrastructure.persistence.entity.PropertyValueEntity;
import uady.arq.proj.infrastructure.persistence.entity.TableEntity;
import uady.arq.proj.infrastructure.persistence.entity.TupleEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Maps between the domain table aggregate and its persistence entities.
 *
 * <p>
 * Converts table, property descriptor, tuple, and property value entities
 * into their corresponding domain objects and vice versa. It coordinates
 * the reconstruction and persistence representation of the complete
 * table aggregate.
 * </p>
 *
 * <p>
 * Property values and descriptor default values are serialized as strings
 * for database storage and deserialized according to their associated
 * {@link ValueType}. Numeric values are represented internally using
 * {@link BigDecimal}.
 * </p>
 *
 * <p>
 * This component is managed by Spring and is used by the persistence
 * adapter to isolate domain objects from database-specific representations.
 * </p>
 */
@Component
public class TableMapper {

    /**
     * Reconstructs a domain table aggregate from its persistence entities.
     *
     * <p>
     * First reconstructs the table and its property descriptors, then
     * groups property values by tuple identifier. Finally, reconstructs
     * each tuple, associates its property values with the corresponding
     * descriptors, and adds it to the table.
     * </p>
     *
     * @param tableEntity        the persistence entity representing the table
     * @param descriptorEntities the persistence entities representing its
     *                           property descriptors
     * @param tupleEntities      the persistence entities representing its tuples
     * @param valueEntities      the persistence entities representing property
     *                           values
     * @return the reconstructed domain table aggregate
     * @throws IllegalStateException if a property value references a descriptor
     *                               that does not exist in the reconstructed
     *                               schema,
     *                               or if the reconstructed aggregate violates
     *                               domain constraints
     */
    public Table toDomain(TableEntity tableEntity,
            List<PropertyDescriptorEntity> descriptorEntities,
            List<TupleEntity> tupleEntities,
            List<PropertyValueEntity> valueEntities) {

        Table table = new Table(
                tableEntity.getId(),
                tableEntity.getName(),
                new TableSchema());

        Map<UUID, PropertyDescriptor> descriptors = new HashMap<>();

        for (PropertyDescriptorEntity entity : descriptorEntities) {
            PropertyDescriptor descriptor = new PropertyDescriptor(
                    entity.getId(),
                    entity.getName(),
                    entity.getValueType(),
                    entity.isRequired(),
                    deserializeValue(entity.getDefaultValue(), entity.getValueType()));

            table.addDescriptor(descriptor);
            descriptors.put(descriptor.getId(), descriptor);
        }

        Map<UUID, List<PropertyValueEntity>> valuesByTuple = valueEntities.stream()
                .collect(Collectors.groupingBy(entity -> entity.getTuple().getId()));

        for (TupleEntity tupleEntity : tupleEntities) {
            Tuple tuple = new Tuple(
                    tupleEntity.getId(),
                    tupleEntity.getName(),
                    tupleEntity.getRank());

            List<PropertyValueEntity> tupleValues = valuesByTuple.getOrDefault(tuple.getId(), List.of());

            for (PropertyValueEntity valueEntity : tupleValues) {
                PropertyDescriptor descriptor = descriptors.get(
                        valueEntity.getDescriptor().getId());

                if (descriptor == null) {
                    throw new IllegalStateException(
                            "Existe un valor asociado a un descriptor inexistente.");
                }

                Property property = new Property(
                        valueEntity.getId(),
                        descriptor,
                        deserializeValue(valueEntity.getValue(), descriptor.getValueType()));

                tuple.addProperty(property);
            }

            table.addTuple(tuple);
        }

        return table;
    }

    /**
     * Converts a domain table into its persistence entity representation.
     *
     * @param table the domain table to convert
     * @return the corresponding table persistence entity
     */
    public TableEntity toTableEntity(Table table) {
        return new TableEntity(table.getId(), table.getName());
    }

    /**
     * Converts the property descriptors defined in a table schema into
     * persistence entities.
     *
     * <p>
     * Each generated entity is associated with the supplied table entity.
     * Descriptor default values are serialized into their textual
     * database representation.
     * </p>
     *
     * @param table       the domain table containing the descriptors
     * @param tableEntity the persistence entity associated with the table
     * @return a list of property descriptor persistence entities
     */
    public List<PropertyDescriptorEntity> toPropertyDescriptorEntities(
            Table table, TableEntity tableEntity) {

        List<PropertyDescriptorEntity> entities = new ArrayList<>();

        for (PropertyDescriptor descriptor : table.getSchema().getDescriptors().values()) {
            entities.add(new PropertyDescriptorEntity(
                    descriptor.getId(),
                    tableEntity,
                    descriptor.getName(),
                    descriptor.getValueType(),
                    descriptor.isRequired(),
                    serializeValue(descriptor.getDefaultValue())));
        }

        return entities;
    }

    /**
     * Converts the tuples contained in a domain table into persistence entities.
     *
     * <p>
     * Each generated tuple entity is associated with the supplied table
     * persistence entity.
     * </p>
     *
     * @param table       the domain table containing the tuples
     * @param tableEntity the persistence entity associated with the table
     * @return a list of tuple persistence entities
     */
    public List<TupleEntity> toTupleEntities(Table table, TableEntity tableEntity) {
        List<TupleEntity> entities = new ArrayList<>();

        for (Tuple tuple : table.getTuples().values()) {
            entities.add(new TupleEntity(
                    tuple.getId(),
                    tableEntity,
                    tuple.getName(),
                    tuple.getRank()));
        }

        return entities;
    }

    /**
     * Converts the property values contained in a domain table into
     * persistence entities.
     *
     * <p>
     * Uses the supplied descriptor and tuple entities to associate each
     * property value with its corresponding persistence relationships.
     * Property values are serialized into their textual database
     * representation.
     * </p>
     *
     * @param table              the domain table containing the property values
     * @param descriptorEntities the persistence entities representing the
     *                           table's property descriptors
     * @param tupleEntities      the persistence entities representing the
     *                           table's tuples
     * @return a list of property value persistence entities
     * @throws IllegalStateException if a property references a descriptor
     *                               without a corresponding persistence entity
     */
    public List<PropertyValueEntity> toPropertyValueEntities(
            Table table,
            List<PropertyDescriptorEntity> descriptorEntities,
            List<TupleEntity> tupleEntities) {

        Map<UUID, PropertyDescriptorEntity> descriptors = descriptorEntities.stream()
                .collect(Collectors.toMap(PropertyDescriptorEntity::getId, entity -> entity));

        Map<UUID, TupleEntity> tuples = tupleEntities.stream()
                .collect(Collectors.toMap(TupleEntity::getId, entity -> entity));

        List<PropertyValueEntity> entities = new ArrayList<>();

        for (Tuple tuple : table.getTuples().values()) {
            TupleEntity tupleEntity = tuples.get(tuple.getId());

            for (Property property : tuple.getProperties().values()) {
                PropertyDescriptorEntity descriptorEntity = descriptors.get(property.getDescriptor().getId());

                if (descriptorEntity == null) {
                    throw new IllegalStateException(
                            "No existe la entidad del descriptor asociado al valor.");
                }

                entities.add(new PropertyValueEntity(
                        property.getId(),
                        table.getId(),
                        tupleEntity,
                        descriptorEntity,
                        serializeValue(property.getValue())));
            }
        }

        return entities;
    }

    /**
     * Converts a textual database value into its corresponding Java
     * representation according to the specified value type.
     *
     * <p>
     * Text values are returned as strings, while numeric values are
     * converted into {@link BigDecimal} instances.
     * </p>
     *
     * @param value the textual value retrieved from the database
     * @param type  the value type determining the conversion
     * @return the converted value, or null if the supplied value is null
     * @throws NumberFormatException if a numeric value cannot be parsed
     *                               as a {@link BigDecimal}
     */
    private Object deserializeValue(String value, ValueType type) {
        if (value == null) {
            return null;
        }

        return switch (type) {
            case TEXTO -> value;
            case NUMERICO -> new BigDecimal(value);
        };
    }

    /**
     * Converts a Java property value into its textual database representation.
     *
     * <p>
     * Numeric values represented by {@link BigDecimal} are converted using
     * {@link BigDecimal#toPlainString()} to avoid scientific notation.
     * Other values are converted using their {@link Object#toString()}
     * representation.
     * </p>
     *
     * @param value the value to serialize
     * @return the textual representation of the value, or null if the
     *         supplied value is null
     */
    private String serializeValue(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }

        return value.toString();
    }
}