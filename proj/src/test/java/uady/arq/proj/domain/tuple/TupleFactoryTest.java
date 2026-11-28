package uady.arq.proj.domain.tuple;

import org.junit.jupiter.api.Test;
import uady.arq.proj.domain.property.PropertyDescriptor;
import uady.arq.proj.domain.property.ValueType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TupleFactoryTest {

    private final TupleFactory factory = new TupleFactory();

    @Test
    void createsTupleUsingSuppliedValues() {
        PropertyDescriptor name = new PropertyDescriptor("name", ValueType.TEXTO, true, null);
        PropertyDescriptor price = new PropertyDescriptor("price", ValueType.NUMERICO, false, null);

        Tuple tuple = factory.create(
                "Record",
                3,
                List.of(name, price),
                Map.of(name.getId(), "Example", price.getId(), new BigDecimal("12.50")));

        assertThat(tuple.getName()).isEqualTo("Record");
        assertThat(tuple.getRank()).isEqualTo(3);
        assertThat(tuple.getProperties()).hasSize(2);
        assertThat(tuple.getProperty(name.getId()).orElseThrow().getValue()).isEqualTo("Example");
        assertThat(tuple.getProperty(price.getId()).orElseThrow().getValue())
                .isEqualTo(new BigDecimal("12.50"));
    }

    @Test
    void usesDefaultValuesWhenNoValueIsSupplied() {
        PropertyDescriptor name = new PropertyDescriptor("name", ValueType.TEXTO, true, "Default");
        PropertyDescriptor price = new PropertyDescriptor("price", ValueType.NUMERICO, false, BigDecimal.ZERO);

        Tuple tuple = factory.create("Record", 0, List.of(name, price), Map.of());

        assertThat(tuple.getProperty(name.getId()).orElseThrow().getValue()).isEqualTo("Default");
        assertThat(tuple.getProperty(price.getId()).orElseThrow().getValue()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void acceptsNullForOptionalPropertyWithoutDefault() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        Tuple tuple = factory.create("Record", 0, List.of(descriptor), Map.of());

        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue()).isNull();
    }

    @Test
    void rejectsMissingRequiredValueWithoutDefault() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, true, null);

        assertThatThrownBy(() -> factory.create("Record", 0, List.of(descriptor), Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void suppliedNullOverridesDefaultValue() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, "Default");

        Tuple tuple = factory.create(
                "Record",
                0,
                List.of(descriptor),
                java.util.Collections.singletonMap(descriptor.getId(), null));

        assertThat(tuple.getProperty(descriptor.getId()).orElseThrow().getValue()).isNull();
    }

    @Test
    void createsTupleWithEmptySchema() {
        Tuple tuple = factory.create("Record", 0, List.of(), Map.of());

        assertThat(tuple.getProperties()).isEmpty();
    }

    @Test
    void rejectsNullArguments() {
        assertThatThrownBy(() -> factory.create("Record", 0, null, Map.of()))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> factory.create("Record", 0, List.of(), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullDescriptor() {
        assertThatThrownBy(() -> factory.create(
                "Record",
                0,
                java.util.Arrays.asList((PropertyDescriptor) null),
                Map.of())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsDuplicateDescriptorIds() {
        UUID id = UUID.randomUUID();
        PropertyDescriptor first = new PropertyDescriptor(id, "first", ValueType.TEXTO, false, null);
        PropertyDescriptor second = new PropertyDescriptor(id, "second", ValueType.TEXTO, false, null);

        assertThatThrownBy(() -> factory.create("Record", 0, List.of(first, second), Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsValuesForDescriptorsOutsideSchema() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        assertThatThrownBy(() -> factory.create(
                "Record",
                0,
                List.of(descriptor),
                Map.of(UUID.randomUUID(), "Unknown"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullSuppliedValueKey() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);
        Map<UUID, Object> values = new java.util.HashMap<>();
        values.put(null, "Invalid");

        assertThatThrownBy(() -> factory.create("Record", 0, List.of(descriptor), values))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsInvalidSuppliedValueType() {
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.NUMERICO, false, null);

        assertThatThrownBy(() -> factory.create(
                "Record",
                0,
                List.of(descriptor),
                Map.of(descriptor.getId(), "not numeric"))).isInstanceOf(IllegalArgumentException.class);
    }
}