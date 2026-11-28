
package uady.arq.proj.domain.property;

import java.math.BigDecimal;

/**
 * Defines the supported value types for dynamic table properties.
 *
 * <p>
 * Each value type is associated with a Java class used to represent and
 * validate property values within the domain model.
 * </p>
 *
 * <p>
 * The currently supported types are:
 * </p>
 * <ul>
 * <li>{@link #TEXTO}: Represents textual values using {@link String}.</li>
 * <li>{@link #NUMERICO}: Represents numeric values using
 * {@link BigDecimal}.</li>
 * </ul>
 */
public enum ValueType {

    TEXTO(String.class),
    NUMERICO(BigDecimal.class);

    private final Class<?> javaType;

    /**
     * Creates a value type associated with the specified Java class.
     *
     * @param javaType the Java class used to represent values of this type
     */
    ValueType(Class<?> javaType) {
        this.javaType = javaType;
    }

    /**
     * Returns the Java class associated with this value type.
     *
     * @return the Java class used to represent values of this type
     */
    public Class<?> getJavaType() {
        return javaType;
    }

    /**
     * Determines whether the specified value is compatible with this type.
     *
     * <p>
     * A {@code null} value is always accepted, since nullability and
     * required-value constraints are enforced separately by the domain model.
     * </p>
     *
     * @param value the value to validate
     * @return {@code true} if the value is {@code null} or an instance of the
     *         Java class associated with this type; {@code false} otherwise
     */
    public boolean accepts(Object value) {
        if (value == null) {
            return true;
        }

        return javaType.isInstance(value);
    }
}
