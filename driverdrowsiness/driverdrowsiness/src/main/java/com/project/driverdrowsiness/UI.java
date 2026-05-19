package com.project.driverdrowsiness;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;


import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.CLAHE;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;


import nu.pattern.OpenCV;

public class UI extends Application {

    // =====================================================
    // CAMERA
    // =====================================================

    private VideoCapture camera;

    private ImageView imageView;

    // =====================================================
    // LABELS
    // =====================================================

    private Label statusLabel;

    private Label blinkLabel;

    private Label fatigueLabel;

    private Label alertLabel;

    private Label modeLabel;

    private Label timerLabel;

    // =====================================================
    // VARIABLES
    // =====================================================

    private int blinkCount = 0;

    private int closedFrames = 0;

    private int fatigueScore = 0;

    private long startTime;
    
    private ProgressBar fatigueMeter;
    
    private Label fatigueLabel1;
    
    private Label meterText;
    
    private ImageView capturedImageView;

    // =====================================================
    // SMART FEATURES
    // =====================================================

    private int previousFaceX = 0;

    private int movementCounter = 0;

    private int yawnCounter = 0;

    private long lastCaptureTime = 0;

    // =====================================================
    // START
    // =====================================================

    @Override
    public void start(Stage stage) {

        OpenCV.loadLocally();

        System.out.println(Core.VERSION);

        // =====================================================
        // CAMERA
        // =====================================================

        camera = new VideoCapture(0);

        camera.set(3, 640);

        camera.set(4, 480);

        imageView = new ImageView();

        imageView.setFitWidth(1000);

        imageView.setFitHeight(620);

        // =====================================================
        // FACE DETECTOR
        // =====================================================

        CascadeClassifier faceDetector =
                new CascadeClassifier(
                        "C:\\Java_Bigginers_Project\\haarcascade_frontalface_default.xml"
                );

        // =====================================================
        // EYE DETECTOR
        // =====================================================

        CascadeClassifier eyeDetector =
                new CascadeClassifier(
                        "C:\\Java_Bigginers_Project\\haarcascade_eye.xml"
                );

        // =====================================================
        // ROOT
        // =====================================================

        BorderPane root =
                new BorderPane();

        root.setStyle(
                "-fx-background-color:#020617;"
        );

        // =====================================================
        // CAMERA PANEL
        // =====================================================

        StackPane cameraPane =
                new StackPane(imageView);

        cameraPane.setPadding(
                new Insets(10)
        );

        cameraPane.setStyle(
                "-fx-background-color:black;" +
                "-fx-border-color:#22c55e;" +
                "-fx-border-width:2;" +
                "-fx-background-radius:20;" +
                "-fx-border-radius:20;" +
                "-fx-effect:dropshadow(gaussian,#22c55e,18,0.4,0,0);"
        );

        root.setLeft(cameraPane);

        // =====================================================
        // DASHBOARD
        // =====================================================

        VBox dashboard =
                new VBox(8);

        dashboard.setAlignment(Pos.TOP_CENTER);

        dashboard.setPadding(
                new Insets(15)
        );

        dashboard.setPrefWidth(380);

        dashboard.setStyle(
                "-fx-background-color:#0f172a;"
        );

        Label title =
                new Label("AI DRIVER MONITOR");

        title.setStyle(
                "-fx-text-fill:#22c55e;" +
                        "-fx-font-size:22px;" +
                        "-fx-font-weight:bold;"
        );

        statusLabel =
                createCardLabel(
                        "✅ STATUS : SAFE"
                );

        blinkLabel =
                createCardLabel(
                        "👀 BLINK : 0"
                );
        fatigueLabel =
                createCardLabel(
                        "📊 FATIGUE : 0%"
                );
        fatigueMeter =
                new ProgressBar(0);

        fatigueMeter.setPrefWidth(250);

        fatigueMeter.setPrefHeight(30);

        fatigueMeter.setStyle(
                "-fx-accent:#22c55e;"
        );
        meterText =
                new Label("0%");

        meterText.setStyle(
                "-fx-text-fill:#22c55e;" +
                "-fx-font-size:28px;" +
                "-fx-font-weight:bold;"
        );

        alertLabel =
                createCardLabel(
                        "🚨 ALERT : LOW"
                );

        modeLabel =
                createCardLabel(
                        "☀ MODE : DAY"
                );

        timerLabel =
                createCardLabel(
                        "⏱ TIMER : 0 sec"
                );
        
     // ======================================
     // AI STATUS PANEL
     // ======================================

     VBox aiPanel =
             new VBox(8);

     aiPanel.setPadding(
             new Insets(4)
     );

     aiPanel.setStyle(
             "-fx-background-color:rgba(255,255,255,0.05);" +
             "-fx-background-radius:15;" +
             "-fx-border-radius:15;" +
             "-fx-border-color:#22c55e;" +
             "-fx-border-width:1.5;" +
             "-fx-effect:dropshadow(gaussian,#22c55e,15,0.3,0,0);"
     );

     Label aiTitle =
             new Label("🤖 AI STATUS");

     aiTitle.setStyle(
             "-fx-text-fill:#22c55e;" +
             "-fx-font-size:16px;" +
             "-fx-font-weight:bold;"
     );

     Label s1 =
             new Label("✔ FACE TRACKING");

     Label s2 =
             new Label("✔ EYE TRACKING");

     Label s3 =
             new Label("✔ ALERT SYSTEM");

     Label s4 =
             new Label("✔ LIVE MONITORING");

     for (Label l : new Label[]{s1,s2,s3,s4}) {

         l.setStyle(
                 "-fx-text-fill:white;" +
                 "-fx-font-size:12px;" +
                 "-fx-font-weight:bold;"
         );
     }

     aiPanel.getChildren().addAll(
             aiTitle,
             s1,
             s2,
             s3,
             s4
     );

     // ======================================
     // LIVE PREVIEW TITLE
     // ======================================

     Label previewTitle =
             new Label("📸 LIVE PREVIEW");

     previewTitle.setStyle(
             "-fx-text-fill:#22c55e;" +
             "-fx-font-size:16px;" +
             "-fx-font-weight:bold;"
     );

     // ======================================
     // LIVE IMAGE PREVIEW
     // ======================================

     capturedImageView =
             new ImageView();

     capturedImageView.setFitWidth(140);

     capturedImageView.setFitHeight(80);

     capturedImageView.setPreserveRatio(true);

     capturedImageView.setStyle(
             "-fx-background-color:black;" +
             "-fx-border-color:#22c55e;" +
             "-fx-border-width:3;" +
             "-fx-border-radius:15;" +
             "-fx-background-radius:15;" +
             "-fx-effect:dropshadow(gaussian,#22c55e,20,0.5,0,0);"
     );        
        dashboard.getChildren().addAll(
                title,
                fatigueMeter,
                meterText,
                statusLabel,
                blinkLabel,
                fatigueLabel,
                alertLabel,
                modeLabel,
                timerLabel,
                aiPanel,
                previewTitle,
                capturedImageView
        );

        root.setRight(dashboard);

        // =====================================================
        // BANNER
        // =====================================================

        Label banner =
                new Label(
                        "🚨 DRIVER ALERT SYSTEM ACTIVE 🚨"
                );
        Timeline blinkTimeline = new Timeline(
                new KeyFrame(Duration.seconds(0.5), e -> {

                    if (banner.getStyle().contains("#dc2626")) {

                        banner.setStyle(
                                "-fx-background-color:black;" +
                                "-fx-text-fill:#ff0000;" +
                                "-fx-font-size:20px;" +
                                "-fx-font-weight:bold;"
                        );

                    } else {

                        banner.setStyle(
                                "-fx-background-color:linear-gradient(to right,#7f1d1d,#dc2626,#7f1d1d);" +
                                "-fx-text-fill:white;" +
                                "-fx-font-size:20px;" +
                                "-fx-font-weight:bold;"
                        );
                    }
                })
        );

        blinkTimeline.setCycleCount(Timeline.INDEFINITE);

        banner.setAlignment(
                Pos.CENTER
        );

        banner.setMaxWidth(
                Double.MAX_VALUE
        );

        banner.setPadding(
                new Insets(5)
        );

        banner.setStyle(
                "-fx-background-color:linear-gradient(to right,#7f1d1d,#dc2626,#7f1d1d);" +
                "-fx-text-fill:white;" +
                "-fx-font-size:18px;" +
                "-fx-font-weight:bold;"
        );

        root.setBottom(banner);

        // =====================================================
        // SCENE
        // =====================================================

        Scene scene =
                new Scene(
                        root,
                        1500,
                        1180
                );

        stage.setScene(scene);

        stage.setTitle(
                "Professional Driver Monitoring System"
        );

        stage.show();

        // =====================================================
        // TIMER
        // =====================================================

        startTime =
                System.currentTimeMillis();

        // =====================================================
        // MAIN LOOP
        // =====================================================

        AnimationTimer timer =
                new AnimationTimer() {

                    @Override
                    public void handle(long now) {

                        Mat frame =
                                new Mat();

                        if (camera.read(frame)) {

                            // =============================================
                            // GRAY
                            // =============================================

                            Mat gray =
                                    new Mat();

                            Imgproc.cvtColor(
                                    frame,
                                    gray,
                                    Imgproc.COLOR_BGR2GRAY
                            );

                            // =============================================
                            // NIGHT MODE
                            // =============================================

                            CLAHE clahe =
                                    Imgproc.createCLAHE();

                            clahe.apply(
                                    gray,
                                    gray
                            );

                            // =============================================
                            // FACE DETECTION
                            // =============================================

                            MatOfRect faces =
                                    new MatOfRect();

                            faceDetector.detectMultiScale(
                                    gray,
                                    faces,
                                    1.1,
                                    5,
                                    0,
                                    new Size(120, 120),
                                    new Size()
                            );

                            // =============================================
                            // NO FACE
                            // =============================================

                            if (faces.toArray().length == 0) {

                                statusLabel.setText(
                                        "⚠ DRIVER NOT FOUND"
                                );

                                alertLabel.setText(
                                        "⚠ CHECK CAMERA"
                                );

                                banner.setText(
                                        "⚠ DRIVER MISSING ⚠"
                                );
                            }

                            // =============================================
                            // FACE LOOP
                            // =============================================

                            for (Rect face :
                                    faces.toArray()) {

                                Imgproc.rectangle(
                                        frame,
                                        face.tl(),
                                        face.br(),
                                        new Scalar(0, 255, 0),
                                        3
                                );

                                // =========================================
                                // HEAD MOVEMENT
                                // =========================================

                                int currentFaceX = face.x;

                                if (previousFaceX != 0) {

                                    int difference =
                                            Math.abs(
                                                    currentFaceX
                                                            - previousFaceX
                                            );

                                    if (difference > 3) {

                                        movementCounter++;

                                    } else {

                                        movementCounter =
                                                Math.max(
                                                        0,
                                                        movementCounter - 1
                                                );
                                    }
                                }

                                previousFaceX =
                                        currentFaceX;

                                // =========================================
                                // YAWNING
                                // =========================================

                                if (face.height > 220) {

                                    yawnCounter++;

                                } else {

                                    yawnCounter =
                                            Math.max(
                                                    0,
                                                    yawnCounter - 1
                                            );
                                }

                                Rect safeFace =
                                        new Rect(
                                                Math.max(face.x, 0),
                                                Math.max(face.y, 0),
                                                Math.min(
                                                        face.width,
                                                        gray.width() - face.x
                                                ),
                                                Math.min(
                                                        face.height,
                                                        gray.height() - face.y
                                                )
                                        );

                                Mat faceROI =
                                        gray.submat(safeFace);

                                // =========================================
                                // EYE DETECTION
                                // =========================================

                                MatOfRect eyes =
                                        new MatOfRect();

                                eyeDetector.detectMultiScale(
                                        faceROI,
                                        eyes
                                );

                                // =========================================
                                // DRAW EYES
                                // =========================================

                                for (Rect eye :
                                        eyes.toArray()) {

                                    Point eyeTL =
                                            new Point(
                                                    face.x + eye.x,
                                                    face.y + eye.y
                                            );

                                    Point eyeBR =
                                            new Point(
                                                    face.x + eye.x + eye.width,
                                                    face.y + eye.y + eye.height
                                            );

                                    Imgproc.rectangle(
                                            frame,
                                            eyeTL,
                                            eyeBR,
                                            new Scalar(255, 0, 0),
                                            2
                                    );
                                }

                                // =========================================
                                // BLINK LOGIC
                                // =========================================

                                int eyeCount =
                                        eyes.toArray().length;

                                if (eyeCount < 2) {

                                    closedFrames++;

                                } else {

                                    if (closedFrames >= 3
                                            &&
                                            closedFrames <= 6) {

                                        blinkCount++;
                                    }

                                    closedFrames = 0;
                                }

                                // =========================================
                                // FATIGUE
                                // =========================================

                                if (closedFrames > 3) {

                                    fatigueScore++;

                                } else {

                                    fatigueScore =
                                            Math.max(
                                                    0,
                                                    fatigueScore - 1
                                            );
                                }

                                fatigueScore =
                                        Math.min(
                                                100,
                                                fatigueScore
                                        );

                                // =========================================
                                // HEAD MOVEMENT ALERT
                                // =========================================

                                if (movementCounter > 1) {

                                    statusLabel.setText(
                                            "⚠ HEAD MOVEMENT"
                                    );

                                    statusLabel.setStyle(
                                            "-fx-background-color:rgba(255,255,0,0.15);" +
                                            "-fx-text-fill:#ffd700;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#ffd700;" +
                                            "-fx-border-width:2;" +
                                            "-fx-effect:dropshadow(gaussian,#ffd700,20,0.5,0,0);"
                                    );

                                    alertLabel.setText(
                                            "⚠ DRIVER UNSTABLE"
                                    );
                                    alertLabel.setStyle(
                                            "-fx-background-color:rgba(255,255,0,0.25);" +
                                            "-fx-text-fill:#ffd700;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#ffd700;" +
                                            "-fx-border-width:2.5;" +
                                            "-fx-effect:dropshadow(gaussian,#ffd700,25,0.8,0,0);"
                                    );
                                   

                                    banner.setText(
                                            "⚠ KEEP HEAD STABLE ⚠"
                                    );
                                }

                                // =========================================
                                // YAWNING ALERT
                                // =========================================

                                if (yawnCounter > 0) {

                                    statusLabel.setText(
                                            "🥱 YAWNING DETECTED"
                                    );

                                    statusLabel.setStyle(
                                            "-fx-background-color:rgba(255,255,0,0.15);" +
                                            "-fx-text-fill:#ffd700;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#ffd700;" +
                                            "-fx-border-width:2;" +
                                            "-fx-effect:dropshadow(gaussian,#ffd700,20,0.5,0,0);"
                                    );

                                    alertLabel.setText(
                                            "⚠ DRIVER TIRED"
                                    );

                                    alertLabel.setStyle(
                                            "-fx-background-color:rgba(255,0,0,0.25);" +
                                            "-fx-text-fill:#ff4444;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#ff0000;" +
                                            "-fx-border-width:2.5;" +
                                            "-fx-effect:dropshadow(gaussian,#ff0000,25,0.8,0,0);"
                                    );

                                    banner.setText(
                                            "🥱 TAKE A BREAK 🥱"
                                    );
                                }

                                // =========================================
                                // DROWSY ALERT
                                // =========================================

                                if (fatigueScore > 5) {

                                    statusLabel.setText(
                                            "🚨 STATUS : DROWSY"
                                    );

                                    statusLabel.setStyle(
                                            "-fx-background-color:rgba(255,0,0,0.15);" +
                                            "-fx-text-fill:white;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#ff0000;" +
                                            "-fx-border-width:2;" +
                                            "-fx-effect:dropshadow(gaussian,#ff0000,20,0.6,0,0);"
                                    );

                                    alertLabel.setText(
                                            "🚨 ALERT : HIGH"
                                    );

                                    alertLabel.setStyle(
                                            "-fx-background-color:rgba(255,0,0,0.25);" +
                                            "-fx-text-fill:#ff4444;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#ff0000;" +
                                            "-fx-border-width:2.5;" +
                                            "-fx-effect:dropshadow(gaussian,#ff0000,25,0.8,0,0);"
                                    );
                                   

                                    banner.setText(
                                            "🚨 WAKE UP DRIVER 🚨"
                                    );
                                    blinkTimeline.play();

                                    String path =
                                            getClass()
                                            .getResource("/alarm.wav")
                                            .toExternalForm();

                                    Media media =
                                            new Media(path);

                                    MediaPlayer mediaPlayer =
                                            new MediaPlayer(media);

                                    mediaPlayer.setVolume(1.0);

                                    mediaPlayer.play();

                                    // =====================================
                                    // PHOTO CAPTURE
                                    // =====================================

                                    if (System.currentTimeMillis()
                                            - lastCaptureTime > 5000) {

                                        String filename =
                                                "drowsy_"
                                                        + System.currentTimeMillis()
                                                        + ".png";

                                        Imgcodecs.imwrite(
                                                filename,
                                                frame
                                        );

                                        capturedImageView.setImage(
                                                new Image(
                                                        new java.io.File(filename)
                                                                .toURI()
                                                                .toString()
                                                )
                                        );

                                        lastCaptureTime =
                                                System.currentTimeMillis();
                                    }

                                } else {

                                    statusLabel.setText(
                                            "✅ STATUS : SAFE"
                                    );

                                    statusLabel.setStyle(
                                            "-fx-background-color:rgba(255,255,255,0.08);" +
                                            "-fx-text-fill:white;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#22c55e;" +
                                            "-fx-border-width:1.5;" +
                                            "-fx-effect:dropshadow(gaussian,#22c55e,15,0.3,0,0);"
                                    );

                                    alertLabel.setText(
                                            "✅ ALERT : LOW"
                                    );

                                    alertLabel.setStyle(
                                            "-fx-background-color:rgba(255,255,255,0.08);" +
                                            "-fx-text-fill:white;" +
                                            "-fx-font-size:19px;" +
                                            "-fx-font-weight:bold;" +
                                            "-fx-background-radius:18;" +
                                            "-fx-border-radius:18;" +
                                            "-fx-border-color:#22c55e;" +
                                            "-fx-border-width:1.5;"
                                    );

                                    banner.setText(
                                            "🚨 DRIVER ALERT SYSTEM ACTIVE 🚨"
                                    );

                                    blinkTimeline.stop();

                                    banner.setStyle(
                                            "-fx-background-color:linear-gradient(to right,#7f1d1d,#dc2626,#7f1d1d);" +
                                            "-fx-text-fill:white;" +
                                            "-fx-font-size:18px;" +
                                            "-fx-font-weight:bold;"
                                    );
                                    }

                                blinkLabel.setText(
                                        "👀 BLINK : " + blinkCount
                                );

                                fatigueLabel.setText(
                                        "📊 FATIGUE : "
                                                + fatigueScore
                                                + "%"
                                );
                                

                                fatigueMeter.setProgress(
                                        fatigueScore / 100.0
                                );
                                meterText.setText(
                                        fatigueScore + "%"
                                );

                                // =========================================
                                // DAY/NIGHT
                                // =========================================

                                Scalar meanBrightness =
                                        Core.mean(gray);

                                double brightness =
                                        meanBrightness.val[0];

                                if (brightness < 70) {

                                    modeLabel.setText(
                                            "🌙 MODE : NIGHT"
                                    );

                                } else {

                                    modeLabel.setText(
                                            "☀ MODE : DAY"
                                    );
                                }

                                // =========================================
                                // TIMER
                                // =========================================

                                long seconds =
                                        (
                                                System.currentTimeMillis()
                                                        - startTime
                                        ) / 1000;

                                timerLabel.setText(
                                        "⏱ TIMER : "
                                                + seconds
                                                + " sec"
                                );
                            }

                            imageView.setImage(
                                    Utils.mat2Image(frame)
                            );
                        }
                    }
                };

        timer.start();
    }

    // =====================================================
    // CARD LABEL
    // =====================================================

    private Label createCardLabel(String text) {

        Label label =
                new Label(text);

        label.setPadding(
                new Insets(15)
        );

        label.setMaxWidth(
                Double.MAX_VALUE
        );

        label.setStyle(
                "-fx-background-color:rgba(255,255,255,0.08);" +
                "-fx-text-fill:white;" +
                "-fx-font-size:19px;" +
                "-fx-font-weight:bold;" +
                "-fx-background-radius:18;" +
                "-fx-border-radius:18;" +
                "-fx-border-color:#22c55e;" +
                "-fx-border-width:1.5;" +
                "-fx-effect:dropshadow(gaussian,#22c55e,15,0.3,0,0);"
        );

        return label;
    }

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        launch();
    }
}