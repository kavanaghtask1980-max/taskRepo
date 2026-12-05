package app;

import java.util.List;

import api.JenkinsApiClient;
import base.BaseEngine;

public class ApiActions {

    private final BaseEngine engine;
    private final JenkinsApiClient apiClient;

    public ApiActions(BaseEngine engine) {
        this.engine = engine;
        this.apiClient = new JenkinsApiClient();
    }

    public List<String> getJobNames() {
        return apiClient.getAllJobNames();
    }

    public int getAuthenticatedStatus(String endpoint) {
        return apiClient.getEndpointStatus(endpoint, true);
    }

    public int createFreestyleJob(String jobName, String description) {
        engine.log("[API] Creating Freestyle job: " + jobName);
        return apiClient.createFreestyleJobViaApi(jobName, description);
    }

    public int deleteJob(String jobName) {
        engine.log("[API] Deleting job: " + jobName);
        return apiClient.deleteJob(jobName);
    }

    public int triggerBuild(String jobName) {
        engine.log("[API] Triggering build for job: " + jobName);
        return apiClient.triggerBuild(jobName);
    }

    public int triggerParameterizedBuild(String jobName, String paramName, String paramValue) {
        engine.log("[API] Triggering parameterized build for job: " + jobName + " (" + paramName + "=" + paramValue + ")");
        return apiClient.triggerParameterizedBuild(jobName, paramName, paramValue);
    }
}
