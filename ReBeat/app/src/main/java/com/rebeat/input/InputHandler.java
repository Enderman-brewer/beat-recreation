package com.rebeat.input;

import com.rebeat.parser.NoteData;

/**
 * Handles input from Quest controllers / Android gamepads.
 * Maps controller buttons to saber gameplay actions:
 * - Trigger press -> Cut/slice note
 * - Grip press -> Hold long-note
 * - Analog stick -> Player movement (optional)
 */
public class InputHandler {

    /** Callback when player cuts a note (trigger pressed) */
    public interface OnCutCallback {
        void onCut(NoteData note, float cutAccuracy);
    }
    
    /** Callback when player starts holding a long-note */
    public interface OnHoldStartCallback {
        void onHoldStart(NoteData note);
    }
    
    /** Callback when player releases a long-note */
    public interface OnHoldEndCallback {
        void onHoldEnd(NoteData note, float holdAccuracy);
    }

    // Cut accuracy: how close to the optimal timing window the cut was
    private static final float GREAT_ACCURACY = 0.9f;  // within 10%
    private static final float GOOD_ACCURACY = 0.8f;   // within 20%
    
    // Input state tracking
    private boolean triggerPressed;
    private boolean gripPressed;
    private long lastCutTime;
    private static final long CUT_DEBOUNCE_MS = 100; // prevent double-cuts
    
    // Callbacks
    private OnCutCallback cutCallback;
    private OnHoldStartCallback holdStartCallback;
    private OnHoldEndCallback holdEndCallback;
    
    public InputHandler() {
        resetState();
    }
    
    public void setOnCutCallback(OnCutCallback cutCallback) {
        this.cutCallback = cutCallback;
    }
    
    public void setOnHoldStartCallback(OnHoldStartCallback holdStartCallback) {
        this.holdStartCallback = holdStartCallback;
    }
    
    public void setOnHoldEndCallback(OnHoldEndCallback holdEndCallback) {
        this.holdEndCallback = holdEndCallback;
    }
    
    public void setTriggerPressed(boolean pressed) {
        this.triggerPressed = pressed;
        handleTrigger();
    }
    
    public void setGripPressed(boolean pressed) {
        this.gripPressed = pressed;
        handleGrip();
    }
    
    private void handleTrigger() {
        if (triggerPressed && System.currentTimeMillis() - lastCutTime > CUT_DEBOUNCE_MS) {
            lastCutTime = System.currentTimeMillis();
            // Trigger was pressed - notify gameplay system
            if (cutCallback != null) {
                // Cut accuracy would be calculated by the game system
                // For now, pass 0.0f (will be computed by main game loop)
                cutCallback.onCut(null, 0.0f);
            }
        }
    }
    
    private void handleGrip() {
        if (gripPressed) {
            if (holdStartCallback != null) {
                holdStartCallback.onHoldStart(null);
            }
        } else {
            if (holdEndCallback != null) {
                holdEndCallback.onHoldEnd(null, 0.0f);
            }
        }
    }
    
    private void resetState() {
        triggerPressed = false;
        gripPressed = false;
        lastCutTime = 0;
    }
    
    /** Check if a cut was within the timing window */
    public static float calculateCutAccuracy(float noteSpeed, float timingErrorMs) {
        // Timing window: ±576ms at 10.8 m/s default
        float windowMs = 576.0f;
        float accuracy = 1.0f - Math.abs(timingErrorMs) / windowMs;
        
        if (accuracy >= 0.9f) return 1.0f; // Great
        if (accuracy >= 0.8f) return 0.8f; // Good
        if (accuracy >= 0.7f) return 0.5f; // Bad
        return 0.0f; // Miss
    }
}