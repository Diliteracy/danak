package org.onebillion.onecourse.unit.oc_sharing;

import static org.onebillion.onecourse.unit.generic.OC_Generic.copyPoint;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;


import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.unit.generic.OC_Generic_Event;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBLabel;
import org.onebillion.onecourse.widget.OBPath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * Created by zahra hosseini
 */
public class OC_Sharing_Quiz extends OC_Quiz {
    private HashMap<String, List> containers;
    private int answer;
    private OC_Generic_Event oc_generic_event = new OC_Generic_Event();

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadEvent("master1");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
    }

    public void setSceneQ1() {
        loadEvent("Q1");
        action_createNumbers();
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));

        containers = new HashMap<>();
        for (OBControl container : filterControls("container.*")) {
            OBPath containerPath = (OBPath) container;
            containerPath.sizeToBoundingBoxIncludingStroke();
            //
            containers.put((String) container.attributes().get("id"), new ArrayList<>(answer));
        }
        for (OBControl control : filterControls("object.*")) {
            control.setProperty("originalPosition", copyPoint(control.position()));
            control.setProperty("originalScale", control.scale());
        }
        for (OBControl control : filterControls("place.*")) {
            control.hide();
        }

        setStatus(STATUS_AWAITING_CLICK);
    }

    public void setSceneQ2() {
        loadEvent("Q2");
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));
        action_createNumbers();

    }

    public void setSceneQ3() {
        loadEvent("Q3");
        containers = new HashMap<>();
        for (OBGroup container : (List<OBGroup>) (Object) filterControls(String.format("%s.*", "container"))) {
            container.showMembers(".*");
            container.hideMembers("smile_happy");
            container.hideMembers("drop");
            container.hideMembers("place.*");

            containers.put((String) container.attributes().get("id"), new ArrayList<>(answer));
        }

        for (OBControl control : filterControls(String.format("%s_.*", "object"))) {
            control.setProperty("originalPosition", OC_Generic.copyPoint(control.position()));
            control.setProperty("originalScale", control.scale());
        }
        setStatus(STATUS_AWAITING_CLICK);
    }

    public void setSceneQ4() {
        loadEvent("Q4");
        action_createNumbers();
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));

        containers = new HashMap<>();
        for (OBControl container : filterControls("container.*")) {
            OBPath containerPath = (OBPath) container;
            containerPath.sizeToBoundingBoxIncludingStroke();
            //
            containers.put((String) container.attributes().get("id"), new ArrayList<>(answer));
        }
        for (OBControl control : filterControls("object.*")) {
            control.setProperty("originalPosition", copyPoint(control.position()));
            control.setProperty("originalScale", control.scale());
        }
        for (OBControl control : filterControls("place.*")) {
            control.hide();
        }

        setStatus(STATUS_AWAITING_CLICK);
    }

    public void setSceneQ5() {
        loadEvent("Q5");
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));
        action_createNumbers();
    }

    public void setSceneQ6() {
        loadEvent("Q6");
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));
        action_createNumbers();
    }

    public void setSceneQ7() {
        loadEvent("Q7");
        action_createNumbers();
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));

        containers = new HashMap<>();
        for (OBControl container : filterControls("container.*")) {
            OBPath containerPath = (OBPath) container;
            containerPath.sizeToBoundingBoxIncludingStroke();
            //
            containers.put((String) container.attributes().get("id"), new ArrayList<>(answer));
        }
        for (OBControl control : filterControls("object.*")) {
            control.setProperty("originalPosition", copyPoint(control.position()));
            control.setProperty("originalScale", control.scale());
        }
        for (OBControl control : filterControls("place.*")) {
            control.hide();
        }

        setStatus(STATUS_AWAITING_CLICK);
    }

    public void setSceneQ8() {
        loadEvent("Q8");
        containers = new HashMap<>();
        for (OBGroup container : (List<OBGroup>) (Object) filterControls(String.format("%s.*", "container"))) {
            container.showMembers(".*");
            container.hideMembers("smile_happy");
            container.hideMembers("drop");
            container.hideMembers("place.*");

            containers.put((String) container.attributes().get("id"), new ArrayList<>(answer));
        }

        for (OBControl control : filterControls(String.format("%s_.*", "object"))) {
            control.setProperty("originalPosition", OC_Generic.copyPoint(control.position()));
            control.setProperty("originalScale", control.scale());
        }
        setStatus(STATUS_AWAITING_CLICK);
    }

    public void setSceneQ9() {
        loadEvent("Q9");
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));
        action_createNumbers();
    }

    public void setSceneQ10() {
        loadEvent("Q10");
        answer = Integer.parseInt(Objects.requireNonNull(eventAttributes.get("answer")));
        action_createNumbers();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        super.touchDownAtPoint(pt, v);
        if (status() == STATUS_AWAITING_CLICK) {
            switch (currentEvent()) {
                case "Q1":
                case "Q4":
                case "Q7":
                    final OBControl q1 = findTarget(pt);
                    if (q1 != null) {
                        OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                            public void run() throws Exception {
                                checkDragTarget(q1, pt);
                            }
                        });
                    } else {
                        final OBGroup num1 = (OBGroup) findNumber(pt);
                        if (num1 != null) {
                            OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                                public void run() throws Exception {
                                    if (action_isPlacementOver())
                                        checkNumber(num1);
                                    else action_wrongAnswer();
                                }
                            });
                        }
                    }
                    break;
                case "Q2":
                case "Q5":
                case "Q6":
                case "Q9":
                case "Q10":
                    final OBControl num2 = findNumber(pt);
                    if (num2 != null) {
                        OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                            public void run() throws Exception {
                                checkNumberQ2(num2);
                            }
                        });
                    }
                    break;
                case "Q3":
                case "Q8":
                    final OBControl q3 = findTarget(pt);
                    if (q3 != null) {
                        checkDragTarget(q3, pt);
                    }
                    break;
            }
        }
    }

    public boolean action_isPlacementOver() {
        List<OBControl> controls = filterControls("object.*");
        for (OBControl control : controls) {
            if (control.isEnabled()) return false;
        }
        return true;
    }

    public void checkDragAtPoint(PointF pt) {
        try {
            setStatus(STATUS_CHECKING);
            OBControl object = target;
            target = null;
            OBControl container = findContainer(pt);
            if (container != null) {
                action_placeObjectInContainer(object, container);
                waitSFX();
                gotItRightBigTick(false);
                waitSFX();
                setReplayAudio((List<Object>) (Object) getAudioForScene(currentEvent(), "REPEAT2"));
                playAudioQueuedScene("PROMPT2", 0.3f, false);

            } else {
                action_returnObject(object);
                action_wrongAnswer();
            }
            setStatus(STATUS_AWAITING_CLICK);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public OBControl findContainer(PointF pt) {
        return finger(0, 2, filterControls("container.*"), pt);
    }

    public void checkDragTarget(OBControl targ, PointF pt) {
        setStatus(STATUS_DRAGGING);
        target = targ;
        OC_Generic.sendObjectToTop(targ, this);
        targ.animationKey = (long) OC_Generic.currentTime();
        dragOffset = OB_Maths.DiffPoints(targ.position(), pt);
    }

    public void action_placeObjectInContainer(OBControl object, OBControl container) throws Exception {
        List<OBControl> placements;
        if (currentEvent().equals("Q3") || currentEvent().equals("Q8")) {
            OBGroup containerQ3 = (OBGroup) container;
            placements = containerQ3.filterMembers("place.*");
        } else placements = action_getPlacementsForContainer(container);
        float bestDistance = -1;
        OBControl bestPlacement = null;
        for (OBControl placement : placements) {
            if (placement.isEnabled()) {
                float distance = OB_Maths.PointDistance(placement.getWorldPosition(), object.getWorldPosition());
                if (bestDistance == -1 || distance < bestDistance) {
                    bestDistance = distance;
                    bestPlacement = placement;
                }
            }
        }
        if (bestPlacement != null) {
            object.disable();
            bestPlacement.disable();
            playSfxAudio("place_object", false);
            oc_generic_event.moveObjectToPoint(object, bestPlacement.getWorldPosition(), 0.3f, false);
            containers.get(container.attributes().get("id")).add(object);
            switch (currentEvent()) {
                case "Q1":
                case "Q4":
                case "Q7":
                    if (action_isPlacementOver())
                        oc_generic_event.playSceneAudio("DEMO", false);
                    break;
                case "Q3":
                case "Q8":
                    if (action_isPlacementOver()) {
                        action_fin(containers.get("container_1").size() == containers.get("container_2").size());
                    }
            }

        } else {
            action_returnObject(object);
        }

        setStatus(STATUS_AWAITING_CLICK);
    }

    private void action_createNumbers() {
        for (OBControl number : filterControls("number.*")) {
            OBLabel label = new OBLabel(
                    String.valueOf(number.attributes().get("number")),
                    OBUtils.standardTypeFace(),
                    applyGraphicScale(60));
            label.setColour(Color.BLACK);
            label.setAlignment(OBLabel.OBLABEL_ALIGN_CENTRE);
            label.setZPosition(3);
            label.sizeToBoundingBox();
            label.setPosition(number.position());
            label.show();
            attachControl(label);
        }
    }

    public OBControl findNumber(PointF pt) {
        return finger(0, 2, filterControls("number.*"), pt);

    }

    public OBControl findTarget(PointF pt) {
        return finger(0, 2, filterControls("object.*"), pt, true);

    }

    public void action_returnObject(OBControl object) throws Exception {
        PointF originalPosition = (PointF) object.propertyValue("originalPosition");
        OC_Generic_Event oc_generic_event = new OC_Generic_Event();
        oc_generic_event.moveObjectToPoint(object, originalPosition, 0.3f, false);
    }

    public List<OBControl> action_getPlacementsForContainer(OBControl container) {
        List<OBControl> result = new ArrayList<>();
        for (OBControl place : filterControls("place.*")) {
            if (action_getOverlap(place, container) > 0) {
                result.add(place);
            }
        }
        return result;
    }

    public float action_getOverlap(OBControl first, OBControl second) {
        float width = Math.min(first.right(), second.right()) - Math.max(first.left(), second.left());
        if (width < 0) return 0;
        //
        float height = Math.min(first.bottom(), second.bottom()) - Math.max(first.top(), second.top());
        if (height < 0) return 0;
        //
        float overlap = (height * width) / (first.height() * first.width());
        //
        return overlap;
    }

    public void touchUpAtPoint(final PointF pt, View v) {
        if (status() == STATUS_DRAGGING) {
            OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                public void run() throws Exception {
                    checkDragAtPoint(pt);
                }
            });
        }
    }

    public void action_wrongAnswer() throws Exception {
        gotItWrongWithSfx();
        playAudioQueuedScene("INCORRECT", 0.3f, false);
    }

    public void checkNumber(OBGroup number) throws Exception {
        setStatus(STATUS_CHECKING);
        action_hiliteNumber(number);
        int selectedValue = Integer.parseInt((String) Objects.requireNonNull(number.attributes().get("number")));
        if (selectedValue == answer) {
            action_fin(true);
        } else {
            action_fin(false);
        }
    }

    public void checkNumberQ2(OBControl number) {
        try {
            setStatus(STATUS_CHECKING);
            int selectedValue = Integer.parseInt((String) Objects.requireNonNull(number.attributes().get("number")));
            if (selectedValue == answer) {
                gotItRightBigTick(false);
                waitForSecs(0.3f);
                number.setHighlightColour(Color.argb(255, 253, 231, 39));
                waitForSecs(0.5f);
                action_fin(true);
            } else {
                action_wrongAnswer();
                action_fin(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void action_hiliteNumber(OBGroup number) {
        lockScreen();
        for (OBGroup control : (List<OBGroup>) (Object) filterControls("number.*")) {
            if (control.equals(number)) {
                control.objectDict.get("selected").show();
            } else {
                control.objectDict.get("selected").hide();
            }
        }
        unlockScreen();
    }

    private void action_fin(Boolean selectedAnswer) {
        OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
            public void run() throws Exception {
                switch (currentEvent()) {
                    case "Q1":
                        if (containers.get("container_1").size() == answer &&
                                containers.get("container_2").size() == answer &&
                                containers.get("container_3").size() == answer) {
                            gotItRightBigTick(false);
                            waitForSecs(0.3f);
                            setAnswerCorrect(selectedAnswer);
                            setQuestionStatus(true);
                            setStatus(STATUS_AWAITING_CLICK);
                        }
                        break;
                    case "Q2":
                    case "Q3":
                    case "Q5":
                    case "Q6":
                    case "Q8":
                    case "Q9":
                    case "Q10":
                        setAnswerCorrect(selectedAnswer);
                        setQuestionStatus(true);
                        setStatus(STATUS_AWAITING_CLICK);
                        break;
                    case "Q4":
                    case "Q7":
                        if (containers.get("container_1").size() == answer && containers.get("container_2").size() == answer) {
                            gotItRightBigTick(false);
                            waitForSecs(0.3f);
                            setAnswerCorrect(selectedAnswer);
                            setStatus(STATUS_AWAITING_CLICK);
                        }
                        setQuestionStatus(true);
                        break;
                }

            }
        });
    }


}
