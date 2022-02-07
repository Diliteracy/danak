package org.onebillion.onecourse.unit.oc_compare;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by zahra hosseini
 */
public class OC_Compare_S6 extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }
        super.setSceneXX(scene);
        objects.clear();
        objects.addAll(filterControls("obj.*"));

        targets.clear();
        if (eventAttributes.get("target") != null) {
            String[] targetNames = eventAttributes.get("target").split(",");
            for (String target : targetNames) {
                targets.add(objectDict.get(target));
            }
        }

        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo6a);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            final OBControl control = finger(0, 0, filterControls("obj.*"), pt);
            if (control != null && control.isEnabled()) {
                OBUtils.runOnOtherThread(() -> checkTarget(control));
            }
        }
    }

    private void checkTarget(OBControl control) throws Exception {
        setStatus(STATUS_BUSY);

        boolean isAnswerCorrect = targets.contains(control);

        // highlight touched object
        control.highlight();

        if (isAnswerCorrect) {

            control.disable();

            gotItRightBigTick(true);
            waitForSecs(0.3f);

            waitForSecs(0.3f);

            lockScreen();

            for (OBControl obj : objects) {
                obj.lowlight();
                obj.enable();
                obj.setOpacity(1);
            }

            unlockScreen();

            waitForSecs(0.3f);
            nextScene();
        } else {
            gotItWrongWithSfx();
            waitSFX();
            control.lowlight();
            setStatus(STATUS_AWAITING_CLICK);
            playAudioQueuedScene("INCORRECT", 0.3f, false);
        }
    }

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_AWAITING_CLICK),
                this);
    }

    private void demo6a() throws Exception {

        for (OBControl con : objects) {
            con.show();
            attachControl(con);
        }

        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO", 0, false);
        movePointerToPoint(OB_Maths.locationForRect(
                0.38f,
                0.5f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);


        playAudioScene("DEMO", 1, true);

        movePointerToPoint(OB_Maths.locationForRect(
                0.75f,
                0.83f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO2", 0, true);

        movePointerToPoint(OB_Maths.locationForRect(
                0.38f,
                0.5f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO3", 0, true);

        movePointerToPoint(OB_Maths.locationForRect(
                0.75f,
                0.83f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO4", 0, true);

        thePointer.hide();
        waitForSecs(0.3);

        nextScene();
    }

    public void demo6b() throws Exception {

        playAudioScene("INTRO", 0, true);

        startTwoOptionEvent();
    }

    public void demo6c() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6d() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6e() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6f() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6g() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6h() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6i() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6j() throws Exception {
        startTwoOptionEvent();
    }

    public void demo6k() throws Exception {
        playAudioScene("INTRO", 0, true);
        startThreeOptionEvent();
    }

    public void demo6l() throws Exception {
        startThreeOptionEvent();
    }

    public void demo6m() throws Exception {
        startThreeOptionEvent();
    }

    public void demo6n() throws Exception {
        startThreeOptionEvent();
    }


    private void startTwoOptionEvent() throws Exception {

        playAudioScene("OPTION1", 0, false);
        attachControl(objects.get(1));
        objects.get(1).show();
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("OPTION2", 0, false);
        attachControl(objects.get(0));
        objects.get(0).show();
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("PROMPT", 0, true);
        waitAudio();
        waitForSecs(2f);
        startScene();
    }

    private void startThreeOptionEvent() throws Exception {

        playAudioScene("OPTION1", 0, false);
        attachControl(objects.get(2));
        objects.get(2).show();
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("OPTION2", 0, false);
        attachControl(objects.get(0));
        objects.get(0).show();
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("OPTION3", 0, false);
        attachControl(objects.get(1));
        objects.get(1).show();
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("PROMPT", 0, true);
        waitAudio();
        waitForSecs(2f);
        startScene();
    }

}
