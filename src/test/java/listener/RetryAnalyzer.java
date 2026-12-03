package listener;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempt = 0;
    private static final int MAX_RETRIES = 1;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < MAX_RETRIES) {
            attempt++;
            System.out.println("[RetryAnalyzer] Retrying flaky test '" + result.getName()
                    + "' (attempt " + attempt + " of " + MAX_RETRIES + ")...");
            return true;
        }
        return false;
    }
}
