/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/NeoText.java
 * Modified for Forge Draft League: retain source substitution and fallback; select language from native Forge preferences; isolate League-only messages.
 */
package forge.gamemodes.league;

import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class LeagueMessages {
    private static final String DEFAULT = "en-US";
    private static final Properties ENGLISH = read(DEFAULT);
    private static Properties chosen = ENGLISH;
    private static String current = DEFAULT;

    private LeagueMessages() { }

    private static Properties read(final String language) {
        final Properties p = new Properties();
        try (InputStream in = LeagueMessages.class.getResourceAsStream("/forge/gamemodes/league/lang/league-" + language + ".properties")) {
            if (in != null) {
                try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    p.load(reader);
                }
            }
        } catch (IOException e) {
            System.err.println("[league] could not read messages: " + e);
        }
        return p;
    }

    public static synchronized String get(final String key, final Object... args) {
        String language = FModel.getPreferences().getPref(FPref.UI_LANGUAGE);
        if (language == null || !language.matches("[a-z]{2}-[A-Z]{2}")) language = DEFAULT;
        if (!language.equals(current)) {
            chosen = DEFAULT.equals(language) ? ENGLISH : read(language);
            current = language;
        }
        String text = chosen.getProperty(key);
        if (text == null || text.isEmpty()) text = ENGLISH.getProperty(key, key);
        for (int i = 0; i < args.length; i++) {
            text = text.replace("{" + i + "}", args[i] == null ? "" : args[i].toString());
        }
        return text;
    }
}
