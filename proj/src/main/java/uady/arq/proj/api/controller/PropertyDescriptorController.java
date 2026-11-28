package uady.arq.proj.api.controller;

import uady.arq.proj.api.dto.PropertyDescriptorRequest;
import uady.arq.proj.api.dto.PropertyDescriptorResponse;
import uady.arq.proj.application.DynamicTableService;
import uady.arq.proj.domain.property.PropertyDescriptor;
import uady.arq.proj.domain.property.ValueType;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * REST controller responsible for managing property descriptors.
 *
 * <p>
 * Exposes endpoints for creating, retrieving, updating, and deleting
 * property descriptors through the {@code /api/property-descriptors}
 * resource.
 * </p>
 *
 * <p>
 * Delegates business operations to {@link DynamicTableService} and
 * converts domain objects into API response DTOs.
 * </p>
 */
@RestController
@RequestMapping("/api/property-descriptors")
public class PropertyDescriptorController {

    private final DynamicTableService service;

    /**
     * Creates the controller with the required application service.
     *
     * @param service the service responsible for dynamic table operations
     */
    public PropertyDescriptorController(DynamicTableService service) {
        this.service = service;
    }

    /**
     * Retrieves all property descriptors defined in the table.
     *
     * @return a list of property descriptor responses
     */
    @GetMapping
    public List<PropertyDescriptorResponse> getProperties() {
        return service.getProperties().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Creates a new property descriptor in the table schema.
     *
     * <p>
     * Numeric default values are normalized to {@link BigDecimal} before
     * being passed to the application service.
     * </p>
     *
     * @param request the request containing the descriptor definition
     * @return a response containing the created descriptor with HTTP 201
     */
    @PostMapping
    public ResponseEntity<PropertyDescriptorResponse> addProperty(
            @RequestBody PropertyDescriptorRequest request) {

        PropertyDescriptor descriptor = service.addProperty(
                request.name(),
                request.valueType(),
                request.required(),
                normalizeDefaultValue(request.valueType(), request.defaultValue()));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(descriptor));
    }

    /**
     * Updates the definition of an existing property descriptor.
     *
     * <p>
     * Numeric default values are normalized to {@link BigDecimal} before
     * being passed to the application service.
     * </p>
     *
     * @param id      the identifier of the descriptor to update
     * @param request the request containing the updated descriptor definition
     * @return an empty response with HTTP 204
     */
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateProperty(
            @PathVariable UUID id,
            @RequestBody PropertyDescriptorRequest request) {

        service.updateProperty(
                id,
                request.name(),
                request.valueType(),
                request.required(),
                normalizeDefaultValue(request.valueType(), request.defaultValue()));

        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes an existing property descriptor from the table schema.
     *
     * @param id the identifier of the descriptor to delete
     * @return an empty response with HTTP 204
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProperty(@PathVariable UUID id) {
        service.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Normalizes numeric default values to {@link BigDecimal}.
     *
     * <p>
     * This ensures that numeric values received through JSON requests
     * use the numeric representation expected by the domain model.
     * Values of other types are returned unchanged.
     * </p>
     *
     * @param type  the declared property value type
     * @param value the default value to normalize
     * @return the normalized default value, or the original value if
     *         normalization is not required
     */
    private Object normalizeDefaultValue(ValueType type, Object value) {
        if (type == ValueType.NUMERICO && value instanceof Number number) {
            return new BigDecimal(number.toString());
        }

        return value;
    }

    /**
     * Converts a domain property descriptor into its corresponding API
     * response DTO.
     *
     * @param descriptor the domain property descriptor to convert
     * @return the corresponding property descriptor response
     */
    private PropertyDescriptorResponse toResponse(PropertyDescriptor descriptor) {
        return new PropertyDescriptorResponse(
                descriptor.getId(),
                descriptor.getName(),
                descriptor.getValueType(),
                descriptor.isRequired(),
                descriptor.getDefaultValue());
    }
}