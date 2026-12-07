package com.github.hanyaeger.api.entities.impl;

import com.github.hanyaeger.api.Coordinate2D;
import com.github.hanyaeger.api.Size;
import com.github.hanyaeger.api.entities.YaegerEntity;
import com.github.hanyaeger.core.ResourceConsumer;
import com.github.hanyaeger.core.factories.MediaFactory;
import com.google.inject.Injector;
import javafx.scene.Node;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

import java.util.Optional;

/**
 * A {@link VideoEntity} displays and plays a video resource on a scene. Playback starts
 * when the entity is initialized and plays once by default. The video resource must be
 * available on the class path.
 */
public abstract class VideoEntity extends YaegerEntity implements ResourceConsumer {

    private final String resource;
    private final Size size;
    private int cycleCount = 1;
    private double volume = 1D;
    private boolean preserveAspectRatio = true;
    private Optional<MediaView> mediaView = Optional.empty();
    private Optional<MediaPlayer> mediaPlayer = Optional.empty();

    /**
     * Create a video entity at the given location using the video's original dimensions.
     *
     * @param resource the video file path, relative to the resources folder
     * @param initialLocation the initial location of this entity
     */
    protected VideoEntity(final String resource, final Coordinate2D initialLocation) {
        this(resource, initialLocation, null);
    }

    /**
     * Create a video entity at the given location and size.
     *
     * @param resource the video file path, relative to the resources folder
     * @param initialLocation the initial location of this entity
     * @param size the dimensions at which the video should be displayed
     */
    protected VideoEntity(final String resource, final Coordinate2D initialLocation, final Size size) {
        super(initialLocation);
        this.resource = resource;
        this.size = size;
    }

    @Override
    public void init(final Injector injector) {
        var media = MediaFactory.createMedia(createPathForResource(resource));
        var player = MediaFactory.createMediaPlayer(media);
        var view = MediaFactory.createMediaView(player);

        player.setCycleCount(cycleCount);
        player.setVolume(volume);
        view.setPreserveRatio(preserveAspectRatio);
        if (size != null) {
            view.setFitWidth(size.width());
            view.setFitHeight(size.height());
        }

        mediaPlayer = Optional.of(player);
        mediaView = Optional.of(view);

        super.init(injector);
        player.play();
    }

    /**
     * Start or resume video playback.
     */
    public void play() {
        mediaPlayer.ifPresent(MediaPlayer::play);
    }

    /**
     * Pause video playback.
     */
    public void pause() {
        mediaPlayer.ifPresent(MediaPlayer::pause);
    }

    /**
     * Stop video playback.
     */
    public void stop() {
        mediaPlayer.ifPresent(MediaPlayer::stop);
    }

    /**
     * Set how many times the video should play. Use {@link MediaPlayer#INDEFINITE} to loop forever.
     *
     * @param cycleCount the number of plays, or {@link MediaPlayer#INDEFINITE}
     */
    public void setCycleCount(final int cycleCount) {
        if (cycleCount < 1 && cycleCount != MediaPlayer.INDEFINITE) {
            throw new IllegalArgumentException("Cycle count must be positive or MediaPlayer.INDEFINITE.");
        }
        this.cycleCount = cycleCount;
        mediaPlayer.ifPresent(player -> player.setCycleCount(cycleCount));
    }

    /**
     * Set the video's playback volume. The value is clamped by JavaFX to the range [0.0, 1.0].
     *
     * @param volume the playback volume
     */
    public void setVolume(final double volume) {
        this.volume = volume;
        mediaPlayer.ifPresent(player -> player.setVolume(volume));
    }

    /**
     * Return the video's playback volume.
     *
     * @return the playback volume
     */
    public double getVolume() {
        return mediaPlayer.map(MediaPlayer::getVolume).orElse(volume);
    }

    /**
     * Preserve the video's aspect ratio when displaying it at a specified size.
     *
     * @param preserveAspectRatio whether to preserve the video's aspect ratio
     */
    public void setPreserveAspectRatio(final boolean preserveAspectRatio) {
        this.preserveAspectRatio = preserveAspectRatio;
        mediaView.ifPresent(view -> view.setPreserveRatio(preserveAspectRatio));
    }

    @Override
    public Optional<? extends Node> getNode() {
        return mediaView;
    }

    @Override
    public final void setAnchorLocation(final Coordinate2D anchorLocation) {
        super.setAnchorLocation(anchorLocation);
        mediaView.ifPresent(view -> {
            view.setX(anchorLocation.getX());
            view.setY(anchorLocation.getY());
        });
    }

    @Override
    public final void remove() {
        mediaPlayer.ifPresent(player -> {
            player.stop();
            player.dispose();
        });
        mediaView.ifPresent(view -> view.setMediaPlayer(null));
        super.remove();
    }
}
