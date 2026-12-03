package com.github.hanyaeger.api.entities.impl;

import com.github.hanyaeger.api.Coordinate2D;
import com.github.hanyaeger.api.Size;
import com.github.hanyaeger.core.Updater;
import com.github.hanyaeger.core.entities.EntityCollection;
import com.github.hanyaeger.core.factories.MediaFactory;
import com.github.hanyaeger.core.entities.motion.MotionApplier;
import com.google.inject.Injector;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DynamicVideoEntityTest {

    private static final Coordinate2D LOCATION = new Coordinate2D(10, 20);
    private static final Size SIZE = new Size(320, 240);

    private Media media;
    private MediaPlayer mediaPlayer;
    private MediaView mediaView;
    private Injector injector;
    private MockedStatic<MediaFactory> mediaFactory;
    private DynamicVideoEntityImpl sut;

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
        sut = new DynamicVideoEntityImpl("video/test.mp4", LOCATION);
    }

    @AfterEach
    void tearDown() {
        mediaFactory.close();
    }

    @Test
    void createsMotionBufferBeforeInitialization() {

        // Assert
        assertTrue(sut.getBuffer().isPresent());
    }

    @Test
    void transfersBufferedMotionDuringInitialization() {
        // Arrange
        var sut = new DynamicVideoEntityImpl("video/test.mp4", LOCATION, SIZE);
        var motionApplier = mock(MotionApplier.class);
        sut.setMotionApplier(motionApplier);
        sut.setMotion(42, 90);

        // Act
        sut.init(injector);

        // Assert
        verify(motionApplier).setMotion(42, 90);
        assertTrue(sut.getBuffer().isEmpty());
    }

    @Test
    void updateDelegatesToUpdater() {
        // Arrange
        var updater = mock(Updater.class);
        sut.setUpdater(updater);

        // Act
        sut.update(123L);

        // Assert
        verify(updater).update(123L);
    }

    @Test
    void addsItselfToDynamicEntities() {
        // Arrange
        var collection = mock(EntityCollection.class);

        // Act
        sut.addToEntityCollection(collection);

        // Assert
        verify(collection).addDynamicEntity(sut);
    }

    @Test
    void storesRotationSpeed() {
        // Act
        sut.setRotationSpeed(2.5);

        // Assert
        assertEquals(2.5, sut.getRotationSpeed());
    }

    private static class DynamicVideoEntityImpl extends DynamicVideoEntity {

        DynamicVideoEntityImpl(final String resource, final Coordinate2D location) {
            super(resource, location);
        }

        DynamicVideoEntityImpl(final String resource, final Coordinate2D location, final Size size) {
            super(resource, location, size);
        }

        @Override
        public String createPathForResource(final String resource) {
            return "file:/" + resource;
        }
    }
}
