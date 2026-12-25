package antan.competitivetoolkit.config;

public final class ClientConfig implements ValidatedConfig {
    private boolean guiAnimations = true;
    private boolean guiSounds = true;

    @Override
    public void validate() {
    }

    public boolean guiAnimations() {
        return guiAnimations;
    }

    public boolean guiSounds() {
        return guiSounds;
    }
}
