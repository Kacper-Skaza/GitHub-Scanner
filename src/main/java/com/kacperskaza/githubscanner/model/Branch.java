package com.kacperskaza.githubscanner.model;

public record Branch(
		String name,
		String lastCommitSha
) {}
