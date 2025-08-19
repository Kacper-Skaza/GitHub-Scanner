# GitHub Scanner

**GitHub Scanner** is a straightforward Spring Boot application that allows API consumers to retrieve a list of public GitHub repositories for a specified user. Application filters out forks and provides details for each returned repository's branches (name and last commit SHA). A 404 error response is provided for non-existent users.

Developed using **Java 21**, **Spring Boot 3.5.4**, and **Gradle 8.14.3**, this project serves as a strong example of my technical abilities, making it a valuable addition to my CV.

## 🔥 Key Features

- ✅ **Repository Listing** - Fetches public, non-forked GitHub repositories for a given user
- ✅ **Branch Details** - Provides names and last commit SHAs for each repository's branches
- ✅ **Error Handling** - Returns HTTP 404 with a clear message for non-existent users

## 📦 Installation

1. **Build the project using Gradle:**
	```
	./gradlew clean build
	```
	This command will download all dependencies and compile the code creating an executable JAR file

2. **Run the application:**
	```
	java -jar build/libs/githubscanner-1.0.0.jar
	```
	Application will start on port `8080` by default. You can change it in the `application.properties`

## 🚀 Usage

### Get User Repositories

- **URL:** `/api/users/{username}/repos`
- **Method:** `GET`
- **Path Parameters:**
	- `username` (string, required): GitHub username for which you want to retrieve repositories

#### Examples

* **Success (existing user):**
	```
	GET http://localhost:8080/api/users/octocat/repos
	```
    ```json
    [
      {
        "repositoryName": "Spoon-Knife",
        "ownerLogin": "octocat",
        "branches": [
          {
            "name": "main",
            "lastCommitSha": "dd9b70b4355554602bb6374092b3a1a679267123"
          }
        ]
      }
    ]
    ```

* **Error (non-existent user):**
	```
	GET http://localhost:8080/api/users/non_existent_github_user/repos
	```
    ```json
    {
      "status": 404,
      "message": "User with username 'non_existent_github_user' not found on GitHub."
    }
    ```

## 🛡️ License

**GitHub Scanner** is licensed under the `Apache License 2.0`  
For details see [LICENSE file](https://github.com/Kacper-Skaza/GitHub-Scanner/blob/main/LICENSE) or visit http://www.apache.org/licenses/LICENSE-2.0
