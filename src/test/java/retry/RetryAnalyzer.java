package retry;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Retries each failed test at most twice, for at most three attempts total. */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;
    // This is the number of retries after the initial attempt.
    private static final int maxRetryCount = 2;

    @Override
    public boolean retry(ITestResult result) {

        if (retryCount < maxRetryCount) {
            retryCount++;
            return true;
        }

        return false;
    }
}
