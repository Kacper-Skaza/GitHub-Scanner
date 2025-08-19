package com.kacperskaza.githubscanner;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GitHubScannerApplicationIT {

	@Autowired
	private TestRestTemplate restTemplate;

	@Test
	void repositoriesForExistingUser() {
		// Given
		String user = "octocat";
		String userUrl = "/api/users/" + user + "/repos";

		// When
		ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
				userUrl,
				org.springframework.http.HttpMethod.GET,
				null,
				new ParameterizedTypeReference<List<Map<String, Object>>>() {}
		);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody()).isNotEmpty();

		// Further check: Verify structure of one repository (if available)
		Map<String, Object> firstRepo = response.getBody().getFirst();
		assertThat(firstRepo).containsKey("repositoryName");
		assertThat(firstRepo).containsKey("ownerLogin");
		assertThat(firstRepo).containsKey("branches");
		assertThat(firstRepo.get("branches")).isInstanceOf(List.class);
	}

	@Test
	void errorForNonExistingUser() {
		// Given
		String user = "non_existent_github_user_622A674561434A6A";
		String userUrl = "/api/users/" + user + "/repos";

		// When
		ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
				userUrl,
				org.springframework.http.HttpMethod.GET,
				null,
				new ParameterizedTypeReference<Map<String, Object>>() {}
		);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody()).containsEntry("status", HttpStatus.NOT_FOUND.value());
		assertThat(response.getBody()).containsKey("message");
		assertThat(response.getBody().get("message").toString())
				.containsIgnoringCase("User with username '" + user + "' not found on GitHub.");
	}

}
