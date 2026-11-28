
package uady.arq.proj.api.dto;

import uady.arq.proj.domain.property.ValueType;

public record PropertyDescriptorRequest(
        String name,
        ValueType valueType,
        boolean required,
        Object defaultValue) {
}
