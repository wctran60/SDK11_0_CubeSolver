package org.firstinspires.ftc.teamcode;

/*
 * Copyright (c) 2024 Phil Malone
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

//package org.firstinspires.ftc.robotcontroller.external.samples;

import android.util.Size;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.kociemba.Search;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.opencv.ImageRegion;
import org.firstinspires.ftc.vision.opencv.PredominantColorProcessor;

/*
 * This OpMode illustrates how to use a video source (camera) as a color sensor
 *
 * A "color sensor" will typically determine the color of the object that it is pointed at.
 *
 * This sample performs the same function, except it uses a video camera to inspect an object or scene.
 * The user may choose to inspect all, or just a Region of Interest (ROI), of the active camera view.
 * The user must also provide a list of "acceptable colors" (Swatches) from which the closest matching color will be selected.
 *
 * To perform this function, a VisionPortal runs a PredominantColorProcessor process.
 *   The PredominantColorProcessor process is created first, and then the VisionPortal is built to use this process.
 *   The PredominantColorProcessor analyses the ROI and splits the colored pixels into several color-clusters.
 *   The largest of these clusters is then considered to be the "Predominant Color"
 *   The process then matches the Predominant Color with the closest Swatch and returns that match.
 *
 * To aid the user, a colored rectangle is drawn on the camera preview to show the RegionOfInterest,
 * The Predominant Color is used to paint the rectangle border, so the user can verify that the color is reasonable.
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 */

//@Disabled
@Autonomous(name = "Color Scan")
public class ColorScan extends LinearOpMode
{
    StringBuffer scramble = new StringBuffer(54);
    int[][] cameraPos = new int[54][4];

    @Override
    public void runOpMode() {
        for (int i = 0; i < 54; i++)
        {
            scramble.insert(i, 'U'); //Initialize default as white
        }
        // Put in values for camera positions
        cameraPos[9] = new int[]{100, 33, 105, 38}; //R1
        cameraPos[10] = new int[]{115, 26, 125, 33}; //R2
        cameraPos[11] = new int[]{140, 12, 150, 20}; //R3
        cameraPos[12] = new int[]{90, 79, 98, 87}; //R4
        //cameraPos[13] = new int[]{90, 79, 98, 87}; //R5 Red center
        cameraPos[14] = new int[]{140, 45, 150, 53}; //R6
        cameraPos[15] = new int[]{90, 110, 98, 118}; //R7
        cameraPos[16] = new int[]{115, 97, 125, 104}; //R8
        cameraPos[17] = new int[]{140, 85, 150, 93}; //R9

        //cameraPos[27] = new int[]{100, 33, 105, 38}; //D1 blocked by arm
        cameraPos[28] = new int[]{130, 138, 138, 143}; //D2
        cameraPos[29] = new int[]{96, 130, 105, 135}; //D3
        cameraPos[30] = new int[]{180, 140, 185, 145}; //D4
        //cameraPos[31] = new int[]{100, 33, 105, 38}; //D5 Yellow center
        cameraPos[32] = new int[]{123, 122, 133, 127}; //D6
        cameraPos[33] = new int[]{208, 132, 218, 137}; //D7
        cameraPos[34] = new int[]{177, 123, 197, 128}; //D8
        cameraPos[35] = new int[]{155, 110, 175, 115}; //D9

        cameraPos[45] = new int[]{170, 14, 179, 23}; //B1
        cameraPos[46] = new int[]{197, 29, 207, 35}; //B2
        cameraPos[47] = new int[]{214, 31, 219, 36}; //B3
        cameraPos[48] = new int[]{167, 45, 177, 52}; //B4
        //cameraPos[49] = new int[]{90, 79, 98, 87}; //B5 Blue center
        cameraPos[50] = new int[]{222, 77, 230, 87}; //B6
        cameraPos[51] = new int[]{123, 122, 133, 127}; //B7
        cameraPos[52] = new int[]{200, 95, 210, 105}; //B8
        cameraPos[53] = new int[]{222, 105, 231, 115}; //B9

        // Build a "Color Sensor" vision processor based on the PredominantColorProcessor class.
        PredominantColorProcessor colorSensor = new PredominantColorProcessor.Builder()
                .setRoi(ImageRegion.asImageCoordinates(70,113,76,119))
                .setSwatches(
                        PredominantColorProcessor.Swatch.RED,
                        PredominantColorProcessor.Swatch.BLUE,
                        PredominantColorProcessor.Swatch.YELLOW,
                        PredominantColorProcessor.Swatch.GREEN,
                        PredominantColorProcessor.Swatch.ORANGE,
                        PredominantColorProcessor.Swatch.WHITE)
                .build();


         // Build a vision portal to run the Color Sensor process.
        VisionPortal portal = new VisionPortal.Builder()
                .addProcessor(colorSensor)
                .setCameraResolution(new Size(320, 240))
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 2"))
                .build();

        telemetry.setMsTransmissionInterval(50);  // Speed up telemetry updates, Just use for debugging.
        telemetry.setDisplayFormat(Telemetry.DisplayFormat.MONOSPACE);

        // WARNING:  To be able to view the stream preview on the Driver Station, this code runs in INIT mode.
        while (opModeIsActive() || opModeInInit()) {

            // Request the most recent color analysis.
            PredominantColorProcessor.Result result = colorSensor.getAnalysis();

            // Display the Color Sensor result.
            telemetry.addData("Best Match", result.closestSwatch);
            telemetry.addLine(String.format("RGB   (%3d, %3d, %3d)", result.RGB[0], result.RGB[1], result.RGB[2]));
            telemetry.addLine(String.format("HSV   (%3d, %3d, %3d)", result.HSV[0], result.HSV[1], result.HSV[2]));
            telemetry.update();

            for (int j = 0; j < 54; j++) {
                if (result.closestSwatch == PredominantColorProcessor.Swatch.WHITE) {
                    scramble.insert(j, 'U');
                }
                if (result.closestSwatch == PredominantColorProcessor.Swatch.YELLOW) {
                    scramble.insert(j, 'D');
                }
                if (result.closestSwatch == PredominantColorProcessor.Swatch.RED) {
                    scramble.insert(j, 'R');
                }
                if (result.closestSwatch == PredominantColorProcessor.Swatch.ORANGE) {
                    scramble.insert(j, 'L');
                }
                if (result.closestSwatch == PredominantColorProcessor.Swatch.BLUE) {
                    scramble.insert(j, 'B');
                }
                if (result.closestSwatch == PredominantColorProcessor.Swatch.GREEN) {
                    scramble.insert(j, 'F');
                }
                sleep(20);
            }


            //this is what get input into the Kociemba function/call
            //String result = Search.solution(cubeString, maxDepth, maxTime, useSeparator);
        }

    }
}
