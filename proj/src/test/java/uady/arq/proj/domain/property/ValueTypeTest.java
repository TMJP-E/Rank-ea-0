package uady.arq.proj.domain.property;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ValueTypeTest {

    @Test
    void textoAcceptsStrings() {
        assertThat(ValueType.TEXTO.accepts("texto")).isTrue();
        assertThat(ValueType.TEXTO.accepts("")).isTrue();
    }

    @Test
    void numericoAcceptsBigDecimals() {
        assertThat(ValueType.NUMERICO.accepts(BigDecimal.ZERO)).isTrue();
        assertThat(ValueType.NUMERICO.accepts(new BigDecimal("123.45"))).isTrue();
    }

    @Test
    void rejectsValuesOfDifferentTypes() {
        assertThat(ValueType.TEXTO.accepts(123)).isFalse();
        assertThat(ValueType.NUMERICO.accepts("123.45")).isFalse();
        assertThat(ValueType.NUMERICO.accepts(123)).isFalse();
    }

    @Test
    void bothTypesAcceptNull() {
        assertThat(ValueType.TEXTO.accepts(null)).isTrue();
        assertThat(ValueType.NUMERICO.accepts(null)).isTrue();
    }

    @Test
    void exposesExpectedJavaTypes() {
        assertThat(ValueType.TEXTO.getJavaType()).isEqualTo(String.class);
        assertThat(ValueType.NUMERICO.getJavaType()).isEqualTo(BigDecimal.class);
    }
}