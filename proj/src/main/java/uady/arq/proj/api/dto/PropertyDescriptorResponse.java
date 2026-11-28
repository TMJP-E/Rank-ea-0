package uady.arq.proj.api.dto;

import uady.arq.proj.domain.property.ValueType;
import java.util.UUID;

/**
 * Represents the response returned by the API when retrieving a property
 * descriptor.
 *
 * <p>
 * The response contains the descriptor's identifier, name, value type,
 * required status, and default value. These attributes define the
 * structure and validation requirements of a dynamic table property.
 * </p>
 *
 * @param id           the unique identifier of the property descriptor
 * @param name         the name of the property descriptor
 * @param valueType    the type of values accepted by the property
 * @param required     whether the property requires a non-null value
 * @param defaultValue the default value assigned when the property is omitted
 */
public record PropertyDescriptorResponse(
                UUID id,
                String name,
                ValueType valueType,
                boolean required,
                Object defaultValue) {
}