package uady.arq.proj.domain.property;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class PropertyDescriptorTest {

    @Test
    void createsDescriptorWithValidValues() {
        PropertyDescriptor descriptor = new PropertyDescriptor(
                "price", ValueType.NUMERICO, true, BigDecimal.ZERO);

        assertThat(descriptor.getId()).isNotNull();
        assertThat(descriptor.getName()).isEqualTo("price");
        assertThat(descriptor.getValueType()).isEqualTo(ValueType.NUMERICO);
        assertThat(descriptor.isRequired()).isTrue();
        assertThat(descriptor.getDefaultValue()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThatThrownBy(() -> new PropertyDescriptor(null, "name", ValueType.TEXTO, false, null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new PropertyDescriptor(UUID.randomUUID(), null, ValueType.TEXTO, false, null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new PropertyDescriptor(" ", ValueType.TEXTO, false, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new PropertyDescriptor("name", null, false, null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new PropertyDescriptor("price", ValueType.NUMERICO, false, "invalid"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validatesRequiredValues() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, true, null);

        assertThatThrownBy(() -> descriptor.validate(null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatCode(() -> descriptor.validate("value")).doesNotThrowAnyException();
    }

    @Test
    void acceptsNullForOptionalProperties() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        assertThatCode(() -> descriptor.validate(null)).doesNotThrowAnyException();
    }

    @Test
    void rejectsValuesWithIncorrectTypes() {
        PropertyDescriptor descriptor = new PropertyDescriptor("price", ValueType.NUMERICO, false, null);

        assertThatThrownBy(() -> descriptor.validate("12.50"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changesDefinitionWithValidValues() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        descriptor.changeDefinition(ValueType.NUMERICO, true, BigDecimal.TEN);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.NUMERICO);
        assertThat(descriptor.isRequired()).isTrue();
        assertThat(descriptor.getDefaultValue()).isEqualTo(BigDecimal.TEN);
    }

    @Test
    void rejectsInvalidDefinitionChanges() {
        PropertyDescriptor descriptor = new PropertyDescriptor("name", ValueType.TEXTO, false, null);

        assertThatThrownBy(() -> descriptor.changeDefinition(null, false, null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> descriptor.changeDefinition(ValueType.NUMERICO, false, "invalid"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(descriptor.getValueType()).isEqualTo(ValueType.TEXTO);
        assertThat(descriptor.isRequired()).isFalse();
        assertThat(descriptor.getDefaultValue()).isNull();
    }
}