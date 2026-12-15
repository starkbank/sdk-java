import com.starkbank.BoletoCustomer;
import com.starkbank.BoletoLink;
import com.starkbank.Settings;
import com.starkcore.error.InputErrors;
import org.junit.Assert;
import org.junit.Test;
import utils.User;

import java.util.HashMap;

public class TestBoletoLink {

    @Test
    public void testBoletoLinkCreate() throws Exception {
        Settings.user = User.defaultProject();

        BoletoLink link = BoletoLink.create(customerId());

        Assert.assertTrue(link.id.matches("^[0-9a-f]{32}$"));
        Assert.assertTrue(link.url.endsWith("/boletolink/" + link.id));
    }

    @Test
    public void testBoletoLinkCreateTwice() throws Exception {
        Settings.user = User.defaultProject();
        String customerId = customerId();

        BoletoLink first = BoletoLink.create(customerId);
        BoletoLink second = BoletoLink.create(customerId);

        Assert.assertEquals(first.id, second.id);
        Assert.assertEquals(first.url, second.url);
    }

    @Test
    public void testBoletoLinkCreateInvalidCustomer() throws Exception {
        Settings.user = User.defaultProject();

        try {
            BoletoLink.create("0");
        } catch (InputErrors e) {
            Assert.assertEquals("invalidCustomer", e.errors.get(0).code);
            return;
        }
        Assert.fail("expected InputErrors");
    }

    @Test
    public void testBoletoLinkCreateInvalidEmail() throws Exception {
        Settings.user = User.defaultProject();

        try {
            BoletoLink.create(customerId(), new String[]{"not-an-email"});
        } catch (InputErrors e) {
            Assert.assertEquals("invalidEmail", e.errors.get(0).code);
            return;
        }
        Assert.fail("expected InputErrors");
    }

    private static String customerId() throws Exception {
        HashMap<String, Object> params = new HashMap<>();
        params.put("limit", 1);
        return BoletoCustomer.page(params).customers.get(0).id;
    }
}
