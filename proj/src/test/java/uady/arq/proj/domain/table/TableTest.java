package uady.arq.proj.domain.table;

import org.junit.jupiter.api.Test;
import uady.arq.proj.domain.property.Property;
import uady.arq.proj.domain.property.PropertyDescriptor;
import uady.arq.proj.domain.property.TableSchema;
import uady.arq.proj.domain.property.ValueType;
import uady.arq.proj.domain.tuple.Tuple;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TableTest {

    @Test
    void createsTableWithValidValues() {
        UUID id = UUID.randomUUID();
        TableSchema schema = new TableSchema();

        Table table = new Table(id, "Products", schema);

        assertThat(table.getId()).isEqualTo(id);
        assertThat(table.getName()).isEqualTo("Products");
        assertThat(table.getSchema()).isSameAs(schema);
        assertThat(table.getTuples()).isEmpty();
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        TableSchema schema = new TableSchema();

        assertThatThrownBy(() -> new Table(null, "Products", schema))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new Table(UUID.randomUUID(), null, schema))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Table(UUID.randomUUID(), " ", schema))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Table(UUID.randomUUID(), "Products", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void createsTableWithEmptySchemaUsingNameConstructor() {
        Table table = new Table("Products");

        assertThat(table.getId()).isNotNull();
        assertThat(table.getName()).isEqualTo("Products");
        assertThat(table.getSchema().getDescriptors()).isEmpty();
    }

    @Test
    void createsAndRetrievesTuple() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, true, null);
        table.addDescriptor(descriptor);

        Tuple tuple = table.createTuple("Product A", 1, Map.of(descriptor.getId(), "Example"));

        assertThat(table.getTuple(tuple.getId())).containsSame(tuple);
        assertThat(table.getTuples()).containsEntry(tuple.getId(), tuple);
    }

    @Test
    void rejectsTupleCreationWithMissingRequiredValue() {
        Table table = new Table("Products");
        table.addDescriptor(new PropertyDescriptor("name", ValueType.TEXTO, true, null));

        assertThatThrownBy(() -> table.createTuple("Product A", 1, Map.of()))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(table.getTuples()).isEmpty();
    }

    @Test
    void addsTupleWithMatchingSchema() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple tuple = new Tuple("Product A", 1);
        tuple.addProperty(new Property(descriptor, "Example"));

        table.addTuple(tuple);

        assertThat(table.getTuple(tuple.getId())).containsSame(tuple);
    }

    @Test
    void rejectsNullAndDuplicateTuples() {
        Table table = new Table("Products");
        Tuple tuple = new Tuple("Product A", 1);

        assertThatThrownBy(() -> table.addTuple(null))
                .isInstanceOf(NullPointerException.class);

        table.addTuple(tuple);

        assertThatThrownBy(() -> table.addTuple(tuple))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(table.getTuples()).hasSize(1);
    }

    @Test
    void rejectsTuplesWithMissingOrExtraProperties() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple missing = new Tuple("Missing", 1);

        Tuple extra = new Tuple("Extra", 1);
        extra.addProperty(new Property(descriptor, "Example"));
        extra.addProperty(new Property(
                new PropertyDescriptor("other", ValueType.TEXTO, false, null), "Value"));

        assertThatThrownBy(() -> table.addTuple(missing))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> table.addTuple(extra))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(table.getTuples()).isEmpty();
    }

    @Test
    void rejectsTupleWithForeignDescriptorInstance() {
        UUID descriptorId = UUID.randomUUID();
        PropertyDescriptor schemaDescriptor = new PropertyDescriptor(
                descriptorId, "name", ValueType.TEXTO, false, null);
        PropertyDescriptor foreignDescriptor = new PropertyDescriptor(
                descriptorId, "name", ValueType.TEXTO, false, null);

        TableSchema schema = new TableSchema();
        schema.addDescriptor(schemaDescriptor);
        Table table = new Table(UUID.randomUUID(), "Products", schema);

        Tuple tuple = new Tuple("Product A", 1);
        tuple.addProperty(new Property(foreignDescriptor, "Example"));

        assertThatThrownBy(() -> table.addTuple(tuple))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(table.getTuples()).isEmpty();
    }

    @Test
    void rejectsTupleWithInvalidPropertyValue() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        Property property = new Property(descriptor, "Example");

        TableSchema schema = new TableSchema();
        schema.addDescriptor(descriptor);
        schema.changeDescriptorDefinition(descriptor.getId(), ValueType.NUMERICO, false, null);

        Table table = new Table(UUID.randomUUID(), "Products", schema);
        Tuple tuple = new Tuple("Product A", 1);
        tuple.addProperty(property);

        assertThatThrownBy(() -> table.addTuple(tuple))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(table.getTuples()).isEmpty();
    }

    @Test
    void removesTuple() {
        Table table = new Table("Products");
        Tuple tuple = new Tuple("Product A", 1);
        table.addTuple(tuple);

        table.removeTuple(tuple.getId());

        assertThat(table.getTuple(tuple.getId())).isEmpty();
        assertThat(table.getTuples()).isEmpty();
    }

    @Test
    void rejectsRemovingUnknownOrNullTupleId() {
        Table table = new Table("Products");

        assertThatThrownBy(() -> table.removeTuple(null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> table.removeTuple(UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullTupleLookupId() {
        Table table = new Table("Products");

        assertThatThrownBy(() -> table.getTuple(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void returnsUnmodifiableTupleMap() {
        Table table = new Table("Products");
        Tuple tuple = new Tuple("Product A", 1);
        table.addTuple(tuple);

        assertThatThrownBy(() -> table.getTuples().put(UUID.randomUUID(), tuple))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void addsDescriptorToExistingTuplesUsingDefaultValue() {
        Table table = new Table("Products");
        Tuple tuple = table.createTuple("Product A", 1, Map.of());

        PropertyDescriptor descriptor = new PropertyDescriptor(
                "name", ValueType.TEXTO, true, "Default");

        table.addDescriptor(descriptor);

        assertThat(table.getSchema().getDescriptor(descriptor.getId())).containsSame(descriptor);
        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo("Default");
    }

    @Test
    void rejectsRequiredDescriptorWithoutDefaultWhenTuplesExist() {
        Table table = new Table("Products");
        Tuple tuple = table.createTuple("Product A", 1, Map.of());
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, true, null);

        assertThatThrownBy(() -> table.addDescriptor(descriptor))
                .isInstanceOf(IllegalStateException.class);

        assertThat(table.getSchema().getDescriptor(descriptor.getId())).isEmpty();
        assertThat(tuple.getProperties()).isEmpty();
    }

    @Test
    void removesDescriptorFromSchemaAndAllTuples() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple first = table.createTuple("First", 1, Map.of(descriptor.getId(), "A"));
        Tuple second = table.createTuple("Second", 2, Map.of(descriptor.getId(), "B"));

        table.removeDescriptor(descriptor.getId());

        assertThat(table.getSchema().getDescriptor(descriptor.getId())).isEmpty();
        assertThat(first.getProperty(descriptor.getId())).isEmpty();
        assertThat(second.getProperty(descriptor.getId())).isEmpty();
    }

    @Test
    void rejectsRemovingUnknownDescriptor() {
        Table table = new Table("Products");

        assertThatThrownBy(() -> table.removeDescriptor(UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> table.removeDescriptor(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void renamesDescriptor() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        table.renameDescriptor(descriptor.getId(), "title");

        assertThat(descriptor.getName()).isEqualTo("title");
        assertThat(table.getSchema().getDescriptorByName("title")).containsSame(descriptor);
    }

    @Test
    void changesDescriptorDefinitionAndMigratesStringToBigDecimal() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple tuple = table.createTuple("Product A", 1, Map.of(descriptor.getId(), "12.50"));

        table.changeDescriptorDefinition(descriptor.getId(), ValueType.NUMERICO, false, null);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.NUMERICO);
        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo(new BigDecimal("12.50"));
    }

    @Test
    void changesDescriptorDefinitionAndMigratesBigDecimalToString() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.NUMERICO, false, null);
        table.addDescriptor(descriptor);

        Tuple tuple = table.createTuple("Product A", 1, Map.of(descriptor.getId(), new BigDecimal("12.50")));

        table.changeDescriptorDefinition(descriptor.getId(), ValueType.TEXTO, false, null);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.TEXTO);
        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue()).isEqualTo("12.50");
    }

    @Test
    void usesDefaultWhenValueCannotBeConverted() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple tuple = table.createTuple("Product A", 1, Map.of(descriptor.getId(), "invalid"));

        table.changeDescriptorDefinition(
                descriptor.getId(), ValueType.NUMERICO, false, BigDecimal.ZERO);

        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void usesNullWhenConversionFailsAndNoDefaultExists() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple tuple = table.createTuple("Product A", 1, Map.of(descriptor.getId(), "invalid"));

        table.changeDescriptorDefinition(descriptor.getId(), ValueType.NUMERICO, false, null);

        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue()).isNull();
    }

    @Test
    void usesDefaultWhenMigratingNullValueToRequiredProperty() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple tuple = table.createTuple("Product A", 1, Collections.singletonMap(descriptor.getId(), null));

        table.changeDescriptorDefinition(
                descriptor.getId(), ValueType.TEXTO, true, "Default");

        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo("Default");
    }

    @Test
    void rejectsRequiredDefinitionWithoutDefault() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);
        Tuple tuple = table.createTuple("Product A", 1, Map.of(descriptor.getId(), "Original"));

        assertThatThrownBy(() -> table.changeDescriptorDefinition(descriptor.getId(), ValueType.TEXTO, true, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(descriptor.isRequired()).isFalse();
        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo("Original");
    }

    @Test
    void rejectsInvalidDefinitionWithoutChangingExistingState() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);
        Tuple tuple = table.createTuple("Product A", 1, Map.of(descriptor.getId(), "Original"));

        assertThatThrownBy(
                () -> table.changeDescriptorDefinition(descriptor.getId(), ValueType.NUMERICO, false, "invalid"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.TEXTO);
        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo("Original");
    }

    @Test
    void rejectsMigrationWhenTupleIsMissingDescriptorWithoutPartialChanges() {
        Table table = new Table("Products");
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.TEXTO, false, null);
        table.addDescriptor(descriptor);

        Tuple first = table.createTuple("First", 1, Map.of(descriptor.getId(), "12.50"));
        Tuple second = table.createTuple("Second", 2, Map.of(descriptor.getId(), "20.00"));

        second.removeProperty(descriptor.getId());

        assertThatThrownBy(() -> table.changeDescriptorDefinition(descriptor.getId(), ValueType.NUMERICO, false, null))
                .isInstanceOf(IllegalStateException.class);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.TEXTO);
        assertThat(first.getProperty(descriptor.getId()).orElseThrow().getValue()).isEqualTo("12.50");
    }

    @Test
    void rejectsChangingDefinitionOfUnknownDescriptor() {
        Table table = new Table("Products");

        assertThatThrownBy(() -> table.changeDescriptorDefinition(UUID.randomUUID(), ValueType.TEXTO, false, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}