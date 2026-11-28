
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

@Component
public class TableMapper {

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

    public TableEntity toTableEntity(Table table) {
        return new TableEntity(table.getId(), table.getName());
    }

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

    private Object deserializeValue(String value, ValueType type) {
        if (value == null) {
            return null;
        }

        return switch (type) {
            case TEXTO -> value;
            case NUMERICO -> new BigDecimal(value);
        };
    }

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
