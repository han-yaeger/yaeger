package com.github.hanyaeger.api.entities.impl;

import com.github.hanyaeger.api.Coordinate2D;
import com.github.hanyaeger.api.Size;
import com.github.hanyaeger.api.entities.ContinuousRotatable;
import com.github.hanyaeger.core.UpdateDelegator;
import com.github.hanyaeger.core.Updater;
import com.github.hanyaeger.core.entities.EntityCollection;
import com.github.hanyaeger.core.entities.motion.BufferedMovable;
import com.github.hanyaeger.core.entities.motion.EntityMotionInitBuffer;
import com.github.hanyaeger.core.entities.motion.MotionApplier;
import com.google.inject.Inject;
import com.google.inject.Injector;

import java.util.Optional;

/**
 * A {@link DynamicVideoEntity} extends {@link VideoEntity} with movement and per-frame updates.
 */
public abstract class DynamicVideoEntity extends VideoEntity implements UpdateDelegator, BufferedMovable, ContinuousRotatable {

    private MotionApplier motionApplier;
    private Updater updater;
    private Optional<EntityMotionInitBuffer> buffer = Optional.of(new EntityMotionInitBuffer());
    private double rotationSpeed;

    /**
     * Create a dynamic video entity at the given location using the video's original dimensions.
     *
     * @param resource the video file path, relative to the resources folder
     * @param initialLocation the initial location of this entity
     */
    protected DynamicVideoEntity(final String resource, final Coordinate2D initialLocation) {
        super(resource, initialLocation);
    }

    /**
     * Create a dynamic video entity at the given location and size.
     *
     * @param resource the video file path, relative to the resources folder
     * @param initialLocation the initial location of this entity
     * @param size the dimensions at which the video should be displayed
     */
    protected DynamicVideoEntity(final String resource, final Coordinate2D initialLocation, final Size size) {
        super(resource, initialLocation, size);
    }

    @Override
    public MotionApplier getMotionApplier() {
        return motionApplier;
    }

    @Override
    public Updater getUpdater() {
        return updater;
    }

    @Override
    public void init(final Injector injector) {
        super.init(injector);

        buffer.ifPresent(entityMotionInitBuffer -> {
            entityMotionInitBuffer.setMotionApplier(motionApplier);
            entityMotionInitBuffer.init(injector);
        });
        buffer = Optional.empty();
    }

    @Override
    public final void update(final long timestamp) {
        getUpdater().update(timestamp);
    }

    @Override
    public void addToEntityCollection(final EntityCollection collection) {
        collection.addDynamicEntity(this);
    }

    @Override
    public Optional<EntityMotionInitBuffer> getBuffer() {
        return buffer;
    }

    @Override
    public void setRotationSpeed(final double rotationSpeed) {
        this.rotationSpeed = rotationSpeed;
    }

    @Override
    public double getRotationSpeed() {
        return rotationSpeed;
    }

    @Inject
    @Override
    public void setMotionApplier(final MotionApplier motionApplier) {
        this.motionApplier = motionApplier;
    }

    /**
     * Set the {@link Updater} used to update this entity.
     * <p>
     * This method is part of the internal API and should not be used by game implementations.
     *
     * @param updater an instance of {@link Updater}
     */
    @Inject
    public void setUpdater(final Updater updater) {
        this.updater = updater;
    }
}
