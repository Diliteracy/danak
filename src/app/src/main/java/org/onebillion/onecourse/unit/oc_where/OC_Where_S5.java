package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.oc_compare.OC_Compare_S3p;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by zahra hosseini
 */
public class OC_Where_S5 extends OC_SectionController {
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
        objects.addAll(filterControls("kid_.*"));
        objects.addAll(filterControls("obj_.*"));

        targets.clear();
        if (eventAttributes.get("target") != null) {
            String[] targetNames = eventAttributes.get("target").split(",");
            for (String target : targetNames) {
                targets.add(objectDict.get(target));
            }
        }

    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo5a);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            final OBControl control = finger(0, 0, filterControls("kid_.*"), pt);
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

    private void demo5a() throws Exception {

      /*  loadPointer(POINTER_LEFT);
        //point to middle of page
        movePointerToPoint(OB_Maths.locationForRect(
                0.5f,
                0.5f,
                this.bounds()), -35, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        //look
        playAudioScene("DEMO", 0, true);
        waitAudio();
        waitForSecs(0.3f);

        //point to blue shirt boy in left
        movePointerToPoint(OB_Maths.locationForRect(
                0.21f,
                0.60f,
                this.bounds()), -35, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO2", 0, true);
        waitForSecs(0.3);

        //point to red cap boy in right
        movePointerToPoint(OB_Maths.locationForRect(
                0.88f,
                0.60f,
                this.bounds()), -35, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO3", 0, true);

        thePointer.hide();
        waitForSecs(0.3);*/

        nextScene();
    }

    public void demo5i() throws Exception {
        //now look
      /*  playAudioScene("DEMO", 0, true);
        waitAudio();
        waitForSecs(0.7f);

        playAudioScene("DEMO2", 0, true);
        waitForSecs(0.3);*/

        nextScene();
    }

    @Override
    public void fin() {
        try {
            waitForSecs(0.3f);
            goToCard(OC_Where_S5n.class, (String) params,false);
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
}