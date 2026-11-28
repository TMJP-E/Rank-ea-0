package uady.arq.proj.domain.property;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TableSchemaTest {

    @Test
    void createsSchemaWithValidId() {
        UUID id = UUID.randomUUID();

        TableSchema schema = new TableSchema(id);

        assertThat(schema.getId()).isEqualTo(id);
        assertThat(schema.getDescriptors()).isEmpty();
    }

    @Test
    void rejectsNullSchemaId() {
        assertThatThrownBy(() -> new TableSchema(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void addsAndRetrievesDescriptor() {
        TableSchema schema = new TableSchema();
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, true, null);

        schema.addDescriptor(descriptor);

        assertThat(schema.getDescriptor(descriptor.getId())).containsSame(descriptor);
        assertThat(schema.getDescriptorByName("name")).containsSame(descriptor);
        assertThat(schema.getDescriptors()).containsEntry(descriptor.getId(), descriptor);
    }

    @Test
    void rejectsNullAndDuplicateDescriptors() {
        TableSchema schema = new TableSchema();
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        assertThatThrownBy(() -> schema.addDescriptor(null))
                .isInstanceOf(NullPointerException.class);

        schema.addDescriptor(descriptor);

        assertThatThrownBy(() -> schema.addDescriptor(descriptor))
                .isInstanceOf(IllegalArgumentException.class);

        PropertyDescriptor duplicateId = new PropertyDescriptor(
                descriptor.getId(), "other", ValueType.TEXTO, false, null);

        assertThatThrownBy(() -> schema.addDescriptor(duplicateId))
                .isInstanceOf(IllegalArgumentException.class);

        PropertyDescriptor duplicateName = new PropertyDescriptor(
                "name", ValueType.NUMERICO, false, null);

        assertThatThrownBy(() -> schema.addDescriptor(duplicateName))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void preventsDescriptorFromBelongingToMultipleSchemas() {
        TableSchema firstSchema = new TableSchema();
        TableSchema secondSchema = new TableSchema();
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        firstSchema.addDescriptor(descriptor);

        assertThatThrownBy(() -> secondSchema.addDescriptor(descriptor))
                .isInstanceOf(IllegalStateException.class);

        assertThat(firstSchema.getDescriptor(descriptor.getId())).containsSame(descriptor);
        assertThat(secondSchema.getDescriptors()).isEmpty();
    }

    @Test
    void removesDescriptorAndReleasesOwnership() {
        TableSchema firstSchema = new TableSchema();
        TableSchema secondSchema = new TableSchema();
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        firstSchema.addDescriptor(descriptor);
        PropertyDescriptor removed = firstSchema.removeDescriptor(descriptor.getId());

        assertThat(removed).isSameAs(descriptor);
        assertThat(firstSchema.getDescriptor(descriptor.getId())).isEmpty();

        secondSchema.addDescriptor(descriptor);
        assertThat(secondSchema.getDescriptor(descriptor.getId())).containsSame(descriptor);
    }

    @Test
    void rejectsRemovalOfNullOrUnknownDescriptor() {
        TableSchema schema = new TableSchema();

        assertThatThrownBy(() -> schema.removeDescriptor(null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> schema.removeDescriptor(UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void renamesDescriptorAndMaintainsUniqueNames() {
        TableSchema schema = new TableSchema();
        PropertyDescriptor first = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        PropertyDescriptor second = new PropertyDescriptor("price", ValueType.NUMERICO, false, null);

        schema.addDescriptor(first);
        schema.addDescriptor(second);

        schema.renameDescriptor(first.getId(), "title");

        assertThat(first.getName()).isEqualTo("title");
        assertThat(schema.getDescriptorByName("title")).containsSame(first);
        assertThat(schema.getDescriptorByName("name")).isEmpty();

        assertThatThrownBy(() -> schema.renameDescriptor(first.getId(), "price"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> schema.renameDescriptor(first.getId(), " "))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(first.getName()).isEqualTo("title");
    }

    @Test
    void rejectsRenamingUnknownDescriptor() {
        TableSchema schema = new TableSchema();

        assertThatThrownBy(() -> schema.renameDescriptor(UUID.randomUUID(), "name"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changesDescriptorDefinition() {
        TableSchema schema = new TableSchema();
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        schema.addDescriptor(descriptor);

        schema.changeDescriptorDefinition(descriptor.getId(), ValueType.NUMERICO, true, null);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.NUMERICO);
        assertThat(descriptor.isRequired()).isTrue();
        assertThat(descriptor.getDefaultValue()).isNull();
    }

    @Test
    void rejectsInvalidDefinitionChangesWithoutModifyingDescriptor() {
        TableSchema schema = new TableSchema();
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        schema.addDescriptor(descriptor);

        assertThatThrownBy(() -> schema.changeDescriptorDefinition(descriptor.getId(), null, true, null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(
                () -> schema.changeDescriptorDefinition(descriptor.getId(), ValueType.NUMERICO, true, "invalid"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.TEXTO);
        assertThat(descriptor.isRequired()).isFalse();
        assertThat(descriptor.getDefaultValue()).isNull();
    }

    @Test
    void rejectsDefinitionChangeForUnknownDescriptor() {
        TableSchema schema = new TableSchema();

        assertThatThrownBy(() -> schema.changeDescriptorDefinition(UUID.randomUUID(), ValueType.TEXTO, false, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void returnsUnmodifiableDescriptorMap() {
        TableSchema schema = new TableSchema();
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        schema.addDescriptor(descriptor);

        assertThatThrownBy(() -> schema.getDescriptors().put(UUID.randomUUID(), descriptor))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void returnsEmptyWhenDescriptorIsNotFound() {
        TableSchema schema = new TableSchema();

        assertThat(schema.getDescriptor(UUID.randomUUID())).isEmpty();

        assertThatThrownBy(() -> schema.getDescriptor(null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> schema.getDescriptorByName(null))
                .isInstanceOf(NullPointerException.class);
    }
}