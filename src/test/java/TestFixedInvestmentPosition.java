import com.starkbank.FixedInvestment;
import com.starkbank.Settings;
import org.junit.Assert;
import org.junit.Test;
import utils.FixedInvestmentFixture;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;


public class TestFixedInvestmentPosition {

    private static void assertPosition(FixedInvestment.Position position) {
        Assert.assertNotNull(position);
        Long[] amounts = {
                position.initialNominalAmount,
                position.depositedAmount,
                position.withdrawnAmount,
                position.yieldAmount,
                position.finalNominalAmount,
                position.irPreview,
                position.regressiveAndFeePreview
        };
        Assert.assertEquals(7, amounts.length);
        for (Long amount : amounts) {
            Assert.assertNotNull(amount);
        }
        System.out.println(position);
    }

    @Test
    public void testPosition() throws Exception {
        Settings.user = utils.User.defaultProject();

        Map<String, Object> params = new HashMap<>();
        params.put("after", LocalDate.now().minusDays(30).toString());
        params.put("before", LocalDate.now().toString());
        assertPosition(FixedInvestmentFixture.retryRead(() -> FixedInvestment.position(params)));
    }

    @Test
    public void testPositionWithStringDates() throws Exception {
        Settings.user = utils.User.defaultProject();

        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, Object> params = new HashMap<>();
        params.put("after", LocalDate.now().minusDays(30).format(format));
        params.put("before", LocalDate.now().format(format));
        assertPosition(FixedInvestmentFixture.retryRead(() -> FixedInvestment.position(params)));
    }

    @Test
    public void testPositionRequiresBothDates() {
        // fails before any request, so no user is needed
        Map<String, Object> onlyAfter = new HashMap<>();
        onlyAfter.put("after", "2026-11-01");
        Assert.assertThrows(Exception.class, () -> FixedInvestment.position(onlyAfter));
        Assert.assertThrows(Exception.class, () -> FixedInvestment.position(new HashMap<>()));
    }
}
