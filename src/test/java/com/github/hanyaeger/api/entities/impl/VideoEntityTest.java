package com.github.hanyaeger.api.entities.impl;

import com.github.hanyaeger.api.Coordinate2D;
import com.github.hanyaeger.api.Size;
import com.github.hanyaeger.core.factories.MediaFactory;
import com.google.inject.Injector;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class VideoEntityTest {

    private static final String RESOURCE = "video/test.mp4";
    private static final Coordinate2D LOCATION = new Coordinate2D(10, 20);
    private static final Size SIZE = new Size(320, 240);

    private Media media;
    private MediaPlayer mediaPlayer;
    private MediaView mediaView;
    private Injector injector;
    private MockedStatic<MediaFactory> mediaFactory;

    @BeforeEach
    void setUp() {
        media = mock(Media.class);
        mediaPlayer = mock(MediaPlayer.class);
        mediaView = mock(MediaView.class);
        injector = mock(Injector.class);
        mediaFactory = mockStatic(MediaFactory.class);
        mediaFactory.when(() -> MediaFactory.createMedia(anyString())).thenReturn(media);
        mediaFactory.when(() -> MediaFactory.createMediaPlayer(media)).thenReturn(mediaPlayer);
        mediaFactory.when(() -> MediaFactory.createMediaView(mediaPlayer)).thenReturn(mediaView);
    }

    @AfterEach
    void tearDown() {
        mediaFactory.close();
    }

    @Test
    void getNodeIsEmptyBeforeInitialization() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);

        // Act

        // Assert
        assertTrue(sut.getNode().isEmpty());
    }

    @Test
    void initCreatesAndPlaysVideo() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);

        // Act
        sut.init(injector);

        // Assert
        mediaFactory.verify(() -> MediaFactory.createMedia(anyString()));
        mediaFactory.verify(() -> MediaFactory.createMediaPlayer(media));
        mediaFactory.verify(() -> MediaFactory.createMediaView(mediaPlayer));
        verify(mediaPlayer).setCycleCount(1);
        verify(mediaPlayer).setVolume(1D);
        verify(mediaPlayer).play();
        assertTrue(sut.getNode().isPresent());
    }

    @Test
    void initAppliesConfiguredSizeAndCycleCount() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION, SIZE);
        sut.setCycleCount(MediaPlayer.INDEFINITE);
        sut.setVolume(0.5D);

        // Act
        sut.init(injector);

        // Assert
        verify(mediaView).setFitWidth(SIZE.width());
        verify(mediaView).setFitHeight(SIZE.height());
        verify(mediaPlayer).setCycleCount(MediaPlayer.INDEFINITE);
        verify(mediaPlayer).setVolume(0.5D);
    }

    @Test
    void controlsDelegateToMediaPlayer() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);
        sut.init(injector);

        // Act
        sut.pause();
        sut.stop();
        sut.play();

        // Assert
        verify(mediaPlayer).pause();
        verify(mediaPlayer).stop();
        verify(mediaPlayer, times(2)).play();
    }

    @Test
    void playbackSettingsCanBeChangedAfterInitialization() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);
        sut.init(injector);

        // Act
        sut.setCycleCount(3);
        sut.setVolume(0.25D);
        sut.setPreserveAspectRatio(false);

        // Assert
        verify(mediaPlayer).setCycleCount(3);
        verify(mediaPlayer).setVolume(0.25D);
        verify(mediaView).setPreserveRatio(false);
    }

    @Test
    void rejectsInvalidCycleCount() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.setCycleCount(0));
        assertThrows(IllegalArgumentException.class, () -> sut.setCycleCount(-2));
    }

    @Test
    void setAnchorLocationUpdatesMediaView() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);
        sut.init(injector);
        var newLocation = new Coordinate2D(30, 40);

        // Act
        sut.setAnchorLocation(newLocation);

        // Assert
        verify(mediaView).setX(newLocation.getX());
        verify(mediaView).setY(newLocation.getY());
    }

    @Test
    void removeStopsAndDisposesMediaPlayer() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);
        sut.init(injector);

        // Act
        sut.remove();

        // Assert
        verify(mediaPlayer).stop();
        verify(mediaPlayer).dispose();
        verify(mediaView).setMediaPlayer(null);
    }

    @Test
    void controlsBeforeInitializationDoNotFail() {
        // Arrange
        var sut = new VideoEntityImpl(RESOURCE, LOCATION);

        // Act & Assert
        assertDoesNotThrow(() -> {
            sut.play();
            sut.pause();
            sut.stop();
        });
    }

    private static class VideoEntityImpl extends VideoEntity {

        VideoEntityImpl(final String resource, final Coordinate2D location) {
            super(resource, location);
        }

        VideoEntityImpl(final String resource, final Coordinate2D location, final Size size) {
            super(resource, location, size);
        }

        @Override
        public String createPathForResource(final String resource) {
            return "file:/" + resource;
        }
    }
}
