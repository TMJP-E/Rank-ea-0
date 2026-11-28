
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

@RestController
@RequestMapping("/api/tuples")
public class TupleController {

        private final DynamicTableService service;

        public TupleController(DynamicTableService service) {
                this.service = service;
        }

        @GetMapping
        public List<TupleResponse> getAllTuples() {
                return service.getAllTuples().stream()
                                .map(this::toResponse)
                                .toList();
        }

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

        @DeleteMapping
        public ResponseEntity<Void> deleteTuples(
                        @RequestParam List<UUID> ids) {

                service.deleteTuples(ids);
                return ResponseEntity.noContent().build();
        }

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
