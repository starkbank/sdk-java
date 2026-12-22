package com.starkbank;

public final class ApiClient extends User{
    static ClassData data = new ClassData(ApiClient.class, "ApiClient");

    public final String workspaceId;

    /**
     * ApiClient object
     * <p>
     * The ApiClient object is an authentication entity for the SDK that
     * represents an API Client, with or without a specific Workspace.
     * All requests to the Stark Bank API must be authenticated via an SDK user,
     * which must have been previously created at the Stark Bank website
     * [https://web.sandbox.starkbank.com] or [https://web.starkbank.com]
     * before you can use it in this SDK. ApiClients may be passed as the user parameter on
     * each request or may be defined as the default user at the start (See README).
     * If you are accessing a specific Workspace using ApiClient credentials, you should
     * specify the workspace ID when building the ApiClient object or by request, using
     * the ApiClient.replace(apiClient, workspaceId) method, which creates a copy of the ApiClient
     * object with the altered workspace ID.
     * <p>
     * Parameters (required):
     * @param environment [string]: environment where the ApiClient is being used. ex: "sandbox" or "production"
     * @param id [string]: unique id required to identify the ApiClient. ex: "5656565656565656"
     * @param privateKey [string]: PEM string of the private key linked to the ApiClient.
     * <p>
     * Return:
     * @throws Exception error in the request
     */
    public ApiClient(String environment, String id, String privateKey) throws Exception {
        super(environment, id, privateKey);
        this.workspaceId = null;
    }

    /**
     * ApiClient object
     * <p>
     * The ApiClient object is an authentication entity for the SDK that
     * represents an API Client, with or without a specific Workspace.
     * All requests to the Stark Bank API must be authenticated via an SDK user,
     * which must have been previously created at the Stark Bank website
     * [https://web.sandbox.starkbank.com] or [https://web.starkbank.com]
     * before you can use it in this SDK. ApiClients may be passed as the user parameter on
     * each request or may be defined as the default user at the start (See README).
     * If you are accessing a specific Workspace using ApiClient credentials, you should
     * specify the workspace ID when building the ApiClient object or by request, using
     * the ApiClient.replace(apiClient, workspaceId) method, which creates a copy of the ApiClient
     * object with the altered workspace ID.
     * <p>
     * Parameters (required):
     * @param environment [string]: environment where the ApiClient is being used. ex: "sandbox" or "production"
     * @param id [string]: unique id required to identify the ApiClient. ex: "5656565656565656"
     * @param privateKey [string]: PEM string of the private key linked to the ApiClient.
     * @param workspaceId [string]: unique id of the accessed Workspace, if any. ex: null or "4848484848484848"
     * <p>
     * Return:
     * @throws Exception error in the request
     */
    public ApiClient(String environment, String id, String privateKey, String workspaceId) throws Exception {
        super(environment, id, privateKey);
        this.workspaceId = workspaceId;
    }

    public String accessId() {
        if (this.workspaceId != null && !this.workspaceId.isEmpty())
            return "api-client/" + this.id + "/workspace/" + this.workspaceId;
        return "api-client/" + this.id;
    }

    public static ApiClient replace(ApiClient apiClient, String workspaceId) throws Exception {
        return new ApiClient(
            apiClient.environment,
            apiClient.id,
            apiClient.pem,
            workspaceId
        );
    }

}
