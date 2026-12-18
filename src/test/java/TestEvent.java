import com.starkbank.*;
import com.starkcore.error.InvalidSignatureError;
import com.starkbank.utils.Generator;
import org.junit.Assert;
import org.junit.AssumptionViolatedException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class TestEvent {

    private void assertFalseForInconclusive(boolean condition) {
        if(!condition)
            throw new AssumptionViolatedException("Inconclusive");
    }

    @Test
    public void testEventQuery() throws Exception{
        Settings.user = utils.User.defaultProject();
        HashMap<String, Object> params = new HashMap<>();
        params.put("limit", 5);
        params.put("after", "2019-04-01");
        params.put("before", "2030-04-30");
        Generator<Event> events = Event.query(params);

        int i = 0;
        for (Event event : events) {
            i += 1;
            Assert.assertNotNull(event.id);
            Assert.assertNotNull(event.workspaceId);

            HashMap<String, Object> attemptParams = new HashMap<>();
            attemptParams.put("limit", 1);
            attemptParams.put("eventIds", event.id);
            Generator<Event.Attempt> attempts = Event.Attempt.query(attemptParams);
            for (Event.Attempt attempt : attempts) {
                Event.Attempt a = Event.Attempt.get(attempt.id);
                Assert.assertNotNull(a);
            }
        }
        assertFalseForInconclusive(i > 0);
    }

    @Test
    public void testEventQueryGetAndUpdate() throws Exception{
        Settings.user = utils.User.defaultProject();
        HashMap<String, Object> params = new HashMap<>();
        params.put("limit", 100);
        params.put("isDelivered", false);
        Generator<Event> events = Event.query(params);
        HashMap<String, Object> data = new HashMap<>();
        data.put("isDelivered", true);

        int index = new Random().nextInt(100);
        int i = 0;
        for (Event event : events) {
            i ++;
            if (i != index) {
                continue;
            }
            Assert.assertFalse(event.isDelivered);
            event = Event.get(event.id);
            event = Event.update(event.id, data);
            Assert.assertTrue(event.isDelivered);
        }
        assertFalseForInconclusive(i > 0);
    }

    @Test
    public void testEventQueryAndDelete() throws Exception{
        Settings.user = utils.User.defaultProject();
        HashMap<String, Object> params = new HashMap<>();
        params.put("limit", 100);
        int i = 0;
        int index = new Random().nextInt(100);
        for (Event event : Event.query(params)) {
            i ++;
            if (i != index) {
                continue;
            }
            event = Event.delete(event.id);
        }
    }

    @Test
    public void testPage() throws Exception {
        Settings.user = utils.User.defaultProject();

        HashMap<String, Object> params = new HashMap<>();
        params.put("limit", 2);
        params.put("after", "2019-04-01");
        params.put("before", "2030-04-30");
        params.put("cursor", null);

        List<String> ids = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Event.Page page = Event.page(params);
            for (Event event: page.events) {
                if (ids.contains(event.id)) {
                    throw new Exception("repeated id");
                }
                ids.add(event.id);
            }
            if (page.cursor == null) {
                break;
            }
            params.put("cursor", page.cursor);
        }

        if (ids.size() != 4) {
            throw new Exception("ids.size() != 4");
        }
    }

    @Test
    public void testEventParse() throws Exception{
        String content = "{\"event\": {\"attempt\": 0, \"created\": \"2026-12-18T19:51:53.538191+00:00\", \"delivered\": null, \"deliveredTo\": [], \"dependencyId\": null, \"id\": \"4674945324417024\", \"log\": {\"authentication\": \"\", \"created\": \"2026-12-18T19:50:20.462731+00:00\", \"errors\": [], \"id\": \"5865910508191744\", \"invoice\": {\"amount\": 12591, \"brcode\": \"00020101021226890014br.gov.bcb.pix2567brcode-h.sandbox.starkinfra.com/v2/7162a22bb40142a8a2b7f96a889e0b735204000053039865802BR5925Empresa Mock 20018183 Ltd6009Sao Paulo62070503***6304D97C\", \"created\": \"2026-12-18T19:50:20.457191+00:00\", \"descriptions\": [], \"discountAmount\": 0, \"discounts\": [], \"displayDescription\": \"\", \"due\": \"2026-12-20T19:50:20.073155+00:00\", \"expiration\": 1, \"fee\": 0, \"fine\": 0.0, \"fineAmount\": 0, \"id\": \"4740010601349120\", \"interest\": 0.0, \"interestAmount\": 0, \"link\": \"https://starkv2.sandbox.starkbank.com/invoicelink/7162a22bb40142a8a2b7f96a889e0b73\", \"metadata\": {}, \"name\": \"Sim\", \"nominalAmount\": 12591, \"pdf\": \"https://sandbox.api.starkbank.com/v2/invoice/7162a22bb40142a8a2b7f96a889e0b73.pdf\", \"reversalDisplayDescription\": \"\", \"rules\": [], \"splits\": [], \"status\": \"created\", \"tags\": [], \"taxId\": \"883.444.530-97\", \"transactionIds\": [], \"updated\": \"2026-12-18T19:50:24.635742+00:00\"}, \"type\": \"created\"}, \"nextAttemptTime\": \"2026-12-18T19:51:53.538191+00:00\", \"subscription\": \"invoice\", \"workspaceId\": \"6341320293482496\"}}";
        String valid_signature = "MEUCIEswQEcczGFzK6GUYodbxPnI9/7NhTWNImlCzxw40b5TAiEA+6Qhkcd1JhSHMAaCSIdPRL6sUb7V1gu/Y1pwKzMus5A=";

        Settings.user = utils.User.defaultProject();
        Event event = Event.parse(content, valid_signature);

        switch (event.subscription) {
            case "transfer": {
                Transfer.Log log = ((Event.TransferEvent) event).log;
                Assert.assertNotNull(log.transfer.id);
                break;
            }
            case "boleto": {
                Boleto.Log log = ((Event.BoletoEvent) event).log;
                Assert.assertNotNull(log.boleto.id);
                break;
            }
            case "boleto-payment": {
                BoletoPayment.Log log = ((Event.BoletoPaymentEvent) event).log;
                Assert.assertNotNull(log.payment.id);
                break;
            }
            case "utility-payment": {
                UtilityPayment.Log log = ((Event.UtilityPaymentEvent) event).log;
                Assert.assertNotNull(log.payment.id);
                break;
            }
            case "boleto-holmes": {
                BoletoHolmes.Log log = ((Event.BoletoHolmesEvent) event).log;
                Assert.assertNotNull(log.holmes.id);
                break;
            }
            case "brcode-payment": {
                BrcodePayment.Log log = ((Event.BrcodePaymentEvent) event).log;
                Assert.assertNotNull(log.payment.id);
                break;
            }
            case "deposit": {
                Deposit.Log log = ((Event.DepositEvent) event).log;
                Assert.assertNotNull(log.deposit.id);
                break;
            }
            case "invoice": {
                Invoice.Log log = ((Event.InvoiceEvent) event).log;
                Assert.assertNotNull(log.invoice.id);
                break;
            }
            case "verified-account": {
                VerifiedAccount.Log log = ((Event.VerifiedAccountEvent) event).log;
                Assert.assertNotNull(log.account.id);
                break;
            }
            case "invoice-pull-subscription": {
                InvoicePullSubscription.Log log = ((Event.InvoicePullSubscriptionEvent) event).log;
                System.out.println(log.subscription);
                break;
            }
            case "invoice-pull-request": {
                InvoicePullRequest.Log log = ((Event.InvoicePullRequestEvent) event).log;
                System.out.println(log.request);
                break;
            }
        }
    }

    @Test
    public void testEventParseInvalidSignature() throws Exception{
        String content = "{\"event\": {\"log\": {\"transfer\": {\"status\": \"processing\", \"updated\": \"2020-04-03T13:20:33.485644+00:00\", \"fee\": 160, \"name\": \"Lawrence James\", \"accountNumber\": \"10000-0\", \"id\": \"5107489032896512\", \"tags\": [], \"taxId\": \"91.642.017/0001-06\", \"created\": \"2020-04-03T13:20:32.530367+00:00\", \"amount\": 2, \"transactionIds\": [\"6547649079541760\"], \"bankCode\": \"01\", \"branchCode\": \"0001\"}, \"errors\": [], \"type\": \"sending\", \"id\": \"5648419829841920\", \"created\": \"2020-04-03T13:20:33.164373+00:00\"}, \"subscription\": \"transfer\", \"id\": \"6234355449987072\", \"created\": \"2020-04-03T13:20:40.784479+00:00\"}}";
        String invalid_signature = "MEUCIQDOpo1j+V40DNZK2URL2786UQK/8mDXon9ayEd8U0/l7AIgYXtIZJBTs8zCRR3vmted6Ehz/qfw1GRut/eYyvf1yOk=";

        Settings.user = utils.User.defaultProject();
        try{
            Event.parse(content, invalid_signature);
            Assert.fail("Signature incorrectly validated");
        } catch (InvalidSignatureError e){
            System.out.println("Signature correctly rejected");
        }
    }

    @Test
    public void testEventParseMalformedSignature() throws Exception{
        String content = "{\"event\": {\"log\": {\"transfer\": {\"status\": \"processing\", \"updated\": \"2020-04-03T13:20:33.485644+00:00\", \"fee\": 160, \"name\": \"Lawrence James\", \"accountNumber\": \"10000-0\", \"id\": \"5107489032896512\", \"tags\": [], \"taxId\": \"91.642.017/0001-06\", \"created\": \"2020-04-03T13:20:32.530367+00:00\", \"amount\": 2, \"transactionIds\": [\"6547649079541760\"], \"bankCode\": \"01\", \"branchCode\": \"0001\"}, \"errors\": [], \"type\": \"sending\", \"id\": \"5648419829841920\", \"created\": \"2020-04-03T13:20:33.164373+00:00\"}, \"subscription\": \"transfer\", \"id\": \"6234355449987072\", \"created\": \"2020-04-03T13:20:40.784479+00:00\"}}";
        String malformed_signature = "something is definitely wrong";

        Settings.user = utils.User.defaultProject();
        try{
            Event.parse(content, malformed_signature);
            Assert.fail("Signature incorrectly validated");
        } catch (InvalidSignatureError e){
            System.out.println("Signature correctly rejected");
        }
    }
}
