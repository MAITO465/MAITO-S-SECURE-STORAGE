package com.maito.securestorage.files;

import android.content.Context;

import com.maito.securestorage.models.SecureUser;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class SecureUsersJsonStore {

    public static final String FILE_JSON_NAME = "secure_users_vault.json";

    private SecureUsersJsonStore() {}

    public static void saveUsers(Context context, List<SecureUser> users) throws Exception {
        JSONArray arr = new JSONArray();
        for (SecureUser user : users) {
            JSONObject obj = new JSONObject();
            obj.put("id", user.id);
            obj.put("pseudo", user.pseudo);
            obj.put("securityLevel", user.securityLevel);
            arr.put(obj);
        }

        try (var fos = context.openFileOutput(FILE_JSON_NAME, Context.MODE_PRIVATE)) {
            fos.write(arr.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    public static List<SecureUser> loadUsers(Context context) {
        try (var fis = context.openFileInput(FILE_JSON_NAME)) {
            byte[] bytes = new byte[fis.available()];
            fis.read(bytes);
            String json = new String(bytes, StandardCharsets.UTF_8);

            JSONArray arr = new JSONArray(json);
            List<SecureUser> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new SecureUser(obj.getString("id"), obj.getString("pseudo"), obj.getInt("securityLevel")));
            }
            return list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static boolean deleteUsers(Context context) {
        return context.deleteFile(FILE_JSON_NAME);
    }
}
