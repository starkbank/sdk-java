package com.starkbank;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.starkbank.utils.Generator;
import com.starkbank.utils.Resource;
import com.starkbank.utils.Rest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BoletoCustomer extends Resource {
    /**
     * BoletoCustomer object
     * <p>
     * The BoletoCustomer is the payer of your boletos. A BoletoCustomer is created with the first boleto issued
     * to a tax ID and updated with the name and address of the next boletos issued to it.
     * Use its id to create a BoletoLink, the payer page that shows every boleto of that payer.
     * <p>
     * Attributes (return-only):
     * id [string]: unique id returned when the customer is created. ex: "5656565656565656"
     * name [string]: payer full name. ex: "Anthony Edward Stark"
     * taxId [string]: payer tax ID (CPF or CNPJ). ex: "012.345.678-90"
     * email [string]: payer email, null when unknown. ex: "tony@starkindustries.com"
     * phone [string]: payer phone, null when unknown. ex: "+5511999999999"
     * tags [list of strings]: list of strings for tagging. ex: ["tony", "stark"]
     * address [map of strings]: payer address with the keys streetLine1, streetLine2, district, city, zipCode and stateCode
     * chargeCount [map of integers]: number of boletos of this customer. Keys: "pending" and "overdue". ex: {"pending": 2, "overdue": 1}
     */
    static ClassData data = new ClassData(BoletoCustomer.class, "BoletoCustomer");

    public String name;
    public String taxId;
    public String email;
    public String phone;
    public String[] tags;
    public Map<String, String> address;
    public Map<String, Integer> chargeCount;

    /**
     * BoletoCustomer object
     * <p>
     * Attributes (return-only):
     * @param id [string]: unique id returned when the customer is created. ex: "5656565656565656"
     * @param name [string]: payer full name. ex: "Anthony Edward Stark"
     * @param taxId [string]: payer tax ID (CPF or CNPJ). ex: "012.345.678-90"
     * @param email [string]: payer email, null when unknown. ex: "tony@starkindustries.com"
     * @param phone [string]: payer phone, null when unknown. ex: "+5511999999999"
     * @param tags [list of strings]: list of strings for tagging. ex: ["tony", "stark"]
     * @param address [map of strings]: payer address with the keys streetLine1, streetLine2, district, city, zipCode and stateCode
     * @param chargeCount [map of integers]: number of boletos of this customer. Keys: "pending" and "overdue". ex: {"pending": 2, "overdue": 1}
     */
    public BoletoCustomer(String id, String name, String taxId, String email, String phone, String[] tags, Map<String, String> address, Map<String, Integer> chargeCount) {
        super(id);
        this.name = name;
        this.taxId = taxId;
        this.email = email;
        this.phone = phone;
        this.tags = tags;
        this.address = address;
        this.chargeCount = chargeCount;
    }

    public BoletoCustomer() {
        super(null);
    }

    /**
     * Retrieve a specific BoletoCustomer
     * <p>
     * Receive a single BoletoCustomer object by passing its id
     * <p>
     * Parameters (required):
     * @param id [string]: object unique id. ex: "5656565656565656"
     * <p>
     * Return:
     * @return BoletoCustomer object with updated attributes
     * @throws Exception error in the request
     */
    public static BoletoCustomer get(String id) throws Exception {
        return BoletoCustomer.get(id, null);
    }

    /**
     * Retrieve a specific BoletoCustomer
     * <p>
     * Receive a single BoletoCustomer object by passing its id
     * <p>
     * Parameters (required):
     * @param id [string]: object unique id. ex: "5656565656565656"
     * <p>
     * Parameters (optional):
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return BoletoCustomer object with updated attributes
     * @throws Exception error in the request
     */
    public static BoletoCustomer get(String id, User user) throws Exception {
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(Rest.getRaw("boleto/customer/" + id, null, user).content(), JsonObject.class);
        return gson.fromJson(json.get("customer"), BoletoCustomer.class);
    }

    /**
     * Retrieve BoletoCustomers
     * <p>
     * Receive a generator of BoletoCustomer objects.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Parameters (optional):
     * @param params map of parameters
     * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
     * taxId [string, default null]: filter for the payer tax ID. ex: "012.345.678-90"
     * tags [list of strings, default null]: tags to filter retrieved objects. ex: ["tony", "stark"]
     * <p>
     * Return:
     * @return generator of BoletoCustomer objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<BoletoCustomer> query(Map<String, Object> params) throws Exception {
        return query(params, null);
    }

    /**
     * Retrieve BoletoCustomers
     * <p>
     * Receive a generator of BoletoCustomer objects.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Parameters (optional):
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of BoletoCustomer objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<BoletoCustomer> query(User user) throws Exception {
        return query(new HashMap<>(), user);
    }

    /**
     * Retrieve BoletoCustomers
     * <p>
     * Receive a generator of BoletoCustomer objects.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Return:
     * @return generator of BoletoCustomer objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<BoletoCustomer> query() throws Exception {
        return query(new HashMap<>(), null);
    }

    /**
     * Retrieve BoletoCustomers
     * <p>
     * Receive a generator of BoletoCustomer objects.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Parameters (optional):
     * @param params map of parameters
     * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
     * taxId [string, default null]: filter for the payer tax ID. ex: "012.345.678-90"
     * tags [list of strings, default null]: tags to filter retrieved objects. ex: ["tony", "stark"]
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of BoletoCustomer objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<BoletoCustomer> query(Map<String, Object> params, User user) throws Exception {
        Integer limit = (Integer) params.get("limit");
        return new Generator<BoletoCustomer>() {
            public void run() throws Exception {
                Map<String, Object> pageParams = new HashMap<>(params);
                do {
                    Page page = page(pageParams, user);
                    for (BoletoCustomer customer : page.customers) {
                        this.yield(customer);
                    }
                    pageParams.put("cursor", page.cursor);
                } while (limit == null && pageParams.get("cursor") != null);
            }
        };
    }

    public final static class Page {
        public List<BoletoCustomer> customers;
        public String cursor;

        public Page(List<BoletoCustomer> customers, String cursor) {
            this.customers = customers;
            this.cursor = cursor;
        }
    }

    /**
     * Retrieve paged BoletoCustomers
     * <p>
     * Receive a list of up to 100 BoletoCustomer objects and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters (optional):
     * @param params map of parameters
     * cursor [string, default null]: cursor returned on the previous page function call
     * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * taxId [string, default null]: filter for the payer tax ID. ex: "012.345.678-90"
     * tags [list of strings, default null]: tags to filter retrieved objects. ex: ["tony", "stark"]
     * <p>
     * Return:
     * @return BoletoCustomer.Page object:
     * BoletoCustomer.Page.customers: list of BoletoCustomer objects with updated attributes
     * BoletoCustomer.Page.cursor: cursor to retrieve the next page of BoletoCustomer objects
     * @throws Exception error in the request
     */
    public static Page page(Map<String, Object> params) throws Exception {
        return page(params, null);
    }

    /**
     * Retrieve paged BoletoCustomers
     * <p>
     * Receive a list of up to 100 BoletoCustomer objects and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters (optional):
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return BoletoCustomer.Page object:
     * BoletoCustomer.Page.customers: list of BoletoCustomer objects with updated attributes
     * BoletoCustomer.Page.cursor: cursor to retrieve the next page of BoletoCustomer objects
     * @throws Exception error in the request
     */
    public static Page page(User user) throws Exception {
        return page(new HashMap<>(), user);
    }

    /**
     * Retrieve paged BoletoCustomers
     * <p>
     * Receive a list of up to 100 BoletoCustomer objects and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Return:
     * @return BoletoCustomer.Page object:
     * BoletoCustomer.Page.customers: list of BoletoCustomer objects with updated attributes
     * BoletoCustomer.Page.cursor: cursor to retrieve the next page of BoletoCustomer objects
     * @throws Exception error in the request
     */
    public static Page page() throws Exception {
        return page(new HashMap<>(), null);
    }

    /**
     * Retrieve paged BoletoCustomers
     * <p>
     * Receive a list of up to 100 BoletoCustomer objects and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters (optional):
     * @param params map of parameters
     * cursor [string, default null]: cursor returned on the previous page function call
     * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * taxId [string, default null]: filter for the payer tax ID. ex: "012.345.678-90"
     * tags [list of strings, default null]: tags to filter retrieved objects. ex: ["tony", "stark"]
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return BoletoCustomer.Page object:
     * BoletoCustomer.Page.customers: list of BoletoCustomer objects with updated attributes
     * BoletoCustomer.Page.cursor: cursor to retrieve the next page of BoletoCustomer objects
     * @throws Exception error in the request
     */
    public static Page page(Map<String, Object> params, User user) throws Exception {
        // Rest.getPage can't be used: the path is "boleto/customer", not the "boleto-customer" derived from the class name
        Map<String, Object> query = new HashMap<>();
        query.put("cursor", params.get("cursor"));
        query.put("limit", params.get("limit"));
        query.put("taxId", params.get("taxId"));
        Object tags = params.get("tags");
        query.put("tags", tags instanceof String[] ? String.join(",", (String[]) tags) : tags);
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(Rest.getRaw("boleto/customer", query, user).content(), JsonObject.class);
        List<BoletoCustomer> customers = new ArrayList<>();
        JsonArray customersJson = json.get("customers").getAsJsonArray();
        for (JsonElement customerJson : customersJson) {
            customers.add(gson.fromJson(customerJson, BoletoCustomer.class));
        }
        JsonElement cursorJson = json.get("cursor");
        return new Page(customers, cursorJson == null || cursorJson.isJsonNull() ? null : cursorJson.getAsString());
    }
}
