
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

@Service
public class DynamicTableService {

    private final TableRepository repository;
    private final String tableName;

    public DynamicTableService(TableRepository repository, @Value("${app.table-name}") String tableName) {
        this.repository = Objects.requireNonNull(repository, "El repositorio no puede ser nulo.");
        if (tableName == null || tableName.isBlank()) {
            throw new IllegalArgumentException("El nombre de la tabla no puede estar vacío.");
        }

        this.tableName = tableName;
    }

    public Tuple createTuple(String name, int rank, Map<UUID, Object> values) {
        Table table = getTable();
        Tuple tuple = table.createTuple(name, rank, values);
        repository.save(table);
        return tuple;
    }

    public List<Tuple> getAllTuples() {
        return List.copyOf(getTable().getTuples().values());
    }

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

    public PropertyDescriptor addProperty(String name, ValueType type,
            boolean required, Object defaultValue) {
        PropertyDescriptor descriptor = new PropertyDescriptor(name, type, required, defaultValue);

        Table table = getTable();
        table.addDescriptor(descriptor);
        repository.save(table);

        return descriptor;
    }

    public List<PropertyDescriptor> getProperties() {
        return List.copyOf(getTable().getSchema().getDescriptors().values());
    }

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

    public void deleteProperty(UUID descriptorId) {
        Objects.requireNonNull(descriptorId, "El identificador de la propiedad no puede ser nulo.");

        Table table = getTable();
        table.removeDescriptor(descriptorId);
        repository.save(table);
    }

    private Table getTable() {
        return repository.find().orElseGet(() -> {
            Table table = new Table(tableName);
            repository.save(table);
            return table;
        });
    }
}
