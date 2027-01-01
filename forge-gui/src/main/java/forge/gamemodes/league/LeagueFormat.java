/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/match/NeoFormat.java
 * Modified for Forge Draft League: extract only the two formats supported by League; save enum names preserved.
 */
package forge.gamemodes.league;

import forge.deck.Deck;
import forge.game.GameType;
import forge.game.player.RegisteredPlayer;

/** League's Standard is ordinary Constructed, using the selected pool, not rotating Standard legality. */
public enum LeagueFormat {
    COMMANDER(GameType.Commander), ESTANDAR(GameType.Constructed);

    private final GameType gameType;
    LeagueFormat(final GameType gameType) { this.gameType = gameType; }
    public GameType getGameType() { return gameType; }
    public RegisteredPlayer register(final Deck deck, final int playerCount) {
        return this == COMMANDER ? RegisteredPlayer.forCommander(deck) : new RegisteredPlayer(deck);
    }
}
