package uady.arq.proj.domain.property;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PropertyTest {

    @Test
    void createsPropertyWithValidValues() {
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.NUMERICO, true, null);
        UUID id = UUID.randomUUID();

        Property property = new Property(id, descriptor, BigDecimal.TEN);

        assertThat(property.getId()).isEqualTo(id);
        assertThat(property.getDescriptor()).isSameAs(descriptor);
        assertThat(property.getValue()).isEqualTo(BigDecimal.TEN);
    }

    @Test
    void rejectsNullConstructorArguments() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        assertThatThrownBy(() -> new Property(null, descriptor, "value"))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new Property(UUID.randomUUID(), null, "value"))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void validatesInitialValueAgainstDescriptor() {
        PropertyDescriptor required = new PropertyDescriptor("name", ValueType.TEXTO, true, null);
        PropertyDescriptor numeric = new PropertyDescriptor("price", ValueType.NUMERICO, false, null);

        assertThatThrownBy(() -> new Property(required, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new Property(numeric, "invalid"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void acceptsNullForOptionalProperty() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        Property property = new Property(descriptor, null);

        assertThat(property.getValue()).isNull();
    }

    @Test
    void updatesValueWhenValid() {
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.NUMERICO, false, null);
        Property property = new Property(descriptor, BigDecimal.TEN);

        property.updateValue(new BigDecimal("25.50"));

        assertThat(property.getValue()).isEqualTo(new BigDecimal("25.50"));
    }

    @Test
    void rejectsInvalidUpdatesWithoutChangingExistingValue() {
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.NUMERICO, true, null);
        Property property = new Property(descriptor, BigDecimal.TEN);

        assertThatThrownBy(() -> property.updateValue("invalid"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> property.updateValue(null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(property.getValue()).isEqualTo(BigDecimal.TEN);
    }
}