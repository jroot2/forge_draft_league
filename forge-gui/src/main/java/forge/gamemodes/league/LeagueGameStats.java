/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/match/GameStats.java
 * Modified for Forge Draft League: extract original mission counters and match aggregation; omit unrelated postgame presentation, keep event subscription and native bridge.
 */
package forge.gamemodes.league;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import com.google.common.eventbus.Subscribe;
import forge.game.Game;
import forge.game.Match;
import forge.game.event.GameEvent;
import forge.game.event.GameEventCardChangeZone;
import forge.game.event.GameEventPlayerDamaged;
import forge.game.event.GameEventPlayerLivesChanged;
import forge.game.event.GameEventSpellAbilityCast;
import forge.game.player.PlayerView;
import forge.game.spellability.SpellAbility;
import forge.game.zone.ZoneType;

/** League mission statistics, collected from Forge's game events without modifying gameplay. */
public final class LeagueGameStats {
    private static final Map<Game, LeagueGameStats> BY_GAME = new WeakHashMap<>();
    private static final Map<Match, List<LeagueGameStats>> BY_MATCH = new WeakHashMap<>();

    private final WeakReference<Game> game;
    private final Map<Integer, Integer> damageToPlayersBy = new HashMap<>();
    private final Map<Integer, Integer> spellsCast = new HashMap<>();
    private final Map<Integer, Integer> countered = new HashMap<>();
    private final Map<Integer, Integer> creaturesDied = new HashMap<>();
    private final Map<Integer, Integer> lifeGained = new HashMap<>();

    private LeagueGameStats(final Game game) {
        this.game = new WeakReference<>(game);
    }

    /** Attach once to each game, before playing; native match launch/return will call this. */
    public static void attach(final Game game) {
        if (game == null) return;
        synchronized (BY_GAME) {
            if (BY_GAME.containsKey(game)) return;
            final LeagueGameStats stats = new LeagueGameStats(game);
            BY_GAME.put(game, stats);
            BY_MATCH.computeIfAbsent(game.getMatch(), m -> new ArrayList<>()).add(stats);
            game.subscribeToEvents(stats);
        }
    }

    @Subscribe
    public void receive(final GameEvent ev) {
        try {
            if (ev instanceof GameEventPlayerDamaged d) {
                onPlayerDamaged(d);
            } else if (ev instanceof GameEventPlayerLivesChanged l) {
                onLife(l);
            } else if (ev instanceof GameEventSpellAbilityCast c) {
                onCast(c);
            } else if (ev instanceof GameEventCardChangeZone z) {
                onZone(z);
            }
        } catch (RuntimeException e) {
            // Statistics must never interrupt a game.
        }
    }

    private synchronized void onPlayerDamaged(final GameEventPlayerDamaged d) {
        if (d.amount() <= 0 || d.target() == null) return;
        final PlayerView by = d.source() == null ? null : d.source().getController();
        if (by != null) {
            damageToPlayersBy.merge(player(by), d.amount(), Integer::sum);
        }
    }

    private static int player(final PlayerView p) { return p.getId(); }

    private synchronized void onLife(final GameEventPlayerLivesChanged l) {
        if (l.player() != null && l.newLives() > l.oldLives()) {
            lifeGained.merge(player(l.player()), l.newLives() - l.oldLives(), Integer::sum);
        }
    }

    private synchronized void onCast(final GameEventSpellAbilityCast c) {
        if (c.sa() == null || !c.sa().isSpell() || c.sa().getHostCard() == null) {
            return;
        }
        final PlayerView by = c.sa().getHostCard().getController();
        if (by != null) {
            spellsCast.merge(player(by), 1, Integer::sum);
        }
    }

    private synchronized void onZone(final GameEventCardChangeZone z) {
        if (z.card() == null || z.from() == null) {
            return;
        }
        final ZoneType from = z.from().zoneType();
        final ZoneType to = z.to() == null ? null : z.to().zoneType();
        // Una criatura que se muere.
        if (from == ZoneType.Battlefield && to == ZoneType.Graveyard
                && z.card().getCurrentState() != null && z.card().getCurrentState().isCreature()) {
            final PlayerView owner = z.card().getOwner();
            if (owner != null) {
                creaturesDied.merge(player(owner), 1, Integer::sum);
            }
        }
        // Algo que sale de la pila mientras OTRA cosa resuelve: quitado por ella.
        if (from == ZoneType.Stack && to != ZoneType.Battlefield && to != ZoneType.Stack) {
            final Game g = game.get();
            if (g == null || !g.getStack().isResolving()) {
                return;
            }
            final SpellAbility resolving = g.getStack().peekAbility();
            if (resolving == null || resolving.getHostCard() == null
                    || resolving.getHostCard().getId() == z.card().getId()
                    || resolving.getActivatingPlayer() == null) {
                return;
            }
            countered.merge(player(PlayerView.get(resolving.getActivatingPlayer())), 1, Integer::sum);
        }
    }

    public record Totals(int damage, int spells, int kills, int lifeGained, int countered) {
    }

    public synchronized Totals totalsOf(final PlayerView you) {
        if (you == null) {
            return null;
        }
        final int id = you.getId();
        int kills = 0;
        for (final Map.Entry<Integer, Integer> e : creaturesDied.entrySet()) {
            kills += e.getKey() == id ? 0 : e.getValue();
        }
        return new Totals(damageToPlayersBy.getOrDefault(id, 0), spellsCast.getOrDefault(id, 0), kills,
                lifeGained.getOrDefault(id, 0), countered.getOrDefault(id, 0));
    }

    public static Totals totalsOf(final forge.game.Match match, final PlayerView you) {
        final List<LeagueGameStats> games;
        synchronized (BY_GAME) {
            final List<LeagueGameStats> recorded = match == null || you == null ? null : BY_MATCH.get(match);
            games = recorded == null ? null : new ArrayList<>(recorded);
        }
        if (games == null) {
            return null;
        }
        Totals sum = new Totals(0, 0, 0, 0, 0);
        for (final LeagueGameStats g : games) {
            // El asiento lleva el mismo numero en todas las partidas del partido.
            final Totals t = g.totalsOf(you);
            sum = new Totals(sum.damage + t.damage, sum.spells + t.spells, sum.kills + t.kills,
                    sum.lifeGained + t.lifeGained, sum.countered + t.countered);
        }
        return sum;
    }

}
