package utils;

import com.starkbank.FixedInvestment;

import java.net.SocketTimeoutException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public final class FixedInvestmentFixture {

    static final int maxPolls = 24;
    static final long pollMillis = 5000;
    static final int maxReadAttempts = 3;

    public interface Read<T> {
        T run() throws Exception;
    }

    public static FixedInvestment createActiveInvestment(long amount) throws Exception {
        List<FixedInvestment> investments = Collections.singletonList(
                new FixedInvestment(amount, "deposit", null, new String[]{"java-sdk", "test"})
        );
        return waitForStatus(FixedInvestment.create(investments).get(0).id, "active");
    }

    public static Map<String, Object> withdrawal(String id, long remainingAmount) {
        Map<String, Object> withdrawal = new HashMap<>();
        withdrawal.put("id", id);
        withdrawal.put("amount", remainingAmount);
        return withdrawal;
    }

    public static FixedInvestment waitForStatus(String id, String status) throws Exception {
        return waitForStatus(id, status, () -> FixedInvestment.get(id), pollMillis);
    }

    static FixedInvestment waitForStatus(
            String id,
            String status,
            Read<FixedInvestment> fetch,
            long sleepMillis
    ) throws Exception {
        // investments change status asynchronously, ~25s in sandbox for both "active" and "voided"; the limit counts
        // polls instead of wall-clock time so that one stalled connection does not use up the whole wait
        for (int poll = 0; poll < maxPolls; poll++) {
            try {
                FixedInvestment investment = fetch.run();
                if (status.equals(investment.status)) {
                    return investment;
                }
            } catch (Exception error) {
                if (!isConnectTimeout(error)) {
                    throw error;
                }
            }
            Thread.sleep(sleepMillis);
        }
        throw new Exception("investment " + id + " did not reach " + status + " in " + maxPolls + " polls");
    }

    public static <T> T retryRead(Read<T> read) throws Exception {
        // read-only tests have no side effects, so a connection that never opened only means running them again;
        // tests that create or patch never go through here, since repeating them could duplicate a write
        for (int attempt = 1; attempt < maxReadAttempts; attempt++) {
            try {
                return read.run();
            } catch (Exception error) {
                if (!isConnectTimeout(error)) {
                    throw error;
                }
                System.out.println("\n\t\tsandbox unreachable, retrying");
            }
        }
        return read.run();
    }

    static boolean isConnectTimeout(Throwable error) {
        // the core sets a connect timeout on the OkHttp client (5s) and lets the failure propagate untouched, so a
        // connection that never opens raises SocketTimeoutException "Connect timed out" before any byte is sent;
        // a read timeout is also a SocketTimeoutException, but the request may have been delivered, so it is
        // not retried. Streams from query() are no use here: the core generator swallows that exception and
        // simply ends, so reads that must retry list through page() or get()
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (!(cause instanceof SocketTimeoutException)) {
                continue;
            }
            String message = cause.getMessage();
            if (message != null && message.toLowerCase().contains("connect timed out")) {
                return true;
            }
        }
        return false;
    }
}
