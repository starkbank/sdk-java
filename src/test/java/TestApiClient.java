import com.starkbank.ApiClient;
import com.starkbank.Balance;
import com.starkbank.Key;
import com.starkbank.Request;
import com.starkbank.Settings;
import com.starkbank.Workspace;
import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;


public class TestApiClient {

    @Test
    public void testAccessId() throws Exception {
        String privateKey = Key.create().privatePem;

        Assert.assertEquals("api-client/5656565656565656", new ApiClient("sandbox", "5656565656565656", privateKey).accessId());
        Assert.assertEquals("api-client/5656565656565656", new ApiClient("sandbox", "5656565656565656", privateKey, null).accessId());
        Assert.assertEquals("api-client/5656565656565656", new ApiClient("sandbox", "5656565656565656", privateKey, "").accessId());
    }

    @Test
    public void testAccessIdWithWorkspace() throws Exception {
        ApiClient apiClient = new ApiClient("sandbox", "5656565656565656", Key.create().privatePem, "4848484848484848");

        Assert.assertEquals("api-client/5656565656565656/workspace/4848484848484848", apiClient.accessId());
    }

    @Test
    public void testReplace() throws Exception {
        ApiClient apiClient = new ApiClient("sandbox", "5656565656565656", Key.create().privatePem, "4848484848484848");
        ApiClient replaced = ApiClient.replace(apiClient, "1212121212121212");

        Assert.assertNotSame(apiClient, replaced);
        Assert.assertEquals(apiClient.environment, replaced.environment);
        Assert.assertEquals(apiClient.id, replaced.id);
        Assert.assertEquals(apiClient.pem, replaced.pem);
        Assert.assertEquals("1212121212121212", replaced.workspaceId);
        Assert.assertEquals("api-client/5656565656565656/workspace/1212121212121212", replaced.accessId());
        Assert.assertEquals("4848484848484848", apiClient.workspaceId);
        Assert.assertEquals("api-client/5656565656565656/workspace/4848484848484848", apiClient.accessId());
    }

    @Test
    public void testUserParameter() throws Exception {
        ApiClient apiClient = new ApiClient("sandbox", "5656565656565656", Key.create().privatePem, "4848484848484848");
        Map<String, Object> workspaceData = new HashMap<>();
        workspaceData.put("username", "starkbankworkspace");
        workspaceData.put("name", "Stark Bank Workspace");

        com.starkcore.user.User previousUser = Settings.user;
        Integer previousTimeout = Settings.timeout;
        Settings.user = null;
        Settings.timeout = 0;

        try {
            Exception getError = Assert.assertThrows(Exception.class, () -> Request.get("/balance", apiClient));
            Assert.assertTrue(getError.getMessage().contains("Timeout"));

            Exception createError = Assert.assertThrows(Exception.class, () -> Workspace.create(workspaceData, apiClient));
            Assert.assertTrue(createError.getMessage().contains("Timeout"));
        } finally {
            Settings.user = previousUser;
            Settings.timeout = previousTimeout;
        }
    }

    @Test
    public void testDefaultUser() throws Exception {
        com.starkcore.user.User previousUser = Settings.user;
        Integer previousTimeout = Settings.timeout;
        Settings.user = new ApiClient("sandbox", "5656565656565656", Key.create().privatePem);
        Settings.timeout = 0;

        try {
            Exception error = Assert.assertThrows(Exception.class, () -> Request.get("/balance"));
            Assert.assertTrue(error.getMessage().contains("Timeout"));
        } finally {
            Settings.user = previousUser;
            Settings.timeout = previousTimeout;
        }
    }

    @Test
    public void testBalanceGet() throws Exception {
        Balance balance = Balance.get(utils.User.defaultApiClient());
        System.out.println(balance);
        Assert.assertNotNull(balance.id);
        Assert.assertNotNull(balance.currency);
    }
}
