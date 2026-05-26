# MAITO'S SECURE STORAGE 🔒
>### Auteur : AIT OURAJLI MOHAMED

Bienvenue dans le dépôt officiel de **MAITO'S SECURE VAULT** (Implémentation du LAB 14). Ce projet Android hors-ligne a pour objectif de démontrer l'utilisation exhaustive et sécurisée de toutes les méthodes de persistance locale disponibles sous Android.

## 📸 Aperçu de l'interface "Coffre-Fort"

![Screenshot Maito's Secure Storage](screenshot.png)

## 🛡️ Bonnes Pratiques de Sécurité Implémentées

Ce projet respecte de strictes directives de sécurité pour le stockage des données locales :

### 1. `EncryptedSharedPreferences` (Le Coffre-Fort)
Le **Token Secret** n'est **JAMAIS** stocké en clair.
- Il est chiffré en utilisant `AES256_GCM` et `AES256_SIV` grâce à la bibliothèque officielle `androidx.security:security-crypto`.
- La clé de chiffrement maîtresse (`MasterKey`) est générée et protégée de manière matérielle par le **Keystore d'Android**.

### 2. Contrôle Strict des Logs (Logcat)
- Aucune donnée sensible (comme le token) n'est imprimée dans le Logcat.
- Le système logge uniquement des informations de débogage publiques (comme la *longueur* du token ou le statut de l'opération).

### 3. Fichiers Internes & Cache (Sans Permissions)
- L'historique et les journaux de session (`vault_log.txt`) ainsi que les structures JSON d'utilisateurs (`secure_users_vault.json`) sont stockés dans le dossier privé de l'application en utilisant `Context.MODE_PRIVATE`.
- Un cache temporaire (`session.tmp`) est exploité avec `getCacheDir()` et peut être purgé à tout moment.
- Ces fichiers internes sont inaccessibles aux autres applications (non rootées).

### 4. Interface Homme-Machine (IHM)
- L'interface a été conçue sur un modèle sombre, imitant une console de terminal pirate/sécurisée.
- L'entrée du Token est masquée par un input de type `textPassword`.
- Un bouton d'urgence permet de purger absolument toutes les données de l'application instantanément.

## 🏗️ Architecture du Code (Packages)

Le code est rigoureusement séparé par type de stockage :
- `com.maito.securestorage.ui` : Interface principale (`MainActivity`) et vue XML.
- `com.maito.securestorage.prefs` : Préférences publiques (`MaitoAppPrefs`) et privées chiffrées (`MaitoSecurePrefs`).
- `com.maito.securestorage.files` : Stockage JSON et fichiers texte UTF-8 en interne.
- `com.maito.securestorage.cache` : Gestion du stockage éphémère.
- `com.maito.securestorage.external` : Export vers le stockage spécifique à l'application.
- `com.maito.securestorage.models` : Le modèle `SecureUser`.

## 🚀 Installation

Puisqu'aucune connexion internet n'est requise, il vous suffit de :
1. Cloner ce dépôt.
2. Ouvrir le projet avec **Android Studio** (Minimum SDK 24).
3. Compiler et lancer sur votre téléphone ou émulateur.
4. Explorer le "Device File Explorer" d'Android Studio (dans `/data/data/com.maito.securestorage/files` et `/cache`) pour voir vos données s'inscrire au fur et à mesure de vos actions !

---
*Projet réalisé pour la validation du module de persistance et de sécurité Android.*
