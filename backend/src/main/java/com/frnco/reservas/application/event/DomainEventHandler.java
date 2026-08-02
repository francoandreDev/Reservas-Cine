package com.frnco.reservas.application.event;

import com.frnco.reservas.domain.event.DomainEvent;

public interface DomainEventHandler {

	void handle(DomainEvent event);
}
