
package uady.arq.proj.infrastructure.persistence;

import uady.arq.proj.application.TableRepository;
import uady.arq.proj.domain.table.Table;
import uady.arq.proj.infrastructure.persistence.entity.PropertyDescriptorEntity;
import uady.arq.proj.infrastructure.persistence.entity.PropertyValueEntity;
import uady.arq.proj.infrastructure.persistence.entity.TableEntity;
import uady.arq.proj.infrastructure.persistence.entity.TupleEntity;
import uady.arq.proj.infrastructure.persistence.mapper.TableMapper;
import uady.arq.proj.infrastructure.persistence.repository.PropertyDescriptorEntityJpaRepository;
import uady.arq.proj.infrastructure.persistence.repository.PropertyValueEntityJpaRepository;
import uady.arq.proj.infrastructure.persistence.repository.TableEntityJpaRepository;
import uady.arq.proj.infrastructure.persistence.repository.TupleEntityJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class TablePersistenceAdapter implements TableRepository {

    private final TableEntityJpaRepository tableRepository;
    private final PropertyDescriptorEntityJpaRepository descriptorRepository;
    private final TupleEntityJpaRepository tupleRepository;
    private final PropertyValueEntityJpaRepository valueRepository;
    private final TableMapper mapper;

    public TablePersistenceAdapter(
            TableEntityJpaRepository tableRepository,
            PropertyDescriptorEntityJpaRepository descriptorRepository,
            TupleEntityJpaRepository tupleRepository,
            PropertyValueEntityJpaRepository valueRepository,
            TableMapper mapper) {

        this.tableRepository = tableRepository;
        this.descriptorRepository = descriptorRepository;
        this.tupleRepository = tupleRepository;
        this.valueRepository = valueRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Table> find() {
        List<TableEntity> tables = tableRepository.findAll();

        if (tables.size() > 1) {
            throw new IllegalStateException("La base de datos contiene más de una tabla.");
        }

        if (tables.isEmpty()) {
            return Optional.empty();
        }

        TableEntity tableEntity = tables.get(0);

        List<PropertyDescriptorEntity> descriptors = descriptorRepository.findAllByTableId(tableEntity.getId());

        List<TupleEntity> tuples = tupleRepository.findAllByTableId(tableEntity.getId());

        List<PropertyValueEntity> values = valueRepository.findAllByTableId(tableEntity.getId());

        return Optional.of(mapper.toDomain(
                tableEntity,
                descriptors,
                tuples,
                values));
    }

    @Override
    @Transactional
    public void save(Table table) {
        List<TableEntity> existingTables = tableRepository.findAll();

        if (existingTables.size() > 1
                || (!existingTables.isEmpty()
                        && !existingTables.get(0).getId().equals(table.getId()))) {
            throw new IllegalStateException("Ya existe otra tabla en la base de datos.");
        }

        TableEntity tableEntity = tableRepository.save(
                mapper.toTableEntity(table));

        List<PropertyValueEntity> existingValues = valueRepository.findAllByTableId(table.getId());

        valueRepository.deleteAll(existingValues);
        valueRepository.flush();

        List<TupleEntity> existingTuples = tupleRepository.findAllByTableId(table.getId());

        tupleRepository.deleteAll(existingTuples);
        tupleRepository.flush();

        List<PropertyDescriptorEntity> existingDescriptors = descriptorRepository.findAllByTableId(table.getId());

        descriptorRepository.deleteAll(existingDescriptors);
        descriptorRepository.flush();

        List<PropertyDescriptorEntity> descriptors = descriptorRepository.saveAll(
                mapper.toPropertyDescriptorEntities(table, tableEntity));

        descriptorRepository.flush();

        List<TupleEntity> tuples = tupleRepository.saveAll(
                mapper.toTupleEntities(table, tableEntity));

        tupleRepository.flush();

        List<PropertyValueEntity> values = mapper.toPropertyValueEntities(table, descriptors, tuples);

        valueRepository.saveAll(values);
    }
}
