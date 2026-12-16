package com.starkbank;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.starkbank.utils.Resource;
import com.starkbank.utils.Rest;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public final class BoletoLink extends Resource {
    /**
     * BoletoLink object
     * <p>
     * The BoletoLink is the payer page that shows every boleto of one BoletoCustomer.
     * The link never expires and cannot be revoked: send it only to the payer.
     * Creating the link again for the same customer returns the same id and url.
     * <p>
     * Attributes (return-only):
     * id [string]: unique id of the link. ex: "0a1b2c3d4e5f60718293a4b5c6d7e8f9"
     * url [string]: payer page url. ex: "https://my-workspace.sandbox.starkbank.com/boletolink/0a1b2c3d4e5f60718293a4b5c6d7e8f9"
     */
    static ClassData data = new ClassData(BoletoLink.class, "BoletoLink");

    public String url;

    /**
     * BoletoLink object
     * <p>
     * Attributes (return-only):
     * @param id [string]: unique id of the link. ex: "0a1b2c3d4e5f60718293a4b5c6d7e8f9"
     * @param url [string]: payer page url. ex: "https://my-workspace.sandbox.starkbank.com/boletolink/0a1b2c3d4e5f60718293a4b5c6d7e8f9"
     */
    public BoletoLink(String id, String url) {
        super(id);
        this.url = url;
    }

    public BoletoLink() {
        super(null);
    }

    /**
     * Create a BoletoLink
     * <p>
     * Create the payer page link of a BoletoCustomer
     * <p>
     * Parameters (required):
     * @param customerId [string]: BoletoCustomer id. ex: "5656565656565656"
     * <p>
     * Return:
     * @return BoletoLink object with updated attributes
     * @throws Exception error in the request
     */
    public static BoletoLink create(String customerId) throws Exception {
        return create(customerId, null, null);
    }

    /**
     * Create a BoletoLink
     * <p>
     * Create the payer page link of a BoletoCustomer and send it by email
     * <p>
     * Parameters (required):
     * @param customerId [string]: BoletoCustomer id. ex: "5656565656565656"
     * <p>
     * Parameters (optional):
     * @param emails [list of strings, default null]: payer emails to send the link to. Each call sends the link again. ex: ["tony@starkindustries.com"]
     * <p>
     * Return:
     * @return BoletoLink object with updated attributes
     * @throws Exception error in the request
     */
    public static BoletoLink create(String customerId, String[] emails) throws Exception {
        return create(customerId, emails, null);
    }

    /**
     * Create a BoletoLink
     * <p>
     * Create the payer page link of a BoletoCustomer and send it by email
     * <p>
     * Parameters (required):
     * @param customerId [string]: BoletoCustomer id. ex: "5656565656565656"
     * <p>
     * Parameters (optional):
     * @param emails [list of strings, default null]: payer emails to send the link to. Each call sends the link again. ex: ["tony@starkindustries.com"]
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return BoletoLink object with updated attributes
     * @throws Exception error in the request
     */
    public static BoletoLink create(String customerId, String[] emails, User user) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("customerId", customerId);
        if (emails != null && emails.length > 0) {
            body.put("emails", Arrays.asList(emails));
        }
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(Rest.postRaw("boleto-link", body, user).content(), JsonObject.class);
        return gson.fromJson(json.get("sharedlink"), BoletoLink.class);
    }
}
