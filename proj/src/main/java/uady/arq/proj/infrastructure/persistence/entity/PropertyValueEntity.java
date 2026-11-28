
package uady.arq.proj.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "PROPERTY_VALUE")
public class PropertyValueEntity {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "table_id", nullable = false, length = 36)
    private UUID tableId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tuple_id", nullable = false)
    private TupleEntity tuple;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "descriptor_id", nullable = false)
    private PropertyDescriptorEntity descriptor;

    @Column(name = "value", columnDefinition = "LONGTEXT")
    private String value;

    protected PropertyValueEntity() {
    }

    public PropertyValueEntity(UUID id, UUID tableId, TupleEntity tuple,
            PropertyDescriptorEntity descriptor, String value) {
        this.id = id;
        this.tableId = tableId;
        this.tuple = tuple;
        this.descriptor = descriptor;
        this.value = value;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTableId() {
        return tableId;
    }

    public void setTableId(UUID tableId) {
        this.tableId = tableId;
    }

    public TupleEntity getTuple() {
        return tuple;
    }

    public void setTuple(TupleEntity tuple) {
        this.tuple = tuple;
    }

    public PropertyDescriptorEntity getDescriptor() {
        return descriptor;
    }

    public void setDescriptor(PropertyDescriptorEntity descriptor) {
        this.descriptor = descriptor;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
