package com.kacperskaza.githubscanner.controller;

import java.util.List;

import com.kacperskaza.githubscanner.exception.UserNotFoundException;
import com.kacperskaza.githubscanner.model.ErrorResponse;
import com.kacperskaza.githubscanner.model.Repository;
import com.kacperskaza.githubscanner.service.GithubService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class GithubController {

	private static final Logger log = LoggerFactory.getLogger(GithubController.class); // Logger
	private final GithubService githubService;

	public GithubController(final GithubService githubService) {
		this.githubService = githubService;
	}

	@GetMapping("/{username}/repos")
	public List<Repository> getUserRepositories(@PathVariable final String username) {
		log.info("Received request for repositories of user: {}", username);
		return githubService.getUserRepositories(username);
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleUserNotFoundException(final UserNotFoundException ex) {
		log.warn("Handling UserNotFoundException: {}", ex.getMessage());
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(new ErrorResponse(
						HttpStatus.NOT_FOUND,
						ex.getMessage()
				));
	}

}
