package raybullet.implementation;

import raybullet.model.MediaFile;

/**
 * Bridge Implementation Interface (Implementor).
 * Defines the low-level operations that the media engines must support.
 * This is decoupled from the player abstraction.
 */
public interface IMediaEngine {
    void startPlayback(MediaFile file);
    void stopPlayback();
}
