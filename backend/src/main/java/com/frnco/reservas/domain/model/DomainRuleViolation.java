package com.frnco.reservas.domain.model;

public final class DomainRuleViolation extends RuntimeException {

	public DomainRuleViolation(String message) {
		super(message);
	}
}
