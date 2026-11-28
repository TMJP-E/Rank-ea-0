
package uady.arq.proj.domain.tuple;

import uady.arq.proj.domain.property.Property;
import uady.arq.proj.domain.property.PropertyDescriptor;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class TupleFactory {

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
