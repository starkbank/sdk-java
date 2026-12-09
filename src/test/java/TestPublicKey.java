import com.starkbank.PublicKey;
import com.starkbank.Settings;
import com.starkcore.error.InputErrors;
import com.starkbank.utils.Generator;
import org.junit.Assert;
import org.junit.Test;
import utils.User;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TestPublicKey {

    @Test
    public void testPublicKeyQuery() throws Exception {
        Settings.user = User.defaultProject();

        List<PublicKey> publicKeys = toList(PublicKey.query());
        Assert.assertTrue(publicKeys.size() >= 1);

        OffsetDateTime previous = null;
        for (PublicKey publicKey : publicKeys) {
            Assert.assertTrue(publicKey.content.contains("BEGIN PUBLIC KEY"));
            Assert.assertNotNull(publicKey.created);
            Assert.assertFalse(publicKey.created.isEmpty());
            OffsetDateTime created = OffsetDateTime.parse(publicKey.created);
            if (previous != null) {
                Assert.assertFalse(created.isAfter(previous));
            }
            previous = created;
        }
    }

    @Test
    public void testPublicKeyQueryWithLimit() throws Exception {
        Settings.user = User.defaultProject();

        List<PublicKey> allPublicKeys = toList(PublicKey.query());
        List<PublicKey> publicKeys = toList(PublicKey.query(1));
        Assert.assertEquals(1, publicKeys.size());
        Assert.assertEquals(allPublicKeys.get(0).content, publicKeys.get(0).content);
    }

    @Test
    public void testPublicKeyQueryInvalidLimit() throws Exception {
        Settings.user = User.defaultProject();

        try {
            toList(PublicKey.query(150));
        } catch (InputErrors e) {
            Assert.assertEquals(1, e.errors.size());
            Assert.assertEquals("invalidLimit", e.errors.get(0).code);
            return;
        }
        Assert.fail("expected InputErrors");
    }

    @Test
    public void testPublicKeyPage() throws Exception {
        Settings.user = User.defaultProject();

        Set<String> contents = new HashSet<>();
        String cursor = null;
        for (int i = 0; i < 2; i++) {
            PublicKey.Page page = PublicKey.page(cursor, 1);
            for (PublicKey publicKey : page.publicKeys) {
                Assert.assertTrue(contents.add(publicKey.content));
            }
            Assert.assertTrue(page.publicKeys.size() <= 1);
            cursor = page.cursor;
            if (cursor == null || cursor.isEmpty()) {
                break;
            }
        }
        Assert.assertTrue(contents.size() >= 1);
    }

    private static List<PublicKey> toList(Generator<PublicKey> generator) {
        List<PublicKey> publicKeys = new ArrayList<>();
        for (PublicKey publicKey : generator) {
            publicKeys.add(publicKey);
        }
        return publicKeys;
    }
}
