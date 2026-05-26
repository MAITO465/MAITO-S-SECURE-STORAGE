package com.maito.securestorage.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.maito.securestorage.R;
import com.maito.securestorage.cache.TempCacheStore;
import com.maito.securestorage.external.ExternalStorageHelper;
import com.maito.securestorage.files.InternalDataStore;
import com.maito.securestorage.files.SecureUsersJsonStore;
import com.maito.securestorage.models.SecureUser;
import com.maito.securestorage.prefs.MaitoAppPrefs;
import com.maito.securestorage.prefs.MaitoSecurePrefs;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MaitoVaultSecure";
    private final List<String> availableLangs = Arrays.asList("fr", "en", "es");

    private EditText etPseudo;
    private EditText etToken;
    private Spinner spLang;
    private Switch swDark;
    private TextView tvConsole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etPseudo = findViewById(R.id.etPseudo);
        etToken = findViewById(R.id.etToken);
        spLang = findViewById(R.id.spLang);
        swDark = findViewById(R.id.swDark);
        tvConsole = findViewById(R.id.tvConsole);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, availableLangs);
        spLang.setAdapter(adapter);

        findViewById(R.id.btnSavePrefs).setOnClickListener(v -> actionSavePrefs());
        findViewById(R.id.btnLoadPrefs).setOnClickListener(v -> actionLoadPrefs());
        findViewById(R.id.btnSaveJson).setOnClickListener(v -> actionSaveJson());
        findViewById(R.id.btnLoadJson).setOnClickListener(v -> actionLoadJson());
        findViewById(R.id.btnClear).setOnClickListener(v -> actionClearAll());

        actionLoadPrefs();
    }

    private void actionSavePrefs() {
        String pseudo = etPseudo.getText().toString().trim();
        String lang = availableLangs.get(Math.max(0, spLang.getSelectedItemPosition()));
        boolean isDark = swDark.isChecked();

        boolean ok = MaitoAppPrefs.savePreferences(this, pseudo, lang, isDark);

        String token = etToken.getText().toString();
        if (!token.isEmpty()) {
            try {
                MaitoSecurePrefs.storeToken(this, token);
            } catch (Exception e) {
                printToConsole("ERREUR Chiffrement : " + e.getMessage());
                return;
            }
        }

        // Sécurité : Jamais de token en clair dans les logs
        Log.i(TAG, "Preferences sauvegardées. Pseudo=" + pseudo + ", Lang=" + lang + ", Dark=" + isDark);

        try {
            TempCacheStore.saveToCache(this, "session.tmp", "Session active: " + pseudo);
            ExternalStorageHelper.exportData(this, "vault_export.txt", "Export public pour " + pseudo);
        } catch (Exception ignored) {}

        printToConsole("> Préférences verrouillées.\n> Token chiffré AES256-GCM : " + (token.isEmpty() ? "NON" : "OUI"));
    }

    private void actionLoadPrefs() {
        MaitoAppPrefs.AppConfig config = MaitoAppPrefs.loadPreferences(this);
        etPseudo.setText(config.pseudo);
        swDark.setChecked(config.isDarkMode);

        int idx = availableLangs.indexOf(config.lang);
        spLang.setSelection(Math.max(idx, 0));

        int tokenLength = 0;
        try {
            String token = MaitoSecurePrefs.retrieveToken(this);
            tokenLength = token.length();
        } catch (Exception ignored) {}

        Log.i(TAG, "Chargement préférences. TokenLength=" + tokenLength);
        printToConsole("> Chargement réussi.\n> Pseudo: " + config.pseudo + "\n> Longueur du token secret: " + tokenLength + " chars.");
    }

    private void actionSaveJson() {
        List<SecureUser> users = Arrays.asList(
                new SecureUser("UID-01", "AdminMaito", 99),
                new SecureUser("UID-02", "AgentX", 5)
        );

        try {
            SecureUsersJsonStore.saveUsers(this, users);
            InternalDataStore.saveTextUtf8(this, "vault_log.txt", "Opération JSON réussie.");
            printToConsole("> Fichier JSON généré (Espace Interne Sécurisé).");
        } catch (Exception e) {
            printToConsole("Erreur écriture interne : " + e.getMessage());
        }
    }

    private void actionLoadJson() {
        List<SecureUser> users = SecureUsersJsonStore.loadUsers(this);
        String logNote;
        try {
            logNote = InternalDataStore.loadTextUtf8(this, "vault_log.txt");
        } catch (Exception e) {
            logNote = "(Fichier log absent)";
        }

        StringBuilder sb = new StringBuilder("> Lecture JSON Interne:\n> Note: " + logNote + "\n");
        for (SecureUser u : users) {
            sb.append("- [").append(u.id).append("] ").append(u.pseudo).append(" (Lvl: ").append(u.securityLevel).append(")\n");
        }
        printToConsole(sb.toString());
    }

    private void actionClearAll() {
        MaitoAppPrefs.wipePreferences(this);
        try {
            MaitoSecurePrefs.destroyVault(this);
        } catch (Exception ignored) {}
        
        SecureUsersJsonStore.deleteUsers(this);
        InternalDataStore.deleteFile(this, "vault_log.txt");
        ExternalStorageHelper.deleteData(this, "vault_export.txt");
        
        int cacheDeleted = TempCacheStore.purgeCache(this);

        etPseudo.setText("");
        etToken.setText("");
        swDark.setChecked(false);
        spLang.setSelection(0);

        Log.w(TAG, "PURGE COMPLÈTE EFFECTUÉE.");
        printToConsole("> TOUTES LES DONNÉES ONT ÉTÉ PURGÉES.\n> Fichiers internes supprimés.\n> Cache purgé (" + cacheDeleted + " fichier(s)).\n> Vault détruit.");
    }

    private void printToConsole(String msg) {
        tvConsole.setText(msg);
    }
}
