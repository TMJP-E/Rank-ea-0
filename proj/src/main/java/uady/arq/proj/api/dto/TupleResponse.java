package uady.arq.proj.api.dto;

import java.util.Map;
import java.util.UUID;

/**
 * Represents the response returned by the API when retrieving a tuple.
 *
 * <p>
 * The response contains the tuple's identifier, name, rank, and property
 * values. Property values are represented as a map associating property
 * descriptor identifiers with their corresponding values.
 * </p>
 *
 * @param id     the unique identifier of the tuple
 * @param name   the name of the tuple
 * @param rank   the rank of the tuple, between 0 and 9 inclusive
 * @param values the property values associated with their descriptor
 *               identifiers
 */
public record TupleResponse(
                UUID id,
                String name,
                int rank,
                Map<UUID, Object> values) {
}