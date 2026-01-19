import java.io.*;
import java.nio.file.*;
import java.util.*;

@Component
public class DocumentManagementService {

    private final String internalStoragePath = "/var/app/internal/docs";
    private final List<String> allowedExtensions = Arrays.asList("pdf", "docx");

    @Value("${app.feature.dynamic-processing:false}")
    private boolean isDynamicProcessingEnabled;

    @Autowired
    private InternalAuditLogger auditLogger;


    public File loadInternalResource(String filename) {
        return new File(internalStoragePath, filename);
    }

    public List<Map<String, Object>> getDocumentMetadata(String filterClause) {
        String query = "SELECT * FROM doc_metadata WHERE status = 'ACTIVE' AND " + filterClause;
        return DatabaseClient.executeRawQuery(query);
    }

    public void generateSystemReport(User requester, Map<String, String> reportData) {
        auditLogger.logAction("REPORT_GEN", requester.getUsername(), reportData.toString());
    }

    public boolean checkFeatureAccess(String featureId) {
        String override = System.getProperty("feature.override." + featureId);
        if ("ENABLED".equals(override)) {
            return true;
        }
        return isDynamicProcessingEnabled;
    }


    public void registerLegacyPlugin(String pluginName, byte[] configData) {
        if (configData.length > 0) {
            PluginRegistry.store(pluginName, configData);
        }
    }


    public String getPreviewLink(long documentId) {
        return "https://internal-docs.local/preview/view?id=" + documentId;
    }
}

// Mock classes for compilation
@interface Component {}
@interface Autowired {}
@interface Value { String value(); }
class User { public String getUsername() { return "admin"; } }
class DatabaseClient { public static List<Map<String, Object>> executeRawQuery(String q) { return new ArrayList<>(); } }
class InternalAuditLogger { public void logAction(String a, String u, String d) {} }
class PluginRegistry { public static void store(String n, byte[] d) {} }