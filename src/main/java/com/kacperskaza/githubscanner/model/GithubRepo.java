package com.kacperskaza.githubscanner.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubRepo(
		String name,
		@JsonProperty("owner") Owner owner,
		@JsonProperty("fork") boolean isFork
) {

	public record Owner(String login) {
	}

}
