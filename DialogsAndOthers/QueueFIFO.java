package org.example.schedulingconcepts.DialogsAndOthers;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.beans.value.WritableValue;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.util.Duration;
import org.example.schedulingconcepts.Interfaces.DefaultWindowsInterface;

import java.util.ArrayList;
import java.util.Random;

public class QueueFIFO extends Canvas implements DefaultWindowsInterface {
    //Man,Woman={100,100}
    private final static double scaleFactorXY = 100;
    private final static double SPACING = 20;
    private final static double[] queueCoords = new double[]{((double) width / 2) + SPACING, (double) height / 2};
    private final static ArrayList<Queue> menAndWomenQueue = new ArrayList<>(1);
    private final ArrayList<float[]> timeData=new ArrayList<>();
    private final Image shop = new Image(getClass().getResource("/ImageResources/ShopVector.jpg").toExternalForm());//            400 x 400
    public QueueFIFO() {
        this.setWidth(width);
        this.setHeight(height-275);
        updateQueue();
    }
    private void updateQueue() {
        this.getGraphicsContext2D().clearRect(0, 0, width, height);
        GraphicsContext context = this.getGraphicsContext2D();
        context.drawImage(shop, scaleFactorXY , queueCoords[1] - scaleFactorXY * 1.25, scaleFactorXY * 2, scaleFactorXY * 2);
        context.setImageSmoothing(true);
        for (Queue queue : menAndWomenQueue) {
            context.drawImage(queue.manOrWoman, queue.x, queue.y, scaleFactorXY, scaleFactorXY);
        }
    }

    public void addMember() throws InterruptedException {
        if (menAndWomenQueue.size() + 1 > 10) {
            throw new InterruptedException("Maximum Members");
        }
        menAndWomenQueue.add(new Queue());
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
            timeData.add(new float[]{person.arrivalTime, person.burstTime, person.waitingTime, person.completionTime, person.turnAroundTime});
        }
        Queue.avgWT = totalWT / menAndWomenQueue.size();
        Queue.avgTAT = totalTAT / menAndWomenQueue.size();
        animateArrival();
        updateQueue();
    }
    int currentServingIndex = -1;

    void updateQueueWithFade() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);

        // Draw shop
        gc.drawImage(shop, scaleFactorXY, queueCoords[1] - scaleFactorXY * 1.25,
                scaleFactorXY * 2, scaleFactorXY * 2);

        for (int i = 0; i < menAndWomenQueue.size(); i++) {
            Queue q = menAndWomenQueue.get(i);

            // Fade out current serving person
            if (i == currentServingIndex) {
                gc.setGlobalAlpha(0.3); // adjust transparency (0.0=transparent, 1.0=opaque)
            } else {
                gc.setGlobalAlpha(1.0);
            }

            // Draw person
            gc.drawImage(q.manOrWoman, q.x, q.y, scaleFactorXY, scaleFactorXY);
        }

        // Reset alpha
        gc.setGlobalAlpha(1.0);
    }

    public void serveEntireQueue(Runnable onFinished) {
        if (menAndWomenQueue.isEmpty()) {
            if (onFinished != null) onFinished.run(); // queue already empty
            return;
        }
        // Serve the next person, then recursively continue
        System.out.println(menAndWomenQueue.getFirst().arrivalTime);
        serveNextWithAnimation(() -> serveEntireQueue(onFinished));
    }

    public void serveNextWithAnimation(Runnable onFinished) {
        if (menAndWomenQueue.isEmpty()) {
            if (onFinished != null) onFinished.run();
            return;
        }

        // Use class-level currentServingIndex
        currentServingIndex = 0; // always serve the first person

        Timeline exitTimeline = getTimeline();

        exitTimeline.setOnFinished(e -> {
            menAndWomenQueue.remove(currentServingIndex); // remove served person
            currentServingIndex = -1; // reset index
            shiftQueueForward(); // animate remaining people

            if (onFinished != null) {
                // small delay to ensure shift animation is visible
                PauseTransition delay = new PauseTransition(Duration.seconds(0.3));
                delay.setOnFinished(ev -> onFinished.run());
                delay.play();
            }
        });

        exitTimeline.play();
    }

    private Timeline getTimeline() {
        Queue person = menAndWomenQueue.get(currentServingIndex);

        // Animate horizontal movement
        var writableX = new WritableValue<Double>() {
            @Override
            public Double getValue() { return person.x; }
            @Override
            public void setValue(Double value) { person.x = value; updateQueueWithFade(); }
        };

        // Animate vertical movement
        var writableY = new WritableValue<Double>() {
            @Override
            public Double getValue() { return person.y; }
            @Override
            public void setValue(Double value) { person.y = value; updateQueueWithFade(); }
        };

        Timeline exitTimeline = new Timeline(
                new KeyFrame(Duration.seconds(2),
                        new KeyValue(writableX, (double) width + 50),
                        new KeyValue(writableY, person.y - 50))
        );
        return exitTimeline;
    }
    public ArrayList<float[]> getTimes(){
        return timeData;
    }

    void animateArrival() {
        double targetX = 3*scaleFactorXY + (menAndWomenQueue.size() - 1) * (SPACING + scaleFactorXY);
        var lastPerson = menAndWomenQueue.getLast();
        Timeline timeline = new Timeline();
        KeyValue kv = new KeyValue(new WritableValue<>() {
            @Override
            public Double getValue() {
                return lastPerson.x;
            }
            @Override
            public void setValue(Double newX) {
                lastPerson.x = newX;
                updateQueue();
            }
        }, targetX);

        KeyFrame kf = new KeyFrame(Duration.seconds((double) 10 /(menAndWomenQueue.size()+1)), kv);
        timeline.getKeyFrames().add(kf);
        timeline.play();

    }

    private void shiftQueueForward() {
        Timeline timeline = new Timeline();
        for (int i = 0; i < menAndWomenQueue.size(); i++) {
            var person = menAndWomenQueue.get(i);
            double targetX = 3*scaleFactorXY + i * (SPACING + scaleFactorXY);
            KeyValue kv = new KeyValue(new WritableValue<>() {
                @Override
                public Double getValue() {
                    return person.x;
                }
                @Override
                public void setValue(Double newX) {
                    person.x = newX;
                    updateQueue();
                }
            }, targetX);
            KeyFrame kf = new KeyFrame(Duration.seconds(1), kv);
            timeline.getKeyFrames().add(kf);
        }
        timeline.play();
    }


    private static final class Queue {
        public static int persons = 0;
        private final Image manOrWoman;
        public static int time=10;
        public double x, y;
        public final int arrivalTime;
        public final int burstTime;
        public int waitingTime;
        public int turnAroundTime;
        public int completionTime;
        public static float avgWT=0.0f;
        public static float avgTAT=0.0f;
        private final Random random=new Random();
        public Queue() {
            x = width-100;
            y = queueCoords[1] - scaleFactorXY / 2;
            Image woman = new Image(getClass().getResource("/ImageResources/StickStandWoman.jpg").toExternalForm());
            Image man = new Image(getClass().getResource("/ImageResources/StickStandMan.jpg").toExternalForm());
            if (persons % 2 == 0) manOrWoman = man;
            else manOrWoman = woman;
            persons++;
            arrivalTime=time;
            burstTime=random.nextInt(1,30);
            time+=10;
        }
    }
}