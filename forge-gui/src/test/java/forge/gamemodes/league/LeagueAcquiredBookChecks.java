package forge.gamemodes.league;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Executable checks for collection chronology, without the card database. */
final class LeagueAcquiredBookChecks {
    public static void main(String[] args) throws Exception {
        run();
        System.out.println("League collection chronology checks passed.");
    }

    static void run() throws Exception {
        Path dir = Files.createTempDirectory("league-book-test");
        Path file = dir.resolve("acquired.tsv");
        try {
            LeagueAcquiredBook book = new LeagueAcquiredBook();
            book.read(file.toFile());
            check(book.isEmpty(), "new ledger");
            book.update(Map.of("bolt", 1), true, 10);
            check(book.stampOf("bolt") == 0, "rebasing is not acquisition");
            book.update(Map.of("bolt", 2, "bear", 1), false, 20);
            check(book.stampOf("bolt") == 20 && book.stampOf("bear") == 20, "new copies");
            book.update(Map.of("bolt", 2, "bear", 1), false, 30);
            check(book.stampOf("bolt") == 20, "unchanged copies");
            book.update(Map.of("bolt", 1), false, 40);
            check(book.stampOf("bolt") == 20, "decreasing count");
            book.update(Map.of("bolt", 1, "bear", 1), false, 50);
            check(book.stampOf("bear") == 50, "reacquired card");
            book.update(Map.of("bolt", 4, "bear", 1, "owl", 1), true, 60);
            check(book.stampOf("bolt") == 20 && book.stampOf("owl") == 0, "loading preserves stamps");
            book.write();
            Files.writeString(file, "bad row\nnot-a-number\t1\tbroken\n", java.nio.file.StandardOpenOption.APPEND);
            LeagueAcquiredBook loaded = new LeagueAcquiredBook();
            loaded.read(file.toFile());
            check(loaded.stampOf("bolt") == 20 && loaded.stampOf("bear") == 50, "save/load");
            check(loaded.stampOf("broken") == 0, "bad row ignored");
            loaded.update(Map.of("bolt", 4, "bear", 1, "owl", 1), false, 70);
            check(loaded.stampOf("bolt") == 20, "count saved as well as timestamp");
            loaded.clear();
            loaded.write();
            book.read(file.toFile());
            check(book.isEmpty(), "clear persisted");
        } finally {
            Files.deleteIfExists(dir.resolve("acquired.tsv.tmp"));
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }

    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }
}
