
package uady.arq.proj.domain.tuple;

import uady.arq.proj.domain.property.Property;
import uady.arq.proj.domain.property.PropertyDescriptor;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Factory responsible for creating tuples using the property descriptors
 * defined by a dynamic table schema.
 *
 * <p>
 * The factory initializes each tuple with a property for every supplied
 * descriptor, using explicitly provided values when available or the
 * descriptor's default value otherwise.
 * </p>
 *
 * <p>
 * It also ensures that supplied values reference valid descriptors and
 * delegates property value validation to the corresponding domain objects.
 * </p>
 */
public class TupleFactory {

    /**
     * Creates a tuple with the specified name, rank, property descriptors,
     * and supplied property values.
     *
     * <p>
     * Every descriptor produces a property in the resulting tuple. If a
     * value is not explicitly supplied, the descriptor's default value is used.
     * Property validation is performed during initialization.
     * </p>
     *
     * @param name           the name of the tuple
     * @param rank           the rank of the tuple, between 0 and 9 inclusive
     * @param descriptors    the collection of property descriptors defining
     *                       the tuple's properties
     * @param suppliedValues a map associating descriptor identifiers with
     *                       their explicitly supplied values
     * @return the newly created tuple containing the initialized properties
     * @throws NullPointerException     if the descriptor collection, supplied
     *                                  values,
     *                                  or any descriptor is null
     * @throws IllegalArgumentException if the descriptor collection contains
     *                                  duplicate identifiers, a supplied value
     *                                  references a descriptor
     *                                  outside the collection, or a property value
     *                                  violates its
     *                                  descriptor's validation rules
     */
    public Tuple create(
            String name,
            int rank,
            Collection<PropertyDescriptor> descriptors,
            Map<UUID, Object> suppliedValues) {
        Objects.requireNonNull(descriptors, "Los descriptores no pueden ser nulos.");
        Objects.requireNonNull(suppliedValues, "Los valores proporcionados no pueden ser nulos.");

        // Validate descriptor collection
        Map<UUID, PropertyDescriptor> descriptorMap = new HashMap<>();
        for (PropertyDescriptor descriptor : descriptors) {
            Objects.requireNonNull(descriptor, "La colección contiene un descriptor nulo.");
            UUID descriptorId = descriptor.getId();
            if (descriptorMap.putIfAbsent(descriptorId, descriptor) != null) {
                throw new IllegalArgumentException("La colección contiene identificadores de descriptor duplicados.");
            }
        }

        // Validate supplied descriptor ownership
        for (UUID descriptorId : suppliedValues.keySet()) {
            if (!descriptorMap.containsKey(descriptorId)) {
                throw new IllegalArgumentException(
                        "Se proporcionó un valor para un descriptor que no pertenece al esquema.");
            }
        }

        Tuple tuple = new Tuple(name, rank);

        // Initialize properties
        for (PropertyDescriptor descriptor : descriptors) {
            UUID descriptorId = descriptor.getId();
            Object value;
            if (suppliedValues.containsKey(descriptorId)) {
                value = suppliedValues.get(descriptorId);
            } else {
                value = descriptor.getDefaultValue();
            }
            Property property = new Property(descriptor, value);
            tuple.addProperty(property);
        }

        return tuple;
    }
}
