package com.staybits.gigmapapi.connections.domain.model.aggregates;

import com.staybits.gigmapapi.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "connections")
public class Connection extends AuditableAbstractAggregateRoot<Connection> {

    @Column(name = "fan1_id", nullable = false)
    private Long fan1Id;

    @Column(name = "fan2_id", nullable = false)
    private Long fan2Id;

    public Connection() {
        super();
    }

    public Connection(Long fan1Id, Long fan2Id) {
        this();
        this.fan1Id = Math.min(fan1Id, fan2Id);
        this.fan2Id = Math.max(fan1Id, fan2Id);
    }

    public static Connection createFrom(ConnectionRequest request) {
        if (request.getStatus() != com.staybits.gigmapapi.connections.domain.model.valueobjects.ConnectionRequestStatus.ACCEPTED) {
            throw new IllegalArgumentException("Cannot create connection from a non-ACCEPTED request");
        }
        return new Connection(request.getRequesterId(), request.getTargetId());
    }

    public Long getOtherUserId(Long userId) {
        if (fan1Id.equals(userId)) {
            return fan2Id;
        } else if (fan2Id.equals(userId)) {
            return fan1Id;
        }
        throw new IllegalArgumentException("User is not part of this connection");
    }
}
