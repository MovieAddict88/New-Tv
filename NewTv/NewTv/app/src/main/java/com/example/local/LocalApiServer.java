package com.example.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.db.AssetDatabaseHelper;

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import fi.iki.elonen.NanoHTTPD;

public class LocalApiServer extends NanoHTTPD {

    private final Context context;
    private final AssetDatabaseHelper dbHelper;

    public LocalApiServer(Context context, int port) {
        super(port);
        this.context = context.getApplicationContext();
        this.dbHelper = new AssetDatabaseHelper(this.context);
    }

    public void startServer() {
        try {
            start(SOCKET_READ_TIMEOUT, false);
        } catch (IOException e) {
            throw new RuntimeException("Failed to start LocalApiServer", e);
        }
    }

    @Override
    public Response serve(IHTTPSession session) {
        if (Method.POST.equals(session.getMethod()) && "/api.php".equals(session.getUri())) {
            Map<String, String> files = new HashMap<>();
            try {
                session.parseBody(files);
            } catch (Exception e) {
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", "Parse error");
            }

            Map<String, String> params = session.getParms();
            String dataParam = params.get("data");
            if (dataParam == null) {
                return newFixedLengthResponse(Response.Status.BAD_REQUEST, "text/plain", "Missing data param");
            }
            try {
                String json = new String(android.util.Base64.decode(dataParam, android.util.Base64.DEFAULT));
                JSONObject request = new JSONObject(json);
                SQLiteDatabase db = dbHelper.getReadableDatabase();
                JSONObject result = LocalApiHandler.handle(context, db, request);
                return newFixedLengthResponse(Response.Status.OK, "application/json", result.toString());
            } catch (Exception e) {
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", e.getMessage());
            }
        }
        return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not Found");
    }
}

