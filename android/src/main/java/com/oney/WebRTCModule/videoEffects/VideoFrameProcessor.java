package com.oney.WebRTCModule.videoEffects;

import org.webrtc.SurfaceTextureHelper;
import org.webrtc.VideoFrame;

/**
 * Interface contains process method to process VideoFrame.
 * The caller takes ownership of the object.
 */
public interface VideoFrameProcessor {
    /**
     * Applies the image processing algorithms to the frame. Returns the processed frame.
     * The caller is responsible for releasing the returned frame.
     * @param frame raw videoframe which need to be processed
     * @param textureHelper
     * @return processed videoframe which will rendered
     */
    public VideoFrame process(VideoFrame frame, SurfaceTextureHelper textureHelper);

    /**
     * Called after the last frame, when the effects of the track change or the track is disposed.
     * Override it to free the resources of the processor. Called on the WebRTCModule executor thread.
     */
    default void release() {}
}
