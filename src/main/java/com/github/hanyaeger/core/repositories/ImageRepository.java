package com.github.hanyaeger.core.repositories;

import com.github.hanyaeger.core.Destroyable;
import com.github.hanyaeger.core.ResourceConsumer;
import com.github.hanyaeger.core.factories.image.ImageFactory;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.scene.image.Image;

import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

/**
 * An {@code ImageRepository} provides a central repository for acquiring sprites.
 */
@Singleton
public class ImageRepository implements ResourceConsumer, Destroyable {

    private final Cache<ImageKey, Image> imageCache = CacheBuilder.newBuilder()
            .weakValues()
            .build();
    private ImageFactory factory;

    /**
     * Return an {@link Image} with content loaded from the specified
     * url.
     *
     * @param url the string representing the URL to use in fetching the pixel
     *            data
     * @return an {@link Image} with content loaded from the specified url
     */
    public Image get(final String url) {
        return get(ImageKey.original(url), () -> factory.create(createPathForResource(url)));
    }

    /**
     * Construct a new {@code Image} with the specified parameters.
     *
     * @param url             the string representing the URL to use in fetching the pixel
     *                        data
     * @param requestedWidth  the image's bounding box width
     * @param requestedHeight the image's bounding box height
     * @param preserveRatio   indicates whether to preserve the aspect ratio of
     *                        the original image when scaling to fit the image within the
     *                        specified bounding box
     * @return an {@link Image} with content loaded from the specified url
     */
    public Image get(final String url, final double requestedWidth, final double requestedHeight, final boolean preserveRatio) {
        var key = ImageKey.scaled(url, requestedWidth, requestedHeight, preserveRatio);
        return get(key, () -> factory.create(createPathForResource(url), requestedWidth, requestedHeight, preserveRatio));
    }

    /**
     * Returns the number of images currently cached. Images that are no longer
     * strongly referenced elsewhere may have been garbage collected.
     *
     * @return the number of live cached images
     */
    public int size() {
        imageCache.cleanUp();
        return (int) Math.min(imageCache.size(), Integer.MAX_VALUE);
    }

    @Override
    public void destroy() {
        imageCache.invalidateAll();
        imageCache.cleanUp();
    }

    private Image get(final ImageKey key, final Supplier<Image> imageSupplier) {
        try {
            return imageCache.get(key, imageSupplier::get);
        } catch (final UncheckedExecutionException e) {
            final var cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Unable to load image for resource: " + key.resource(), cause);
        } catch (final ExecutionException e) {
            final var cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Unable to load image for resource: " + key.resource(), cause);
        }
    }

    private record ImageKey(String resource, ScaledDimensions dimensions) {

        private static ImageKey original(final String resource) {
            return new ImageKey(resource, null);
        }

        private static ImageKey scaled(
                final String resource,
                final double width,
                final double height,
                final boolean preserveRatio
        ) {
            return new ImageKey(resource, new ScaledDimensions(width, height, preserveRatio));
        }
    }

    private record ScaledDimensions(double width, double height, boolean preserveRatio) {
    }

    /**
     * Set the {@link ImageFactory} to be used.
     *
     * @param factory the {@link ImageFactory} to be used
     */
    @Inject
    public void setFactory(final ImageFactory factory) {
        this.factory = factory;
    }
}
