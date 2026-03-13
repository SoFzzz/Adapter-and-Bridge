package raybullet.abstraction;

import raybullet.implementation.IMediaEngine;
import raybullet.model.MediaFile;


public abstract class MediaPlayer {
    

    protected IMediaEngine engine;

    public MediaPlayer(IMediaEngine engine) {
        this.engine = engine;
    }

    /**
     * Allows changing the engine implementation dynamically at runtime.
     * @param engine the new media engine
     */
    public void setEngine(IMediaEngine engine) {
        this.engine = engine;
    }

    // Abstract methods to be defined by refined abstractions
    public abstract void play(MediaFile file);
    public abstract void stop();
}
