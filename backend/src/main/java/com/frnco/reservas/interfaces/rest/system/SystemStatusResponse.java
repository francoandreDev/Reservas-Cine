package com.frnco.reservas.interfaces.rest.system;

import java.time.Instant;

record SystemStatusResponse(String service, String status, Instant checkedAt) {
}
