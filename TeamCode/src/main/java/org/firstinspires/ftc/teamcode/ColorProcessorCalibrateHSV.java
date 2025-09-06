package org.firstinspires.ftc.teamcode;


import android.graphics.Canvas;

import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

// =========================
// VisionProcessor for 27 facelets with calibrated HSV
// =========================
public class ColorProcessorCalibrateHSV implements VisionProcessor {
    private final String name;
    private final int frameW;
    private final int frameH;

    private final Rect[] rois;
    private final String[] colors;
    private final Object snapshotLock = new Object();
    private String[] snapshot;

    public ColorProcessorCalibrateHSV(String name, int frameW, int frameH) {
        this.name = name;
        this.frameW = frameW;
        this.frameH = frameH;

        rois = new Rect[27];
        colors = new String[27];

        int faceSize = Math.min(frameH, frameW / 3);
        int faceTop = (frameH - faceSize) / 2;

        for (int faceIndex = 0; faceIndex < 3; faceIndex++) {
            int faceLeft = faceIndex * faceSize + (frameW - 3 * faceSize) / 2;
            int tile = faceSize / 3;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    int roiIndex = faceIndex * 9 + r * 3 + c;
                    int left = faceLeft + c * tile;
                    int top = faceTop + r * tile;
                    int inset = Math.max(2, tile / 10);
                    int w = Math.max(4, tile - 2 * inset);
                    int h = Math.max(4, tile - 2 * inset);
                    rois[roiIndex] = new Rect(left + inset, top + inset, w, h);
                    colors[roiIndex] = "UNKNOWN";
                }
            }
        }

        snapshot = colors.clone();
    }

    @Override
    public void init(int width, int height, CameraCalibration calibration) {

    }

    @Override
    public Object processFrame(Mat frame, long captureTimeNanos) {
        if (frame == null || frame.empty()) return null;

        Mat hsv = new Mat();
        Imgproc.cvtColor(frame, hsv, Imgproc.COLOR_RGB2HSV);

        for (int i = 0; i < rois.length; i++) {
            Rect r = rois[i];

            int left = Math.max(0, r.x);
            int top = Math.max(0, r.y);
            int width = Math.min(hsv.cols() - left, r.width);
            int height = Math.min(hsv.rows() - top, r.height);
            if (width <= 0 || height <= 0) {
                colors[i] = "OUT_OF_BOUNDS";
                continue;
            }

            Mat sub = hsv.submat(new Rect(left, top, width, height));
            Scalar avg = Core.mean(sub);
            sub.release();

            double h = avg.val[0];
            double s = avg.val[1];
            double v = avg.val[2];

            colors[i] = classifyHSV(h, s, v);
        }

        hsv.release();

        synchronized (snapshotLock) {
            snapshot = colors.clone();
        }
        return null;
    }

    @Override
    public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight, float scaleBmpPxToCanvasPx, float scaleCanvasDensity, Object userContext) {

    }

    public String[] getFaceletColorsSnapshot() {
        synchronized (snapshotLock) {
            return snapshot.clone();
        }
    }

    private String classifyHSV(double h, double s, double v) {
        // WHITE: low saturation, high value
        if (v >= 200 && s <= 60) return "WHITE";

        // Too dark / low saturation
        if (s < 70 || v < 50) return "UNKNOWN";

        // RED: wraparound hue
        if ((h >= 0 && h <= 8) || (h >= 170 && h <= 179)) return "RED";

        // ORANGE
        if (h >= 9 && h <= 18) return "ORANGE";

        // YELLOW
        if (h >= 19 && h <= 35) return "YELLOW";

        // GREEN
        if (h >= 36 && h <= 85) return "GREEN";

        // BLUE
        if (h >= 86 && h <= 140) return "BLUE";

        return "UNKNOWN";
    }

}

