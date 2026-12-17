package com.example.tms.network;

/**
 * ApiClient manages the REST API Base URL and network configuration
 * connecting the Android Frontend to the Node.js Backend Service.
 */
public class ApiClient {
    // Local Android Emulator loopback URL for Node.js backend (port 5000)
    private static final String LOCAL_EMULATOR_URL = "http://10.0.2.2:5000/api/";
    // Production API Base URL
    private static final String PRODUCTION_URL = "https://api.vtms.bzu.edu.pk/api/";

    private static boolean useLocalServer = true;

    public static String getBaseUrl() {
        return useLocalServer ? LOCAL_EMULATOR_URL : PRODUCTION_URL;
    }

    public static void setUseLocalServer(boolean local) {
        useLocalServer = local;
    }
}
