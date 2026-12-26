package ph.com.guanzongroup.cas.porc.integration;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import org.junit.Assume;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.MiscUtil;

/**
 * Connection for the cas-porc integration tests (copied from cas-po's
 * ItDatabase). The configuration folder is given with
 * {@code -Dporc.it.config=<folder>}; without it the tests are skipped.
 */
final class ItDatabase {

    static final String CONFIG = "porc.it.config";

    private static GRiderCAS poApp;

    private ItDatabase() {
    }

    static synchronized GRiderCAS connect() {
        String lsConfig = System.getProperty(CONFIG, "").trim();
        Assume.assumeTrue("Integration tests skipped: run with -D" + CONFIG + "=<test configuration folder>.",
                !lsConfig.isEmpty());
        if (poApp != null) {
            return poApp;
        }

        System.setProperty("sys.default.path.config", lsConfig);
        System.setProperty("sys.default.path.metadata", lsConfig + "/config/metadata/new/");
        System.setProperty("sys.default.path.temp", System.getProperty("porc.it.temp", System.getProperty("java.io.tmpdir")));
        loadProperties(lsConfig);

        poApp = MiscUtil.Connect();
        assertNotNull("Unable to connect with the configuration in " + lsConfig, poApp);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> signOut(poApp)));
        return poApp;
    }

    private static void loadProperties(String fsConfig) {
        Properties loProps = new Properties();
        try (InputStream loFile = new FileInputStream(fsConfig + "/config/cas.properties")) {
            loProps.load(loFile);
        } catch (IOException ex) {
            fail("Unable to read " + fsConfig + "/config/cas.properties: " + ex.getMessage());
        }
        for (String lsKey : loProps.stringPropertyNames()) {
            if (System.getProperty(lsKey) == null) {
                System.setProperty(lsKey, loProps.getProperty(lsKey));
            }
        }
        System.setProperty("sys.default.client.token", fsConfig + "/client.token");
        System.setProperty("sys.default.access.token", fsConfig + "/access.token");
    }

    /** First value of a column, or null. */
    static String scalar(GRiderCAS foApp, String fsSQL, String fsColumn) throws SQLException {
        ResultSet loRS = foApp.executeQuery(fsSQL);
        if (loRS == null) {
            return null;
        }
        try {
            return loRS.next() ? loRS.getString(fsColumn) : null;
        } finally {
            MiscUtil.close(loRS);
        }
    }

    private static void signOut(GRiderCAS foGRider) {
        if (foGRider == null) {
            return;
        }
        try {
            foGRider.logoutUser();
        } catch (Exception ex) {
            //nothing more to do
        }
        if (foGRider.getGConnection() != null) {
            try {
                foGRider.getGConnection().close();
            } catch (Exception ex) {
                //nothing more to do
            }
        }
    }
}
