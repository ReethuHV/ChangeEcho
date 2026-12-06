package com.changeecho.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Base64;

@Service
public class GitHubService {

    private final RestClient restClient;

    public GitHubService() {

        String githubToken = System.getenv("GITHUB_TOKEN");

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github+json");

        if (githubToken != null && !githubToken.isBlank()) {
            builder.defaultHeader(
                    "Authorization", "Bearer " + githubToken);
        }

        this.restClient = builder.build();
    }

    public String getRepository(String owner, String repo) {

        String url = "/repos/" + owner + "/" + repo;

        return restClient.get()
                .uri(url)
                .retrieve()
                .body(String.class);
    }

    public String getRepositoryFiles(String owner, String repo) {

        String url = "/repos/" + owner + "/" + repo
                + "/git/trees/master?recursive=1";

        return restClient.get()
                .uri(url)
                .retrieve()
                .body(String.class);
    }

    public String getFileContent(String owner, String repo, String path) {

        String url = "/repos/" + owner + "/" + repo
                + "/contents/" + path + "?ref=master";

        String response = restClient.get()
                .uri(url)
                .retrieve()
                .body(String.class);

        try {
            com.fasterxml.jackson.databind.JsonNode json =
                    new com.fasterxml.jackson.databind.ObjectMapper()
                    .readTree(response);

            String encodedContent = json.get("content").asText();

            return decodeFileContent(encodedContent);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to decode GitHub file", e);
        }
    }

    public String decodeFileContent(String encodedContent) {

        byte[] decodedBytes = Base64.getMimeDecoder()
                .decode(encodedContent);

        return new String(decodedBytes,
                java.nio.charset.StandardCharsets.UTF_8);
    }
}
