package com.kacperskaza.githubscanner.service;

import java.util.Collections;
import java.util.List;

import com.kacperskaza.githubscanner.exception.UserNotFoundException;
import com.kacperskaza.githubscanner.model.Branch;
import com.kacperskaza.githubscanner.model.GithubBranch;
import com.kacperskaza.githubscanner.model.GithubRepo;
import com.kacperskaza.githubscanner.model.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class GithubService {

	private static final Logger log = LoggerFactory.getLogger(GithubService.class); // Logger
	private final RestClient githubRestClient;

	@Value("${github.token}")
	private String githubToken;

	public GithubService(final RestClient githubRestClient) {
		this.githubRestClient = githubRestClient;
	}

	public List<Repository> getUserRepositories(final String username) {
		try {
			var request = githubRestClient.get()
					.uri("/users/{username}/repos", username);

			// Authorization
			if (githubToken != null && !githubToken.isBlank()) {
				request = request.header(HttpHeaders.AUTHORIZATION, "Bearer " + githubToken);
			}

			final var githubRepos = request.retrieve()
					.onStatus(HttpStatus.NOT_FOUND::equals, (req, res) -> {
						throw new UserNotFoundException("User with username '" + username + "' not found on GitHub.");
					})
					.body(new ParameterizedTypeReference<List<GithubRepo>>() {});

			if (githubRepos == null || githubRepos.isEmpty()) {
				log.info("No repositories found for user: {}", username);
				return Collections.emptyList();
			}

			var filteredRepos = githubRepos.stream()
					.filter(repo -> !repo.isFork())
					.map(repo -> {
						final var branches = getRepositoryBranches(username, repo.name());
						return new Repository(repo.name(), repo.owner().login(), branches);
					})
					.toList();

			log.info("Successfully fetched {} repositories for user: {}", filteredRepos.size(), username);
			return filteredRepos;
		}
		catch (final HttpClientErrorException ex) { // Other errors
			throw new RuntimeException("Error communicating with GitHub API for user: " + username, ex);
		}
	}

	private List<Branch> getRepositoryBranches(final String username, final String repoName) {
		var request = githubRestClient.get()
				.uri("/repos/{username}/{repoName}/branches", username, repoName);

		// Authorization
		if (githubToken != null && !githubToken.isBlank()) {
			request = request.header(HttpHeaders.AUTHORIZATION, "Bearer " + githubToken);
		}

		final var githubBranches = request.retrieve()
				.body(new ParameterizedTypeReference<List<GithubBranch>>() {});

		if (githubBranches == null || githubBranches.isEmpty()) {
			log.debug("No branches found for repository: {}/{}", username, repoName);
			return Collections.emptyList();
		}

		var branches = githubBranches.stream()
				.map(branch -> new Branch(branch.name(), branch.commit().sha()))
				.toList();

		log.debug("Fetched {} branches for repository: {}/{}", branches.size(), username, repoName);
		return branches;
	}

}
