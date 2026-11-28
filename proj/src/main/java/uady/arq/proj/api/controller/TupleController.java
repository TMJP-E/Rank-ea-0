package uady.arq.proj.api.controller;

import uady.arq.proj.api.dto.TupleRequest;
import uady.arq.proj.api.dto.TupleResponse;
import uady.arq.proj.application.DynamicTableService;
import uady.arq.proj.domain.tuple.Tuple;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller responsible for managing tuples.
 *
 * <p>
 * Exposes endpoints for creating, retrieving, updating, and deleting
 * tuples through the {@code /api/tuples} resource.
 * </p>
 *
 * <p>
 * Delegates business operations to {@link DynamicTableService} and
 * converts domain objects into API response DTOs.
 * </p>
 */
@RestController
@RequestMapping("/api/tuples")
public class TupleController {

        private final DynamicTableService service;

        /**
         * Creates the controller with the required application service.
         *
         * @param service the service responsible for dynamic table operations
         */
        public TupleController(DynamicTableService service) {
                this.service = service;
        }

        /**
         * Retrieves all tuples contained in the table.
         *
         * @return a list of tuple responses
         */
        @GetMapping
        public List<TupleResponse> getAllTuples() {
                return service.getAllTuples().stream()
                                .map(this::toResponse)
                                .toList();
        }

        /**
         * Creates a new tuple using the supplied name, rank, and property values.
         *
         * <p>
         * Numeric property values are normalized to {@link BigDecimal} before
         * being passed to the application service.
         * </p>
         *
         * @param request the request containing the tuple data
         * @return a response containing the created tuple with HTTP 201
         */
        @PostMapping
        public ResponseEntity<TupleResponse> createTuple(
                        @RequestBody TupleRequest request) {

                Tuple tuple = service.createTuple(
                                request.name(),
                                request.rank(),
                                normalizeValues(request.values()));

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(toResponse(tuple));
        }

        /**
         * Updates the name, rank, and property values of an existing tuple.
         *
         * <p>
         * Numeric property values are normalized to {@link BigDecimal} before
         * being passed to the application service.
         * </p>
         *
         * @param id      the identifier of the tuple to update
         * @param request the request containing the updated tuple data
         * @return an empty response with HTTP 204
         */
        @PutMapping("/{id}")
        public ResponseEntity<Void> updateTuple(
                        @PathVariable UUID id,
                        @RequestBody TupleRequest request) {

                service.updateTuple(
                                id,
                                request.name(),
                                request.rank(),
                                normalizeValues(request.values()));

                return ResponseEntity.noContent().build();
        }

        /**
         * Deletes multiple tuples from the table.
         *
         * @param ids the identifiers of the tuples to delete
         * @return an empty response with HTTP 204
         */
        @DeleteMapping
        public ResponseEntity<Void> deleteTuples(
                        @RequestParam List<UUID> ids) {

                service.deleteTuples(ids);
                return ResponseEntity.noContent().build();
        }

        /**
         * Normalizes numeric property values to {@link BigDecimal}.
         *
         * <p>
         * This ensures that numeric values received through JSON requests
         * use the numeric representation expected by the domain model.
         * If the supplied map is null, an empty map is returned. Values
         * of other types are preserved unchanged.
         * </p>
         *
         * @param values the property values to normalize
         * @return a map containing the normalized property values
         */
        private Map<UUID, Object> normalizeValues(Map<UUID, Object> values) {
                if (values == null) {
                        return Map.of();
                }

                Map<UUID, Object> normalizedValues = new HashMap<>();

                values.forEach((id, value) -> normalizedValues.put(
                                id,
                                value instanceof Number number
                                                ? new BigDecimal(number.toString())
                                                : value));

                return normalizedValues;
        }

        /**
         * Converts a domain tuple into its corresponding API response DTO.
         *
         * <p>
         * Property values are extracted into a map associating each property
         * descriptor identifier with its corresponding value.
         * </p>
         *
         * @param tuple the domain tuple to convert
         * @return the corresponding tuple response
         */
        private TupleResponse toResponse(Tuple tuple) {
                Map<UUID, Object> values = new HashMap<>();

                tuple.getProperties().values()
                                .forEach(property -> values.put(property.getDescriptor().getId(), property.getValue()));

                return new TupleResponse(
                                tuple.getId(),
                                tuple.getName(),
                                tuple.getRank(),
                                values);
        }
}