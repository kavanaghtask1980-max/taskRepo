package tests.security;

import org.testng.Assert;
import org.testng.annotations.Test;

import api.JenkinsApiClient;

public class SecurityAccessTests {

    @Test(priority = 1, groups = {"security"},
          description = "Verify unauthenticated POST /createItem requests are rejected with HTTP 403")
    public void verifyUnauthenticatedPostIsRejected() {
        JenkinsApiClient api = new JenkinsApiClient();

        System.out.println("[Security] Sending unauthenticated POST /createItem without token or crumb...");
        int unauthCreateStatus = api.postUnauthenticatedStatus("createItem?name=unauth-security-probe");
        System.out.println("[Security] POST /createItem response => HTTP " + unauthCreateStatus);

        Assert.assertEquals(unauthCreateStatus, 403,
                "Expected unauthenticated POST /createItem to be rejected with HTTP 403");
    }

    @Test(priority = 2, groups = {"security"},
          description = "Verify unauthenticated GET /me/api/json user endpoint is rejected with HTTP 403")
    public void verifyUnauthenticatedGetIsRejected() {
        JenkinsApiClient api = new JenkinsApiClient();

        System.out.println("[Security] Sending unauthenticated GET /me/api/json without Authorization header...");
        int unauthUserStatus = api.getEndpointStatus("me/api/json", false);
        System.out.println("[Security] GET /me/api/json response => HTTP " + unauthUserStatus);

        Assert.assertEquals(unauthUserStatus, 403,
                "Expected unauthenticated GET /me/api/json to be rejected with HTTP 403");
    }



    @Test(priority = 3, groups = {"security"},
          description = "Verify invalid API credentials are rejected with HTTP 401 Unauthorized")
    public void verifyInvalidTokenIsRejectedWithUnauthorized() {
        JenkinsApiClient api = new JenkinsApiClient();

        System.out.println("[Security] Sending GET /api/json with invalid Basic auth token...");
        int invalidTokenStatus = api.getWithInvalidTokenStatus("api/json");
        System.out.println("[Security] Invalid token response => HTTP " + invalidTokenStatus);

        Assert.assertEquals(invalidTokenStatus, 401,
                "Expected invalid Basic auth token on GET /api/json to return HTTP 401");
    }

    @Test(priority = 4, groups = {"security"},
          description = "Verify XML external entity (XXE) DOCTYPE payloads are blocked or stripped safely")
    public void verifyXxeExternalEntityDoesNotLeakFiles() {
        JenkinsApiClient api = new JenkinsApiClient();
        String probeJob = "xml-entity-validation-job";

        String xxePayload = """
                <?xml version='1.1' encoding='UTF-8'?>
                <!DOCTYPE foo [
                  <!ELEMENT foo ANY >
                  <!ENTITY xxe_linux SYSTEM "file:///etc/passwd" >
                  <!ENTITY xxe_win SYSTEM "file:///C:/Windows/win.ini" >
                ]>
                <project>
                  <description>&xxe_linux;&xxe_win;</description>
                </project>
                """;

        System.out.println("[Security] Sending XML external entity payload -> POST /createItem?name=" + probeJob);
        int status = api.postRawXmlStatus("createItem?name=" + probeJob, xxePayload);
        System.out.println("[Security] XML entity payload response => HTTP " + status);

        if (status == 200) {
            try {
                String jobJson = api.getEndpointBody("job/" + probeJob + "/api/json");
                Assert.assertFalse(jobJson.contains("root:") || jobJson.contains("[extensions]"),
                        "External file entity content should never be resolved into job description");
            } finally {
                api.deleteJob(probeJob);
            }
        } else {
            Assert.assertTrue(status >= 400, "Expected XXE payload to be rejected with 4xx/5xx error, got HTTP " + status);
        }
    }

    @Test(priority = 5, groups = {"security"},
          description = "Verify malformed XML configuration payloads are rejected without persisting a job")
    public void verifyMalformedXmlPayloadIsRejectedCleanly() {
        JenkinsApiClient api = new JenkinsApiClient();
        String probeJob = "malformed-xml-validation-job";
        String brokenXml = "<?xml version='1.1' encoding='UTF-8'?><project><description>unclosed-corrupted-tag";

        System.out.println("[Security] Sending malformed XML payload -> POST /createItem?name=" + probeJob);
        int status = api.postRawXmlStatus("createItem?name=" + probeJob, brokenXml);
        System.out.println("[Security] Malformed XML response => HTTP " + status);

        Assert.assertTrue(status >= 400, "Expected malformed XML to be rejected with 4xx/5xx error, got HTTP " + status);
        Assert.assertFalse(api.getAllJobNames().contains(probeJob),
                "Malformed XML should never create a job in Jenkins");
    }
}
