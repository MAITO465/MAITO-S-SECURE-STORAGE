package com.maito.securestorage.files;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public final class InternalDataStore {

    private InternalDataStore() {}

    public static void saveTextUtf8(Context context, String filename, String content) throws Exception {
        try (FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String loadTextUtf8(Context context, String filename) throws Exception {
        try (FileInputStream fis = context.openFileInput(filename)) {
            byte[] bytes = new byte[fis.available()];
            fis.read(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    public static boolean deleteFile(Context context, String filename) {
        return context.deleteFile(filename);
    }
}
