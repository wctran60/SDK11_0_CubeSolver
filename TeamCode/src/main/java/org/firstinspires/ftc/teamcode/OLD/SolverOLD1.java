package org.firstinspires.ftc.teamcode.OLD;

import android.util.Size;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.JavaUtil;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.opencv.ImageRegion;
import org.firstinspires.ftc.vision.opencv.PredominantColorProcessor;

import java.util.List;

@Disabled
@TeleOp (group="Primary", name= "Solver1")

public class SolverOLD1 extends OpMode {
//    HardwareRobot robot = new HardwareRobot();
    StringBuffer scramble = new StringBuffer(54);
    int[][] cameraPos = new int[54][4];


    VisionPortal.Builder myVisionPortalBuilder;
    boolean USE_WEBCAM_1;
    int Portal_1_View_ID;
    boolean USE_WEBCAM_2;
    int Portal_2_View_ID;
    VisionPortal myVisionPortal_1;
    VisionPortal myVisionPortal_2;

    VisionPortal portal1;
    VisionPortal portal2;
    AprilTagProcessor aprilTagProcessor1;
    AprilTagProcessor aprilTagProcessor2;

    String[][] colors;
    PredominantColorProcessor colorSensor1;
    PredominantColorProcessor colorSensor2;



    //init()
    @Override
    public void init() {
//        List myPortalsList;
//        myPortalsList = JavaUtil.makeIntegerList(VisionPortal.makeMultiPortalView(2, VisionPortal.MultiPortalLayout.HORIZONTAL));
//        Portal_1_View_ID = ((Integer) JavaUtil.inListGet(myPortalsList, JavaUtil.AtMode.FROM_START, (int) 0, false)).intValue();
//        Portal_2_View_ID = ((Integer) JavaUtil.inListGet(myPortalsList, JavaUtil.AtMode.FROM_START, (int) 1, false)).intValue();
//        myVisionPortalBuilder = new VisionPortal.Builder();
//        myVisionPortalBuilder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));
//        myVisionPortalBuilder.setCameraResolution(new Size(320, 240));
//        myVisionPortalBuilder.setStreamFormat(VisionPortal.StreamFormat.MJPEG);
//        myVisionPortalBuilder.addProcessor(colorSensor);
//        myVisionPortalBuilder.setLiveViewContainerId(Portal_1_View_ID);
//        myVisionPortal_1 = myVisionPortalBuilder.build();
//
//        myVisionPortalBuilder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 2"));
//        myVisionPortalBuilder.setCameraResolution(new Size(320, 240));
//        myVisionPortalBuilder.setStreamFormat(VisionPortal.StreamFormat.MJPEG);
//        myVisionPortalBuilder.addProcessor(colorSensor);
//        myVisionPortalBuilder.setLiveViewContainerId(Portal_2_View_ID);
//        myVisionPortal_2 = myVisionPortalBuilder.build();




    //    robot.init(hardwareMap);   //note hardwareMap is default and part of FTC Robot Controller HardwareMap class

        initPortal();
        telemetry.addData(">", "Hardware Initialized");
        telemetry.update();
    }

    //init_loop()
    @Override
    public void init_loop() {

        telemetryAprilTag1();
        telemetryAprilTag2();

        telemetry.addLine("");
        telemetry.addLine("key:");
        telemetry.addLine("XYZ = X (Right), Y (Forward), Z (Up) dist.");
        telemetry.addLine("PRY = Pitch, Roll & Yaw (XYZ Rotation)");
        telemetry.addLine("RBE = Range, Bearing & Elevation");
        telemetry.update();

    }


    //start()
    @Override
    public void start() {
    //    robot.start();

    }

    //loop()
    @Override
    public void loop() {
    }








    private void initPortal() {
// Because we want to show two camera feeds simultaneously, we need to inform
        // the SDK that we want it to split the camera monitor area into two smaller
        // areas for us. It will then give us View IDs which we can pass to the individual
        // vision portals to allow them to properly hook into the UI in tandem.
        int[] viewIds = VisionPortal.makeMultiPortalView(2, VisionPortal.MultiPortalLayout.VERTICAL);

        // We extract the two view IDs from the array to make our lives a little easier later.
        // NB: the array is 2 long because we asked for 2 portals up above.
        int portal1ViewId = viewIds[0];
        int portal2ViewId = viewIds[1];

        aprilTagProcessor1 = AprilTagProcessor.easyCreateWithDefaults();
        aprilTagProcessor2 = AprilTagProcessor.easyCreateWithDefaults();

        // Build a "Color Sensor" vision processor based on the PredominantColorProcessor class.
        PredominantColorProcessor colorSensor1 = new PredominantColorProcessor.Builder()
                .setRoi(ImageRegion.asImageCoordinates(70,113,76,119))
                .setSwatches(
                        PredominantColorProcessor.Swatch.RED,
                        PredominantColorProcessor.Swatch.BLUE,
                        PredominantColorProcessor.Swatch.YELLOW,
                        PredominantColorProcessor.Swatch.GREEN,
                        PredominantColorProcessor.Swatch.ORANGE,
                        PredominantColorProcessor.Swatch.WHITE)
                .build();
        PredominantColorProcessor colorSensor2 = new PredominantColorProcessor.Builder()
                .setRoi(ImageRegion.asImageCoordinates(70,113,76,119))
                .setSwatches(
                        PredominantColorProcessor.Swatch.RED,
                        PredominantColorProcessor.Swatch.BLUE,
                        PredominantColorProcessor.Swatch.YELLOW,
                        PredominantColorProcessor.Swatch.GREEN,
                        PredominantColorProcessor.Swatch.ORANGE,
                        PredominantColorProcessor.Swatch.WHITE)
                .build();

        // Now we build both portals. The CRITICAL thing to notice here is the call to
        // setLiveViewContainerId(), where we pass in the IDs we received earlier from
        // makeMultiPortalView().
        /*
         * Build a vision portal to run the Color Sensor process.
         *
         *  - Add the colorSensor process created above.
         *  - Set the desired video resolution.
         *      Since a high resolution will not improve this process, choose a lower resolution that is
         *      supported by your camera.  This will improve overall performance and reduce latency.
         *  - Choose your video source.  This may be
         *      .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))  .....   for a webcam
         *  or
         *      .setCamera(BuiltinCameraDirection.BACK)    ... for a Phone Camera
         */
        portal1 = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .setLiveViewContainerId(portal1ViewId)
                //.addProcessor(colorSensor1)
                .setCameraResolution(new Size(640, 480))
                //.setCameraResolution(new Size(320, 240))
                .addProcessor(aprilTagProcessor1)
                .build();

        portal2 = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 2"))
                .setLiveViewContainerId(portal2ViewId)
                //.addProcessor(colorSensor2)
                .setCameraResolution(new Size(640, 480))
                //.setCameraResolution(new Size(320, 240))
                .addProcessor(aprilTagProcessor2)
                .build();
    }




    private void telemetryAprilTag1() {
        List<AprilTagDetection> myAprilTagDetections;
        AprilTagDetection myAprilTagDetection;

        myAprilTagDetections = aprilTagProcessor1.getDetections();
        // Alternate: get only fresh detections.
        // Get a list containing detections that were detected since the last call to this method, or null if no new detections are available. This is useful to avoid re-processing the same detections multiple times.
        // myAprilTagDetections = myAprilTagProcessor.getFreshDetections();

        if (myAprilTagDetections != null) {
            telemetry.addData("# AprilTags Detected", JavaUtil.listLength(myAprilTagDetections));
            // Iterate through list and call a function to
            // display info for each recognized AprilTag.
            for (AprilTagDetection myAprilTagDetection_item : myAprilTagDetections) {
                myAprilTagDetection = myAprilTagDetection_item;
                // Display info about the detection.
                telemetry.addLine("Processor 1");
                if (myAprilTagDetection.metadata != null) {
                    telemetry.addLine("==== (ID " + myAprilTagDetection.id + ") " + myAprilTagDetection.metadata.name);
                    telemetry.addLine("XYZ " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.x, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.y, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.z, 6, 1) + "  (inch)");
                    telemetry.addLine("PRY " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.yaw, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.pitch, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.roll, 6, 1) + "  (deg)");
                    telemetry.addLine("RBE " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.range, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.bearing, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.elevation, 6, 1) + "  (inch, deg, deg)");
                } else {
                    telemetry.addLine("==== (ID " + myAprilTagDetection.id + ") Unknown");
                    telemetry.addLine("Center " + JavaUtil.formatNumber(myAprilTagDetection.center.x, 6, 0) + "" + JavaUtil.formatNumber(myAprilTagDetection.center.y, 6, 0) + " (pixels)");
                }
            } // end for() loop
        } // end if != null
    }

    private void telemetryAprilTag2() {
        List<AprilTagDetection> myAprilTagDetections;
        AprilTagDetection myAprilTagDetection;

        myAprilTagDetections = aprilTagProcessor2.getDetections();
        // Alternate: get only fresh detections.
        // Get a list containing detections that were detected since the last call to this method, or null if no new detections are available. This is useful to avoid re-processing the same detections multiple times.
        // myAprilTagDetections = myAprilTagProcessor.getFreshDetections();

        if (myAprilTagDetections != null) {
            telemetry.addData("# AprilTags Detected", JavaUtil.listLength(myAprilTagDetections));
            // Iterate through list and call a function to
            // display info for each recognized AprilTag.
            for (AprilTagDetection myAprilTagDetection_item : myAprilTagDetections) {
                myAprilTagDetection = myAprilTagDetection_item;
                // Display info about the detection.
                telemetry.addLine("Processor 2");
                if (myAprilTagDetection.metadata != null) {
                    telemetry.addLine("==== (ID " + myAprilTagDetection.id + ") " + myAprilTagDetection.metadata.name);
                    telemetry.addLine("XYZ " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.x, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.y, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.z, 6, 1) + "  (inch)");
                    telemetry.addLine("PRY " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.yaw, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.pitch, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.roll, 6, 1) + "  (deg)");
                    telemetry.addLine("RBE " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.range, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.bearing, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.elevation, 6, 1) + "  (inch, deg, deg)");
                } else {
                    telemetry.addLine("==== (ID " + myAprilTagDetection.id + ") Unknown");
                    telemetry.addLine("Center " + JavaUtil.formatNumber(myAprilTagDetection.center.x, 6, 0) + "" + JavaUtil.formatNumber(myAprilTagDetection.center.y, 6, 0) + " (pixels)");
                }
            } // end for() loop
        } // end if != null
    }






}
