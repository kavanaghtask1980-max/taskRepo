package api;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import config.ConfigManager;

public class JenkinsApiClient {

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

    private HttpResponse<String> sendRequest(HttpRequest request, String errorContext) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(errorContext + " (interrupted)", e);
        } catch (IOException e) {
            throw new RuntimeException(errorContext, e);
        }
    }

    public List<String> getAllJobNames() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "api/json?tree=jobs[name]"))
                .header("Authorization", authHeader)
                .GET()
                .build();

        HttpResponse<String> response = sendRequest(request, "Failed to fetch Jenkins jobs via REST API");
        if (response.statusCode() != 200) {
            throw new RuntimeException("GET /api/json failed with HTTP " + response.statusCode());
        }

        List<String> jobNames = new ArrayList<>();
        try {
            JSONObject root = (JSONObject) new JSONParser().parse(response.body());
            JSONArray jobs = (JSONArray) root.get("jobs");
            for (Object item : jobs) {
                JSONObject job = (JSONObject) item;
                jobNames.add((String) job.get("name"));
            }
        } catch (ParseException e) {
            throw new RuntimeException("Failed to parse JSON job list from /api/json", e);
        }
        return jobNames;
    }

    public int deleteJob(String jobName) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "job/" + encodeUrlSegment(jobName) + "/doDelete"))
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = sendRequest(request, "Failed to delete Jenkins job via API: " + jobName);
        if (response.statusCode() == 401 || response.statusCode() == 403) {
            throw new RuntimeException(
                    "Jenkins API rejected deleteJob('" + jobName + "') with HTTP " + response.statusCode()
                    + ". Check that JENKINS_TOKEN (or configs/secrets.properties -> jenkinsToken) is valid!"
            );
        }
        return response.statusCode();
    }

    public int triggerBuild(String jobName) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "job/" + encodeUrlSegment(jobName) + "/build"))
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        return sendRequest(request, "Failed to trigger build via API for: " + jobName).statusCode();
    }

    public int triggerParameterizedBuild(String jobName, String paramName, String paramValue) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "job/" + encodeUrlSegment(jobName) + "/buildWithParameters?"
                        + encodeUrlSegment(paramName) + "=" + encodeUrlSegment(paramValue)))
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        return sendRequest(request, "Failed to trigger parameterized build via API for: " + jobName).statusCode();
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
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + relativePath))
                .header("Authorization", authHeader)
                .header("Content-Type", "application/xml")
                .POST(HttpRequest.BodyPublishers.ofString(rawXml))
                .build();

        return sendRequest(request, "Failed authenticated XML POST to: " + relativePath).statusCode();
    }

    public int postUnauthenticatedStatus(String relativePath) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + relativePath))
                .header("Content-Type", "application/xml")
                .POST(HttpRequest.BodyPublishers.ofString("<project/>"))
                .build();

        return sendRequest(request, "Failed unauthenticated POST to: " + relativePath).statusCode();
    }

    public int getEndpointStatus(String relativePath, boolean authenticated) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + relativePath))
                .GET();
        if (authenticated) {
            builder.header("Authorization", authHeader);
        }
        return sendRequest(builder.build(), "Failed GET request to: " + relativePath).statusCode();
    }

    public int getWithInvalidTokenStatus(String relativePath) {
        String bogusAuth = "Basic " + Base64.getEncoder().encodeToString("invalid-user:forged-token-00000".getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + relativePath))
                .header("Authorization", bogusAuth)
                .GET()
                .build();

        return sendRequest(request, "Failed invalid-token GET request to: " + relativePath).statusCode();
    }

    public String getEndpointBody(String relativePath) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + relativePath))
                .header("Authorization", authHeader)
                .GET()
                .build();

        return sendRequest(request, "Failed GET body request to: " + relativePath).body();
    }
}
