package com.oney.WebRTCModule.videoEffects;

/**
 * Factory for creating VideoFrameProcessor instances.
 */
public interface VideoFrameProcessorFactoryInterface {
    /**
     * Returns a new VideoFrameProcessor on each call, not a shared one.
     * The caller takes ownership and calls release() on it when the chain is replaced.
     */
    public VideoFrameProcessor build();
}
