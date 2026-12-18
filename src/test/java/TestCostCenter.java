import com.starkbank.CostCenter;
import com.starkbank.Project;
import com.starkbank.Settings;
import com.starkcore.error.ErrorElement;
import com.starkcore.error.InputErrors;
import com.starkbank.utils.Generator;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;


public class TestCostCenter {

    private Project project;
    private final List<String> createdIds = new ArrayList<>();

    @Before
    public void setUp() throws Exception {
        project = utils.User.defaultProject();
        Settings.user = project;
    }

    @After
    public void tearDown() {
        for (String id : createdIds) {
            try {
                CostCenter.delete(id);
            } catch (Exception e) {
                // already deleted by the test or sandbox timeout; leftovers are swept separately
            }
        }
    }

    private String uniqueName() {
        return "#sdk-test-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private Map<String, Object> exampleData() {
        Map<String, Object> data = new HashMap<>();
        data.put("name", uniqueName());
        data.put("selfApproval", false);
        data.put("users", Arrays.asList(
                new CostCenter.User(project.id, "project", Arrays.asList("view", "request"), null, null, null, null)
        ));
        data.put("rules", Arrays.asList(
                new CostCenter.Rule("Default", 1L, 1, Arrays.asList(
                        new CostCenter.Eligible(project.id, "project", null, null, null, null)
                ))
        ));
        data.put("policy", new CostCenter.Policy(
                Arrays.asList("transfer", "brcode-payment"),
                Arrays.asList("20018183000180"),
                null,
                null
        ));
        return data;
    }

    private boolean hasCode(InputErrors e, String code) {
        for (ErrorElement error : e.errors) {
            if (error.code.equals(code)) {
                return true;
            }
        }
        return false;
    }

    private CostCenter createExample() throws Exception {
        CostCenter center = CostCenter.create(exampleData());
        createdIds.add(center.id);
        return center;
    }

    @Test
    public void testCreateGetAndDelete() throws Exception {
        CostCenter center = createExample();
        Assert.assertNotNull(center.id);
        Assert.assertEquals(Arrays.asList("20.018.183/0001-80"), center.policy.allowedTaxIds);
        Assert.assertEquals(project.id, center.rules.get(0).eligibles.get(0).id);

        Map<String, Object> params = new HashMap<>();
        params.put("expand", new String[]{"emailBoxes"});
        CostCenter fetched = CostCenter.get(center.id, params);
        Assert.assertEquals(center.id, fetched.id);
        Assert.assertEquals(center.name, fetched.name);
        Assert.assertEquals(project.id, fetched.users.get(0).id);
        Assert.assertNotNull(fetched.emailBoxes);

        CostCenter deleted = CostCenter.delete(center.id);
        Assert.assertEquals(center.id, deleted.id);

        try {
            CostCenter.get(center.id);
            Assert.fail("expected invalidCostCenter");
        } catch (InputErrors e) {
            Assert.assertTrue(hasCode(e, "invalidCostCenter"));
        }
    }

    @Test
    public void testCreateWithMaps() throws Exception {
        Map<String, Object> user = new HashMap<>();
        user.put("id", project.id);
        user.put("type", "project");
        user.put("permissions", Arrays.asList("view"));
        Map<String, Object> eligible = new HashMap<>();
        eligible.put("id", project.id);
        eligible.put("type", "project");
        Map<String, Object> rule = new HashMap<>();
        rule.put("name", "Default");
        rule.put("amountTrigger", 1);
        rule.put("approvalsRequired", 1);
        rule.put("eligibles", Arrays.asList(eligible));
        Map<String, Object> data = new HashMap<>();
        data.put("name", uniqueName());
        data.put("selfApproval", true);
        data.put("users", Arrays.asList(user));
        data.put("rules", Arrays.asList(rule));
        Map<String, Object> account = new HashMap<>();
        account.put("bankCode", "20018183");
        account.put("branchCode", "0001");
        account.put("accountNumber", "6341320293413440");
        account.put("taxId", "20.018.183/0001-80");
        Map<String, Object> policy = new HashMap<>();
        policy.put("paymentTypes", Arrays.asList("transfer"));
        policy.put("allowedAccounts", Arrays.asList(account));
        policy.put("allowedPixKeys", Arrays.asList("tony@starkbank.com"));
        data.put("policy", policy);

        CostCenter center = CostCenter.create(data);
        createdIds.add(center.id);
        Assert.assertEquals(1, center.policy.allowedAccounts.size());
        Assert.assertEquals("6341320293413440", center.policy.allowedAccounts.get(0).get("accountNumber"));
        Assert.assertEquals(Arrays.asList("tony@starkbank.com"), center.policy.allowedPixKeys);
        Assert.assertTrue(center.selfApproval);
    }

    @Test
    public void testUpdate() throws Exception {
        CostCenter center = createExample();
        String name = center.name + "-updated";

        Map<String, Object> patch = new HashMap<>();
        patch.put("name", name);
        patch.put("policy", new CostCenter.Policy(Arrays.asList("transfer", "boleto-payment"), null, null, null));
        CostCenter updated = CostCenter.update(center.id, patch);
        Assert.assertEquals(name, updated.name);
        Assert.assertEquals(Arrays.asList("transfer", "boleto-payment"), updated.policy.paymentTypes);
        Assert.assertTrue(updated.policy.allowedTaxIds.isEmpty());
        Assert.assertEquals(1, updated.rules.size());

        List<String> empty = new ArrayList<>();
        patch = new HashMap<>();
        patch.put("policy", new CostCenter.Policy(empty, empty, empty, new ArrayList<Map<String, Object>>()));
        updated = CostCenter.update(center.id, patch);
        Assert.assertTrue(updated.policy.paymentTypes.isEmpty());

        Map<String, Object> example = exampleData();
        patch = new HashMap<>();
        patch.put("users", example.get("users"));
        patch.put("rules", example.get("rules"));
        updated = CostCenter.update(center.id, patch);
        Assert.assertEquals(project.id, updated.users.get(0).id);
    }

    @Test
    public void testEmptyUpdate() throws Exception {
        CostCenter center = createExample();
        try {
            CostCenter.update(center.id, new HashMap<String, Object>());
            Assert.fail("expected invalidJson");
        } catch (InputErrors e) {
            Assert.assertTrue(hasCode(e, "invalidJson"));
        }
    }

    @Test
    public void testInvalidName() throws Exception {
        Map<String, Object> data = exampleData();
        data.put("name", "Invalid Name");
        try {
            CostCenter center = CostCenter.create(data);
            createdIds.add(center.id);
            Assert.fail("expected invalidName");
        } catch (InputErrors e) {
            Assert.assertTrue(hasCode(e, "invalidName"));
        }
    }

    @Test
    public void testDuplicateName() throws Exception {
        CostCenter center = createExample();
        Map<String, Object> data = exampleData();
        data.put("name", center.name);
        try {
            CostCenter duplicate = CostCenter.create(data);
            createdIds.add(duplicate.id);
            Assert.fail("expected invalidCostCenter");
        } catch (InputErrors e) {
            Assert.assertTrue(hasCode(e, "invalidCostCenter"));
        }
    }

    @Test
    public void testQueryByIdsAndLimit() throws Exception {
        CostCenter center = createExample();

        Map<String, Object> params = new HashMap<>();
        params.put("ids", new String[]{center.id});
        List<String> ids = new ArrayList<>();
        for (CostCenter found : CostCenter.query(params)) {
            ids.add(found.id);
        }
        Assert.assertEquals(Arrays.asList(center.id), ids);

        params = new HashMap<>();
        params.put("limit", 5);
        int count = 0;
        Generator<CostCenter> centers = CostCenter.query(params);
        for (CostCenter found : centers) {
            count += 1;
        }
        Assert.assertTrue(count > 0 && count <= 5);
    }

    @Test
    public void testQuerySearch() throws Exception {
        CostCenter center = createExample();

        Map<String, Object> params = new HashMap<>();
        params.put("search", center.name);
        boolean found = false;
        for (CostCenter match : CostCenter.query(params)) {
            found = found || match.id.equals(center.id);
        }
        Assert.assertTrue(found);
    }

    @Test
    public void testPage() throws Exception {
        for (int i = 0; i < 3; i++) {
            createExample();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("limit", 2);
        CostCenter.Page page = CostCenter.page(params);
        Assert.assertEquals(2, page.centers.size());
        Assert.assertNotNull(page.cursor);

        Set<String> ids = new HashSet<>();
        for (CostCenter center : page.centers) {
            ids.add(center.id);
        }
        params.put("cursor", page.cursor);
        page = CostCenter.page(params);
        for (CostCenter center : page.centers) {
            Assert.assertTrue("repeated id", ids.add(center.id));
        }
        Assert.assertTrue(ids.size() >= 3);
    }
}
