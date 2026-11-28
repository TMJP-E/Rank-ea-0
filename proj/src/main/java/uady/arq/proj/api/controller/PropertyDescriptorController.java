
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

@RestController
@RequestMapping("/api/property-descriptors")
public class PropertyDescriptorController {

    private final DynamicTableService service;

    public PropertyDescriptorController(DynamicTableService service) {
        this.service = service;
    }

    @GetMapping
    public List<PropertyDescriptorResponse> getProperties() {
        return service.getProperties().stream()
                .map(this::toResponse)
                .toList();
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProperty(@PathVariable UUID id) {
        service.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }

    private Object normalizeDefaultValue(ValueType type, Object value) {
        if (type == ValueType.NUMERICO && value instanceof Number number) {
            return new BigDecimal(number.toString());
        }

        return value;
    }

    private PropertyDescriptorResponse toResponse(PropertyDescriptor descriptor) {
        return new PropertyDescriptorResponse(
                descriptor.getId(),
                descriptor.getName(),
                descriptor.getValueType(),
                descriptor.isRequired(),
                descriptor.getDefaultValue());
    }
}
