package com.project.driverdrowsiness;

import org.opencv.core.*;
import org.opencv.videoio.VideoCapture;
import org.opencv.highgui.HighGui;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.imgcodecs.Imgcodecs;

import java.awt.Toolkit;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class TestCamera {

    static {
        System.load("C:\\opencv\\build\\java\\x64\\opencv_java4120.dll");
    }

    public static void main(String[] args) {

        int ALERT_THRESHOLD = 12;
        int WARNING_THRESHOLD = 8;

        VideoCapture cap = new VideoCapture(0);

        CascadeClassifier faceDetector =
            new CascadeClassifier("C:\\opencv\\sources\\data\\haarcascades\\haarcascade_frontalface_default.xml");

        CascadeClassifier eyeDetector =
            new CascadeClassifier("C:\\opencv\\sources\\data\\haarcascades\\haarcascade_eye.xml");

        int closedEyesFrames = 0;
        int blinkCount = 0;
        boolean prevClosed = false;

        long drowsyStartTime = 0;
        int alertCount = 0;
        long lastAlertTime = 0;

        Mat frame = new Mat();

        while (true) {

            cap.read(frame);
            if (frame.empty()) break;

            Mat enhanced = new Mat();
            frame.convertTo(enhanced, -1, 1.5, 30);

            Mat gray = new Mat();
            Imgproc.cvtColor(enhanced, gray, Imgproc.COLOR_BGR2GRAY);

            double brightness = Core.mean(gray).val[0];
            boolean isNight = brightness < 60;

            MatOfRect faces = new MatOfRect();
            faceDetector.detectMultiScale(gray, faces);

            boolean eyesDetected = false;
            int eyeCountGlobal = 0;
            boolean headDown = false;

            Rect mainFace = null;
            double maxArea = 0;

            for (Rect rect : faces.toArray()) {
                double area = rect.width * rect.height;
                if (area > maxArea) {
                    maxArea = area;
                    mainFace = rect;
                }
            }

            if (mainFace != null) {

                Imgproc.rectangle(frame, mainFace, new Scalar(0,255,0), 2);

                Mat faceROI = gray.submat(mainFace);

                MatOfRect eyes = new MatOfRect();
                eyeDetector.detectMultiScale(faceROI, eyes);

                int validEyes = 0;

                for (Rect eye : eyes.toArray()) {
                    if (eye.width > 30 && eye.height > 30) {
                        validEyes++;
                        Imgproc.rectangle(frame,
                            new Point(mainFace.x + eye.x, mainFace.y + eye.y),
                            new Point(mainFace.x + eye.x + eye.width,
                                      mainFace.y + eye.y + eye.height),
                            new Scalar(255,0,0), 2);
                    }
                }

                eyeCountGlobal = Math.min(validEyes, 2);
                eyesDetected = eyeCountGlobal >= 1;

                if (mainFace.y > frame.rows()/2) headDown = true;

            } else {
                Imgproc.putText(frame, "NO DRIVER DETECTED",
                    new Point(50,50),
                    Imgproc.FONT_HERSHEY_SIMPLEX, 1,
                    new Scalar(0,0,255), 2);
            }

            // Blink logic
            if (!eyesDetected) {
                closedEyesFrames++;

                if (!prevClosed) {
                    blinkCount++;
                    prevClosed = true;
                }

            } else {
                closedEyesFrames = 0;
                prevClosed = false;
                drowsyStartTime = 0;
            }

            boolean warning = closedEyesFrames > WARNING_THRESHOLD;
            boolean isDrowsy = closedEyesFrames > ALERT_THRESHOLD;

            if (isDrowsy && drowsyStartTime == 0) {
                drowsyStartTime = System.currentTimeMillis();
            }

            long drowsyDuration = drowsyStartTime == 0 ? 0 :
                    (System.currentTimeMillis() - drowsyStartTime)/1000;

            if (isDrowsy || (!eyesDetected && headDown)) {

                Imgproc.rectangle(frame, new Point(0,0),
                    new Point(frame.cols(),80),
                    new Scalar(0,0,255), -1);

                Imgproc.putText(frame, "DROWSY ALERT!",
                    new Point(50,50),
                    Imgproc.FONT_HERSHEY_SIMPLEX,1,
                    new Scalar(255,255,255),3);

                if (System.currentTimeMillis() - lastAlertTime > 2000) {
                    Toolkit.getDefaultToolkit().beep();
                    lastAlertTime = System.currentTimeMillis();
                    alertCount++;

                    try {
                        FileWriter fw = new FileWriter("log.csv", true);
                        fw.write(LocalDateTime.now() + ",DROWSY\n");
                        fw.close();
                    } catch(IOException e){ }
                }
            } else if (warning) {
                Imgproc.putText(frame, "WARNING!",
                    new Point(50,50),
                    Imgproc.FONT_HERSHEY_SIMPLEX,1,
                    new Scalar(0,255,255),2);
            }

            String status = isDrowsy ? "DROWSY" : "AWAKE";

            // SIDE DASHBOARD
            Imgproc.rectangle(frame,
                new Point(frame.cols()-200,0),
                new Point(frame.cols(),frame.rows()),
                new Scalar(0,0,0), -1);

            int x = frame.cols()-190;

            Imgproc.putText(frame,"DASHBOARD", new Point(x,30),
                Imgproc.FONT_HERSHEY_SIMPLEX,0.6,new Scalar(0,255,255),2);

            Imgproc.putText(frame,"Status: "+status,new Point(x,70),
                Imgproc.FONT_HERSHEY_SIMPLEX,0.5,new Scalar(255,255,255),1);

            Imgproc.putText(frame,"Eyes: "+eyeCountGlobal,new Point(x,100),
                Imgproc.FONT_HERSHEY_SIMPLEX,0.5,new Scalar(255,255,255),1);

            Imgproc.putText(frame,"Blinks: "+blinkCount,new Point(x,130),
                Imgproc.FONT_HERSHEY_SIMPLEX,0.5,new Scalar(255,255,255),1);

            Imgproc.putText(frame,"Alerts: "+alertCount,new Point(x,160),
                Imgproc.FONT_HERSHEY_SIMPLEX,0.5,new Scalar(255,255,255),1);

            Imgproc.putText(frame,"Drowsy: "+drowsyDuration+"s",new Point(x,190),
                Imgproc.FONT_HERSHEY_SIMPLEX,0.5,new Scalar(255,255,255),1);

            String mode = isNight ? "Night" : "Day";
            Imgproc.putText(frame,"Mode: "+mode,new Point(x,220),
                Imgproc.FONT_HERSHEY_SIMPLEX,0.5,new Scalar(255,255,255),1);

            HighGui.imshow("Driver Monitoring System", frame);

            if (HighGui.waitKey(30)==27) break;
        }

        cap.release();
        HighGui.destroyAllWindows();
    }
}