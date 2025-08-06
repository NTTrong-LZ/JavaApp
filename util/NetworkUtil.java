package util;

import java.net.HttpURLConnection;
import java.net.URL;

public class NetworkUtil {
    public static boolean hasInternet() {
        try {
            URL url = new URL("https://www.google.com");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(2000);
            conn.connect();
            return conn.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }
} 