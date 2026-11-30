package utils;

import com.starkbank.FixedInvestment;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public final class FixedInvestmentFixture {

    static final int maxPolls = 24;
    static final long pollMillis = 5000;
    static final int maxReadAttempts = 3;
    static final Set<String> finalStatuses = new HashSet<>(Arrays.asList("failed", "voided"));

    public interface Read<T> {
        T run() throws Exception;
    }

    public static FixedInvestment createActiveInvestment(long amount) throws Exception {
        List<FixedInvestment> investments = Collections.singletonList(
                new FixedInvestment(amount, "deposit", null, new String[]{"java-sdk", "test"})
        );
        String id = FixedInvestment.create(investments).get(0).id;
        System.out.println("\n\t\tcreated investment " + id);
        return waitForStatus(id, "active");
    }

    public static Map<String, Object> withdrawal(String id, long remainingAmount) {
        Map<String, Object> withdrawal = new HashMap<>();
        withdrawal.put("id", id);
        withdrawal.put("amount", remainingAmount);
        return withdrawal;
    }

    public static void withdrawAll(List<String> ids) throws Exception {
        List<Map<String, Object>> withdrawals = new ArrayList<>();
        for (String id : ids) {
            waitForStatus(id, "active");
            waitForWithdrawals(id);
            withdrawals.add(withdrawal(id, 0));
        }
        FixedInvestment.patch(withdrawals);
        System.out.println("\n\t\twithdrew everything from investments " + ids);
    }

    static void waitForWithdrawals(String id) throws Exception {
        for (int poll = 0; poll < maxPolls; poll++) {
            if (!hasPendingWithdrawal(id)) {
                return;
            }
            Thread.sleep(pollMillis);
        }
        throw new Exception("investment " + id + " still had a pending withdrawal after " + maxPolls + " polls");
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
                if (finalStatuses.contains(investment.status)) {
                    throw new Exception("investment " + id + " ended " + investment.status + " instead of " + status);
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

    private static boolean hasPendingWithdrawal(String id) throws Exception {
        // a withdrawal keeps the investment "active" while it is processed, and the API rejects a new withdrawal with
        // invalidRequest until it ends, so a pending one is a "withdrawing" log not yet matched by a "withdrawn" log;
        // logs are listed through page() so that a connect timeout raises instead of ending the listing empty
        Map<String, Object> params = new HashMap<>();
        params.put("investmentIds", Collections.singletonList(id));
        int pending = 0;
        do {
            FixedInvestment.Log.Page page;
            try {
                page = FixedInvestment.Log.page(params);
            } catch (Exception error) {
                if (!isConnectTimeout(error)) {
                    throw error;
                }
                System.out.println("\n\t\tlogs of investment " + id + " unreachable, retrying");
                return true;
            }
            for (FixedInvestment.Log log : page.logs) {
                if ("withdrawing".equals(log.type)) {
                    pending += 1;
                }
                if ("withdrawn".equals(log.type)) {
                    pending -= 1;
                }
            }
            params.put("cursor", page.cursor);
        } while (params.get("cursor") != null);
        return pending > 0;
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
