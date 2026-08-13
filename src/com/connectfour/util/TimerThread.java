package com.connectfour.util;

import javafx.application.Platform;  
import javafx.scene.control.Label;
import java.util.Timer;
import java.util.TimerTask;

public class TimerThread {
    private Timer timer;
    private int seconds;
    private Label timerLabel;
    private boolean isRunning;
    
    
    public TimerThread(Label timerLabel) {
        this.timerLabel = timerLabel;
        this.seconds = 0;
        this.isRunning = false;
        this.timer = new Timer(true);
    }
    
    public void start() {
        if (isRunning) return;
        
        isRunning = true;
        updateTimerLabel();
        
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                seconds++;
                Platform.runLater(() -> updateTimerLabel());
            }
        }, 1000, 1000);
    }
    
    
    public void pause() {
        if (!isRunning) return;
        timer.cancel();
        timer = new Timer(true);
        isRunning = false;
    }
    
    
    public void resume() {
        if (isRunning) return;
        
        isRunning = true;
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                seconds++;
                Platform.runLater(() -> updateTimerLabel());
            }
        }, 1000, 1000);
    }
    
    public void stop() {
        if (timer != null) {
            timer.cancel();
            timer.purge();
        }
        isRunning = false;
        updateTimerLabel();
    }
    
    
    public void reset() {
        stop();
        seconds = 0;
        start();
    }
    
    public int getTimeInSeconds() {
        return seconds;
    }
    
    public void setTime(int seconds) {
        this.seconds = seconds;
        updateTimerLabel();
    }
    
    public String getFormattedTime() {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
    
    private void updateTimerLabel() {
        if (timerLabel != null) {
            timerLabel.setText("Time: " + getFormattedTime());
        }
    }
    
    public boolean isRunning() {
        return isRunning;
    }
}