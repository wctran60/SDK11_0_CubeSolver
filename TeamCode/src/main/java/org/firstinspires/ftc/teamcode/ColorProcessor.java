package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import android.graphics.Canvas;

import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;
import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;


public class ColorProcessor implements VisionProcessor {
        private final String name;
        private final int frameW;
        private final int frameH;

        private final Rect[] rois;    // 27 facelets
        private final String[] colors;
        private final double[][] lastHSV; // Stores H,S,V for each ROI
        private final Object snapshotLock = new Object();
        private String[] snapshot;

        // HSV thresholds (OpenCV H:0..179, S,V:0..255)
        private static final double WHITE_V_MIN = 200;
        private static final double WHITE_S_MAX = 60;

        private static final double H_RED_LOW1 = 0;
        private static final double H_RED_HIGH1 = 8;
        private static final double H_RED_LOW2 = 170;
        private static final double H_RED_HIGH2 = 179;

        private static final double H_ORANGE_LOW = 9;
        private static final double H_ORANGE_HIGH = 18;

        private static final double H_YELLOW_LOW = 19;
        private static final double H_YELLOW_HIGH = 35;

        private static final double H_GREEN_LOW = 36;
        private static final double H_GREEN_HIGH = 85;

        private static final double H_BLUE_LOW = 86;
        private static final double H_BLUE_HIGH = 140;

        private static final double MIN_SAT = 70;
        private static final double MIN_VAL = 40;

        public ColorProcessor(String name, int frameW, int frameH) {
            this.name = name;
            this.frameW = frameW;
            this.frameH = frameH;

            rois = new Rect[27];
            colors = new String[27];
            lastHSV = new double[27][3];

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
            if (frame != null && !frame.empty()) {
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

                    synchronized (snapshotLock) {
                        lastHSV[i][0] = h;
                        lastHSV[i][1] = s;
                        lastHSV[i][2] = v;
                    }

                }

                hsv.release();
                synchronized (snapshotLock) {
                    snapshot = colors.clone();
                }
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

    public double[][] getFaceletHSV() {
        synchronized (snapshotLock) {
            double[][] copy = new double[27][3];
            for (int i = 0; i < 27; i++) {
                copy[i][0] = lastHSV[i][0];
                copy[i][1] = lastHSV[i][1];
                copy[i][2] = lastHSV[i][2];
            }
            return copy;
        }
    }


    public String classifyHSV(double h, double s, double v) {
        if (v >= WHITE_V_MIN && s <= WHITE_S_MAX) return "WHITE";
        if (s < MIN_SAT || v < MIN_VAL) return "UNKNOWN";
        if ((h >= H_RED_LOW1 && h <= H_RED_HIGH1) || (h >= H_RED_LOW2 && h <= H_RED_HIGH2)) return "RED";
        if (h >= H_ORANGE_LOW && h <= H_ORANGE_HIGH) return "ORANGE";
        if (h >= H_YELLOW_LOW && h <= H_YELLOW_HIGH) return "YELLOW";
        if (h >= H_GREEN_LOW && h <= H_GREEN_HIGH) return "GREEN";
        if (h >= H_BLUE_LOW && h <= H_BLUE_HIGH) return "BLUE";
        return "UNKNOWN";
    }


}

