package com.usermanagement;

import com.usermanagement.dao.UserDao;
import com.usermanagement.model.User;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class UserManagement extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final Gson gson = new Gson();

    /* ==========================================================
       POST /addUser
       ========================================================== */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();

        if (!"/addUser".equals(path)) {
            sendError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Unknown endpoint");
            return;
        }

        try {
            User user = gson.fromJson(req.getReader(), User.class);

            if (user == null) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid request body");
                return;
            }
            if (isBlank(user.getName()) || isBlank(user.getEmail())) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "name and email are required");
                return;
            }

            user.setId(UUID.randomUUID().toString());
            userDao.insert(user);

            sendJson(resp, HttpServletResponse.SC_CREATED, user);

        } catch (Exception e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, String.valueOf(e.getMessage()));
        }
    }

    /* ==========================================================
       GET /getAllUsers    GET /getUser?id=...
       ========================================================== */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();

        try {
            if ("/getAllUsers".equals(path)) {
                sendJson(resp, HttpServletResponse.SC_OK, userDao.findAll());
                return;
            }

            if ("/getUser".equals(path)) {
                String id = req.getParameter("id");
                if (isBlank(id)) {
                    sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "id is required");
                    return;
                }

                User user = userDao.findById(id);
                if (user == null) {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "User not found");
                    return;
                }
                sendJson(resp, HttpServletResponse.SC_OK, user);
                return;
            }

            sendError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Unknown endpoint");

        } catch (Exception e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, String.valueOf(e.getMessage()));
        }
    }

    /* ==========================================================
       PUT /updateUser
       ========================================================== */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();

        if (!"/updateUser".equals(path)) {
            sendError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Unknown endpoint");
            return;
        }

        try {
            User user = gson.fromJson(req.getReader(), User.class);
            if (user == null
                    || isBlank(user.getId())
                    || isBlank(user.getName())
                    || isBlank(user.getEmail())) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "id, name and email are required");
                return;
            }

            boolean updated = userDao.update(user);
            if (!updated) {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "User not found");
                return;
            }

            sendJson(resp, HttpServletResponse.SC_OK, user);

        } catch (Exception e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, String.valueOf(e.getMessage()));
        }
    }

    /* ==========================================================
       DELETE /deleteUser?id=...           (single)
       DELETE /deleteUser  { "ids": [...] } (batch)
       ========================================================== */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();

        if (!"/deleteUser".equals(path)) {
            sendError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Unknown endpoint");
            return;
        }

        try {
            String id = req.getParameter("id");
            if (!isBlank(id)) {
                boolean deleted = userDao.delete(id);
                if (!deleted) {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "User not found");
                    return;
                }
                Map<String, Object> result = new HashMap<String, Object>();
                result.put("deleted", id);
                sendJson(resp, HttpServletResponse.SC_OK, result);
                return;
            }

            String body = readBody(req);
            if (!isBlank(body)) {
                JsonElement parsed = new JsonParser().parse(body);
                if (parsed.isJsonObject()) {
                    JsonObject json = parsed.getAsJsonObject();

                    if (json.has("ids")) {
                        JsonArray array = json.getAsJsonArray("ids");
                        List<String> ids = new ArrayList<String>();

                        for (JsonElement el : array) {
                            ids.add(el.getAsString());
                        }

                        int count = userDao.deleteBatch(ids);

                        Map<String, Object> result = new HashMap<String, Object>();
                        result.put("deletedCount", count);
                        sendJson(resp, HttpServletResponse.SC_OK, result);
                        return;
                    }
                }
            }

            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "id (or ids array) is required");

        } catch (Exception e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, String.valueOf(e.getMessage()));
        }
    }

    /* ==========================================================
       helpers
       ========================================================== */
    private void sendJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(data));
        out.flush();
    }

    private void sendError(HttpServletResponse resp, int status, String message) throws IOException {
        Map<String, String> error = new HashMap<String, String>();
        error.put("error", message);
        sendJson(resp, status, error);
    }
    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString().trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().length() == 0;
    }
}