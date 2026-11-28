package uady.arq.proj.domain.property;

import java.math.BigDecimal;

public enum ValueType {

    TEXTO(String.class),
    NUMERICO(BigDecimal.class);

    private final Class<?> javaType;

    ValueType(Class<?> javaType) {
        this.javaType = javaType;
    }

    public Class<?> getJavaType() {
        return javaType;
    }

    public boolean accepts(Object value) {
        if (value == null) {
            return true;
        }

        return javaType.isInstance(value);
    }
}
