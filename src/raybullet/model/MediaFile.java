package raybullet.model;

/**
 * Model class for the Multimedia Player system.
 * Represents the data of a media file.
 */
public class MediaFile {
    private String filename;
    private String format;
    private int durationSeconds;

    public MediaFile(String filename, String format, int durationSeconds) {
        this.filename = filename;
        this.format = format;
        this.durationSeconds = durationSeconds;
    }

    public String getFilename() {
        return filename;
    }

    public String getFormat() {
        return format;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    @Override
    public String toString() {
        return filename + " [" + format + "] - " + durationSeconds + "s";
    }
}
