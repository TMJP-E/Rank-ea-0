
package uady.arq.proj.api.dto;

import uady.arq.proj.domain.property.ValueType;
import java.util.UUID;

public record PropertyDescriptorResponse(
        UUID id,
        String name,
        ValueType valueType,
        boolean required,
        Object defaultValue) {
}
