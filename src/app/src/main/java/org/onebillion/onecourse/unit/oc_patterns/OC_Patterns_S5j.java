package org.onebillion.onecourse.unit.oc_patterns;

import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.unit.generic.OC_Generic_SelectCorrectObject;
import org.onebillion.onecourse.core.utils.OBUtils;

/**
 * Created by pedroloureiro on 17/03/2017.
 */

public class OC_Patterns_S5j extends OC_Generic_SelectCorrectObject {

    String presenterPrefix;

    @Override
    public void prepare() {

        presenterPrefix = parameters.get("presenter") == null || parameters.get("presenter").isEmpty() ? "" :
                parameters.get("presenter").toLowerCase() + "_";
    }

    @Override
    public String action_getScenesProperty() {
        return "scenes2";
    }


    @Override
    public String action_getObjectPrefix() {
        return "obj";
    }

    @Override
    public void action_answerIsCorrect(OBControl target) throws Exception {
        gotItRightBigTick(true);
        waitForSecs(0.3);
        //
        playSceneAudio("CORRECT", true, presenterPrefix);
        waitForSecs(0.3);
        //
        playSceneAudio("FINAL", true, presenterPrefix);
        //
        nextScene();
    }


    @Override
    public void action_answerIsWrong(final OBControl target) throws Exception {
        OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
            @Override
            public void run() throws Exception {
                gotItWrongWithSfx();
                waitForSecs(0.3);
                //
                action_lowlight(target);
                //
                playSceneAudio("INCORRECT", false, presenterPrefix);
            }
        });
    }

}
