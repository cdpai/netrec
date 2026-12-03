package cdpai.netrec.cmd;

import cdpai.netrec.*;
import jarrunner.jr.apputils.JrApp;
import jarrunner.jr.apputils.UpdateResult;
import jarrunner.jr.apputils.Updater;
import picocli.CommandLine.*;
import java.io.File;
import java.util.concurrent.Callable;

@Command(name = "update", description = "Update netrec to the newest release (jr checks the download's sha256 and swaps "
    + "the exe). The daemon is stopped first, so the next command runs the new version.")
public final class UpdateCmd implements Callable<Integer> {
    static final String RELEASES = "https://github.com/cdpai/netrec/releases/latest";

    @Option(names = "--check", description = "only say whether a newer release is out")
    boolean checkOnly;

    public Integer call() throws Exception {
        var exe = JrApp.exe();
        if (exe.isEmpty()) {
            System.err.println("update replaces the netrec exe, and this netrec was not started from one.");
            System.err.println("Download the newest from " + RELEASES);
            return 2;
        }
        var check = Updater.run(false, true);
        System.out.println(check.message());
        if (check.status() != UpdateResult.Status.NEWER || checkOnly) return check.ok() ? 0 : 1;
        if (Daemon.stop()) System.out.println("stopped the daemon, so it restarts on the new version");
        var r = Updater.update();
        if (!r.updated()) return r.ok() ? 0 : 1;
        System.out.println("fetching the new netrec jar now, so the next command starts at once");
        var nul = new File(System.getProperty("os.name").startsWith("Windows") ? "NUL" : "/dev/null");
        var warm = new ProcessBuilder(exe.get().toString(), "-Xjr:yes", "-Xjr:aot=false", "-V")
            .redirectInput(ProcessBuilder.Redirect.from(nul))
            .redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        if (warm.waitFor() != 0) System.out.println("the new version will fetch its jar on its first run instead");
        System.out.println("updated to " + r.latest());
        return 0;
    }
}
