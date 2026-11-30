package ph.com.guanzongroup.cas.porc;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Types;

/**
 * Writes the column metadata a model reads in initialize()
 * (sys.default.path.metadata + name + ".xml"), so models can be built
 * without the real metadata folder.
 */
public final class Metadata {

    private Metadata() {
    }

    /** A temporary metadata folder, set as sys.default.path.metadata. */
    public static File folder() throws IOException {
        File loDir = Files.createTempDirectory("porc-meta").toFile();
        loDir.deleteOnExit();
        System.setProperty("sys.default.path.metadata", loDir.getAbsolutePath() + File.separator);
        return loDir;
    }

    /** Column types follow the name prefix: s = varchar, n = decimal, d = timestamp, c = char. */
    public static void write(File foDir, String fsName, String... faColumns) throws IOException {
        StringBuilder loXML = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<metadata>\n");
        for (String lsColumn : faColumns) {
            int lnType;
            int lnLength;
            switch (lsColumn.charAt(0)) {
                case 'n':
                    lnType = Types.DECIMAL;
                    lnLength = 12;
                    break;
                case 'd':
                    lnType = Types.TIMESTAMP;
                    lnLength = 19;
                    break;
                case 'c':
                    lnType = Types.CHAR;
                    lnLength = 1;
                    break;
                default:
                    lnType = Types.VARCHAR;
                    lnLength = 64;
            }
            loXML.append("  <column><COLUMN_NAME>").append(lsColumn).append("</COLUMN_NAME>")
                    .append("<COLUMN_LABEL>").append(lsColumn).append("</COLUMN_LABEL>")
                    .append("<DATA_TYPE>").append(lnType).append("</DATA_TYPE>")
                    .append("<NULLABLE>1</NULLABLE>")
                    .append("<LENGTH>").append(lnLength).append("</LENGTH>")
                    .append("<PRECISION>").append(lnLength).append("</PRECISION>")
                    .append("<SCALE>").append(lnType == Types.DECIMAL ? 2 : 0).append("</SCALE></column>\n");
        }
        loXML.append("</metadata>\n");
        File loFile = new File(foDir, fsName + ".xml");
        Files.write(loFile.toPath(), loXML.toString().getBytes(StandardCharsets.UTF_8));
        loFile.deleteOnExit();
    }

    /** The Inventory columns the models touch. */
    public static final String[] INVENTORY = {"sStockIDx", "sBarCodex", "sDescript", "sAltBarCd", "sBrandIDx", "sModelIDx",
        "sColorIDx", "sMeasurID", "sInvTypCd", "sVrntIDxx", "sSupersed", "sCategCd1", "sCategCd2", "sCategCd3", "sCategCd4",
        "sIndstCdx", "nUnitPrce", "nSelPrice", "nDiscLev1", "nDiscLev2", "nDiscLev3", "nDealrDsc", "nMinLevel", "nMaxLevel", "nShlfLife", "cComboInv", "cWthPromo",
        "cSerialze", "cUnitType", "cInvStatx", "cRecdStat", "sModified", "dModified"};

    /** The Inventory_Child_Unit columns. */
    public static final String[] CHILD_UNIT = {"sStockIDx", "sCnvrsnID", "nEntryNox", "cRecdStat", "sModified", "dModified"};
}
