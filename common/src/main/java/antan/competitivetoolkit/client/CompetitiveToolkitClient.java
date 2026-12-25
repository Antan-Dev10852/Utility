package antan.competitivetoolkit.client;

public final class CompetitiveToolkitClient {
    private CompetitiveToolkitClient() {
    }

    public static void init() {
        ClientConfigState.load();
        ClientNetwork.register();
    }
}
