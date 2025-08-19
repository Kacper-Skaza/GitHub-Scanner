package com.kacperskaza.githubscanner.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubBranch(
		String name,
		@JsonProperty("commit") GithubCommit commit
) {}
