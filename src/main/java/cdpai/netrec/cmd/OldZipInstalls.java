package cdpai.netrec.cmd;

import jarrunner.jr.apputils.Install;
import jarrunner.jr.apputils.Places;
import java.io.File;
import java.nio.file.*;
import java.util.List;

/** The zip of 0.2 and earlier: a folder put on the user PATH holding netrec.exe beside netrec.jrc and netrec.jar, a
 *  port-based browser launcher, and a desktop shortcut to it. Left in place it shadows or confuses the real install. */
final class OldZipInstalls {
    static final List<String> FILES = List.of("netrec.exe", "netrec.jar", "netrec.jrc", "install.cmd", "install.ps1",
        "start-browser-debug.cmd", "start-browser-debug.ps1", "HOWTO.md", "README.md");

    private OldZipInstalls() {}

    static void remove() {
        if (Places.os() != Places.Os.WINDOWS) return;
        var path = System.getenv("PATH");
        if (path != null) for (var entry : path.split(File.pathSeparator)) {
            if (entry.isBlank()) continue;
            var dir = Path.of(entry.trim());
            if (!Files.isRegularFile(dir.resolve("netrec.jrc")) || !Files.isRegularFile(dir.resolve("netrec.jar"))) continue;
            if (Install.removeFromUserPath(dir)) System.out.println("took the old zip install " + dir + " off your PATH");
            for (var f : FILES) quietly(dir.resolve(f));
            quietly(dir);
        }
        var lnk = Places.desktopDir().resolve("Start browser for netrec.lnk");
        if (Files.exists(lnk) && quietly(lnk)) System.out.println("removed the old desktop shortcut " + lnk);
    }

    static boolean quietly(Path p) {
        try { return Files.deleteIfExists(p); } catch (Exception inUseOrNotEmpty) { return false; }
    }
}
