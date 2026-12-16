import org.junit.Assert;
import org.junit.Test;

import com.google.gson.JsonObject;
import com.starkbank.BoletoCustomer;
import com.starkbank.BoletoLink;
import com.starkbank.CorporateHolder;
import com.starkbank.Event;
import com.starkbank.Invoice;
import com.starkbank.MerchantCard;
import com.starkbank.MerchantInstallment;
import com.starkbank.MerchantPurchase;
import com.starkbank.MerchantSession;
import com.starkbank.PublicKey;
import com.starkbank.Split;
import com.starkbank.SplitReceiver;
import com.starkbank.utils.GsonAdapters;
import com.starkcore.utils.GsonEvent;

public class TestNoArgsConstructor {

    // Without a no-args constructor Gson falls back to sun.misc.Unsafe, which some application servers block
    private static final Class<?>[] classes = {
        BoletoCustomer.class,
        BoletoLink.class,
        CorporateHolder.Permission.class,
        Invoice.Rule.class,
        MerchantCard.class,
        MerchantCard.Log.class,
        MerchantInstallment.class,
        MerchantInstallment.Log.class,
        MerchantPurchase.class,
        MerchantPurchase.Log.class,
        MerchantSession.class,
        MerchantSession.AllowedInstallment.class,
        MerchantSession.Log.class,
        MerchantSession.Purchase.class,
        PublicKey.class,
        Split.Log.class,
        SplitReceiver.Log.class,
    };

    @Test
    public void testNoArgsConstructor() throws Exception {
        for (Class<?> cls : classes) {
            Assert.assertNotNull(cls.getName(), cls.getConstructor().newInstance());
        }
    }

    @Test
    public void testMerchantPurchaseEventDeserialize() {
        GsonAdapters.setup();
        String content = "{\"created\": \"2026-01-01T12:00:00.000000+00:00\", \"id\": \"5656565656565656\", \"log\": {\"created\": \"2026-01-01T12:00:00.000000+00:00\", \"errors\": [], \"id\": \"5757575757575757\", \"purchase\": {\"amount\": 1000, \"cardEnding\": \"1234\", \"fundingType\": \"credit\", \"id\": \"5858585858585858\", \"installmentCount\": 1, \"metadata\": {}, \"network\": \"mastercard\", \"status\": \"approved\", \"tags\": [], \"transactionIds\": []}, \"type\": \"approved\"}, \"subscription\": \"merchant-purchase\", \"workspaceId\": \"4848484848484848\"}";
        JsonObject json = GsonEvent.getInstance().fromJson(content, JsonObject.class);

        Event.MerchantPurchaseEvent event = (Event.MerchantPurchaseEvent) GsonEvent.getInstance().fromJson(json, Event.class);

        Assert.assertEquals(MerchantPurchase.Log.class, event.log.getClass());
        Assert.assertEquals("approved", event.log.type);
        Assert.assertEquals("5858585858585858", event.log.purchase.id);
        Assert.assertEquals("approved", event.log.purchase.status);
    }
}
