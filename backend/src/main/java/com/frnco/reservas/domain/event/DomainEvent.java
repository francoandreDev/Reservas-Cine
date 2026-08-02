package com.frnco.reservas.domain.event;

import java.time.OffsetDateTime;

public interface DomainEvent {

	OffsetDateTime occurredAt();
}
