package com.oney.WebRTCModule.videoEffects;

import android.util.Log;

import org.webrtc.SurfaceTextureHelper;
import org.webrtc.ThreadUtils;
import org.webrtc.VideoFrame;
import org.webrtc.VideoProcessor;
import org.webrtc.VideoSink;

import java.util.List;

/**
 * Lightweight abstraction for an object that can receive video frames, process and add effects in
 * them, and pass them on to another object.
 */
public class VideoEffectProcessor implements VideoProcessor {
    private static final String TAG = VideoEffectProcessor.class.getSimpleName();

    private VideoSink mSink;
    final private SurfaceTextureHelper textureHelper;
    final private List<VideoFrameProcessor> videoFrameProcessors;

    public VideoEffectProcessor(List<VideoFrameProcessor> processors, SurfaceTextureHelper textureHelper) {
        this.textureHelper = textureHelper;
        this.videoFrameProcessors = processors;
    }

    @Override
    public void onCapturerStarted(boolean success) {}

    @Override
    public void onCapturerStopped() {}

    @Override
    public void setSink(VideoSink sink) {
        mSink = sink;
    }

    /**
     * Called just after the frame is captured.
     * Will process the VideoFrame with the help of VideoFrameProcessor and send the processed
     * VideoFrame back to webrtc using onFrame method in VideoSink.
     * @param frame raw VideoFrame received from webrtc.
     */
    @Override
    public void onFrameCaptured(VideoFrame frame) {
        frame.retain();
        VideoFrame outputFrame = frame;
        for (VideoFrameProcessor processor : this.videoFrameProcessors) {
            VideoFrame inputFrame = outputFrame;
            outputFrame = processor.process(inputFrame, textureHelper);
            inputFrame.release();

            if (outputFrame == null) {
                mSink.onFrame(frame);
                return;
            }
        }

        mSink.onFrame(outputFrame);
        outputFrame.release();
    }

    /**
     * Releases the frame processors on the capture thread, where their GL context is current.
     * Call it only after the video source stops sending frames here.
     */
    public void release() {
        ThreadUtils.invokeAtFrontUninterruptibly(textureHelper.getHandler(), () -> {
            for (VideoFrameProcessor processor : this.videoFrameProcessors) {
                try {
                    processor.release();
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to release video frame processor " + processor.getClass().getName(), t);
                }
            }
        });
    }
}
