package alphaflow;

public class AIHelper {
    private String configPath;
    private String logPath;

    public AIHelper(String configPath, String logPath) {
        this.configPath = configPath;
        this.logPath = logPath;
    }

    public boolean isConfigured() {
        return false;
    }

    public String ask(String prompt) throws AIServiceException {
        throw new AIServiceException("AI service not configured.");
    }
}
