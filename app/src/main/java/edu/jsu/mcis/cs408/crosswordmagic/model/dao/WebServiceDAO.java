package edu.jsu.mcis.cs408.crosswordmagic.model.dao;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class WebServiceDAO {

    private final DAOFactory daoFactory;

    private static final String HTTP_METHOD = "GET";
    private static final String ROOT_URL = "http://ec2-3-137-195-31.us-east-2.compute.amazonaws.com:8080/CrosswordMagicServer/puzzle";

    private String requestUrl;

    WebServiceDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public JSONArray list() {

        requestUrl = ROOT_URL;
        JSONArray result = null;

        ExecutorService pool = Executors.newSingleThreadExecutor();

        try {
            Future<String> pending = pool.submit(new CallableHTTPRequest());
            String response = pending.get();
            result = new JSONArray(response);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            pool.shutdown();
        }

        return result;

    }

    public JSONObject find(Integer id) {

        requestUrl = ROOT_URL + "?id=" + id;
        JSONObject result = null;

        ExecutorService pool = Executors.newSingleThreadExecutor();

        try {
            Future<String> pending = pool.submit(new CallableHTTPRequest());
            String response = pending.get();
            result = new JSONObject(response);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            pool.shutdown();
        }

        return result;

    }

    public class CallableHTTPRequest implements Callable<String> {

        @Override
        public String call() {

            HttpURLConnection connection = null;
            StringBuilder response = new StringBuilder();

            try {

                URL url = new URL(requestUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod(HTTP_METHOD);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setDoInput(true);

                InputStream stream = connection.getResponseCode() >= 400
                        ? connection.getErrorStream()
                        : connection.getInputStream();

                if (stream != null) {

                    BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();
                    stream.close();

                }

            }
            catch (Exception e) {
                e.printStackTrace();
            }
            finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }

            return response.toString().trim();

        }

    }

}
