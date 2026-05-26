package com.maito.securestorage.cache;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public final class TempCacheStore {

    private TempCacheStore() {}

    public static void saveToCache(Context context, String filename, String content) throws Exception {
        File file = new File(context.getCacheDir(), filename);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String loadFromCache(Context context, String filename) throws Exception {
        File file = new File(context.getCacheDir(), filename);
        if (!file.exists()) return null;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = new byte[fis.available()];
            fis.read(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    public static int purgeCache(Context context) {
        File[] files = context.getCacheDir().listFiles();
        if (files == null) return 0;
        int deleted = 0;
        for (File f : files) {
            if (f.delete()) deleted++;
        }
        return deleted;
    }
}
