package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.PointF;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Dragon {
    private final OBGroup dragon;
    private final OBGroup walkingDragon;
    private final OC_SectionController controller;

    public OC_Dragon(OBGroup dragon, OBGroup walkingDragon, OC_SectionController controller) {
        this.dragon = dragon;
        this.walkingDragon = walkingDragon;
        this.controller = controller;
    }

    public OBGroup getWalkingDragon() {
        return walkingDragon;
    }

    /**
     * Make dragon walk.
     *
     * @param to       the point which dragon will walk toward it
     * @param duration animation duration in seconds
     * @param wait     true will make thread wait for the animation to be completed
     */
    public void walk(PointF to, float duration, boolean wait) {
        faceSide();

        List<OBAnim> anims = new ArrayList<>();

        anims.add(OBAnim.moveAnim(to, walkingDragon));

        anims.add(OBAnim.sequenceAnim(walkingDragon,
                OBUtils.getFramesList("frame_", 4, 6),
                0f,
                true));

        OBAnimationGroup.runAnims(anims,
                duration,
                wait,
                OBAnim.ANIM_LINEAR,
                this::faceFront,
                controller);
    }

    /**
     * Show red smoke's animation
     *
     * @param duration animation duration in seconds
     * @param wait     true will make thread wait for the animation to be completed
     */
    public void animateRedSmoke(float duration, boolean wait) {
        faceFront();
        dragon.objectDict.get("smoke_red").show();

        OBAnimationGroup.chainAnimations(
                Arrays.asList(
                        Collections.singletonList(
                                OBAnim.opacityAnim(0f, dragon.objectDict.get("smoke_red"))),
                        Collections.singletonList(
                                OBAnim.opacityAnim(1.0f, dragon.objectDict.get("smoke_red")))
                ),
                Arrays.asList(duration, duration),
                wait,
                Arrays.asList(OBAnim.ANIM_EASE_IN_EASE_OUT, OBAnim.ANIM_EASE_IN_EASE_OUT),
                1,
                () -> dragon.objectDict.get("smoke_red").hide(),
                controller
        );
    }

    public void faceSide() {
        dragon.hide();
        walkingDragon.show();
    }

    public void faceFront() {
        walkingDragon.hide();
        dragon.show();
    }
}
