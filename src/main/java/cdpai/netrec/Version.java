package cdpai.netrec;

import jarrunner.jr.apputils.JrApp;
import picocli.CommandLine.IVersionProvider;
import java.util.Objects;

/** The version this netrec really is: what the release exe says (jr passes it in), else the jar's manifest, which
 *  carries the pom version. Never a literal in the source, which is how 0.3 came to call itself 0.2. */
public final class Version implements IVersionProvider {
    public static final String VALUE = JrApp.appVersion()
        .orElseGet(() -> Objects.requireNonNullElse(Version.class.getPackage().getImplementationVersion(), "dev"));

    public String[] getVersion() { return new String[] { "netrec " + VALUE }; }
}
