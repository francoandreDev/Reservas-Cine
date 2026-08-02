package com.frnco.reservas.application.event;

import com.frnco.reservas.domain.event.DomainEvent;
import java.util.List;
import java.util.Objects;

public final class DomainEventPublisher {

	private final List<DomainEventHandler> handlers;

	public DomainEventPublisher(List<DomainEventHandler> handlers) {
		this.handlers = List.copyOf(Objects.requireNonNull(handlers, "Domain event handlers are required"));
	}

	public void publish(DomainEvent event) {
		Objects.requireNonNull(event, "Domain event is required");
		for (DomainEventHandler handler : handlers) {
			try {
				handler.handle(event);
			}
			catch (RuntimeException ignored) {
				// Secondary processes must not roll back the domain decision; see docs/features/09-domain-events.md.
			}
		}
	}
}
