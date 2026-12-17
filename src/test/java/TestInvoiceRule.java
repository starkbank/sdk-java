import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import com.google.gson.JsonObject;
import com.starkbank.Event;
import com.starkbank.Invoice;
import com.starkbank.utils.GsonAdapters;
import com.starkcore.utils.GsonEvent;

public class TestInvoiceRule {

    // first installment Invoice of a qrcodeAndPayment InvoicePullSubscription, as the sandbox returns it
    private static final String subscriptionInvoice = "{\"amount\": 1234, \"id\": \"4621328441147392\", \"rules\": [{\"key\": \"brcodeType\", \"value\": \"qrcodeAndPayment\"}], \"status\": \"created\", \"tags\": [\"probe-rules\"], \"taxId\": \"012.345.678-90\"}";
    private static final String createdInvoice = "{\"amount\": 400000, \"id\": \"6241246358011904\", \"rules\": [{\"key\": \"allowedTaxIds\", \"value\": [\"012.345.678-90\", \"45.059.493/0001-73\"]}], \"status\": \"created\", \"tags\": [], \"taxId\": \"312.454.825-64\"}";

    @Before
    public void setup() {
        GsonAdapters.setup();
    }

    @Test
    public void testStringValue() {
        Invoice invoice = GsonEvent.getInstance().fromJson(subscriptionInvoice, Invoice.class);

        Assert.assertEquals("brcodeType", invoice.rules.get(0).key);
        Assert.assertEquals("qrcodeAndPayment", invoice.rules.get(0).value);
    }

    @Test
    public void testListValue() {
        Invoice invoice = GsonEvent.getInstance().fromJson(createdInvoice, Invoice.class);

        Assert.assertEquals("allowedTaxIds", invoice.rules.get(0).key);
        Assert.assertArrayEquals(new String[]{"012.345.678-90", "45.059.493/0001-73"}, (String[]) invoice.rules.get(0).value);
    }

    @Test
    public void testInvoiceEventWithStringValue() {
        String content = "{\"created\": \"2026-12-17T20:52:27.378294+00:00\", \"id\": \"5656565656565656\", \"log\": {\"created\": \"2026-12-17T20:52:27.378294+00:00\", \"errors\": [], \"id\": \"5757575757575757\", \"invoice\": " + subscriptionInvoice + ", \"type\": \"created\"}, \"subscription\": \"invoice\", \"workspaceId\": \"4848484848484848\"}";
        JsonObject json = GsonEvent.getInstance().fromJson(content, JsonObject.class);

        Event.InvoiceEvent event = (Event.InvoiceEvent) GsonEvent.getInstance().fromJson(json, Event.class);

        Assert.assertEquals("brcodeType", event.log.invoice.rules.get(0).key);
        Assert.assertEquals("qrcodeAndPayment", event.log.invoice.rules.get(0).value);
    }
}
