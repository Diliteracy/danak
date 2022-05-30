package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.PointF;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimBlock;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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

    public OBGroup getDragon() {
        return dragon;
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
     * Make dragon walk out.
     *
     * @param to       the point which dragon will walk toward it
     * @param duration animation duration in seconds
     * @param wait     true will make thread wait for the animation to be completed
     */
    public void walkOut(PointF to, float duration, boolean wait) {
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
                this::hideDragon,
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

    /**
     * Show yellow smoke's animation
     *
     * @param duration animation duration in seconds
     * @param wait     true will make thread wait for the animation to be completed
     */
    public void animateYellowSmoke(float duration, boolean wait) {
        faceFront();
        dragon.objectDict.get("smoke_yellow").show();

        OBAnimationGroup.chainAnimations(
                Arrays.asList(
                        Collections.singletonList(
                                OBAnim.opacityAnim(0f, dragon.objectDict.get("smoke_yellow"))),
                        Collections.singletonList(
                                OBAnim.opacityAnim(1.0f, dragon.objectDict.get("smoke_yellow")))
                ),
                Arrays.asList(duration, duration),
                wait,
                Arrays.asList(OBAnim.ANIM_EASE_IN_EASE_OUT, OBAnim.ANIM_EASE_IN_EASE_OUT),
                1,
                () -> dragon.objectDict.get("smoke_yellow").hide(),
                controller
        );
    }

    /**
     * Move foods to dragon's mouth with an animation.
     * @param foods list of foods to be eaten.
     * @param onAnimationCompleted runs after animation completed.
     */
    public void animateEatFood(List<OBControl> foods,
                               OBUtils.RunLambda onAnimationCompleted) {
        showMouthWideOpen();
        List<List<OBAnim>> animations = new ArrayList<>();
        List<Float> durations = new ArrayList<>();
        List<Integer> timingFunctions = new ArrayList<>();
        for (OBControl food : foods) {
            OBAnim moveAnim = OBAnim.moveAnim(
                    new PointF(dragon.objectDict.get("mouth_back").getWorldPosition().x,
                            dragon.objectDict.get("mouth_back").getWorldPosition().y), food);
            moveAnim.retrieveInitialValue();
            OBAnim scaleAnim = OBAnim.scaleAnim(0f, food);
            scaleAnim.retrieveInitialValue();

            OBAnim anim = new OBAnimBlock() {
                @Override
                public void runAnimBlock(float frac) {
                    if (frac > 0.5f) {
                        food.setScale((Float) scaleAnim.valueForT((frac - 0.5f) * 2));
                        food.setPosition((PointF) moveAnim.valueForT(1));
                    } else {
                        food.setPosition((PointF) moveAnim.valueForT(frac * 2));
                    }
                }
            };
            animations.add(Collections.singletonList(anim));
            durations.add(0.5f);
            timingFunctions.add(OBAnim.ANIM_LINEAR);
        }
        OBAnimationGroup.chainAnimations(
                animations,
                durations,
                false,
                timingFunctions,
                1,
                onAnimationCompleted,
                controller
        );
    }

    /**
     * Set face and body expression of dragon.
     *
     * @param expression the expression to be set.
     * @see Expression
     */
    public void setExpression(Expression expression) {
        controller.lockScreen();
        for (Map.Entry<String, OBControl> entry : dragon.objectDict.entrySet()) {
            entry.getValue().hide();
        }
        switch (expression) {
            case NEUTRAL:
                dragon.objectDict.get("body").show();
                dragon.objectDict.get("head_neutral").show();
                dragon.objectDict.get("neutral").show();
                dragon.objectDict.get("wrinkles").show();
                break;
            case ANGRY:
                dragon.objectDict.get("body_angry").show();
                dragon.objectDict.get("head_neutral").show();
                dragon.objectDict.get("angry").show();
                dragon.objectDict.get("wrinkles").show();
                break;
            case HAPPY:
                dragon.objectDict.get("body").show();
                dragon.objectDict.get("head_happy").show();
                dragon.objectDict.get("happy").show();
                dragon.objectDict.get("wrinkles").show();
                break;
            case ENVIOUS_RIGHT:
                if (dragon.objectDict.get("envious_right") != null) {
                    dragon.objectDict.get("envious_right").show();
                    dragon.objectDict.get("body").show();
                    dragon.objectDict.get("head_neutral").show();
                    dragon.objectDict.get("wrinkles").show();
                } else {
                    setExpression(Expression.ENVIOUS_LEFT);
                }
                break;
            case ENVIOUS_LEFT:
                if (dragon.objectDict.get("envious_left") != null) {
                    dragon.objectDict.get("envious_left").show();
                    dragon.objectDict.get("body").show();
                    dragon.objectDict.get("head_neutral").show();
                    dragon.objectDict.get("wrinkles").show();
                } else {
                    setExpression(Expression.ENVIOUS_RIGHT);
                }
                break;
            case SMUG:
                dragon.objectDict.get("body").show();
                dragon.objectDict.get("head_neutral").show();
                dragon.objectDict.get("smug").show();
                dragon.objectDict.get("wrinkles").show();
                break;
        }
        controller.unlockScreen();
    }

    public void showMouthOpen() {
        setExpression(Expression.NEUTRAL);
        controller.lockScreen();
        dragon.objectDict.get("wrinkles").hide();
        dragon.objectDict.get("head_neutral").hide();
        dragon.objectDict.get("neutral").hide();
        dragon.objectDict.get("mouth_open").show();
        dragon.objectDict.get("mouth_back").show();
        controller.unlockScreen();
    }

    public void showMouthWideOpen() {
        setExpression(Expression.NEUTRAL);
        controller.lockScreen();
        dragon.objectDict.get("wrinkles").hide();
        dragon.objectDict.get("head_neutral").hide();
        dragon.objectDict.get("neutral").hide();
        dragon.objectDict.get("mouth_wide_open").show();
        dragon.objectDict.get("mouth_back").show();
        controller.unlockScreen();
    }

    public void faceSide() {
        controller.lockScreen();
        dragon.hide();
        walkingDragon.show();
        controller.unlockScreen();
    }

    public void faceFront() {
        controller.lockScreen();
        walkingDragon.hide();
        dragon.show();
        controller.unlockScreen();
    }

    public void hideDragon() {
        controller.lockScreen();
        walkingDragon.hide();
        dragon.hide();
        controller.unlockScreen();
    }

    enum Expression {
        NEUTRAL, ANGRY, HAPPY, ENVIOUS_RIGHT, ENVIOUS_LEFT, SMUG
    }
}
