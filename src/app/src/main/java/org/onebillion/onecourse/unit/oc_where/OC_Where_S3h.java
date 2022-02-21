package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Created by zahra hosseini
 */
public class OC_Where_S3h extends OC_SectionController {
    private OBGroup object;
    private List<OBControl> objects = new ArrayList<>();
    private OBGroup obGroup;
    List<OBControl> options = new ArrayList<>();

    private String target;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("masterb");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }

        for (OBControl option : options) {
            option.hide();
            detachControl(option);
        }

        object.hide();
        detachControl(object);

        super.setSceneXX(scene);

        obGroup = (OBGroup) objectDict.get("main");

        for (Map.Entry<String, OBControl> o : obGroup.objectDict.entrySet()) {
            if (o.getKey().contains("obj_"))
                options.add(o.getValue());
        }

        objects.clear();
        options.clear();
        object = (OBGroup) objectDict.get("main");
        objects.addAll(object.filterMembers("obj_.*"));

        if (eventAttributes.get("target") != null) {
            target = eventAttributes.get("target");
        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::startScene);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {

            final OBControl control = finger(0, 0, options, pt);
            if (control != null && control.isEnabled()) {
                OBUtils.runOnOtherThread(() -> checkTarget(control));
            }
        }
    }

    private void checkTarget(OBControl control) throws Exception {
        setStatus(STATUS_BUSY);

        boolean isAnswerCorrect = control.settings.get("name").toString().contains(target);

        control.highlight();

        if (isAnswerCorrect) {
            control.lowlight();

            control.disable();

            gotItRightBigTick(true);
            waitForSecs(0.3f);

            lockScreen();

            //  control.enable();
            // control.setOpacity(1);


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


}