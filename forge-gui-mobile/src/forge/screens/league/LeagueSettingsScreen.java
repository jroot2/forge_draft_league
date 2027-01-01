package forge.screens.league;

import forge.gamemodes.league.LeaguePoolArt;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;
import forge.toolbox.FCheckBox;

/** League-specific options only; ordinary Forge settings and other modes are unchanged. */
final class LeagueSettingsScreen extends LeaguePage {
    LeagueSettingsScreen() { super(t("common.settings")); }

    @Override protected void build() {
        FCheckBox art = addRow(new FCheckBox(t("league.settings.art"), LeaguePoolArt.enabled()));
        art.setCommand(e -> LeaguePoolArt.setEnabled(art.isSelected()));
        text(t("league.settings.art.note"));
        FCheckBox custom = addRow(new FCheckBox(t("league.settings.custom"),
                FModel.getPreferences().getPrefBoolean(FPref.LEAGUE_CUSTOM_PACKS)));
        custom.setCommand(e -> {
            FModel.getPreferences().setPref(FPref.LEAGUE_CUSTOM_PACKS, custom.isSelected());
            FModel.getPreferences().save();
        });
        text(t("league.settings.custom.note"));
    }
}
