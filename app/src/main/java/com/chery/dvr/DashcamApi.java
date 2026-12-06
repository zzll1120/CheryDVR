package com.chery.dvr;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class DashcamApi {

    private static final String CONTROL_URL =
        "http://192.168.43.1:8020/";

    private static final String DEVICE_ID =
        "4d0a7ce17833e7a6ee9e9db176d9de9d";

    private static Network getWifiNetwork(Context context)
            throws Exception {
        ConnectivityManager cm =
            (ConnectivityManager) context.getSystemService(
                Context.CONNECTIVITY_SERVICE
            );

        if (cm == null) throw new Exception("无法获取网络管理器");

        for (Network network : cm.getAllNetworks()) {
            NetworkCapabilities caps =
                cm.getNetworkCapabilities(network);

            if (caps != null &&
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                return network;
            }
        }

        throw new Exception("没有连接 Wi-Fi，请先连接 Cloud_E68EE7");
    }

    public static JSONObject sendCommand(
            Context context, String cmd, JSONObject data)
            throws Exception {

        Network network = getWifiNetwork(context);

        JSONObject body = new JSONObject();
        body.put("version", "00.00.01");
        body.put("cmd", cmd);
        body.put("data", data);

        HttpURLConnection conn = null;

        try {
            URL url = new URL(CONTROL_URL);
            conn = (HttpURLConnection) network.openConnection(url);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(10000);
            conn.setDoOutput(true);
            conn.setRequestProperty(
                "Content-Type", "application/json; charset=utf-8"
            );

            byte[] bytes =
                body.toString().getBytes(StandardCharsets.UTF_8);

            conn.setFixedLengthStreamingMode(bytes.length);

            try (OutputStream out = conn.getOutputStream()) {
                out.write(bytes);
                out.flush();
            }

            int status = conn.getResponseCode();

            InputStream stream = status >= 200 && status < 400
                ? conn.getInputStream()
                : conn.getErrorStream();

            if (stream == null) {
                throw new Exception("设备无响应，HTTP " + status);
            }

            StringBuilder result = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                        stream, StandardCharsets.UTF_8
                    ))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
            }

            if (result.length() == 0) {
                throw new Exception("设备返回空内容，HTTP " + status);
            }

            JSONObject response = new JSONObject(result.toString());
            response.put("_httpStatus", status);
            return response;

        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static JSONObject connect(Context context)
            throws Exception {
        JSONObject data = new JSONObject();
        data.put("deviceId", DEVICE_ID);
        return sendCommand(context, "1000", data);
    }

    public static JSONObject getRecordings(
            Context context, String type) throws Exception {

        JSONObject data = new JSONObject();
        data.put("deviceId", DEVICE_ID);
        data.put("type", type);
        data.put("count", "-10");
        data.put("time", "0");

        return sendCommand(context, "1002", data);
    }
}
