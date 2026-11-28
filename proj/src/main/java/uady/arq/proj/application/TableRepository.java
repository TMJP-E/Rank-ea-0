package uady.arq.proj.application;

import uady.arq.proj.domain.table.Table;

import java.util.Optional;

public interface TableRepository {

    Optional<Table> find();

    void save(Table table);
}