
package uady.arq.proj.api.dto;

import java.util.Map;
import java.util.UUID;

public record TupleRequest(
        String name,
        int rank,
        Map<UUID, Object> values) {
}
