import com.starkbank.BoletoCustomer;
import com.starkbank.Settings;
import com.starkcore.error.InputErrors;
import org.junit.Assert;
import org.junit.Test;
import utils.User;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class TestBoletoCustomer {

    @Test
    public void testBoletoCustomerQuery() throws Exception {
        Settings.user = User.defaultProject();

        HashMap<String, Object> firstParams = new HashMap<>();
        firstParams.put("limit", 3);
        BoletoCustomer first = null;
        for (BoletoCustomer customer : BoletoCustomer.query(firstParams)) {
            first = customer;
            break;
        }
        Assert.assertNotNull(first);

        HashMap<String, Object> params = new HashMap<>();
        params.put("taxId", first.taxId);
        params.put("limit", 10);
        Set<String> ids = new HashSet<>();
        for (BoletoCustomer customer : BoletoCustomer.query(params)) {
            Assert.assertEquals(first.taxId, customer.taxId);
            ids.add(customer.id);
        }

        Assert.assertTrue(ids.contains(first.id));
    }

    @Test
    public void testBoletoCustomerPage() throws Exception {
        Settings.user = User.defaultProject();

        HashMap<String, Object> params = new HashMap<>();
        params.put("limit", 2);
        BoletoCustomer.Page first = BoletoCustomer.page(params);
        Assert.assertNotNull(first.cursor);
        params.put("cursor", first.cursor);
        BoletoCustomer.Page second = BoletoCustomer.page(params);

        Set<String> ids = new HashSet<>();
        for (BoletoCustomer customer : first.customers) {
            ids.add(customer.id);
        }
        for (BoletoCustomer customer : second.customers) {
            ids.add(customer.id);
        }
        Assert.assertEquals(first.customers.size() + second.customers.size(), ids.size());

        BoletoCustomer firstCustomer = first.customers.get(0);
        HashMap<String, Object> taxIdParams = new HashMap<>();
        taxIdParams.put("taxId", firstCustomer.taxId);
        taxIdParams.put("limit", 100);
        Set<String> taxIdIds = new HashSet<>();
        for (BoletoCustomer customer : BoletoCustomer.page(taxIdParams).customers) {
            Assert.assertEquals(firstCustomer.taxId, customer.taxId);
            taxIdIds.add(customer.id);
        }
        Assert.assertTrue(taxIdIds.contains(firstCustomer.id));
    }

    @Test
    public void testBoletoCustomerGet() throws Exception {
        Settings.user = User.defaultProject();

        HashMap<String, Object> params = new HashMap<>();
        params.put("limit", 1);
        BoletoCustomer queried = BoletoCustomer.page(params).customers.get(0);
        BoletoCustomer customer = BoletoCustomer.get(queried.id);

        Assert.assertEquals(queried.id, customer.id);
        Assert.assertEquals(queried.name, customer.name);
        Assert.assertEquals(queried.taxId, customer.taxId);
        Assert.assertNotNull(customer.chargeCount);
    }

    @Test
    public void testBoletoCustomerGetInvalid() throws Exception {
        Settings.user = User.defaultProject();

        try {
            BoletoCustomer.get("0");
        } catch (InputErrors e) {
            Assert.assertEquals("invalidCustomer", e.errors.get(0).code);
            return;
        }
        Assert.fail("expected InputErrors");
    }
}
