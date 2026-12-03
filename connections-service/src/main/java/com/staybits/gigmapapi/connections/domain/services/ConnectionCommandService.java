package com.staybits.gigmapapi.connections.domain.services;

import com.staybits.gigmapapi.connections.domain.model.aggregates.Connection;
import com.staybits.gigmapapi.connections.domain.model.aggregates.ConnectionRequest;
import com.staybits.gigmapapi.connections.domain.model.commands.AcceptConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.commands.CreateConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.commands.RejectConnectionRequestCommand;

public interface ConnectionCommandService {
    ConnectionRequest createRequest(CreateConnectionRequestCommand command);

    Connection acceptRequest(AcceptConnectionRequestCommand command);

    void rejectRequest(RejectConnectionRequestCommand command);
}
