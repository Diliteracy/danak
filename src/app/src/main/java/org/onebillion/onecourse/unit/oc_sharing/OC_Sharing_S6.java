package org.onebillion.onecourse.unit.oc_sharing;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import java.util.Arrays;

/**
 * Created by zahra hosseini
 */
public class OC_Sharing_S6 extends OC_SectionController {

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master1");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {

        super.setSceneXX(scene);

    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo6a);
    }

    @Override
    public void doMainXX() throws Exception {
        playSceneAudio("", STATUS_WAITING_FOR_DRAG);
    }

    private void playSceneAudio(String promptPostfix, int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                promptPostfix,
                this);
    }

    private void demo6a() throws Exception {
        loadPointer(POINTER_LEFT);


        nextScene();
    }
}
