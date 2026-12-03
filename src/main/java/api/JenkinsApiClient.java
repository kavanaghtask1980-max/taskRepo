package api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Set;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import config.ConfigManager;

public class JenkinsApiClient {

    private static final Set<String> DEFAULT_PROTECTED_JOBS = Set.of(
        "Jenkins-CI-Automation-Runner",
        "Jenkins-Declarative-Pipeline",
        "Jenkins-Declarative-Pipe"
    );

    private final HttpClient client;
    private final String baseUrl;
    private final String authHeader;

    public JenkinsApiClient() {
        this.client = HttpClient.newHttpClient();
        String rawUrl = ConfigManager.getEnv("url");
        this.baseUrl = rawUrl.endsWith("/") ? rawUrl : rawUrl + "/";

        String user = ConfigManager.getEnv("jenkinsUser");
        String token = ConfigManager.getEnv("jenkinsToken");
        String secret = (token != null && !token.isBlank()) ? token : ConfigManager.getEnv("jenkinsPass");

        String encoded = Base64.getEncoder().encodeToString((user + ":" + secret).getBytes(StandardCharsets.UTF_8));
        this.authHeader = "Basic " + encoded;
    }

    private String encodeUrlSegment(String raw) {
        return URLEncoder.encode(raw, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public List<String> getAllJobNames() {
        List<String> jobNames = new ArrayList<>();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "api/json?tree=jobs[name]"))
                    .header("Authorization", authHeader)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("GET /api/json failed with HTTP " + response.statusCode());
            }

            JSONObject root = (JSONObject) new JSONParser().parse(response.body());
            JSONArray jobs = (JSONArray) root.get("jobs");

            for (Object item : jobs) {
                JSONObject job = (JSONObject) item;
                jobNames.add((String) job.get("name"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Jenkins jobs via REST API", e);
        }
        return jobNames;
    }

    public int deleteJob(String jobName) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "job/" + encodeUrlSegment(jobName) + "/doDelete"))
                    .header("Authorization", authHeader)
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 401 || response.statusCode() == 403) {
                throw new RuntimeException(
                    "Jenkins API rejected deleteJob('" + jobName + "') with HTTP " + response.statusCode()
                    + ". Check that JENKINS_TOKEN (or configs/secrets.properties -> jenkinsToken) is valid!"
                );
            }
            return response.statusCode();
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete Jenkins job via API: " + jobName, e);
        }
    }

    public int resetAllJobsExcept(String protectedJobsCsv) {
        java.util.Set<String> protectedSet = new java.util.HashSet<>(DEFAULT_PROTECTED_JOBS);
        if (protectedJobsCsv != null && !protectedJobsCsv.isBlank()) {
            for (String item : protectedJobsCsv.split(",")) {
                String trimmed = item.trim();
                if (!trimmed.isEmpty()) {
                    protectedSet.add(trimmed);
                }
            }
        }

        int removedCount = 0;
        for (String jobName : getAllJobNames()) {
            if (!protectedSet.contains(jobName)) {
                int status = deleteJob(jobName);
                System.out.println("[API Reset] Deleted '" + jobName + "' -> HTTP " + status);
                removedCount++;
            }
        }
        return removedCount;
    }

    public int wipeAllJobs() {
        List<String> jobs = getAllJobNames();
        int deletedCount = 0;

        for (String job : jobs) {
            int status = deleteJob(job);
            System.out.println("[API Vanilla Wipe] Deleted '" + job + "' -> HTTP " + status);
            deletedCount++;
        }
        return deletedCount;
    }

    public int createFreestyleJobViaApi(String jobName, String description) {
        String configXml = """
                <?xml version='1.1' encoding='UTF-8'?>
                <project>
                  <description>%s</description>
                  <keepDependencies>false</keepDependencies>
                  <properties/>
                  <scm class="hudson.scm.NullSCM"/>
                  <canRoam>true</canRoam>
                  <disabled>false</disabled>
                  <blockBuildWhenDownstreamBuilding>false</blockBuildWhenDownstreamBuilding>
                  <blockBuildWhenUpstreamBuilding>false</blockBuildWhenUpstreamBuilding>
                  <triggers/>
                  <concurrentBuild>false</concurrentBuild>
                  <builders/>
                  <publishers/>
                  <buildWrappers/>
                </project>
                """.formatted(description);

        return postRawXmlStatus("createItem?name=" + encodeUrlSegment(jobName), configXml);
    }

    public int postRawXmlStatus(String relativePath, String rawXml) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + relativePath))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/xml")
                    .POST(HttpRequest.BodyPublishers.ofString(rawXml))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode();
        } catch (Exception e) {
            throw new RuntimeException("Failed authenticated XML POST to: " + relativePath, e);
        }
    }

    public int getEndpointStatus(String relativePath, boolean authenticated) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + relativePath))
                    .GET();
            if (authenticated) {
                builder.header("Authorization", authHeader);
            }
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString()).statusCode();
        } catch (Exception e) {
            throw new RuntimeException("Failed GET request to: " + relativePath, e);
        }
    }

    public int getWithInvalidTokenStatus(String relativePath) {
        String bogusAuth = "Basic " + Base64.getEncoder().encodeToString("invalid-user:forged-token-00000".getBytes(StandardCharsets.UTF_8));
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + relativePath))
                    .header("Authorization", bogusAuth)
                    .GET()
                    .build();
            return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode();
        } catch (Exception e) {
            throw new RuntimeException("Failed invalid-token GET request to: " + relativePath, e);
        }
    }

    public String getEndpointBody(String relativePath) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + relativePath))
                    .header("Authorization", authHeader)
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("GET " + relativePath + " returned HTTP " + response.statusCode());
            }
            return response.body();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch body from: " + relativePath, e);
        }
    }

    public int postUnauthenticatedStatus(String relativePath) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + relativePath))
                    .header("Content-Type", "application/xml")
                    .POST(HttpRequest.BodyPublishers.ofString("<project/>"))
                    .build();
            return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode();
        } catch (Exception e) {
            throw new RuntimeException("Failed unauthenticated POST to: " + relativePath, e);
        }
    }
}
