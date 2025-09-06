package org.firstinspires.ftc.teamcode;

import android.util.Size;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.kociemba.Search;
import org.firstinspires.ftc.vision.VisionPortal;
import org.openftc.easyopencv.OpenCvCamera;

/**
 * Camera 1 (at upper right corner) sees:
 * Position	Face	Description
 * Left	    U	    Up face (top of cube)--white
 * Center	F	    Front face--green
 * Right	R	    Right face--red
 *
 *Camera 2  (at bottom left corner?) sees:
 * Position	Face	Description
 * Left	    D	    Down face (bottom)--yellow
 * Center	B	    Back face--blue
 * Right	L	    Left face--orange
 *
 * expected start: UUUUUUUUU LLLLLLLLL FFFFFFFFF RRRRRRRRR BBBBBBBBB DDDDDDDDD
 * face         white-up  orange-left green-front red-right  blue-back yellow-down
 *              cam1          cam2        cam1      cam1      cam2        cam2
 *
 * Detected Color	Cube Face Letter
 * WHITE	        U
 * YELLOW	        D
 * GREEN	        F
 * BLUE	            B
 * RED	            R
 * ORANGE	        L
 *
 * input format for the Kociemba solver.
 * U (0-8), R (9-17), F (18-26), D (27-35), L (36-44), B (45-53)
 *
 *
 */


@TeleOp (group="Primary", name= "Solver3")

public class Solver extends OpMode {
    private static final String WEBCAM1_NAME = "Webcam 1";
    private static final String WEBCAM2_NAME = "Webcam 2";

    private static final int FRAME_W = 640;
    private static final int FRAME_H = 480;

    private VisionPortal portal1;
    private VisionPortal portal2;

    public ColorProcessor proc1;
    public ColorProcessor proc2;
    //private ColorProcessorCalibrateHSV proc1;
    //private ColorProcessorCalibrateHSV proc2;

    int Portal_1_View_ID;
    int Portal_2_View_ID;
    VisionPortal myVisionPortal_1;
    VisionPortal myVisionPortal_2;

    public String solverString, solverString1, result;

    @Override
    public void init() {
        proc1 = new ColorProcessor("CAM1", FRAME_W, FRAME_H);
        proc2 = new ColorProcessor("CAM2", FRAME_W, FRAME_H);


        //proc1 = new ColorProcessorCalibrateHSV("CAM1", FRAME_W, FRAME_H);
        //proc2 = new ColorProcessorCalibrateHSV("CAM2", FRAME_W, FRAME_H);

        int[] viewIds = VisionPortal.makeMultiPortalView(2, VisionPortal.MultiPortalLayout.VERTICAL);
        int portal1ViewId = viewIds[0];
        int portal2ViewId = viewIds[1];



        portal1 = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, WEBCAM1_NAME))
                .setLiveViewContainerId(portal1ViewId)
                .setCameraResolution(new Size(FRAME_W, FRAME_H))
                .addProcessor(proc1)
                .build();

        portal2 = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, WEBCAM2_NAME))
                .setLiveViewContainerId(portal2ViewId)
                .setCameraResolution(new Size(FRAME_W, FRAME_H))
                .addProcessor(proc2)
                .build();

        telemetry.addData(">", "Hardware Initialized");
        telemetry.update();
    }

    //init_loop()
    @Override
    public void init_loop() {
        String[] cam1 = proc1.getFaceletColorsSnapshot(); // 27 facelets
        String[] cam2 = proc2.getFaceletColorsSnapshot(); // 27 facelets


        // Map detected colors to solver letters
        char[] solver54 = new char[54];

        // Camera1: Left=U, Center=F, Right=R
        mapFacelets(cam1, solver54, 0, 'U');  // U face, indices 0-8
        mapFacelets(cam1, solver54, 18, 'F'); // F face, indices 18-26
        mapFacelets(cam1, solver54, 9, 'R');  // R face, indices 9-17

        // Camera2: Left=D, Center=B, Right=L
        mapFacelets(cam2, solver54, 27, 'D'); // D face, indices 27-35
        mapFacelets(cam2, solver54, 45, 'B'); // B face, indices 45-53
        mapFacelets(cam2, solver54, 36, 'L'); // L face, indices 36-44

        String solverString = new String(solver54);

        telemetry.addLine("===== 54-Facelet Solver String =====");
        telemetry.addData("String", solverString);

        double[][] hsvValues1 = proc1.getFaceletHSV();
        double[][] hsvValues2 = proc2.getFaceletHSV();
        for (int i = 0; i < hsvValues1.length; i++) {
            telemetry.addData("Facelet " + i,
                    "H:%.1f S:%.1f V:%.1f C:%", hsvValues1[i][0], hsvValues1[i][1], hsvValues1[i][2]);
            telemetry.addLine("Facelet " + i + "C: " + proc1.classifyHSV(hsvValues1[i][0], hsvValues1[i][1], hsvValues1[i][2]));
        }
        for (int i = 0; i < hsvValues1.length; i++) {
            telemetry.addData("Facelet " + i,
                    "H:%.1f S:%.1f V:%.1f C:%", hsvValues1[i][0], hsvValues1[i][1], hsvValues1[i][2]);
            telemetry.addLine("Facelet " + i + "C: " + proc1.classifyHSV(hsvValues1[i][0], hsvValues1[i][1], hsvValues1[i][2]));
        }
        for (int i = 0; i < hsvValues2.length; i++) {
            telemetry.addData("Facelet " + (i+27),
                    "H:%.1f S:%.1f V:%.1f C:%", hsvValues2[i][0], hsvValues2[i][1], hsvValues2[i][2]);
            telemetry.addLine("Facelet " + (i+27) + "C: " + proc2.classifyHSV(hsvValues2[i][0], hsvValues2[i][1], hsvValues2[i][2]));
        }

        telemetry.update();


    }


    //start()
    @Override
    public void start() {
    //    robot.start();
    portal1.close();
    portal2.close();
    int maxDepth = 24, maxTime = 5;
    boolean useSeparator = true;
    solverString1 = solverString;

    // ++++++++++++++++++++++++ Call Search.solution method from package org.kociemba.twophase ++++++++++++++++++++++++
    result = Search.solution(solverString, maxDepth, maxTime, useSeparator);

        // +++++++++++++++++++ Replace the error messages with more meaningful ones in your language ++++++++++++++++++++++
        if (result.contains("Error"))
            switch (result.charAt(result.length() - 1)) {
                case '1':
                    result = "There are not exactly nine facelets of each color!";
                    break;
                case '2':
                    result = "Not all 12 edges exist exactly once!";
                    break;
                case '3':
                    result = "Flip error: One edge has to be flipped!";
                    break;
                case '4':
                    result = "Not all 8 corners exist exactly once!";
                    break;
                case '5':
                    result = "Twist error: One corner has to be twisted!";
                    break;
                case '6':
                    result = "Parity error: Two corners or two edges have to be exchanged!";
                    break;
                case '7':
                    result = "No solution exists for the given maximum move number!";
                    break;
                case '8':
                    result = "Timeout, no solution found within given maximum time!";
                    break;
            }
        telemetry.addLine(result);
    }




    //loop()
    @Override
    public void loop() {
    }



//--------------------------------------------------------------------------------------
    private void mapFacelets(String[] src27, char[] dest54, int startIndex, char faceLetter) {
        for (int i = 0; i < 9; i++) {
            String color = src27[i];
            dest54[startIndex + i] = colorNameToSolverLetter(color, faceLetter);
        }
    }
    private char colorNameToSolverLetter(String colorName, char defaultFace) {
        switch (colorName.toUpperCase()) {
            case "WHITE": return 'U';
            case "YELLOW": return 'D';
            case "GREEN": return 'F';
            case "BLUE": return 'B';
            case "RED": return 'R';
            case "ORANGE": return 'L';
            default: return defaultFace; // fallback to center color
        }
    }

}
