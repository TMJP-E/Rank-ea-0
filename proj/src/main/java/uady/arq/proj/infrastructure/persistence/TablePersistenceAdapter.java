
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

/**
 * Implements the application-level table repository using Spring Data JPA.
 *
 * <p>
 * The adapter coordinates persistence operations for the table aggregate,
 * including its property descriptors, tuples, and property values.
 * It uses {@link TableMapper} to convert between domain objects and
 * persistence entities.
 * </p>
 *
 * <p>
 * The adapter ensures that only one table exists in the database and
 * reconstructs or persists the aggregate as a consistent unit.
 * </p>
 */
@Repository
public class TablePersistenceAdapter implements TableRepository {

    private final TableEntityJpaRepository tableRepository;
    private final PropertyDescriptorEntityJpaRepository descriptorRepository;
    private final TupleEntityJpaRepository tupleRepository;
    private final PropertyValueEntityJpaRepository valueRepository;
    private final TableMapper mapper;

    /**
     * Creates a persistence adapter with the required repositories and mapper.
     *
     * @param tableRepository      repository for table entities
     * @param descriptorRepository repository for property descriptor entities
     * @param tupleRepository      repository for tuple entities
     * @param valueRepository      repository for property value entities
     * @param mapper               mapper for converting between domain objects
     *                             and persistence entities
     */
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

    /**
     * Retrieves and reconstructs the table aggregate from the database.
     *
     * <p>
     * The method retrieves the table entity and all associated property
     * descriptors, tuples, and property values. These entities are then
     * converted into a domain {@link Table} using the mapper.
     * </p>
     *
     * @return an {@link Optional} containing the reconstructed table if one
     *         exists, or an empty optional if the database contains no table
     * @throws IllegalStateException if the database contains more than one table
     */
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

    /**
     * Persists the table aggregate and its associated entities.
     *
     * <p>
     * Before saving, the method verifies that no other table exists in the
     * database. It then saves the table entity and replaces its existing
     * property values, tuples, and property descriptors with the current
     * aggregate state.
     * </p>
     *
     * <p>
     * Existing entities are deleted in dependency order, with explicit
     * flush operations to ensure that deletions are executed before
     * the corresponding entities are recreated.
     * </p>
     *
     * <p>
     * The updated descriptors and tuples are persisted before their
     * associated property values are created and saved.
     * </p>
     *
     * @param table the domain table aggregate to persist
     * @throws IllegalStateException if the database contains more than one
     *                               table or another table with a different
     *                               identifier already exists
     */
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
