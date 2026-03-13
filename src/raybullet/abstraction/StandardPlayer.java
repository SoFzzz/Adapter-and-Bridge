package raybullet.abstraction;

import raybullet.implementation.IMediaEngine;
import raybullet.model.MediaFile;

public class StandardPlayer extends MediaPlayer {

    public StandardPlayer(IMediaEngine engine) {
        super(engine);
    }

    @Override
    public void play(MediaFile file) {
        // Delegate core playback to engine
        engine.startPlayback(file);
    }

    @Override
    public void stop() {
        // Delegate core stopping to engine
        engine.stopPlayback();
    }
}
