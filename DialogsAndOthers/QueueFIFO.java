package org.example.schedulingconcepts.DialogsAndOthers;

import javafx.animation.*;
import javafx.beans.value.WritableValue;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.example.schedulingconcepts.Interfaces.DefaultWindowsInterface;

import java.util.ArrayList;
import java.util.Random;

/**
 * Enhanced QueueFIFO with improved animations and visual effects.
 * This class represents a FIFO (First-In, First-Out) queue visualization for scheduling concepts.
 * It displays a shop and people (men and women) arriving and being served.
 */
public class QueueFIFO extends Canvas implements DefaultWindowsInterface {

    // ==================== ANIMATION CONSTANTS ====================
    private static final double ARRIVAL_BASE_DURATION = 1.5;  // Base duration for arrival animation
    private static final double EXIT_DURATION = 2.5;          // Duration for exit animation
    private static final double SHIFT_DURATION = 0.8;         // Duration for shift animation
    private static final double PULSE_DURATION = 1.0;         // Duration for pulse effect
    private static final double SERVING_ALPHA = 0.4;          // Transparency for serving customer
    private static final double SCALE_BOUNCE = 1.2;           // Scale factor for bounce effect
    private static final double ROTATION_ANGLE = 360.0;       // Rotation angle for exit

    // ==================== LAYOUT CONSTANTS ====================
    private final static double scaleFactorXY = 100;
    private final static double SPACING = 20;
    private final static double[] queueCoords = new double[]{((double) width / 2) + SPACING, (double) height / 2};

    // ==================== DATA STRUCTURES ====================
    private final static ArrayList<Queue> menAndWomenQueue = new ArrayList<>(1);
    private final ArrayList<float[]> timeData = new ArrayList<>();
    private final Image shop = new Image(getClass().getResource("/ImageResources/ShopVector.jpg").toExternalForm());

    // Current serving index and animation state
    private int currentServingIndex = -1;
    private Timeline pulseTimeline = null;  // For pulsing effect on serving customer

    /**
     * Constructor for the QueueFIFO.
     * Initializes the canvas size and updates the initial queue display.
     */
    public QueueFIFO() {
        this.setWidth(width);
        this.setHeight(height - 275);
        updateQueue();
    }

    /**
     * Clears the canvas and redraws the shop and all members currently in the queue.
     */
    private void updateQueue() {
        GraphicsContext context = this.getGraphicsContext2D();
        context.clearRect(0, 0, width, height);

        // Draw the shop image with smooth rendering
        context.setImageSmoothing(true);
        context.drawImage(shop, scaleFactorXY, queueCoords[1] - scaleFactorXY * 1.25,
                scaleFactorXY * 2, scaleFactorXY * 2);

        // Draw each person in the queue
        for (Queue queue : menAndWomenQueue) {
            context.drawImage(queue.manOrWoman, queue.x, queue.y,
                    scaleFactorXY * queue.scale, scaleFactorXY * queue.scale);
        }
    }

    /**
     * Adds a new member (person) to the queue with enhanced arrival animation.
     * Calculates waiting time and turnaround time for all members after addition.
     *
     * @throws InterruptedException if the queue size exceeds the maximum limit.
     */
    public void addMember() throws InterruptedException {
        if (menAndWomenQueue.size() + 1 > 10) {
            throw new InterruptedException("Maximum Members");
        }
        menAndWomenQueue.add(new Queue());

        // Recalculate timing data for all members
        recalculateTimingData();

        // Animate the arrival with enhanced effects
        animateArrivalEnhanced();
        updateQueue();
    }

    /**
     * Recalculates waiting time, completion time, and turnaround time for all queue members.
     */
    private void recalculateTimingData() {
        int currentTime = 0;
        float totalWT = 0;
        float totalTAT = 0;
        timeData.clear();

        for (Queue person : menAndWomenQueue) {
            if (currentTime < person.arrivalTime) currentTime = person.arrivalTime;
            person.waitingTime = currentTime - person.arrivalTime;
            person.completionTime = currentTime + person.burstTime;
            person.turnAroundTime = person.completionTime - person.arrivalTime;
            currentTime = person.completionTime;
            totalWT += person.waitingTime;
            totalTAT += person.turnAroundTime;
            timeData.add(new float[]{
                    person.arrivalTime, person.burstTime, person.waitingTime,
                    person.completionTime, person.turnAroundTime
            });
        }

        Queue.avgWT = totalWT / menAndWomenQueue.size();
        Queue.avgTAT = totalTAT / menAndWomenQueue.size();
    }

    /**
     * Enhanced queue display with fade and glow effects for the person currently being served.
     */
    void updateQueueWithEffects() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);
        gc.setImageSmoothing(true);

        // Draw shop
        gc.drawImage(shop, scaleFactorXY, queueCoords[1] - scaleFactorXY * 1.25,
                scaleFactorXY * 2, scaleFactorXY * 2);

        for (int i = 0; i < menAndWomenQueue.size(); i++) {
            Queue q = menAndWomenQueue.get(i);

            // Apply special effects to currently serving person
            if (i == currentServingIndex) {
                gc.setGlobalAlpha(SERVING_ALPHA + q.pulseAlpha); // Dynamic pulsing alpha
            } else {
                gc.setGlobalAlpha(1.0);
            }

            // Draw person with scale and rotation
            gc.save();
            gc.translate(q.x + scaleFactorXY * q.scale / 2, q.y + scaleFactorXY * q.scale / 2);
            gc.rotate(q.rotation);
            gc.drawImage(q.manOrWoman,
                    -scaleFactorXY * q.scale / 2,
                    -scaleFactorXY * q.scale / 2,
                    scaleFactorXY * q.scale,
                    scaleFactorXY * q.scale);
            gc.restore();
        }

        gc.setGlobalAlpha(1.0); // Reset alpha
    }

    /**
     * Starts the process of serving everyone in the queue with animations.
     *
     * @param onFinished A Runnable to be executed when all members have been served.
     */
    public void serveEntireQueue(Runnable onFinished) {
        if (menAndWomenQueue.isEmpty()) {
            if (onFinished != null) onFinished.run();
            return;
        }
        System.out.println("Serving person with arrival time: " + menAndWomenQueue.getFirst().arrivalTime);
        serveNextWithAnimation(() -> serveEntireQueue(onFinished));
    }

    /**
     * Serves the next person in the queue with enhanced animations.
     *
     * @param onFinished A Runnable to be executed after the current person is served.
     */
    public void serveNextWithAnimation(Runnable onFinished) {
        if (menAndWomenQueue.isEmpty()) {
            if (onFinished != null) onFinished.run();
            return;
        }

        currentServingIndex = 0;

        // Start pulsing effect for the customer being served
        startPulseAnimation();

        // Wait a moment to show the pulse, then exit
        PauseTransition showPulse = new PauseTransition(Duration.seconds(1.0));
        showPulse.setOnFinished(e -> {
            stopPulseAnimation();
            Timeline exitTimeline = createExitAnimation();

            exitTimeline.setOnFinished(ev -> {
                menAndWomenQueue.remove(currentServingIndex);
                currentServingIndex = -1;
                shiftQueueForwardEnhanced();

                if (onFinished != null) {
                    PauseTransition delay = new PauseTransition(Duration.seconds(SHIFT_DURATION + 0.2));
                    delay.setOnFinished(event -> onFinished.run());
                    delay.play();
                }
            });

            exitTimeline.play();
        });
        showPulse.play();
    }

    /**
     * Starts a pulsing animation for the customer being served.
     */
    private void startPulseAnimation() {
        if (currentServingIndex < 0 || currentServingIndex >= menAndWomenQueue.size()) return;

        Queue person = menAndWomenQueue.get(currentServingIndex);
        pulseTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(createPulseAlphaWritable(person), 0.0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.seconds(PULSE_DURATION / 2),
                        new KeyValue(createPulseAlphaWritable(person), 0.3, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.seconds(PULSE_DURATION),
                        new KeyValue(createPulseAlphaWritable(person), 0.0, Interpolator.EASE_BOTH))
        );
        pulseTimeline.setCycleCount(Timeline.INDEFINITE);
        pulseTimeline.play();
    }

    /**
     * Stops the pulsing animation.
     */
    private void stopPulseAnimation() {
        if (pulseTimeline != null) {
            pulseTimeline.stop();
            pulseTimeline = null;
        }
    }

    /**
     * Creates an enhanced exit animation with rotation and smooth movement.
     *
     * @return A Timeline object representing the enhanced exit animation.
     */
    private Timeline createExitAnimation() {
        Queue person = menAndWomenQueue.get(currentServingIndex);

        Timeline exitTimeline = new Timeline(
                new KeyFrame(Duration.seconds(EXIT_DURATION),
                        new KeyValue(createXWritable(person), (double) width + 100, Interpolator.EASE_IN),
                        new KeyValue(createYWritable(person), person.y - 100, Interpolator.EASE_IN),
                        new KeyValue(createRotationWritable(person), ROTATION_ANGLE, Interpolator.EASE_IN),
                        new KeyValue(createScaleWritable(person), 0.3, Interpolator.EASE_IN)
                )
        );
        return exitTimeline;
    }

    /**
     * Returns the collected time data for all members.
     *
     * @return An ArrayList of float arrays containing timing information.
     */
    public ArrayList<float[]> getTimes() {
        return timeData;
    }

    /**
     * Enhanced arrival animation with bounce effect and smooth easing.
     */
    void animateArrivalEnhanced() {
        double targetX = 3 * scaleFactorXY + (menAndWomenQueue.size() - 1) * (SPACING + scaleFactorXY);
        var lastPerson = menAndWomenQueue.getLast();

        // Calculate duration - slower with more people (fixed logic)
        double duration = ARRIVAL_BASE_DURATION + (menAndWomenQueue.size() * 0.1);

        Timeline timeline = new Timeline();

        // Main movement animation with ease out
        KeyFrame moveFrame = new KeyFrame(Duration.seconds(duration),
                new KeyValue(createXWritable(lastPerson), targetX, Interpolator.EASE_OUT)
        );
        timeline.getKeyFrames().add(moveFrame);

        // Bounce effect: scale up then back to normal
        Timeline bounceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(createScaleWritable(lastPerson), 0.5, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.seconds(duration * 0.6),
                        new KeyValue(createScaleWritable(lastPerson), SCALE_BOUNCE, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.seconds(duration),
                        new KeyValue(createScaleWritable(lastPerson), 1.0, Interpolator.EASE_IN))
        );

        // Play both animations together
        ParallelTransition parallel = new ParallelTransition(timeline, bounceTimeline);
        parallel.play();
    }

    /**
     * Enhanced shift animation with smooth easing for all remaining queue members.
     */
    private void shiftQueueForwardEnhanced() {
        if (menAndWomenQueue.isEmpty()) return;

        Timeline timeline = new Timeline();

        for (int i = 0; i < menAndWomenQueue.size(); i++) {
            var person = menAndWomenQueue.get(i);
            double targetX = 3 * scaleFactorXY + i * (SPACING + scaleFactorXY);

            KeyFrame kf = new KeyFrame(Duration.seconds(SHIFT_DURATION),
                    new KeyValue(createXWritable(person), targetX, Interpolator.EASE_BOTH)
            );
            timeline.getKeyFrames().add(kf);
        }

        timeline.play();
    }

    // ==================== WRITABLE VALUE FACTORY METHODS ====================
    // These methods create reusable WritableValue objects for animations

    private WritableValue<Double> createXWritable(Queue person) {
        return new WritableValue<>() {
            @Override
            public Double getValue() { return person.x; }
            @Override
            public void setValue(Double value) {
                person.x = value;
                updateQueueWithEffects();
            }
        };
    }

    private WritableValue<Double> createYWritable(Queue person) {
        return new WritableValue<>() {
            @Override
            public Double getValue() { return person.y; }
            @Override
            public void setValue(Double value) {
                person.y = value;
                updateQueueWithEffects();
            }
        };
    }

    private WritableValue<Double> createScaleWritable(Queue person) {
        return new WritableValue<>() {
            @Override
            public Double getValue() { return person.scale; }
            @Override
            public void setValue(Double value) {
                person.scale = value;
                updateQueueWithEffects();
            }
        };
    }

    private WritableValue<Double> createRotationWritable(Queue person) {
        return new WritableValue<>() {
            @Override
            public Double getValue() { return person.rotation; }
            @Override
            public void setValue(Double value) {
                person.rotation = value;
                updateQueueWithEffects();
            }
        };
    }

    private WritableValue<Double> createPulseAlphaWritable(Queue person) {
        return new WritableValue<>() {
            @Override
            public Double getValue() { return person.pulseAlpha; }
            @Override
            public void setValue(Double value) {
                person.pulseAlpha = value;
                updateQueueWithEffects();
            }
        };
    }

    /**
     * Enhanced Queue member class with additional properties for animations.
     */
    private static final class Queue {
        public static int persons = 0;
        private final Image manOrWoman;
        public static int time = 10;
        public double x, y;
        public double scale = 1.0;      // Scale factor for size animations
        public double rotation = 0.0;   // Rotation angle in degrees
        public double pulseAlpha = 0.0; // Additional alpha for pulse effect
        public final int arrivalTime;
        public final int burstTime;
        public int waitingTime;
        public int turnAroundTime;
        public int completionTime;
        public static float avgWT = 0.0f;
        public static float avgTAT = 0.0f;
        private final Random random = new Random();

        public Queue() {
            // Initial off-screen position
            x = width - 100;
            y = queueCoords[1] - scaleFactorXY / 2;

            // Load images
            Image woman = new Image(getClass().getResource("/ImageResources/StickStandWoman.jpg").toExternalForm());
            Image man = new Image(getClass().getResource("/ImageResources/StickStandMan.jpg").toExternalForm());

            // Alternate between man and woman
            manOrWoman = (persons % 2 == 0) ? man : woman;
            persons++;

            arrivalTime = time;
            burstTime = random.nextInt(1, 30);
            time += 10;
        }
    }
}