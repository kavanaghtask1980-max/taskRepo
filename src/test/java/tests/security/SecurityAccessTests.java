package tests.security;

import org.testng.Assert;
import org.testng.annotations.Test;

import api.JenkinsApiClient;

public class SecurityAccessTests {

    @Test(priority = 1, groups = {"security"},
          description = "OWASP Broken Access Control: unauthenticated POST /createItem rejected with HTTP 403")
    public void verifyUnauthenticatedPostIsRejected() {
        JenkinsApiClient api = new JenkinsApiClient();

        System.out.println("[Security Probe 1/5] Simulating anonymous attacker -> POST /createItem with NO token or CSRF crumb...");
        int unauthCreateStatus = api.postUnauthenticatedStatus("createItem?name=unauth-security-probe");
        System.out.println("[Security Probe 1/5] Server response => HTTP " + unauthCreateStatus + " (Expected: 403 Forbidden)");

        Assert.assertEquals(unauthCreateStatus, 403,
                "Expected unauthenticated POST /createItem to be rejected with HTTP 403");
    }

    @Test(priority = 2, groups = {"security"},
          description = "OWASP Broken Access Control: unauthenticated GET /api/json read rejected with HTTP 403")
    public void verifyUnauthenticatedGetIsRejected() {
        JenkinsApiClient api = new JenkinsApiClient();

        System.out.println("[Security Probe 2/5] Simulating anonymous reader -> GET /api/json with NO Authorization header...");
        int unauthReadStatus = api.getEndpointStatus("api/json", false);
        System.out.println("[Security Probe 2/5] Server response => HTTP " + unauthReadStatus + " (Expected: 403 Forbidden)");

        Assert.assertEquals(unauthReadStatus, 403,
                "Expected unauthenticated GET /api/json to be rejected with HTTP 403");
    }

    @Test(priority = 3, groups = {"security"},
          description = "OWASP Authentication Failure: forged/invalid API credentials rejected with HTTP 401")
    public void verifyInvalidTokenIsRejectedWithUnauthorized() {
        JenkinsApiClient api = new JenkinsApiClient();

        System.out.println("[Security Probe 3/5] Dummy/forged Basic token created ('invalid-user:forged-token-00000') -> GET /api/json...");
        int invalidTokenStatus = api.getWithInvalidTokenStatus("api/json");
        System.out.println("[Security Probe 3/5] Server response => HTTP " + invalidTokenStatus + " (Expected: 401 Unauthorized)");

        Assert.assertEquals(invalidTokenStatus, 401,
                "Expected forged/invalid Basic auth token on GET /api/json to return HTTP 401");
    }

    @Test(priority = 4, groups = {"security"},
          description = "OWASP XXE Injection: XML External Entity DOCTYPE payload never leaks OS files")
    public void verifyXxeExternalEntityDoesNotLeakFiles() {
        JenkinsApiClient api = new JenkinsApiClient();
        String probeJob = "owasp-xxe-probe-job";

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

        System.out.println("[Security Probe 4/5] Firing OWASP XXE DOCTYPE external entity payload -> POST /createItem?name=" + probeJob);
        int status = api.postRawXmlStatus("createItem?name=" + probeJob, xxePayload);
        System.out.println("[Security Probe 4/5] Server response => HTTP " + status);

        if (status == 200) {
            try {
                String jobJson = api.getEndpointBody("job/" + probeJob + "/api/json");
                System.out.println("[Security Probe 4/5] Inspecting persisted job JSON to confirm external entities were stripped...");
                Assert.assertFalse(jobJson.contains("root:") || jobJson.contains("[extensions]"),
                        "CRITICAL XXE VULNERABILITY: Server resolved external file entity into job description!");
                System.out.println("[Security Probe 4/5] Verified safe: XStream neutralized external entities (0 bytes leaked).");
            } finally {
                int delStatus = api.deleteJob(probeJob);
                System.out.println("[Security Probe 4/5] Cleaned up '" + probeJob + "' -> HTTP " + delStatus);
            }
        } else {
            Assert.assertTrue(status >= 400, "Expected either safe entity neutralization (200) or parser rejection (4xx/5xx), got HTTP " + status);
        }
    }

    @Test(priority = 5, groups = {"security"},
          description = "Destructive XML Tampering: truncated/malformed XML config is rejected atomically")
    public void verifyMalformedXmlPayloadIsRejectedCleanly() {
        JenkinsApiClient api = new JenkinsApiClient();
        String probeJob = "malformed-xml-probe-job";
        String brokenXml = "<?xml version='1.1' encoding='UTF-8'?><project><description>unclosed-corrupted-tag";

        System.out.println("[Security Probe 5/5] Firing truncated/malformed XML payload -> POST /createItem?name=" + probeJob);
        int status = api.postRawXmlStatus("createItem?name=" + probeJob, brokenXml);
        System.out.println("[Security Probe 5/5] Server response => HTTP " + status + " (Must reject 4xx/5xx atomically)");

        Assert.assertTrue(status >= 400, "Expected malformed XML to be rejected with 4xx/5xx error, got HTTP " + status);
        Assert.assertFalse(api.getAllJobNames().contains(probeJob),
                "Data integrity failure: malformed XML should never create a ghost job!");
    }
}
