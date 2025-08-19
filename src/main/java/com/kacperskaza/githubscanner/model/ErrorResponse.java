package com.kacperskaza.githubscanner.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;

public record ErrorResponse(
		@JsonProperty("status") int status,
		@JsonProperty("message") String message
) {

	public ErrorResponse(HttpStatus status, String message) {
		this(status.value(), message);
	}

}
