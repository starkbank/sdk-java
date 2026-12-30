import com.starkbank.FixedInvestment;
import com.starkbank.Settings;
import com.starkcore.error.InputErrors;
import org.junit.Assert;
import org.junit.Test;
import utils.FixedInvestmentFixture;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class TestFixedInvestment {

    private static FixedInvestment newInvestment(long amount) {
        return new FixedInvestment(amount, "deposit", null, new String[]{"java-sdk", "test"});
    }

    @Test
    public void testCreate() throws Exception {
        Settings.user = utils.User.defaultProject();

        // the typed constructor is already created through createActiveInvestment in the patch tests, so this one
        // goes through the HashMap path and only one investment is left to withdraw
        Map<String, Object> fromMap = new HashMap<>();
        fromMap.put("amount", 100000L);
        fromMap.put("type", "deposit");
        fromMap.put("tags", new String[]{"java-sdk", "test"});
        List<FixedInvestment> investments = FixedInvestment.create(Collections.singletonList(fromMap));

        List<String> ids = new ArrayList<>();
        for (FixedInvestment investment : investments) {
            ids.add(investment.id);
        }
        try {
            Assert.assertEquals(1, investments.size());
            for (FixedInvestment investment : investments) {
                Assert.assertNotNull(investment.id);
                Assert.assertEquals(Long.valueOf(100000), investment.nominalAmount);
                Assert.assertTrue(Arrays.asList("processing", "active").contains(investment.status));
                Assert.assertNotNull(investment.due);
                Assert.assertTrue(investment.startDate.matches("\\d{4}-\\d{2}-\\d{2}"));
                Assert.assertNotNull(investment.created);
                System.out.println(investment);
            }
        } finally {
            FixedInvestmentFixture.withdrawAll(ids);
        }
    }

    @Test
    public void testCreateUnknownMapParameter() {
        Map<String, Object> fromMap = new HashMap<>();
        fromMap.put("amount", 100000L);
        fromMap.put("type", "deposit");
        fromMap.put("unknown", "value");

        Exception error = Assert.assertThrows(Exception.class, () -> new FixedInvestment(fromMap));
        Assert.assertTrue(error.getMessage().contains("unknown"));
    }

    @Test
    public void testCreateBelowMinimum() throws Exception {
        Settings.user = utils.User.defaultProject();

        Assert.assertThrows(InputErrors.class, () -> {
            FixedInvestment.create(Collections.singletonList(newInvestment(99999)));
        });
    }

    @Test
    public void testQueryAfterAndBefore() throws Exception {
        Settings.user = utils.User.defaultProject();

        LocalDate before = LocalDate.now();
        LocalDate after = before.minusDays(30);
        FixedInvestmentFixture.retryRead(() -> {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", 10);
            params.put("after", after.toString());
            params.put("before", before.toString());
            for (FixedInvestment investment : FixedInvestment.query(params)) {
                LocalDate created = LocalDate.parse(investment.created.substring(0, 10));
                Assert.assertFalse(created.isBefore(after));
                Assert.assertFalse(created.isAfter(before.plusDays(1)));
            }
            return null;
        });
    }

    @Test
    public void testQueryStatusList() throws Exception {
        Settings.user = utils.User.defaultProject();

        List<String> status = Arrays.asList("active", "voided");
        FixedInvestmentFixture.retryRead(() -> {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", 10);
            params.put("status", status);
            for (FixedInvestment investment : FixedInvestment.query(params)) {
                Assert.assertTrue(status.contains(investment.status));
            }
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
                FixedInvestment.Page page = FixedInvestment.page(params);
                for (FixedInvestment investment : page.investments) {
                    Assert.assertTrue("repeated id " + investment.id, ids.add(investment.id));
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
            for (FixedInvestment listed : FixedInvestment.page(params).investments) {
                FixedInvestment investment = FixedInvestment.get(listed.id);
                Assert.assertEquals(listed.id, investment.id);
                Assert.assertNotNull(investment.updated);
                Assert.assertTrue(investment.startDate.matches("\\d{4}-\\d{2}-\\d{2}"));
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
                FixedInvestment.get("123");
            } catch (InputErrors expected) {
                return null;
            }
            Assert.fail("expected InputErrors");
            return null;
        });
    }

    @Test
    public void testPatchPartial() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestment investment = FixedInvestmentFixture.createActiveInvestment(200000);
        try {
            List<FixedInvestment> patched = FixedInvestment.patch(
                    Collections.singletonList(FixedInvestmentFixture.withdrawal(investment.id, 100000))
            );

            Assert.assertEquals(1, patched.size());
            Assert.assertEquals(investment.id, patched.get(0).id);
            Assert.assertEquals(Long.valueOf(100000), patched.get(0).amount);
            Assert.assertEquals("active", patched.get(0).status);
        } finally {
            FixedInvestmentFixture.withdrawAll(Collections.singletonList(investment.id));
        }
    }

    @Test
    public void testPatchFull() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestment investment = FixedInvestmentFixture.createActiveInvestment(100000);
        List<FixedInvestment> patched = FixedInvestment.patch(
                Collections.singletonList(FixedInvestmentFixture.withdrawal(investment.id, 0))
        );

        Assert.assertEquals(investment.id, patched.get(0).id);
        FixedInvestmentFixture.waitForStatus(investment.id, "voided");
    }

    @Test
    public void testPatchFullMultiple() throws Exception {
        Settings.user = utils.User.defaultProject();

        List<FixedInvestment> investments = new ArrayList<>();
        investments.add(newInvestment(100000));
        investments.add(newInvestment(100000));
        List<String> ids = new ArrayList<>();
        for (FixedInvestment created : FixedInvestment.create(investments)) {
            ids.add(created.id);
        }
        Assert.assertEquals(2, ids.size());
        System.out.println("\n\t\tcreated investments " + ids);
        for (String id : ids) {
            FixedInvestmentFixture.waitForStatus(id, "active");
        }

        List<Map<String, Object>> withdrawals = new ArrayList<>();
        for (String id : ids) {
            withdrawals.add(FixedInvestmentFixture.withdrawal(id, 0));
        }
        Set<String> patchedIds = new HashSet<>();
        for (FixedInvestment patched : FixedInvestment.patch(withdrawals)) {
            patchedIds.add(patched.id);
        }

        Assert.assertEquals(new HashSet<>(ids), patchedIds);
        for (String id : ids) {
            FixedInvestmentFixture.waitForStatus(id, "voided");
        }
    }

    @Test
    public void testPatchRemainingBelowMinimum() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestment investment = FixedInvestmentFixture.createActiveInvestment(100000);
        try {
            Assert.assertThrows(InputErrors.class, () -> {
                FixedInvestment.patch(Collections.singletonList(FixedInvestmentFixture.withdrawal(investment.id, 50000)));
            });
            Assert.assertEquals(investment.amount, FixedInvestment.get(investment.id).amount);
        } finally {
            FixedInvestmentFixture.withdrawAll(Collections.singletonList(investment.id));
        }
    }

    @Test
    public void testPatchWithdrawnBelowMinimum() throws Exception {
        Settings.user = utils.User.defaultProject();

        FixedInvestment investment = FixedInvestmentFixture.createActiveInvestment(200000);
        try {
            Assert.assertThrows(InputErrors.class, () -> {
                FixedInvestment.patch(Collections.singletonList(
                        FixedInvestmentFixture.withdrawal(investment.id, investment.amount - 50000)
                ));
            });
            Assert.assertEquals(investment.amount, FixedInvestment.get(investment.id).amount);
        } finally {
            FixedInvestmentFixture.withdrawAll(Collections.singletonList(investment.id));
        }
    }

    @Test
    public void testPatchInvalidId() throws Exception {
        Settings.user = utils.User.defaultProject();

        Assert.assertThrows(InputErrors.class, () -> {
            FixedInvestment.patch(Collections.singletonList(FixedInvestmentFixture.withdrawal("123", 0)));
        });
    }
}
