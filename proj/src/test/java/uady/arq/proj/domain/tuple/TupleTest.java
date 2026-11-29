package uady.arq.proj.domain.tuple;

import org.junit.jupiter.api.Test;
import uady.arq.proj.domain.property.Property;
import uady.arq.proj.domain.property.PropertyDescriptor;
import uady.arq.proj.domain.property.ValueType;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TupleTest {

    @Test
    void createsTupleWithValidValues() {
        UUID id = UUID.randomUUID();

        Tuple tuple = new Tuple(id, "Record", 5);

        assertThat(tuple.getId()).isEqualTo(id);
        assertThat(tuple.getName()).isEqualTo("Record");
        assertThat(tuple.getRank()).isEqualTo(5);
        assertThat(tuple.getProperties()).isEmpty();
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThatThrownBy(() -> new Tuple(null, "Record", 5))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new Tuple(UUID.randomUUID(), null, 5))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Tuple(" ", 5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void acceptsRankBoundaries() {
        assertThat(new Tuple("Minimum", 0).getRank()).isZero();
        assertThat(new Tuple("Maximum", 9).getRank()).isEqualTo(9);
    }

    @Test
    void rejectsRankOutsideAllowedRange() {
        assertThatThrownBy(() -> new Tuple("Record", -1))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Tuple("Record", 10))
                .isInstanceOf(IllegalArgumentException.class);

        Tuple tuple = new Tuple("Record", 5);

        assertThatThrownBy(() -> tuple.changeRank(-1))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> tuple.changeRank(10))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(tuple.getRank()).isEqualTo(5);
    }

    @Test
    void changesRankWhenValid() {
        Tuple tuple = new Tuple("Record", 5);

        tuple.changeRank(9);

        assertThat(tuple.getRank()).isEqualTo(9);
    }

    @Test
    void addsAndRetrievesProperty() {
        Tuple tuple = new Tuple("Record", 1);
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        Property property = new Property(descriptor, "Example");

        tuple.addProperty(property);

        assertThat(tuple.getProperty(descriptor.getId())).containsSame(property);
        assertThat(tuple.getProperties()).containsEntry(descriptor.getId(), property);
    }

    @Test
    void rejectsNullAndDuplicateProperties() {
        Tuple tuple = new Tuple("Record", 1);
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        Property property = new Property(descriptor, "Example");

        assertThatThrownBy(() -> tuple.addProperty(null))
                .isInstanceOf(NullPointerException.class);

        tuple.addProperty(property);

        Property duplicate = new Property(descriptor, "Another");

        assertThatThrownBy(() -> tuple.addProperty(duplicate))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(tuple.getProperties()).hasSize(1);
    }

    @Test
    void updatesPropertyValue() {
        Tuple tuple = new Tuple("Record", 1);
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        tuple.addProperty(new Property(descriptor, "Original"));

        tuple.updateProperty(descriptor.getId(), "Updated");

        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo("Updated");
    }

    @Test
    void rejectsInvalidPropertyUpdatesWithoutChangingValue() {
        Tuple tuple = new Tuple("Record", 1);
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, true, null);
        tuple.addProperty(new Property(descriptor, "Original"));

        assertThatThrownBy(() -> tuple.updateProperty(descriptor.getId(), null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> tuple.updateProperty(descriptor.getId(), 123))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue())
                .isEqualTo("Original");
    }

    @Test
    void rejectsUpdatingUnknownProperty() {
        Tuple tuple = new Tuple("Record", 1);

        assertThatThrownBy(() -> tuple.updateProperty(UUID.randomUUID(), "Value"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void removesProperty() {
        Tuple tuple = new Tuple("Record", 1);
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        tuple.addProperty(new Property(descriptor, "Example"));

        tuple.removeProperty(descriptor.getId());

        assertThat(tuple.getProperty(descriptor.getId())).isEmpty();
        assertThat(tuple.getProperties()).isEmpty();
    }

    @Test
    void rejectsRemovingUnknownOrNullPropertyId() {
        Tuple tuple = new Tuple("Record", 1);

        assertThatThrownBy(() -> tuple.removeProperty(null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> tuple.removeProperty(UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullPropertyLookupId() {
        Tuple tuple = new Tuple("Record", 1);

        assertThatThrownBy(() -> tuple.getProperty(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void returnsUnmodifiablePropertyMap() {
        Tuple tuple = new Tuple("Record", 1);
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        Property property = new Property(descriptor, "Example");
        tuple.addProperty(property);

        assertThatThrownBy(() -> tuple.getProperties().put(UUID.randomUUID(), property))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}