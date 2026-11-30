package com.starkbank;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.starkbank.utils.Api;
import com.starkbank.utils.Generator;
import com.starkbank.utils.Resource;
import com.starkbank.utils.Response;
import com.starkbank.utils.Rest;
import com.starkcore.utils.GsonEvent;
import com.starkcore.utils.SubResource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FixedInvestment extends Resource {
    /**
     * FixedInvestment object
     * <p>
     * A FixedInvestment applies your account balance in a digital fixed income product indexed to the CDI.
     * When you initialize a FixedInvestment, the entity will not be automatically
     * created in the Stark Bank API. The "create" function sends the objects
     * to the Stark Bank API and returns the list of created objects.
     * Investments can be created at any time, but they only start to yield on the same day when created
     * on a business day from 10 AM to 5 PM, Brasilia time (GMT-3). Investments created outside this window
     * start to yield on the next business day. The minimum amount to be invested is 100000 (= R$ 1,000.00),
     * and a partial withdrawal must leave at least 100000 (= R$ 1,000.00) in the investment.
     * <p>
     * Parameters (required):
     * amount [long]: amount available in the investment in cents. It changes with the yield, the taxes and every withdrawal. ex: 101360 (= R$ 1,013.60)
     * type [string]: investment type. Options: "deposit" (uses the account balance)
     * <p>
     * Parameters (optional):
     * due [string, default null]: due datetime of the investment. If not informed, it is set by Stark Bank. ex: "2027-11-13 09:30:00.000000+00:00"
     * tags [list of strings, default null]: list of strings for reference when searching for investments. ex: ["reserve", "monthly"]
     * <p>
     * Attributes (return-only):
     * id [string]: unique id returned when the FixedInvestment is created. ex: "5656565656565656"
     * nominalAmount [long]: amount originally invested in cents. It does not change after withdrawals. ex: 100000 (= R$ 1,000.00)
     * yieldAmount [long]: gross yield of the investment in cents. ex: 1754 (= R$ 17.54)
     * tax [long]: total amount of taxes in cents, the sum of the amounts in taxes. ex: 394 (= R$ 3.94)
     * taxes [list of FixedInvestment.Tax]: list of taxes with type and amount. ex: [Tax(type="ir", amount=394)]
     * startDate [string]: date the investment starts to yield. ex: "2025-02-13"
     * interest [double]: percentage of the index paid by the investment. ex: 100 (= 100% of the CDI)
     * interestType [string]: index the investment yields over. ex: "cdi"
     * status [string]: current FixedInvestment status. ex: "processing", "active", "failed" or "voided"
     * transactions [list of maps]: ledger transactions linked to the investment. The first one is the deposit into the investment, and each following one is a withdrawal. ex: [{"id": "5656565656565656"}]
     * created [string]: creation datetime for the FixedInvestment. ex: "2020-03-10 10:30:00.000000+00:00"
     * updated [string]: latest update datetime for the FixedInvestment. ex: "2020-03-10 10:30:00.000000+00:00"
     */
    static ClassData data = new ClassData(FixedInvestment.class, "FixedInvestment");

    public Long amount;
    public String type;
    public String due;
    public String[] tags;
    public Long nominalAmount;
    public Long yieldAmount;
    public Long tax;
    public List<Tax> taxes;
    public String startDate;
    public Double interest;
    public String interestType;
    public String status;
    public List<Map<String, String>> transactions;
    public String created;
    public String updated;

    /**
     * FixedInvestment object
     * <p>
     * A FixedInvestment applies your account balance in a digital fixed income product indexed to the CDI.
     * When you initialize a FixedInvestment, the entity will not be automatically
     * created in the Stark Bank API. The "create" function sends the objects
     * to the Stark Bank API and returns the list of created objects.
     * <p>
     * Parameters (required):
     * @param amount [long]: amount in cents to be invested. The minimum is 100000 (= R$ 1,000.00). ex: 100000
     * @param type [string]: investment type. Options: "deposit" (uses the account balance)
     * <p>
     * Parameters (optional):
     * @param due [string, default null]: due datetime of the investment. If not informed, it is set by Stark Bank. ex: "2027-11-13 09:30:00.000000+00:00"
     * @param tags [list of strings, default null]: list of strings for reference when searching for investments. ex: ["reserve", "monthly"]
     */
    public FixedInvestment(Long amount, String type, String due, String[] tags) {
        super(null);
        this.amount = amount;
        this.type = type;
        this.due = due;
        this.tags = tags;
    }

    /**
     * FixedInvestment object
     * <p>
     * A FixedInvestment applies your account balance in a digital fixed income product indexed to the CDI.
     * When you initialize a FixedInvestment, the entity will not be automatically
     * created in the Stark Bank API. The "create" function sends the objects
     * to the Stark Bank API and returns the list of created objects.
     * <p>
     * Parameters:
     * @param amount [long]: amount available in the investment in cents. ex: 101360 (= R$ 1,013.60)
     * @param type [string]: investment type. Options: "deposit" (uses the account balance)
     * @param due [string]: due datetime of the investment. ex: "2027-11-13 09:30:00.000000+00:00"
     * @param tags [list of strings]: list of strings for reference when searching for investments. ex: ["reserve", "monthly"]
     * @param id [string]: unique id returned when the FixedInvestment is created. ex: "5656565656565656"
     * @param nominalAmount [long]: amount originally invested in cents. ex: 100000 (= R$ 1,000.00)
     * @param yieldAmount [long]: gross yield of the investment in cents. ex: 1754 (= R$ 17.54)
     * @param tax [long]: total amount of taxes in cents. ex: 394 (= R$ 3.94)
     * @param taxes [list of FixedInvestment.Tax]: list of taxes with type and amount. ex: [Tax(type="ir", amount=394)]
     * @param startDate [string]: date the investment starts to yield. ex: "2025-02-13"
     * @param interest [double]: percentage of the index paid by the investment. ex: 100 (= 100% of the CDI)
     * @param interestType [string]: index the investment yields over. ex: "cdi"
     * @param status [string]: current FixedInvestment status. ex: "processing", "active", "failed" or "voided"
     * @param transactions [list of maps]: ledger transactions linked to the investment. ex: [{"id": "5656565656565656"}]
     * @param created [string]: creation datetime for the FixedInvestment. ex: "2020-03-10 10:30:00.000000+00:00"
     * @param updated [string]: latest update datetime for the FixedInvestment. ex: "2020-03-10 10:30:00.000000+00:00"
     */
    public FixedInvestment(Long amount, String type, String due, String[] tags, String id, Long nominalAmount,
                           Long yieldAmount, Long tax, List<Tax> taxes, String startDate, Double interest,
                           String interestType, String status, List<Map<String, String>> transactions, String created, String updated) {
        super(id);
        this.amount = amount;
        this.type = type;
        this.due = due;
        this.tags = tags;
        this.nominalAmount = nominalAmount;
        this.yieldAmount = yieldAmount;
        this.tax = tax;
        this.taxes = taxes;
        this.startDate = startDate;
        this.interest = interest;
        this.interestType = interestType;
        this.status = status;
        this.transactions = transactions;
        this.created = created;
        this.updated = updated;
    }

    /**
     * FixedInvestment object
     * <p>
     * A FixedInvestment applies your account balance in a digital fixed income product indexed to the CDI.
     * When you initialize a FixedInvestment, the entity will not be automatically
     * created in the Stark Bank API. The "create" function sends the objects
     * to the Stark Bank API and returns the list of created objects.
     * <p>
     * Parameters:
     * @param data map of parameters for the creation of the FixedInvestment
     * Parameters (required):
     * amount [long]: amount in cents to be invested. The minimum is 100000 (= R$ 1,000.00). ex: 100000
     * type [string]: investment type. Options: "deposit" (uses the account balance)
     * <p>
     * Parameters (optional):
     * due [string, default null]: due datetime of the investment. If not informed, it is set by Stark Bank. ex: "2027-11-13 09:30:00.000000+00:00"
     * tags [list of strings, default null]: list of strings for reference when searching for investments. ex: ["reserve", "monthly"]
     * @throws Exception unknown parameters in data
     */
    public FixedInvestment(Map<String, Object> data) throws Exception {
        super(null);
        HashMap<String, Object> dataCopy = new HashMap<>(data);

        this.amount = ((Number) dataCopy.remove("amount")).longValue();
        this.type = (String) dataCopy.remove("type");
        this.due = (String) dataCopy.remove("due");
        this.tags = (String[]) dataCopy.remove("tags");

        if (!dataCopy.isEmpty()) {
            throw new Exception("Unknown parameters used in constructor: [" + String.join(", ", dataCopy.keySet()) + "]");
        }
    }

    public FixedInvestment() {
        super(null);
    }

    /**
     * Create FixedInvestments
     * <p>
     * Send a list of FixedInvestment objects for creation in the Stark Bank API
     * <p>
     * Parameters:
     * @param investments [list of FixedInvestment objects or HashMaps]: list of FixedInvestment objects to be created in the API
     * <p>
     * Return:
     * @return list of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    public static List<FixedInvestment> create(List<?> investments) throws Exception {
        return FixedInvestment.create(investments, null);
    }

    /**
     * Create FixedInvestments
     * <p>
     * Send a list of FixedInvestment objects for creation in the Stark Bank API
     * <p>
     * Parameters:
     * @param investments [list of FixedInvestment objects or HashMaps]: list of FixedInvestment objects to be created in the API
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return list of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    @SuppressWarnings("unchecked")
    public static List<FixedInvestment> create(List<?> investments, User user) throws Exception {
        List<FixedInvestment> investmentList = new ArrayList<>();
        for (Object investment : investments) {
            if (investment instanceof Map) {
                investmentList.add(new FixedInvestment((Map<String, Object>) investment));
                continue;
            }
            if (investment instanceof FixedInvestment) {
                investmentList.add((FixedInvestment) investment);
                continue;
            }
            throw new Exception("Unknown type \"" + investment.getClass() + "\", use FixedInvestment or HashMap");
        }
        return Rest.post(data, investmentList, user);
    }

    /**
     * Retrieve a specific FixedInvestment
     * <p>
     * Receive a single FixedInvestment object previously created in the Stark Bank API by its id
     * <p>
     * Parameters:
     * @param id [string]: object unique id. ex: "5656565656565656"
     * <p>
     * Return:
     * @return FixedInvestment object with updated attributes
     * @throws Exception error in the request
     */
    public static FixedInvestment get(String id) throws Exception {
        return FixedInvestment.get(id, null);
    }

    /**
     * Retrieve a specific FixedInvestment
     * <p>
     * Receive a single FixedInvestment object previously created in the Stark Bank API by its id
     * <p>
     * Parameters:
     * @param id [string]: object unique id. ex: "5656565656565656"
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return FixedInvestment object with updated attributes
     * @throws Exception error in the request
     */
    public static FixedInvestment get(String id, User user) throws Exception {
        return Rest.getId(data, id, user);
    }

    /**
     * Retrieve FixedInvestments
     * <p>
     * Receive a generator of FixedInvestment objects previously created in the Stark Bank API.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Parameters:
     * @param params map of parameters
     * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
     * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
     * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
     * status [list of strings, default null]: filter for status of retrieved objects. ex: ["active", "voided"]
     * sort [string, default "-created"]: sort order considered in response. Valid options are "created" or "-created".
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<FixedInvestment> query(Map<String, Object> params, User user) throws Exception {
        return Rest.getStream(data, params, user);
    }

    /**
     * Retrieve FixedInvestments
     * <p>
     * Receive a generator of FixedInvestment objects previously created in the Stark Bank API.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Parameters:
     * @param params map of parameters
     * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
     * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
     * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
     * status [list of strings, default null]: filter for status of retrieved objects. ex: ["active", "voided"]
     * sort [string, default "-created"]: sort order considered in response. Valid options are "created" or "-created".
     * <p>
     * Return:
     * @return generator of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<FixedInvestment> query(Map<String, Object> params) throws Exception {
        return Rest.getStream(data, params, null);
    }

    /**
     * Retrieve FixedInvestments
     * <p>
     * Receive a generator of FixedInvestment objects previously created in the Stark Bank API.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Parameters:
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<FixedInvestment> query(User user) throws Exception {
        return Rest.getStream(data, new HashMap<>(), user);
    }

    /**
     * Retrieve FixedInvestments
     * <p>
     * Receive a generator of FixedInvestment objects previously created in the Stark Bank API.
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * <p>
     * Return:
     * @return generator of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<FixedInvestment> query() throws Exception {
        return Rest.getStream(data, new HashMap<>(), null);
    }

    public final static class Page {
        public List<FixedInvestment> investments;
        public String cursor;

        public Page(List<FixedInvestment> investments, String cursor) {
            this.investments = investments;
            this.cursor = cursor;
        }
    }

    /**
     * Retrieve paged FixedInvestments
     * <p>
     * Receive a list of up to 100 FixedInvestment objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters:
     * @param params parameters of the query
     * cursor [string, default null]: cursor returned on the previous page function call
     * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
     * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
     * status [list of strings, default null]: filter for status of retrieved objects. ex: ["active", "voided"]
     * sort [string, default "-created"]: sort order considered in response. Valid options are "created" or "-created".
     * <p>
     * Return:
     * @return FixedInvestment.Page object:
     * FixedInvestment.Page.investments: list of FixedInvestment objects with updated attributes
     * FixedInvestment.Page.cursor: cursor to retrieve the next page of FixedInvestment objects
     * @throws Exception error in the request
     */
    public static Page page(Map<String, Object> params) throws Exception {
        return page(params, null);
    }

    /**
     * Retrieve paged FixedInvestments
     * <p>
     * Receive a list of up to 100 FixedInvestment objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters:
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return FixedInvestment.Page object:
     * FixedInvestment.Page.investments: list of FixedInvestment objects with updated attributes
     * FixedInvestment.Page.cursor: cursor to retrieve the next page of FixedInvestment objects
     * @throws Exception error in the request
     */
    public static Page page(User user) throws Exception {
        return page(new HashMap<>(), user);
    }

    /**
     * Retrieve paged FixedInvestments
     * <p>
     * Receive a list of up to 100 FixedInvestment objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Return:
     * @return FixedInvestment.Page object:
     * FixedInvestment.Page.investments: list of FixedInvestment objects with updated attributes
     * FixedInvestment.Page.cursor: cursor to retrieve the next page of FixedInvestment objects
     * @throws Exception error in the request
     */
    public static Page page() throws Exception {
        return page(new HashMap<>(), null);
    }

    /**
     * Retrieve paged FixedInvestments
     * <p>
     * Receive a list of up to 100 FixedInvestment objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * <p>
     * Parameters:
     * @param params parameters of the query
     * cursor [string, default null]: cursor returned on the previous page function call
     * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
     * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
     * status [list of strings, default null]: filter for status of retrieved objects. ex: ["active", "voided"]
     * sort [string, default "-created"]: sort order considered in response. Valid options are "created" or "-created".
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return FixedInvestment.Page object:
     * FixedInvestment.Page.investments: list of FixedInvestment objects with updated attributes
     * FixedInvestment.Page.cursor: cursor to retrieve the next page of FixedInvestment objects
     * @throws Exception error in the request
     */
    public static Page page(Map<String, Object> params, User user) throws Exception {
        com.starkcore.utils.Page page = Rest.getPage(data, params, user);
        List<FixedInvestment> investments = new ArrayList<>();
        for (SubResource investment : page.entities) {
            investments.add((FixedInvestment) investment);
        }
        return new Page(investments, page.cursor);
    }

    /**
     * Withdraw from FixedInvestments
     * <p>
     * Withdraw from one or more FixedInvestments by setting the amount that remains in each of them.
     * The difference is withdrawn. The investment stays active while the withdrawal is processed,
     * and a full withdrawal makes it voided.
     * <p>
     * Parameters:
     * @param investments [list of maps]: list of withdrawals, each with the investment "id" and the "amount" in cents that remains in it. Send 0 to withdraw everything. For a partial withdrawal, at least 100000 (= R$ 1,000.00) must remain. ex: [{"id": "5656565656565656", "amount": 500000}]
     * <p>
     * Return:
     * @return list of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    public static List<FixedInvestment> patch(List<Map<String, Object>> investments) throws Exception {
        return FixedInvestment.patch(investments, null);
    }

    /**
     * Withdraw from FixedInvestments
     * <p>
     * Withdraw from one or more FixedInvestments by setting the amount that remains in each of them.
     * The difference is withdrawn. The investment stays active while the withdrawal is processed,
     * and a full withdrawal makes it voided.
     * <p>
     * Parameters:
     * @param investments [list of maps]: list of withdrawals, each with the investment "id" and the "amount" in cents that remains in it. Send 0 to withdraw everything. For a partial withdrawal, at least 100000 (= R$ 1,000.00) must remain. ex: [{"id": "5656565656565656", "amount": 500000}]
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return list of FixedInvestment objects with updated attributes
     * @throws Exception error in the request
     */
    public static List<FixedInvestment> patch(List<Map<String, Object>> investments, User user) throws Exception {
        List<Map<String, Object>> withdrawals = new ArrayList<>();
        for (Map<String, Object> investment : investments) {
            // double-brace maps are anonymous subclasses, which Gson serializes as null
            withdrawals.add(new LinkedHashMap<>(investment));
        }
        return Rest.patchMulti(data, withdrawals, user);
    }

    /**
     * Retrieve the FixedInvestment position
     * <p>
     * Receive the consolidated position of your FixedInvestments between two dates
     * <p>
     * Parameters:
     * @param params map of parameters
     * after [string]: start date of the position. Required. ex: "2026-11-26"
     * before [string]: end date of the position. Required. ex: "2027-11-26"
     * <p>
     * Return:
     * @return FixedInvestment.Position object with the consolidated amounts of the period
     * @throws Exception error in the request, or after/before missing
     */
    public static Position position(Map<String, Object> params) throws Exception {
        return FixedInvestment.position(params, null);
    }

    /**
     * Retrieve the FixedInvestment position
     * <p>
     * Receive the consolidated position of your FixedInvestments between two dates
     * <p>
     * Parameters:
     * @param params map of parameters
     * after [string]: start date of the position. Required. ex: "2026-11-26"
     * before [string]: end date of the position. Required. ex: "2027-11-26"
     * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return FixedInvestment.Position object with the consolidated amounts of the period
     * @throws Exception error in the request, or after/before missing
     */
    public static Position position(Map<String, Object> params, User user) throws Exception {
        if (params == null || params.get("after") == null || params.get("before") == null) {
            throw new Exception("after and before are required to retrieve the FixedInvestment position");
        }
        Map<String, Object> query = new HashMap<>();
        query.put("after", params.get("after"));
        query.put("before", params.get("before"));

        Gson gson = GsonEvent.getInstance();
        Response response = Rest.getRaw(Api.endpoint(data) + "/position", query, user);
        JsonObject raw = gson.fromJson(response.content(), JsonObject.class);
        return gson.fromJson(raw.get("response").getAsJsonObject(), Position.class);
    }

    /**
     * FixedInvestment.Tax object
     * <p>
     * A tax charged over a FixedInvestment, as listed in its taxes
     * <p>
     * Attributes (return-only):
     * @param type [string]: tax type. ex: "ir"
     * @param amount [long]: tax amount in cents. ex: 394 (= R$ 3.94)
     */
    public final static class Tax extends SubResource {
        public String type;
        public Long amount;

        public Tax(String type, Long amount) {
            this.type = type;
            this.amount = amount;
        }

        public Tax() {
        }
    }

    /**
     * FixedInvestment.Position object
     * <p>
     * The FixedInvestment.Position object displays the consolidated position of your
     * FixedInvestments between two dates. It is returned by FixedInvestment.position().
     * <p>
     * Attributes (return-only):
     * @param initialNominalAmount [long]: nominal amount invested at the start date, in cents. ex: 161265163 (= R$ 1,612,651.63)
     * @param depositedAmount [long]: amount deposited into investments in the period, in cents. ex: 1900000 (= R$ 19,000.00)
     * @param withdrawnAmount [long]: amount withdrawn from investments in the period, in cents. ex: 417054 (= R$ 4,170.54)
     * @param yieldAmount [long]: gross yield in the period, in cents. ex: 81894 (= R$ 818.94)
     * @param finalNominalAmount [long]: nominal amount invested at the end date, in cents. ex: 162829295 (= R$ 1,628,292.95)
     * @param irPreview [long]: preview of the income tax (IR) due, in cents. ex: 1256365 (= R$ 12,563.65)
     * @param regressiveAndFeePreview [long]: preview of the regressive tax and fees due, in cents. ex: 3824 (= R$ 38.24)
     */
    public final static class Position extends SubResource {
        public Long initialNominalAmount;
        public Long depositedAmount;
        public Long withdrawnAmount;
        public Long yieldAmount;
        public Long finalNominalAmount;
        public Long irPreview;
        public Long regressiveAndFeePreview;

        public Position(Long initialNominalAmount, Long depositedAmount, Long withdrawnAmount, Long yieldAmount,
                        Long finalNominalAmount, Long irPreview, Long regressiveAndFeePreview) {
            this.initialNominalAmount = initialNominalAmount;
            this.depositedAmount = depositedAmount;
            this.withdrawnAmount = withdrawnAmount;
            this.yieldAmount = yieldAmount;
            this.finalNominalAmount = finalNominalAmount;
            this.irPreview = irPreview;
            this.regressiveAndFeePreview = regressiveAndFeePreview;
        }

        public Position() {
        }
    }

    public final static class Log extends Resource {
        static ClassData data = new ClassData(Log.class, "FixedInvestmentLog");

        public FixedInvestment investment;
        public String type;
        public String description;
        public String[] errors;
        public List<Tax> taxes;
        public String transactionId;
        public Long transactionAmount;
        public Long withdrawnInvestedAmount;
        public Long yieldAmount;
        public String created;

        /**
         * FixedInvestment Log object
         * <p>
         * Every time a FixedInvestment entity is modified, a corresponding FixedInvestment Log
         * is generated for the entity. This log is never generated by the
         * user, but it can be retrieved to check additional information
         * on the FixedInvestment.
         * In withdrawal logs: transactionAmount = withdrawnInvestedAmount + yieldAmount - taxes.
         * <p>
         * Attributes (return-only):
         * @param id [string]: unique id returned when the log is created. ex: "5656565656565656"
         * @param investment [FixedInvestment]: FixedInvestment entity to which the log refers to, as it was at that point.
         * @param type [string]: type of the FixedInvestment event which triggered the log creation. ex: "withdrawing" or "withdrawn"
         * @param description [string]: human readable description of what happened. ex: "Withdraw confirmed in the amount of R$ 2.095,20."
         * @param errors [list of strings]: list of errors linked to this FixedInvestment event
         * @param taxes [list of FixedInvestment.Tax]: taxes charged in this step, with type and amount. ex: [Tax(type="ir", amount=810)]
         * @param transactionId [string]: ledger transaction id tied to this step. ex: "4630817543012352"
         * @param transactionAmount [long]: amount of the ledger transaction tied to this step, in cents. ex: 209520 (= R$ 2,095.20)
         * @param withdrawnInvestedAmount [long]: invested amount withdrawn in this step, in cents. ex: 206700 (= R$ 2,067.00)
         * @param yieldAmount [long]: yield withdrawn in this step, in cents. ex: 3630 (= R$ 36.30)
         * @param created [string]: creation datetime for the log. ex: "2020-03-10 10:30:00.000000+00:00"
         */
        public Log(String id, FixedInvestment investment, String type, String description, String[] errors,
                   List<Tax> taxes, String transactionId, Long transactionAmount, Long withdrawnInvestedAmount,
                   Long yieldAmount, String created) {
            super(id);
            this.investment = investment;
            this.type = type;
            this.description = description;
            this.errors = errors;
            this.taxes = taxes;
            this.transactionId = transactionId;
            this.transactionAmount = transactionAmount;
            this.withdrawnInvestedAmount = withdrawnInvestedAmount;
            this.yieldAmount = yieldAmount;
            this.created = created;
        }

        public Log() {
            super(null);
        }

        /**
         * Retrieve a specific FixedInvestment Log
         * <p>
         * Receive a single FixedInvestment Log object previously created by the Stark Bank API by its id
         * <p>
         * Parameters:
         * @param id [string]: object unique id. ex: "5656565656565656"
         * <p>
         * Return:
         * @return FixedInvestment Log object with updated attributes
         * @throws Exception error in the request
         */
        public static Log get(String id) throws Exception {
            return Log.get(id, null);
        }

        /**
         * Retrieve a specific FixedInvestment Log
         * <p>
         * Receive a single FixedInvestment Log object previously created by the Stark Bank API by its id
         * <p>
         * Parameters:
         * @param id [string]: object unique id. ex: "5656565656565656"
         * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
         * <p>
         * Return:
         * @return FixedInvestment Log object with updated attributes
         * @throws Exception error in the request
         */
        public static Log get(String id, User user) throws Exception {
            return Rest.getId(data, id, user);
        }

        /**
         * Retrieve FixedInvestment Logs
         * <p>
         * Receive a generator of FixedInvestment.Log objects previously created in the Stark Bank API.
         * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
         * <p>
         * Parameters:
         * @param params map of parameters
         * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
         * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
         * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
         * investmentIds [list of strings, default null]: list of FixedInvestment ids to filter logs. ex: ["5656565656565656", "4545454545454545"]
         * <p>
         * Return:
         * @return generator of FixedInvestment Log objects with updated attributes
         * @throws Exception error in the request
         */
        public static Generator<Log> query(Map<String, Object> params) throws Exception {
            return Log.query(params, null);
        }

        /**
         * Retrieve FixedInvestment Logs
         * <p>
         * Receive a generator of FixedInvestment.Log objects previously created in the Stark Bank API.
         * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
         * <p>
         * Parameters:
         * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
         * <p>
         * Return:
         * @return generator of FixedInvestment Log objects with updated attributes
         * @throws Exception error in the request
         */
        public static Generator<Log> query(User user) throws Exception {
            return Log.query(new HashMap<>(), user);
        }

        /**
         * Retrieve FixedInvestment Logs
         * <p>
         * Receive a generator of FixedInvestment.Log objects previously created in the Stark Bank API.
         * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
         * <p>
         * Return:
         * @return generator of FixedInvestment Log objects with updated attributes
         * @throws Exception error in the request
         */
        public static Generator<Log> query() throws Exception {
            return Log.query(new HashMap<>(), null);
        }

        /**
         * Retrieve FixedInvestment Logs
         * <p>
         * Receive a generator of FixedInvestment.Log objects previously created in the Stark Bank API.
         * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
         * <p>
         * Parameters:
         * @param params map of parameters
         * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
         * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
         * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
         * investmentIds [list of strings, default null]: list of FixedInvestment ids to filter logs. ex: ["5656565656565656", "4545454545454545"]
         * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
         * <p>
         * Return:
         * @return generator of FixedInvestment Log objects with updated attributes
         * @throws Exception error in the request
         */
        public static Generator<Log> query(Map<String, Object> params, User user) throws Exception {
            return Rest.getStream(data, params, user);
        }

        public final static class Page {
            public List<Log> logs;
            public String cursor;

            public Page(List<Log> logs, String cursor) {
                this.logs = logs;
                this.cursor = cursor;
            }
        }

        /**
         * Retrieve paged FixedInvestment.Logs
         * <p>
         * Receive a list of up to 100 FixedInvestment.Log objects previously created in the Stark Bank API and the cursor to the next page.
         * Use this function instead of query if you want to manually page your requests.
         * <p>
         * Parameters:
         * @param params parameters of the query
         * cursor [string, default null]: cursor returned on the previous page function call
         * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
         * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
         * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
         * investmentIds [list of strings, default null]: list of FixedInvestment ids to filter logs. ex: ["5656565656565656", "4545454545454545"]
         * <p>
         * Return:
         * @return FixedInvestment.Log.Page object:
         * FixedInvestment.Log.Page.logs: list of FixedInvestment.Log objects with updated attributes
         * FixedInvestment.Log.Page.cursor: cursor to retrieve the next page of FixedInvestment.Log objects
         * @throws Exception error in the request
         */
        public static Log.Page page(Map<String, Object> params) throws Exception {
            return Log.page(params, null);
        }

        /**
         * Retrieve paged FixedInvestment.Logs
         * <p>
         * Receive a list of up to 100 FixedInvestment.Log objects previously created in the Stark Bank API and the cursor to the next page.
         * Use this function instead of query if you want to manually page your requests.
         * <p>
         * Parameters:
         * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
         * <p>
         * Return:
         * @return FixedInvestment.Log.Page object:
         * FixedInvestment.Log.Page.logs: list of FixedInvestment.Log objects with updated attributes
         * FixedInvestment.Log.Page.cursor: cursor to retrieve the next page of FixedInvestment.Log objects
         * @throws Exception error in the request
         */
        public static Log.Page page(User user) throws Exception {
            return Log.page(new HashMap<>(), user);
        }

        /**
         * Retrieve paged FixedInvestment.Logs
         * <p>
         * Receive a list of up to 100 FixedInvestment.Log objects previously created in the Stark Bank API and the cursor to the next page.
         * Use this function instead of query if you want to manually page your requests.
         * <p>
         * Return:
         * @return FixedInvestment.Log.Page object:
         * FixedInvestment.Log.Page.logs: list of FixedInvestment.Log objects with updated attributes
         * FixedInvestment.Log.Page.cursor: cursor to retrieve the next page of FixedInvestment.Log objects
         * @throws Exception error in the request
         */
        public static Log.Page page() throws Exception {
            return Log.page(new HashMap<>(), null);
        }

        /**
         * Retrieve paged FixedInvestment.Logs
         * <p>
         * Receive a list of up to 100 FixedInvestment.Log objects previously created in the Stark Bank API and the cursor to the next page.
         * Use this function instead of query if you want to manually page your requests.
         * <p>
         * Parameters:
         * @param params parameters of the query
         * cursor [string, default null]: cursor returned on the previous page function call
         * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
         * after [string, default null]: date filter for objects created only after specified date. ex: "2020-03-10"
         * before [string, default null]: date filter for objects created only before specified date. ex: "2020-03-10"
         * investmentIds [list of strings, default null]: list of FixedInvestment ids to filter logs. ex: ["5656565656565656", "4545454545454545"]
         * @param user [Organization/Project object]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
         * <p>
         * Return:
         * @return FixedInvestment.Log.Page object:
         * FixedInvestment.Log.Page.logs: list of FixedInvestment.Log objects with updated attributes
         * FixedInvestment.Log.Page.cursor: cursor to retrieve the next page of FixedInvestment.Log objects
         * @throws Exception error in the request
         */
        public static Log.Page page(Map<String, Object> params, User user) throws Exception {
            com.starkcore.utils.Page page = Rest.getPage(data, params, user);
            List<Log> logs = new ArrayList<>();
            for (SubResource log : page.entities) {
                logs.add((Log) log);
            }
            return new Log.Page(logs, page.cursor);
        }
    }
}
