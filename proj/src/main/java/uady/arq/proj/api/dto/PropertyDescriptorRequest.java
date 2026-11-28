package uady.arq.proj.api.dto;

import uady.arq.proj.domain.property.ValueType;

/**
 * Represents the request body used by the API to create or update a
 * property descriptor.
 *
 * <p>
 * The request contains the descriptor's name, value type, required status,
 * and optional default value. These attributes define the structure and
 * validation requirements of a dynamic table property.
 * </p>
 *
 * @param name         the name of the property descriptor
 * @param valueType    the type of values accepted by the property
 * @param required     whether the property requires a non-null value
 * @param defaultValue the default value assigned when the property is omitted
 */
public record PropertyDescriptorRequest(
                String name,
                ValueType valueType,
                boolean required,
                Object defaultValue) {
}