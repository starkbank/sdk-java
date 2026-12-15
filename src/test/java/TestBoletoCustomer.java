import com.starkbank.Boleto;
import com.starkbank.BoletoCustomer;
import com.starkbank.Settings;
import com.starkcore.error.InputErrors;
import com.starkbank.utils.Generator;
import org.junit.Assert;
import org.junit.Test;
import utils.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TestBoletoCustomer {

    private static final String taxId = "20.018.183/0001-80";

    @Test
    public void testBoletoCustomerQuery() throws Exception {
        Settings.user = User.defaultProject();
        createBoleto();

        HashMap<String, Object> params = new HashMap<>();
        params.put("taxId", taxId);
        params.put("limit", 10);
        List<BoletoCustomer> customers = new ArrayList<>();
        Generator<BoletoCustomer> generator = BoletoCustomer.query(params);
        for (BoletoCustomer customer : generator) {
            customers.add(customer);
        }

        Assert.assertEquals(1, customers.size());
        Assert.assertEquals(taxId, customers.get(0).taxId);
        Assert.assertNotNull(customers.get(0).id);
        Assert.assertFalse(customers.get(0).id.isEmpty());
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

    private static void createBoleto() throws Exception {
        HashMap<String, Object> data = new HashMap<>();
        data.put("amount", 4000);
        data.put("name", "Iron Bank S.A.");
        data.put("taxId", taxId);
        data.put("streetLine1", "Av. Faria Lima, 1844");
        data.put("streetLine2", "CJ 13");
        data.put("district", "Itaim Bibi");
        data.put("city", "São Paulo");
        data.put("stateCode", "SP");
        data.put("zipCode", "01500-000");
        List<Boleto> boletos = new ArrayList<>();
        boletos.add(new Boleto(data));
        Boleto.create(boletos);
    }
}
