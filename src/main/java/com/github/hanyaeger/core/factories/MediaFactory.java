package com.github.hanyaeger.core.factories;

import com.google.inject.Singleton;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

/**
 * A {@code MediaFactory} should be used for creating instances of {@link Media},
 * {@link MediaPlayer}, and {@link MediaView}.
 */
@Singleton
public class MediaFactory {

    /**
     * Constructs {@link javafx.scene.media.Media} with content loaded from the specified
     * url.
     *
     * @param url the string representing the URL to use as a media file
     * @return an instance of {@link javafx.scene.media.Media}
     * @throws NullPointerException     if URL is null
     * @throws IllegalArgumentException if URL is invalid or unsupported
     */
    public static Media createMedia(String url) {
        return new Media(url);
    }

    /**
     * Construct a new {@link MediaPlayer} for the specified media.
     *
     * @param media the {@link Media} for which a {@link MediaPlayer} should be created
     * @return The requested {@link MediaPlayer}.
     * @throws NullPointerException if media is null
     */
    public static MediaPlayer createMediaPlayer(final Media media) {
        return new MediaPlayer(media);
    }

    /**
     * Construct a new {@link MediaView} for the specified {@link MediaPlayer}.
     *
     * @param mediaPlayer the {@link MediaPlayer} to display
     * @return the requested {@link MediaView}
     */
    public static MediaView createMediaView(final MediaPlayer mediaPlayer) {
        var mediaView = new MediaView(mediaPlayer);
        mediaView.setManaged(false);
        mediaView.setFocusTraversable(false);
        return mediaView;
    }
}
