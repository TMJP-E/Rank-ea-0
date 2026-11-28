package uady.arq.proj.api.dto;

import java.util.Map;
import java.util.UUID;

/**
 * Represents the request body used by the API to create or update a tuple.
 *
 * <p>
 * The request contains the tuple's name, rank, and property values.
 * Property values are represented as a map associating property descriptor
 * identifiers with their corresponding values.
 * </p>
 *
 * @param name   the name of the tuple
 * @param rank   the rank of the tuple, between 0 and 9 inclusive
 * @param values the property values associated with their descriptor
 *               identifiers
 */
public record TupleRequest(
                String name,
                int rank,
                Map<UUID, Object> values) {
}