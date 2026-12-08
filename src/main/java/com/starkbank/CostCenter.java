package com.starkbank;

import com.starkbank.utils.Generator;
import com.starkbank.utils.Resource;
import com.starkbank.utils.Rest;
import com.starkcore.utils.SubResource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public final class CostCenter extends Resource {
    /**
     * CostCenter object
     * <p>
     * CostCenters group the PaymentRequests of your Workspace. Each cost center defines who can view and create
     * requests in it, the approval rules every request must satisfy before it is paid, and an optional policy
     * restricting which payment types and receivers are allowed.
     * Approving, denying and scheduling payment requests is done exclusively in the Web Banking, so every payment
     * goes through a manual check before it is sent.
     * <p>
     * Parameters (required):
     * name [string]: cost center name, unique in the Workspace. Must start with "#" and have only lowercase letters and numbers, with words separated by "-" or "_". ex: "#marketing"
     * users [list of CostCenter.User objects or HashMaps]: entities with access to the cost center and their permissions. ex: [new CostCenter.User("5656565656565656", "member", Arrays.asList("view", "request"), null, null, null, null)]
     * rules [list of CostCenter.Rule objects or HashMaps]: approval rules. At least one rule must have amountTrigger=1. ex: [new CostCenter.Rule("Default", 1L, 1, Arrays.asList(new CostCenter.Eligible("5656565656565656", "member", null, null, null, null)))]
     * selfApproval [boolean]: whether the entity that created a payment request can also approve it. When false, make sure each rule has enough other eligibles. ex: false
     * <p>
     * Parameters (optional):
     * policy [CostCenter.Policy object or HashMap, default null]: restrictions on the payment types and receivers allowed in the cost center. ex: new CostCenter.Policy(Arrays.asList("transfer"), null, null, null)
     * <p>
     * Attributes (return-only):
     * id [string]: unique id returned when the cost center is created. ex: "5656565656565656"
     * emailBoxes [list of HashMaps]: email boxes bound to the cost center. Only returned when "emailBoxes" is passed in the expand parameter, and on create and update responses.
     * badgeCount [integer]: number of payment requests in the cost center awaiting an action from the user making the call. ex: 0
     * created [string]: creation datetime for the cost center. ex: "2020-03-10 10:30:00.000000+00:00"
     * updated [string]: latest update datetime for the cost center. ex: "2020-03-10 10:30:00.000000+00:00"
     */
    static ClassData data = new ClassData(CostCenter.class, "CostCenter");

    public String name;
    public List<User> users;
    public List<Rule> rules;
    public Boolean selfApproval;
    public Policy policy;
    public List<Map<String, Object>> emailBoxes;
    public Integer badgeCount;
    public String created;
    public String updated;

    /**
     * CostCenter object
     * <p>
     * CostCenters group the PaymentRequests of your Workspace.
     * <p>
     * Parameters (required):
     * @param name [string]: cost center name, unique in the Workspace. Must start with "#" and have only lowercase letters and numbers, with words separated by "-" or "_". ex: "#marketing"
     * @param users [list of CostCenter.User objects]: entities with access to the cost center and their permissions.
     * @param rules [list of CostCenter.Rule objects]: approval rules. At least one rule must have amountTrigger=1.
     * @param selfApproval [boolean]: whether the entity that created a payment request can also approve it. When false, make sure each rule has enough other eligibles. ex: false
     * <p>
     * Parameters (optional):
     * @param policy [CostCenter.Policy object, default null]: restrictions on the payment types and receivers allowed in the cost center.
     * <p>
     * Attributes (return-only):
     * @param id [string]: unique id returned when the cost center is created. ex: "5656565656565656"
     * @param emailBoxes [list of HashMaps]: email boxes bound to the cost center. Only returned when "emailBoxes" is passed in the expand parameter, and on create and update responses.
     * @param badgeCount [integer]: number of payment requests in the cost center awaiting an action from the user making the call. ex: 0
     * @param created [string]: creation datetime for the cost center. ex: "2020-03-10 10:30:00.000000+00:00"
     * @param updated [string]: latest update datetime for the cost center. ex: "2020-03-10 10:30:00.000000+00:00"
     */
    public CostCenter(String name, List<User> users, List<Rule> rules, Boolean selfApproval, Policy policy, String id,
                      List<Map<String, Object>> emailBoxes, Integer badgeCount, String created, String updated) {
        super(id);
        this.name = name;
        this.users = users;
        this.rules = rules;
        this.selfApproval = selfApproval;
        this.policy = policy;
        this.emailBoxes = emailBoxes;
        this.badgeCount = badgeCount;
        this.created = created;
        this.updated = updated;
    }

    /**
     * CostCenter object
     * <p>
     * CostCenters group the PaymentRequests of your Workspace.
     * <p>
     * Parameters:
     * @param data map of properties for the creation of the CostCenter
     * Parameters (required):
     * name [string]: cost center name, unique in the Workspace. Must start with "#" and have only lowercase letters and numbers, with words separated by "-" or "_". ex: "#marketing"
     * users [list of CostCenter.User objects or HashMaps]: entities with access to the cost center and their permissions.
     * rules [list of CostCenter.Rule objects or HashMaps]: approval rules. At least one rule must have amountTrigger=1.
     * selfApproval [boolean]: whether the entity that created a payment request can also approve it. When false, make sure each rule has enough other eligibles. ex: false
     * <p>
     * Parameters (optional):
     * policy [CostCenter.Policy object or HashMap, default null]: restrictions on the payment types and receivers allowed in the cost center.
     * @throws Exception error in the constructor
     */
    @SuppressWarnings("unchecked")
    public CostCenter(Map<String, Object> data) throws Exception {
        super(null);
        HashMap<String, Object> dataCopy = new HashMap<>(data);

        this.name = (String) dataCopy.remove("name");
        this.users = parseUsers((List<Object>) dataCopy.remove("users"));
        this.rules = parseRules((List<Object>) dataCopy.remove("rules"));
        this.selfApproval = (Boolean) dataCopy.remove("selfApproval");
        this.policy = Policy.parse(dataCopy.remove("policy"));
        this.emailBoxes = null;
        this.badgeCount = null;
        this.created = null;
        this.updated = null;

        if (!dataCopy.isEmpty()) {
            throw new Exception("Unknown parameters used in constructor: [" + String.join(", ", dataCopy.keySet()) + "]");
        }
    }

    public CostCenter() {
        super(null);
    }

    /**
     * Create CostCenter
     * <p>
     * Send a single CostCenter for creation in the Stark Bank API
     * <p>
     * Parameters:
     * @param costCenterData parameters for the creation of the cost center
     * name [string]: cost center name, unique in the Workspace. Must start with "#" and have only lowercase letters and numbers, with words separated by "-" or "_". ex: "#marketing"
     * users [list of CostCenter.User objects or HashMaps]: entities with access to the cost center and their permissions.
     * rules [list of CostCenter.Rule objects or HashMaps]: approval rules. At least one rule must have amountTrigger=1.
     * selfApproval [boolean]: whether the entity that created a payment request can also approve it. ex: false
     * policy [CostCenter.Policy object or HashMap, default null]: restrictions on the payment types and receivers allowed in the cost center.
     * <p>
     * Return:
     * @return CostCenter object with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter create(Map<String, Object> costCenterData) throws Exception {
        return CostCenter.create(costCenterData, null);
    }

    /**
     * Create CostCenter
     * <p>
     * Send a single CostCenter for creation in the Stark Bank API
     * <p>
     * Parameters:
     * @param costCenterData parameters for the creation of the cost center
     * name [string]: cost center name, unique in the Workspace. Must start with "#" and have only lowercase letters and numbers, with words separated by "-" or "_". ex: "#marketing"
     * users [list of CostCenter.User objects or HashMaps]: entities with access to the cost center and their permissions.
     * rules [list of CostCenter.Rule objects or HashMaps]: approval rules. At least one rule must have amountTrigger=1.
     * selfApproval [boolean]: whether the entity that created a payment request can also approve it. ex: false
     * policy [CostCenter.Policy object or HashMap, default null]: restrictions on the payment types and receivers allowed in the cost center.
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return CostCenter object with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter create(Map<String, Object> costCenterData, com.starkbank.User user) throws Exception {
        return Rest.postSingle(data, new CostCenter(costCenterData), user);
    }

    /**
     * Retrieve a specific CostCenter
     * <p>
     * Receive a single CostCenter object previously created in the Stark Bank API by its id
     * <p>
     * Parameters:
     * @param id [string]: object unique id. ex: "5656565656565656"
     * <p>
     * Return:
     * @return CostCenter object with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter get(String id) throws Exception {
        return CostCenter.get(id, null, null);
    }

    /**
     * Retrieve a specific CostCenter
     * <p>
     * Receive a single CostCenter object previously created in the Stark Bank API by its id
     * <p>
     * Parameters:
     * @param id [string]: object unique id. ex: "5656565656565656"
     * @param params map of parameters
     * expand [list of strings, default null]: fields to expand information. Options: ["emailBoxes"]
     * <p>
     * Return:
     * @return CostCenter object with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter get(String id, Map<String, Object> params) throws Exception {
        return CostCenter.get(id, params, null);
    }

    /**
     * Retrieve a specific CostCenter
     * <p>
     * Receive a single CostCenter object previously created in the Stark Bank API by its id
     * <p>
     * Parameters:
     * @param id [string]: object unique id. ex: "5656565656565656"
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return CostCenter object with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter get(String id, com.starkbank.User user) throws Exception {
        return CostCenter.get(id, null, user);
    }

    /**
     * Retrieve a specific CostCenter
     * <p>
     * Receive a single CostCenter object previously created in the Stark Bank API by its id
     * <p>
     * Parameters:
     * @param id [string]: object unique id. ex: "5656565656565656"
     * @param params map of parameters
     * expand [list of strings, default null]: fields to expand information. Options: ["emailBoxes"]
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return CostCenter object with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter get(String id, Map<String, Object> params, com.starkbank.User user) throws Exception {
        return Rest.getId(data, id, params, user);
    }

    /**
     * Retrieve CostCenters
     * <p>
     * Receive a generator of CostCenter objects previously created in the Stark Bank API
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * When searching, matches may be spread across pages, so leave limit as null to read every page.
     * <p>
     * Return:
     * @return generator of CostCenter objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<CostCenter> query() throws Exception {
        return CostCenter.query(new HashMap<>(), null);
    }

    /**
     * Retrieve CostCenters
     * <p>
     * Receive a generator of CostCenter objects previously created in the Stark Bank API
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * When searching, matches may be spread across pages, so leave limit as null to read every page.
     * <p>
     * Parameters:
     * @param params parameters of the query
     * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
     * ids [list of strings, default null]: list of ids to filter retrieved objects. ex: ["5656565656565656", "4545454545454545"]
     * search [string, default null]: search cost centers by name. ex: "#marketing"
     * <p>
     * Return:
     * @return generator of CostCenter objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<CostCenter> query(Map<String, Object> params) throws Exception {
        return CostCenter.query(params, null);
    }

    /**
     * Retrieve CostCenters
     * <p>
     * Receive a generator of CostCenter objects previously created in the Stark Bank API
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * When searching, matches may be spread across pages, so leave limit as null to read every page.
     * <p>
     * Parameters:
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of CostCenter objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<CostCenter> query(com.starkbank.User user) throws Exception {
        return CostCenter.query(new HashMap<>(), user);
    }

    /**
     * Retrieve CostCenters
     * <p>
     * Receive a generator of CostCenter objects previously created in the Stark Bank API
     * Use this function instead of page if you want to stream the objects without worrying about cursors and pagination.
     * When searching, matches may be spread across pages, so leave limit as null to read every page.
     * <p>
     * Parameters:
     * @param params parameters of the query
     * limit [integer, default null]: maximum number of objects to be retrieved. Unlimited if null. ex: 35
     * ids [list of strings, default null]: list of ids to filter retrieved objects. ex: ["5656565656565656", "4545454545454545"]
     * search [string, default null]: search cost centers by name. ex: "#marketing"
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return generator of CostCenter objects with updated attributes
     * @throws Exception error in the request
     */
    public static Generator<CostCenter> query(Map<String, Object> params, com.starkbank.User user) throws Exception {
        return Rest.getStream(data, params, user);
    }

    public final static class Page {
        public List<CostCenter> centers;
        public String cursor;

        public Page(List<CostCenter> centers, String cursor) {
            this.centers = centers;
            this.cursor = cursor;
        }
    }

    /**
     * Retrieve paged CostCenters
     * <p>
     * Receive a list of up to 100 CostCenter objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * When searching, matches may be spread across pages, so keep following the cursor until it is null.
     * <p>
     * Return:
     * @return CostCenter.Page object:
     * CostCenter.Page.centers: list of CostCenter objects with updated attributes
     * CostCenter.Page.cursor: cursor to retrieve the next page of CostCenter objects
     * @throws Exception error in the request
     */
    public static Page page() throws Exception {
        return CostCenter.page(new HashMap<>(), null);
    }

    /**
     * Retrieve paged CostCenters
     * <p>
     * Receive a list of up to 100 CostCenter objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * When searching, matches may be spread across pages, so keep following the cursor until it is null.
     * <p>
     * Parameters:
     * @param params parameters of the query
     * cursor [string, default null]: cursor returned on the previous page function call
     * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * ids [list of strings, default null]: list of ids to filter retrieved objects. ex: ["5656565656565656", "4545454545454545"]
     * search [string, default null]: search cost centers by name. ex: "#marketing"
     * <p>
     * Return:
     * @return CostCenter.Page object:
     * CostCenter.Page.centers: list of CostCenter objects with updated attributes
     * CostCenter.Page.cursor: cursor to retrieve the next page of CostCenter objects
     * @throws Exception error in the request
     */
    public static Page page(Map<String, Object> params) throws Exception {
        return CostCenter.page(params, null);
    }

    /**
     * Retrieve paged CostCenters
     * <p>
     * Receive a list of up to 100 CostCenter objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * When searching, matches may be spread across pages, so keep following the cursor until it is null.
     * <p>
     * Parameters:
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return CostCenter.Page object:
     * CostCenter.Page.centers: list of CostCenter objects with updated attributes
     * CostCenter.Page.cursor: cursor to retrieve the next page of CostCenter objects
     * @throws Exception error in the request
     */
    public static Page page(com.starkbank.User user) throws Exception {
        return CostCenter.page(new HashMap<>(), user);
    }

    /**
     * Retrieve paged CostCenters
     * <p>
     * Receive a list of up to 100 CostCenter objects previously created in the Stark Bank API and the cursor to the next page.
     * Use this function instead of query if you want to manually page your requests.
     * When searching, matches may be spread across pages, so keep following the cursor until it is null.
     * <p>
     * Parameters:
     * @param params parameters of the query
     * cursor [string, default null]: cursor returned on the previous page function call
     * limit [integer, default 100]: maximum number of objects to be retrieved. It must be an integer between 1 and 100. ex: 50
     * ids [list of strings, default null]: list of ids to filter retrieved objects. ex: ["5656565656565656", "4545454545454545"]
     * search [string, default null]: search cost centers by name. ex: "#marketing"
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return CostCenter.Page object:
     * CostCenter.Page.centers: list of CostCenter objects with updated attributes
     * CostCenter.Page.cursor: cursor to retrieve the next page of CostCenter objects
     * @throws Exception error in the request
     */
    public static Page page(Map<String, Object> params, com.starkbank.User user) throws Exception {
        com.starkcore.utils.Page page = Rest.getPage(data, params, user);
        List<CostCenter> centers = new ArrayList<>();
        for (SubResource center : page.entities) {
            centers.add((CostCenter) center);
        }
        return new Page(centers, page.cursor);
    }

    /**
     * Update CostCenter entity
     * <p>
     * Update a CostCenter by passing its id. At least one parameter must be informed, and the ones left out are kept unchanged.
     * users and rules replace the whole list, so send every user or rule the cost center must keep.
     * A partial policy clears the restrictions it leaves out. To remove all restrictions, send a policy with every list empty.
     * <p>
     * Parameters:
     * @param id [string]: CostCenter id. ex: "5656565656565656"
     * @param patchData map of parameters to patch
     * name [string, default null]: new cost center name, following the same format as on creation. ex: "#marketing-latam"
     * users [list of CostCenter.User objects or HashMaps, default null]: new list of entities with access to the cost center.
     * rules [list of CostCenter.Rule objects or HashMaps, default null]: new list of approval rules, following the same constraints as on creation.
     * selfApproval [boolean, default null]: whether the entity that created a payment request can also approve it. ex: true
     * policy [CostCenter.Policy object or HashMap, default null]: new policy. ex: new CostCenter.Policy(Arrays.asList("transfer", "boleto-payment"), null, null, null)
     * <p>
     * Return:
     * @return target CostCenter with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter update(String id, Map<String, Object> patchData) throws Exception {
        return CostCenter.update(id, patchData, null);
    }

    /**
     * Update CostCenter entity
     * <p>
     * Update a CostCenter by passing its id. At least one parameter must be informed, and the ones left out are kept unchanged.
     * users and rules replace the whole list, so send every user or rule the cost center must keep.
     * A partial policy clears the restrictions it leaves out. To remove all restrictions, send a policy with every list empty.
     * <p>
     * Parameters:
     * @param id [string]: CostCenter id. ex: "5656565656565656"
     * @param patchData map of parameters to patch
     * name [string, default null]: new cost center name, following the same format as on creation. ex: "#marketing-latam"
     * users [list of CostCenter.User objects or HashMaps, default null]: new list of entities with access to the cost center.
     * rules [list of CostCenter.Rule objects or HashMaps, default null]: new list of approval rules, following the same constraints as on creation.
     * selfApproval [boolean, default null]: whether the entity that created a payment request can also approve it. ex: true
     * policy [CostCenter.Policy object or HashMap, default null]: new policy. ex: new CostCenter.Policy(Arrays.asList("transfer", "boleto-payment"), null, null, null)
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return target CostCenter with updated attributes
     * @throws Exception error in the request
     */
    public static CostCenter update(String id, Map<String, Object> patchData, com.starkbank.User user) throws Exception {
        return Rest.patch(data, id, patchData, user);
    }

    /**
     * Delete a CostCenter entity
     * <p>
     * Delete a CostCenter previously created in the Stark Bank API. This action cannot be undone.
     * Payment requests still pending in the cost center are not canceled, so resolve them before deleting it.
     * <p>
     * Parameters:
     * @param id [string]: CostCenter unique id. ex: "5656565656565656"
     * <p>
     * Return:
     * @return deleted CostCenter object
     * @throws Exception error in the request
     */
    public static CostCenter delete(String id) throws Exception {
        return CostCenter.delete(id, null);
    }

    /**
     * Delete a CostCenter entity
     * <p>
     * Delete a CostCenter previously created in the Stark Bank API. This action cannot be undone.
     * Payment requests still pending in the cost center are not canceled, so resolve them before deleting it.
     * <p>
     * Parameters:
     * @param id [string]: CostCenter unique id. ex: "5656565656565656"
     * @param user [Organization/Project object, default null]: Organization or Project object. Not necessary if starkbank.Settings.user was set before function call
     * <p>
     * Return:
     * @return deleted CostCenter object
     * @throws Exception error in the request
     */
    public static CostCenter delete(String id, com.starkbank.User user) throws Exception {
        return Rest.delete(data, id, user);
    }

    @SuppressWarnings("unchecked")
    private static List<User> parseUsers(List<Object> users) throws Exception {
        if (users == null)
            return null;

        List<User> parsed = new ArrayList<>();
        for (Object user : users) {
            if (user instanceof User) {
                parsed.add((User) user);
                continue;
            }
            parsed.add(new User((Map<String, Object>) user));
        }
        return parsed;
    }

    @SuppressWarnings("unchecked")
    private static List<Rule> parseRules(List<Object> rules) throws Exception {
        if (rules == null)
            return null;

        List<Rule> parsed = new ArrayList<>();
        for (Object rule : rules) {
            if (rule instanceof Rule) {
                parsed.add((Rule) rule);
                continue;
            }
            parsed.add(new Rule((Map<String, Object>) rule));
        }
        return parsed;
    }

    /**
     * CostCenter.User object
     * <p>
     * The CostCenter.User object grants a member, project or other entity access to a CostCenter.
     * <p>
     * Parameters (required):
     * id [string]: unique id of the entity receiving access. ex: "5656565656565656"
     * type [string]: entity type. Options: "member", "project", "organization", "box" or "system"
     * permissions [list of strings]: permissions granted to the entity. Options: "view" (see the cost center and its requests), "request" (create payment requests) and "schedule" (schedule approved requests in the Web Banking). ex: ["view", "request"]
     * <p>
     * Attributes (return-only):
     * name [string]: entity name. ex: "Tony Stark"
     * email [string]: entity email. ex: "tony@starkbank.com"
     * pictureUrl [string]: entity profile picture URL
     * status [string]: entity status. ex: "active"
     */
    public final static class User extends SubResource {
        public String id;
        public String type;
        public List<String> permissions;
        public String name;
        public String email;
        public String pictureUrl;
        public String status;

        /**
         * CostCenter.User object
         * <p>
         * The CostCenter.User object grants a member, project or other entity access to a CostCenter.
         * <p>
         * Parameters (required):
         * @param id [string]: unique id of the entity receiving access. ex: "5656565656565656"
         * @param type [string]: entity type. Options: "member", "project", "organization", "box" or "system"
         * @param permissions [list of strings]: permissions granted to the entity. Options: "view" (see the cost center and its requests), "request" (create payment requests) and "schedule" (schedule approved requests in the Web Banking). ex: ["view", "request"]
         * <p>
         * Attributes (return-only):
         * @param name [string]: entity name. ex: "Tony Stark"
         * @param email [string]: entity email. ex: "tony@starkbank.com"
         * @param pictureUrl [string]: entity profile picture URL
         * @param status [string]: entity status. ex: "active"
         */
        public User(String id, String type, List<String> permissions, String name, String email, String pictureUrl,
                    String status) {
            this.id = id;
            this.type = type;
            this.permissions = permissions;
            this.name = name;
            this.email = email;
            this.pictureUrl = pictureUrl;
            this.status = status;
        }

        /**
         * CostCenter.User object
         * <p>
         * The CostCenter.User object grants a member, project or other entity access to a CostCenter.
         * <p>
         * Parameters:
         * @param data map of properties for the creation of the CostCenter.User
         * id [string]: unique id of the entity receiving access. ex: "5656565656565656"
         * type [string]: entity type. Options: "member", "project", "organization", "box" or "system"
         * permissions [list of strings]: permissions granted to the entity. Options: "view", "request" and "schedule". ex: ["view", "request"]
         * @throws Exception error in the constructor
         */
        @SuppressWarnings("unchecked")
        public User(Map<String, Object> data) throws Exception {
            HashMap<String, Object> dataCopy = new HashMap<>(data);

            this.id = (String) dataCopy.remove("id");
            this.type = (String) dataCopy.remove("type");
            this.permissions = (List<String>) dataCopy.remove("permissions");
            this.name = null;
            this.email = null;
            this.pictureUrl = null;
            this.status = null;

            if (!dataCopy.isEmpty()) {
                throw new Exception("Unknown parameters used in constructor: [" + String.join(", ", dataCopy.keySet()) + "]");
            }
        }

        public User() {
        }
    }

    /**
     * CostCenter.Rule object
     * <p>
     * The CostCenter.Rule object defines the approvals a payment request needs before it is paid.
     * A rule is activated when the request amount is greater than or equal to its amountTrigger, and every
     * activated rule must collect approvalsRequired approvals from its eligibles.
     * At least one rule of the CostCenter must have amountTrigger=1, two rules cannot have the same set of
     * eligibles, and approvalsRequired cannot be greater than the number of eligibles.
     * <p>
     * Parameters (required):
     * name [string]: rule name. ex: "Default"
     * amountTrigger [long]: minimum request amount, in cents, that activates the rule. Must be at least 1. ex: 1 (= R$ 0.01)
     * approvalsRequired [integer]: number of approvals the request needs from the eligibles. ex: 1
     * eligibles [list of CostCenter.Eligible objects or HashMaps]: entities allowed to approve. ex: [new CostCenter.Eligible("5656565656565656", "member", null, null, null, null)]
     */
    public final static class Rule extends SubResource {
        public String name;
        public Long amountTrigger;
        public Integer approvalsRequired;
        public List<Eligible> eligibles;

        /**
         * CostCenter.Rule object
         * <p>
         * The CostCenter.Rule object defines the approvals a payment request needs before it is paid.
         * <p>
         * Parameters (required):
         * @param name [string]: rule name. ex: "Default"
         * @param amountTrigger [long]: minimum request amount, in cents, that activates the rule. Must be at least 1. ex: 1 (= R$ 0.01)
         * @param approvalsRequired [integer]: number of approvals the request needs from the eligibles. ex: 1
         * @param eligibles [list of CostCenter.Eligible objects]: entities allowed to approve.
         */
        public Rule(String name, Long amountTrigger, Integer approvalsRequired, List<Eligible> eligibles) {
            this.name = name;
            this.amountTrigger = amountTrigger;
            this.approvalsRequired = approvalsRequired;
            this.eligibles = eligibles;
        }

        /**
         * CostCenter.Rule object
         * <p>
         * The CostCenter.Rule object defines the approvals a payment request needs before it is paid.
         * <p>
         * Parameters:
         * @param data map of properties for the creation of the CostCenter.Rule
         * name [string]: rule name. ex: "Default"
         * amountTrigger [long]: minimum request amount, in cents, that activates the rule. Must be at least 1. ex: 1 (= R$ 0.01)
         * approvalsRequired [integer]: number of approvals the request needs from the eligibles. ex: 1
         * eligibles [list of CostCenter.Eligible objects or HashMaps]: entities allowed to approve.
         * @throws Exception error in the constructor
         */
        @SuppressWarnings("unchecked")
        public Rule(Map<String, Object> data) throws Exception {
            HashMap<String, Object> dataCopy = new HashMap<>(data);

            this.name = (String) dataCopy.remove("name");
            Object amountTrigger = dataCopy.remove("amountTrigger");
            this.amountTrigger = amountTrigger == null ? null : ((Number) amountTrigger).longValue();
            this.approvalsRequired = (Integer) dataCopy.remove("approvalsRequired");
            this.eligibles = parseEligibles((List<Object>) dataCopy.remove("eligibles"));

            if (!dataCopy.isEmpty()) {
                throw new Exception("Unknown parameters used in constructor: [" + String.join(", ", dataCopy.keySet()) + "]");
            }
        }

        public Rule() {
        }

        @SuppressWarnings("unchecked")
        private static List<Eligible> parseEligibles(List<Object> eligibles) throws Exception {
            if (eligibles == null)
                return null;

            List<Eligible> parsed = new ArrayList<>();
            for (Object eligible : eligibles) {
                if (eligible instanceof Eligible) {
                    parsed.add((Eligible) eligible);
                    continue;
                }
                parsed.add(new Eligible((Map<String, Object>) eligible));
            }
            return parsed;
        }
    }

    /**
     * CostCenter.Eligible object
     * <p>
     * The CostCenter.Eligible object identifies an entity allowed to approve the payment requests that activate a CostCenter.Rule.
     * <p>
     * Parameters (required):
     * id [string]: unique id of the entity allowed to approve. ex: "5656565656565656"
     * type [string]: entity type. Options: "member", "project", "organization", "box" or "system"
     * <p>
     * Attributes (return-only):
     * name [string]: entity name. ex: "Tony Stark"
     * email [string]: entity email. ex: "tony@starkbank.com"
     * pictureUrl [string]: entity profile picture URL
     * status [string]: entity status. ex: "active"
     */
    public final static class Eligible extends SubResource {
        public String id;
        public String type;
        public String name;
        public String email;
        public String pictureUrl;
        public String status;

        /**
         * CostCenter.Eligible object
         * <p>
         * The CostCenter.Eligible object identifies an entity allowed to approve the payment requests that activate a CostCenter.Rule.
         * <p>
         * Parameters (required):
         * @param id [string]: unique id of the entity allowed to approve. ex: "5656565656565656"
         * @param type [string]: entity type. Options: "member", "project", "organization", "box" or "system"
         * <p>
         * Attributes (return-only):
         * @param name [string]: entity name. ex: "Tony Stark"
         * @param email [string]: entity email. ex: "tony@starkbank.com"
         * @param pictureUrl [string]: entity profile picture URL
         * @param status [string]: entity status. ex: "active"
         */
        public Eligible(String id, String type, String name, String email, String pictureUrl, String status) {
            this.id = id;
            this.type = type;
            this.name = name;
            this.email = email;
            this.pictureUrl = pictureUrl;
            this.status = status;
        }

        /**
         * CostCenter.Eligible object
         * <p>
         * The CostCenter.Eligible object identifies an entity allowed to approve the payment requests that activate a CostCenter.Rule.
         * <p>
         * Parameters:
         * @param data map of properties for the creation of the CostCenter.Eligible
         * id [string]: unique id of the entity allowed to approve. ex: "5656565656565656"
         * type [string]: entity type. Options: "member", "project", "organization", "box" or "system"
         * @throws Exception error in the constructor
         */
        public Eligible(Map<String, Object> data) throws Exception {
            HashMap<String, Object> dataCopy = new HashMap<>(data);

            this.id = (String) dataCopy.remove("id");
            this.type = (String) dataCopy.remove("type");
            this.name = null;
            this.email = null;
            this.pictureUrl = null;
            this.status = null;

            if (!dataCopy.isEmpty()) {
                throw new Exception("Unknown parameters used in constructor: [" + String.join(", ", dataCopy.keySet()) + "]");
            }
        }

        public Eligible() {
        }
    }

    /**
     * CostCenter.Policy object
     * <p>
     * The CostCenter.Policy object restricts the payments that can be requested in a CostCenter.
     * An empty or missing list means no restriction on that dimension.
     * allowedTaxIds, allowedPixKeys and allowedAccounts are evaluated together: a payment passes if it matches
     * at least one of the restrictions it can be compared to. A payment that carries none of the restricted data,
     * such as a utility payment, is not blocked by them, so use paymentTypes to block those.
     * The policy is checked when the request is created and again right before the payment is sent.
     * <p>
     * Parameters (optional):
     * paymentTypes [list of strings, default null]: allowed payment types. Options: "transfer", "boleto-payment", "utility-payment", "tax-payment", "darf-payment", "brcode-payment", "starkcode-payment", "transaction", "str-bacen-payment", "str-internal-request", "str-external-request", "str-institution-request" or "str-institution-reversal". ex: ["transfer", "brcode-payment"]
     * allowedTaxIds [list of strings, default null]: up to 100 receiver CPFs or CNPJs, with or without punctuation. ex: ["20.018.183/0001-80"]
     * allowedPixKeys [list of strings, default null]: up to 100 receiver Pix keys. ex: ["tony@starkbank.com"]
     * allowedAccounts [list of HashMaps, default null]: up to 100 receiver accounts, each with "bankCode", "branchCode", "accountNumber" and "taxId", all mandatory. ex: [{"bankCode": "20018183", "branchCode": "0001", "accountNumber": "6341320293413440", "taxId": "20.018.183/0001-80"}]
     */
    public final static class Policy extends SubResource {
        public List<String> paymentTypes;
        public List<String> allowedTaxIds;
        public List<String> allowedPixKeys;
        public List<Map<String, Object>> allowedAccounts;

        /**
         * CostCenter.Policy object
         * <p>
         * The CostCenter.Policy object restricts the payments that can be requested in a CostCenter.
         * <p>
         * Parameters (optional):
         * @param paymentTypes [list of strings, default null]: allowed payment types. ex: ["transfer", "brcode-payment"]
         * @param allowedTaxIds [list of strings, default null]: up to 100 receiver CPFs or CNPJs, with or without punctuation. ex: ["20.018.183/0001-80"]
         * @param allowedPixKeys [list of strings, default null]: up to 100 receiver Pix keys. ex: ["tony@starkbank.com"]
         * @param allowedAccounts [list of HashMaps, default null]: up to 100 receiver accounts, each with "bankCode", "branchCode", "accountNumber" and "taxId", all mandatory.
         */
        public Policy(List<String> paymentTypes, List<String> allowedTaxIds, List<String> allowedPixKeys,
                      List<Map<String, Object>> allowedAccounts) {
            this.paymentTypes = paymentTypes;
            this.allowedTaxIds = allowedTaxIds;
            this.allowedPixKeys = allowedPixKeys;
            this.allowedAccounts = allowedAccounts;
        }

        /**
         * CostCenter.Policy object
         * <p>
         * The CostCenter.Policy object restricts the payments that can be requested in a CostCenter.
         * <p>
         * Parameters:
         * @param data map of properties for the creation of the CostCenter.Policy
         * paymentTypes [list of strings, default null]: allowed payment types. ex: ["transfer", "brcode-payment"]
         * allowedTaxIds [list of strings, default null]: up to 100 receiver CPFs or CNPJs, with or without punctuation. ex: ["20.018.183/0001-80"]
         * allowedPixKeys [list of strings, default null]: up to 100 receiver Pix keys. ex: ["tony@starkbank.com"]
         * allowedAccounts [list of HashMaps, default null]: up to 100 receiver accounts, each with "bankCode", "branchCode", "accountNumber" and "taxId", all mandatory.
         * @throws Exception error in the constructor
         */
        @SuppressWarnings("unchecked")
        public Policy(Map<String, Object> data) throws Exception {
            HashMap<String, Object> dataCopy = new HashMap<>(data);

            this.paymentTypes = (List<String>) dataCopy.remove("paymentTypes");
            this.allowedTaxIds = (List<String>) dataCopy.remove("allowedTaxIds");
            this.allowedPixKeys = (List<String>) dataCopy.remove("allowedPixKeys");
            this.allowedAccounts = (List<Map<String, Object>>) dataCopy.remove("allowedAccounts");

            if (!dataCopy.isEmpty()) {
                throw new Exception("Unknown parameters used in constructor: [" + String.join(", ", dataCopy.keySet()) + "]");
            }
        }

        public Policy() {
        }

        @SuppressWarnings("unchecked")
        private static Policy parse(Object policy) throws Exception {
            if (policy == null)
                return null;
            if (policy instanceof Policy)
                return (Policy) policy;
            return new Policy((Map<String, Object>) policy);
        }
    }
}
