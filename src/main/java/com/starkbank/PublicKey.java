package com.starkbank;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.starkbank.utils.Generator;
import com.starkbank.utils.Rest;
import com.starkcore.utils.SubResource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PublicKey extends SubResource {

    /**
     * PublicKey object
     * <p>
     * The PublicKey object contains a public key used by Stark Bank to sign its responses, such as webhook messages.
     * Use it to verify that a message really came from Stark Bank. The most recent PublicKey is the one currently
     * in use by the API; older ones can be used to verify older messages.
     * <p>
     * Attributes (return-only):
     * content [string]: PEM-encoded public key content. ex: "-----BEGIN PUBLIC KEY-----\nMFYwEAYHKoZIzj0CAQYFK4EEAAoDQgAE...\n-----END PUBLIC KEY-----"
     * created [string]: creation datetime for the PublicKey. ex: "2020-03-10T10:30:00+00:00"
     */
    public String content;
    public String created;

    /**
     * PublicKey object
     * The PublicKey object contains a public key used by Stark Bank to sign its responses, such as webhook messages.
     * <p>
     * Attributes (return-only):
     * @param content [string]: PEM-encoded public key content. ex: "-----BEGIN PUBLIC KEY-----\nMFYwEAYHKoZIzj0CAQYFK4EEAAoDQgAE...\n-----END PUBLIC KEY-----"
     * @param created [string]: creation datetime for the PublicKey. ex: "2020-03-10T10:30:00+00:00"
     */
    public PublicKey(String content, String created) {
        this.content = content;
        this.created = created;
    }

    public PublicKey() {
    }

    /**
     * Retrieve PublicKeys
     * <p>
     * Receive a generator of PublicKey objects, ordered by creation date from newest to oldest
     * <p>
     * Return:
     * @return generator of PublicKey objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<PublicKey> query() throws Exception {
        return query(null, null);
    }

    /**
     * Retrieve PublicKeys
     * <p>
     * Receive a generator of PublicKey objects, ordered by creation date from newest to oldest
     * <p>
     * Parameters:
     * @param limit [integer, default null]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. Unlimited if null. ex: 1
     * <p>
     * Return:
     * @return generator of PublicKey objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<PublicKey> query(Integer limit) throws Exception {
        return query(limit, null);
    }

    /**
     * Retrieve PublicKeys
     * <p>
     * Receive a generator of PublicKey objects, ordered by creation date from newest to oldest
     * <p>
     * Parameters:
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of PublicKey objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<PublicKey> query(User user) throws Exception {
        return query(null, user);
    }

    /**
     * Retrieve PublicKeys
     * <p>
     * Receive a generator of PublicKey objects, ordered by creation date from newest to oldest
     * <p>
     * Parameters:
     * @param limit [integer, default null]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. Unlimited if null. ex: 1
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of PublicKey objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<PublicKey> query(Integer limit, User user) throws Exception {
        return new Generator<PublicKey>() {
            public void run() throws Exception {
                String cursor = null;
                do {
                    Page page = page(cursor, limit, user);
                    for (PublicKey publicKey : page.publicKeys) {
                        this.yield(publicKey);
                    }
                    cursor = page.cursor;
                } while (limit == null && cursor != null && !cursor.isEmpty());
            }
        };
    }

    /**
     * Retrieve paged PublicKeys
     * <p>
     * Receive a list of up to 100 PublicKey objects, ordered by creation date from newest to oldest,
     * and the cursor to the next page. Use this function instead of query if you want to manually page your requests.
     * <p>
     * Return:
     * @return PublicKey.Page object:
     * PublicKey.Page.publicKeys: list of PublicKey objects with updated attributes
     * PublicKey.Page.cursor: cursor to retrieve the next page of PublicKey objects
     * @throws Exception error in the request
     */
    public static Page page() throws Exception {
        return page(null, null, null);
    }

    /**
     * Retrieve paged PublicKeys
     * <p>
     * Receive a list of up to 100 PublicKey objects, ordered by creation date from newest to oldest,
     * and the cursor to the next page. Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters:
     * @param cursor [string, default null]: cursor returned on the previous page function call
     * @param limit [integer, default null]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * <p>
     * Return:
     * @return PublicKey.Page object:
     * PublicKey.Page.publicKeys: list of PublicKey objects with updated attributes
     * PublicKey.Page.cursor: cursor to retrieve the next page of PublicKey objects
     * @throws Exception error in the request
     */
    public static Page page(String cursor, Integer limit) throws Exception {
        return page(cursor, limit, null);
    }

    /**
     * Retrieve paged PublicKeys
     * <p>
     * Receive a list of up to 100 PublicKey objects, ordered by creation date from newest to oldest,
     * and the cursor to the next page. Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters:
     * @param cursor [string, default null]: cursor returned on the previous page function call
     * @param limit [integer, default null]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return PublicKey.Page object:
     * PublicKey.Page.publicKeys: list of PublicKey objects with updated attributes
     * PublicKey.Page.cursor: cursor to retrieve the next page of PublicKey objects
     * @throws Exception error in the request
     */
    public static Page page(String cursor, Integer limit, User user) throws Exception {
        // Rest.getPage can't be used: it derives the list key from the last word of the resource name ("keys"),
        // but this endpoint returns "publicKeys"
        Map<String, Object> query = new HashMap<>();
        query.put("cursor", cursor);
        query.put("limit", limit);
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(Rest.getRaw("public-key", query, user).content(), JsonObject.class);
        List<PublicKey> publicKeys = new ArrayList<>();
        JsonArray publicKeysJson = json.get("publicKeys").getAsJsonArray();
        for (JsonElement publicKeyJson : publicKeysJson) {
            publicKeys.add(gson.fromJson(publicKeyJson, PublicKey.class));
        }
        JsonElement cursorJson = json.get("cursor");
        return new Page(publicKeys, cursorJson == null || cursorJson.isJsonNull() ? null : cursorJson.getAsString());
    }

    public final static class Page {
        public List<PublicKey> publicKeys;
        public String cursor;

        public Page(List<PublicKey> publicKeys, String cursor) {
            this.publicKeys = publicKeys;
            this.cursor = cursor;
        }
    }
}
