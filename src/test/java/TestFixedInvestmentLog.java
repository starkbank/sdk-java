import com.starkbank.FixedInvestment;
import com.starkbank.Settings;
import com.starkcore.error.InputErrors;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Test;
import utils.FixedInvestmentFixture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class TestFixedInvestmentLog {

    @Test
    public void testQueryByInvestmentIds() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestmentFixture.retryRead(() -> {
            // the ids come from page() because a connect timeout inside a query() stream is swallowed by the core
            Map<String, Object> sample = new HashMap<>();
            sample.put("limit", 10);
            Set<String> investmentIds = new HashSet<>();
            for (FixedInvestment.Log log : FixedInvestment.Log.page(sample).logs) {
                investmentIds.add(log.investment.id);
            }
            Assert.assertTrue(investmentIds.size() > 0);

            Map<String, Object> params = new HashMap<>();
            params.put("limit", 50);
            params.put("investmentIds", new ArrayList<>(investmentIds));
            // page() surfaces a connect timeout to retryRead; a query() stream would end empty instead
            List<FixedInvestment.Log> logs = FixedInvestment.Log.page(params).logs;
            Assert.assertTrue(logs.size() > 0);
            for (FixedInvestment.Log log : logs) {
                Assert.assertNotNull(log.investment);
                Assert.assertTrue(investmentIds.contains(log.investment.id));
                Assert.assertNotNull(log.created);
            }
            return null;
        });
    }

    @Test
    public void testWithdrawnAmounts() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestmentFixture.retryRead(() -> {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", 100);
            FixedInvestment.Log withdrawn = null;
            for (FixedInvestment.Log log : FixedInvestment.Log.page(params).logs) {
                if ("withdrawn".equals(log.type)) {
                    withdrawn = log;
                    break;
                }
            }
            Assume.assumeNotNull(withdrawn);

            long taxes = 0;
            if (withdrawn.taxes != null) {
                for (FixedInvestment.Tax tax : withdrawn.taxes) {
                    taxes += tax.amount;
                }
            }
            Assert.assertNotNull(withdrawn.transactionId);
            Assert.assertEquals(
                    withdrawn.withdrawnInvestedAmount + withdrawn.yieldAmount - taxes,
                    withdrawn.transactionAmount.longValue()
            );
            return null;
        });
    }

    @Test
    public void testPage() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestmentFixture.retryRead(() -> {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", 2);
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < 2; i++) {
                FixedInvestment.Log.Page page = FixedInvestment.Log.page(params);
                for (FixedInvestment.Log log : page.logs) {
                    Assert.assertTrue("repeated id " + log.id, ids.add(log.id));
                }
                if (page.cursor == null) {
                    break;
                }
                params.put("cursor", page.cursor);
            }
            Assert.assertTrue(ids.size() > 0);
            return null;
        });
    }

    @Test
    public void testGet() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestmentFixture.retryRead(() -> {
            // the sample comes from page() because a connect timeout inside a query() stream is swallowed by the
            // core, which would end the loop empty instead of raising
            Map<String, Object> params = new HashMap<>();
            params.put("limit", 1);
            int count = 0;
            for (FixedInvestment.Log listed : FixedInvestment.Log.page(params).logs) {
                FixedInvestment.Log log = FixedInvestment.Log.get(listed.id);
                Assert.assertEquals(listed.id, log.id);
                Assert.assertNotNull(log.investment);
                count += 1;
            }
            Assert.assertTrue(count > 0);
            return null;
        });
    }

    @Test
    public void testGetInvalidId() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestmentFixture.retryRead(() -> {
            // a try/catch instead of assertThrows keeps a connect timeout as an Exception, which retryRead can retry
            try {
                FixedInvestment.Log.get("123");
            } catch (InputErrors expected) {
                return null;
            }
            Assert.fail("expected InputErrors");
            return null;
        });
    }
}
