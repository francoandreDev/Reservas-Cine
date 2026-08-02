package com.frnco.reservas.interfaces.rest.system;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system")
class SystemStatusController {

	@GetMapping("/status")
	ResponseEntity<SystemStatusResponse> status() {
		return ResponseEntity.ok(new SystemStatusResponse("reservas-api", "UP", Instant.now()));
	}
}
