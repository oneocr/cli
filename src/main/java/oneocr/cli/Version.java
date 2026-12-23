package oneocr.cli;

import java.io.IOException;
import java.util.Properties;

import picocli.CommandLine.IVersionProvider;

/** The version Maven wrote into the jar, so that it need not be kept in the code as well. */
final class Version implements IVersionProvider {
    static final String FILE = "/META-INF/maven/io.github.oneocr/oneocr-cli/pom.properties";

    @Override
    public String[] getVersion() throws IOException {
        try (var in = Version.class.getResourceAsStream(FILE)) {
            var properties = new Properties();
            if (in != null) properties.load(in);
            return new String[]{"1ocr " + properties.getProperty("version", "(not built by Maven)")};
        }
    }
}
