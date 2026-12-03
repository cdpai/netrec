package cdpai.netrec.cmd;

import cdpai.netrec.*;
import jarrunner.jr.apputils.Install;
import jarrunner.jr.apputils.JrApp;
import picocli.CommandLine.*;
import java.util.concurrent.Callable;

@Command(name = "install", description = "Install this netrec: copy the exe to the standard place for programs and put it "
    + "first on the PATH. Also takes away an old zip install (0.2 and earlier), so only one netrec is left. "
    + "Running it again repairs the install. Recordings and settings in ~/cdpai/netrec are kept.")
public final class InstallCmd implements Callable<Integer> {
    @Option(names = "--uninstall", description = "remove what install made (recordings and settings are kept)")
    boolean uninstall;

    public Integer call() {
        if (Daemon.stop()) System.out.println("stopped the daemon, so the next command starts on this version");
        if (uninstall) return Install.uninstall("netrec", System.out::println).ok() ? 0 : 1;
        if (JrApp.exe().isEmpty()) {
            System.err.println("install copies the running netrec exe, and this netrec was not started from one.");
            System.err.println("Download netrec.exe from " + UpdateCmd.RELEASES + " and run: netrec.exe install");
            return 2;
        }
        var r = Install.app("netrec").displayName("netrec").description("netrec - record browser network traffic")
            .menuShortcut(false).desktopShortcut(false).log(System.out::println).run();
        if (!r.ok()) return 1;
        OldZipInstalls.remove();
        System.out.println();
        System.out.println("  netrec is installed: " + r.command());
        System.out.println("  It works through cdpgate, which must be running: https://github.com/cdpai/gate/releases/latest");
        System.out.println("  Open a new terminal, then: netrec config");
        System.out.println("  To update later: netrec update");
        return 0;
    }
}
