package com.kacperskaza.githubscanner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class GitHubScannerApplication {

	public static void main(final String[] args) {
		SpringApplication.run(GitHubScannerApplication.class, args);
	}

	@Bean
	public RestClient githubRestClient(final RestClient.Builder builder) {
		return builder.baseUrl("https://api.github.com").build();
	}

}
