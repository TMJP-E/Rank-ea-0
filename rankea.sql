USE rankea;

CREATE TABLE APP_TABLE (
    id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    name VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;


CREATE TABLE PROPERTY_DESCRIPTOR (
    id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    table_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    name VARCHAR(255) NOT NULL,
    value_type VARCHAR(16) NOT NULL,
    required BOOLEAN NOT NULL,
    default_value LONGTEXT,

    CONSTRAINT uq_descriptor_table_name
        UNIQUE (table_id, name),

    CONSTRAINT uq_descriptor_id_table
        UNIQUE (id, table_id),

    CONSTRAINT chk_descriptor_value_type
        CHECK (value_type IN ('TEXTO', 'NUMERICO')),

    CONSTRAINT fk_descriptor_table
        FOREIGN KEY (table_id)
        REFERENCES APP_TABLE(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;


CREATE TABLE TUPLE (
    id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    table_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    name VARCHAR(255) NOT NULL,
    rank INT NOT NULL,

    CONSTRAINT uq_tuple_table_name
        UNIQUE (table_id, name),

    CONSTRAINT uq_tuple_id_table
        UNIQUE (id, table_id),

    CONSTRAINT chk_tuple_rank
        CHECK (rank BETWEEN 0 AND 9),

    CONSTRAINT fk_tuple_table
        FOREIGN KEY (table_id)
        REFERENCES APP_TABLE(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;


CREATE TABLE PROPERTY_VALUE (
    id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    table_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    tuple_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    descriptor_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    value LONGTEXT,

    CONSTRAINT uq_property_value_tuple_descriptor
        UNIQUE (tuple_id, descriptor_id),

    CONSTRAINT fk_property_value_tuple
        FOREIGN KEY (tuple_id, table_id)
        REFERENCES TUPLE(id, table_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_property_value_descriptor
        FOREIGN KEY (descriptor_id, table_id)
        REFERENCES PROPERTY_DESCRIPTOR(id, table_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;
