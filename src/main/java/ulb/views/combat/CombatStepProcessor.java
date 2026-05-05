package ulb.views.combat;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.TextArea;
import javafx.util.Duration;
import ulb.models.combat.CombatStep;
import ulb.models.combat.StepType;

/**
 * Handles the asynchronous processing of combat steps, controlling the timeline
 * and triggering UI updates or end-of-combat events.
 */
public class CombatStepProcessor {
    private final CombatView.Listener listener;
    private final TextArea combatLogArea;
    private final Runnable onUpdateUI;
    private final Runnable onHideMenus;
    private final Runnable onProcessingComplete;

    private boolean isProcessing;
    private Timeline timeline;

    /**
     * Initializes the combat step processor with required callbacks.
     */
    public CombatStepProcessor(CombatView.Listener listener, TextArea combatLogArea,
                               Runnable onUpdateUI, Runnable onHideMenus, Runnable onProcessingComplete) {
        this.listener = listener;
        this.combatLogArea = combatLogArea;
        this.onUpdateUI = onUpdateUI;
        this.onHideMenus = onHideMenus;
        this.onProcessingComplete = onProcessingComplete;
    }

    /**
     * Starts a timed loop that processes and displays combat steps one by one.
     */
    public void startProcessing() {
        if (isProcessing) return;
        isProcessing = true;
        onHideMenus.run();

        timeline = new Timeline();
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.getKeyFrames().add(
                new KeyFrame(Duration.seconds(0.5), e -> processSingleStep()));
        timeline.play();
    }

    /**
     * Returns whether the processor is currently animating combat steps.
     */
    public boolean isProcessing() {
        return isProcessing;
    }

    /**
     * Aborts the timeline and resets the processing state.
     */
    public void reset() {
        if (timeline != null) {
            timeline.stop();
        }
        isProcessing = false;
    }

    /**
     * Processes one queued combat step, or finishes the step loop.
     */
    private void processSingleStep() {
        CombatStep step = listener.getNextStep();
        if (step != null) {
            combatLogArea.appendText(step.getMessage() + "\n");
            onUpdateUI.run();
            if (step.getStepType() == StepType.END) {
                timeline.stop();
                combatLogArea.appendText("Combat terminé ! " + step.getMessage() + "\n");
                listener.endCombat();
            }
        } else {
            timeline.stop();
            isProcessing = false;
            onProcessingComplete.run();
        }
    }
}