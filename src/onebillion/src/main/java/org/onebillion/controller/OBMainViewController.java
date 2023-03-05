package org.onebillion.controller;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.hardware.camera2.CameraManager;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.renderscript.RenderScript;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import org.onebillion.ModelRenderer;
import org.onebillion.opengl.OBGLView;
import org.onebillion.opengl.OBRenderer;
import org.onebillion.opengl.TextureShaderProgram;
import org.onebillion.utils.OBSystemsManager;
import org.onebillion.utils.OBUtils;
import org.onebillion.utils.OB_Maths;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBLabel;
import org.onebillion.widget.OBTextLayer;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class OBMainViewController extends OBViewController {
    public static final int SHOW_TOP_LEFT_BUTTON = 1,
            SHOW_TOP_RIGHT_BUTTON = 2,
            SHOW_BOTTOM_LEFT_BUTTON = 4,
            SHOW_BOTTOM_RIGHT_BUTTON = 8;
    public List<OBSectionController> viewControllers;
    public OBControl topLeftButton, topRightButton, bottomLeftButton, bottomRightButton;
    public OBLabel topLabel, bottomLeftLabel;
    public boolean navigating;
    protected Rect _buttonBoxRect = null;
    OBControl downButton;
    public long lastTouchActivity = 0;
    private Integer currentTouchID;
    private final Handler lowlightButtonHandler = new Handler();

    private static OBMainViewController instance;
    private final OBGLView glSurfaceView;
    private final OBRenderer renderer;
    private final ViewGroup rootView = null;
    private final RenderScript renderScript;
    private final CameraManager cameraManager;
    private final ReentrantLock suspendLock;
    private final ModelRenderer modelRenderer;
    private OnPrepareListener onPrepareListener;
    private OnSectionStartListener onSectionStartListener;
    private OnBackButtonClickListener onBackButtonClickListener;
    private OnSectionPopListener onSectionPopListener;
    private OnSectionFinListener onSectionFinListener;
    private OnSectionFinWithAdditionalDataListener onSectionFinWithAdditionalDataListener;
    private OnBatteryStatusListener onBatteryStatusListener;
    private int buttonFlags = OBMainViewController.SHOW_TOP_LEFT_BUTTON
            | OBMainViewController.SHOW_TOP_RIGHT_BUTTON;

    public OBMainViewController(OBGLView glSurfaceView,
                                OBRenderer renderer,
                                RenderScript renderScript,
                                CameraManager cameraManager,
                                ReentrantLock suspendLock,
                                ModelRenderer modelRenderer) {
        this.glSurfaceView = glSurfaceView;
        this.renderer = renderer;
        this.renderScript = renderScript;
        this.cameraManager = cameraManager;
        this.suspendLock = suspendLock;
        this.modelRenderer = modelRenderer;
        viewControllers = new ArrayList<>();
        glView().controller = this;
        navigating = false;
        instance = this;
    }

    public static OBMainViewController getInstance() {
        return instance;
    }

    public static void setInstance(OBMainViewController mainViewController) {
        instance = mainViewController;
    }

    public OBRenderer getRenderer() {
        return renderer;
    }

    public ReentrantLock getSuspendLock() {
        return suspendLock;
    }

    public RenderScript getRenderScript() {
        return renderScript;
    }

    public CameraManager getCameraManager() {
        return cameraManager;
    }

    public ModelRenderer getModelRenderer() {
        return modelRenderer;
    }

    public int getButtonFlags() {
        return buttonFlags;
    }

    public void setButtonFlags(int buttonFlags) {
        this.buttonFlags = buttonFlags;
    }

    public void clickBackButton(OBSectionController previousSection,
                                OBSectionController currentSection) {
        onBackButtonClickListener.onBackButtonClicked(previousSection, currentSection);
    }

    public void setOnPrepareListener(OnPrepareListener onPrepareListener) {
        this.onPrepareListener = onPrepareListener;
    }

    public void setOnSectionStartListener(OnSectionStartListener onSectionStartListener) {
        this.onSectionStartListener = onSectionStartListener;
    }

    public void setOnBackButtonClickListener(OnBackButtonClickListener onBackButtonClickListener) {
        this.onBackButtonClickListener = onBackButtonClickListener;
    }

    public void setOnSectionPopListener(OnSectionPopListener onSectionPopListener) {
        this.onSectionPopListener = onSectionPopListener;
    }

    public void setOnSectionFinListener(OnSectionFinListener onSectionFinListener) {
        this.onSectionFinListener = onSectionFinListener;
    }

    public void setOnSectionFinWithAdditionalDataListener(OnSectionFinWithAdditionalDataListener onSectionFinWithAdditionalDataListener) {
        this.onSectionFinWithAdditionalDataListener = onSectionFinWithAdditionalDataListener;
    }

    public void setOnBatteryStatusListener(OnBatteryStatusListener onBatteryStatusListener) {
        this.onBatteryStatusListener = onBatteryStatusListener;
    }

    public void sectionFin(OBSectionController controller) {
        if (onSectionFinListener != null)
            onSectionFinListener.onSectionFin(controller);
    }

    public void sectionFin(OBSectionController controller, Bundle additionalData) {
        if (onSectionFinWithAdditionalDataListener != null)
            onSectionFinWithAdditionalDataListener.onSectionFin(controller, additionalData);
    }

    public void addButtons() {
        if (topLeftButton != null)
            return;

        Rect bounds = bounds();
        topLeftButton = OBUtils.getInstance().buttonFromSVGName("back");
        topLeftButton.setLeft(0);
        topLeftButton.setTop(0);
        bottomLeftButton = OBUtils.getInstance().buttonFromSVGName("prev");
        bottomLeftButton.setLeft(0);
        bottomLeftButton.setBottom(bounds.height());
        topRightButton = OBUtils.getInstance().buttonFromSVGName("repeataudio");
        topRightButton.setRight(bounds.width());
        topRightButton.setTop(0);
        setBottomRightButton("std");

        float amt = applyGraphicScale(2f);
        for (OBControl c : Arrays.asList(topLeftButton, topRightButton, bottomLeftButton, bottomRightButton)) {
            c.setShadow(0, 0.3f, amt, amt, Color.BLACK);
        }
        //
        Typeface tf = OBUtils.getInstance().standardTypeFace();
        topLabel = new OBLabel("                                                                                                                                                                   ", tf, applyGraphicScale(15));
        topLabel.setColour(Color.BLACK);
        topLabel.controller = this;
        topLabel.sizeToBoundingBox();
        topLabel.setPosition(bounds().centerX(), bounds().centerY());
        topLabel.setJustification(OBTextLayer.JUST_CENTRE);
        topLabel.setTop(0);
        OBSystemsManager.sharedManager.setStatusLabel(topLabel);

        Typeface tf1 = OBUtils.getInstance().standardTypeFace();
        bottomLeftLabel = new OBLabel("                                                                                                                                                                   ", tf1, applyGraphicScale(30));
        bottomLeftLabel.setColour(Color.BLACK);
        bottomLeftLabel.controller = this;
        bottomLeftLabel.sizeToBoundingBox();
        bottomLeftLabel.setLeft(0);
        bottomLeftLabel.setBottom(bounds.height());
        setBottomLeftLabelVisibility(false);
    }

    public void setBottomLeftLabel(String text) {
        Typeface tf = OBUtils.getInstance().standardTypeFace();
        bottomLeftLabel = new OBLabel(text, tf, applyGraphicScale(30));
        bottomLeftLabel.setColour(Color.BLACK);
        bottomLeftLabel.controller = this;
        bottomLeftLabel.sizeToBoundingBox();
        bottomLeftLabel.setLeft(applyGraphicScale(20));
        bottomLeftLabel.setBottom(bounds().height() - applyGraphicScale(20));
    }

    public void setBottomLeftLabelVisibility(boolean visible) {
        bottomLeftLabel.setHidden(!visible);
        bottomLeftLabel.setOpacity(visible ? 1.0f : 0.0f);
    }

    public void setTopLabel(String text) {
        topLabel.setString(text);
    }

    public void setBottomRightButton(String itype) {
        String k = (itype.equals("std")) ? "next" : "next_star";
        if (bottomRightButton != null && k.equals(bottomRightButton.textureKey))
            return;
        bottomRightButton = OBUtils.getInstance().buttonFromSVGName(k);
        bottomRightButton.setRight(bounds().width());
        bottomRightButton.setBottom(bounds().height());
        float amt = applyGraphicScale(2f);
        bottomRightButton.setShadow(0, 0.3f, amt, amt, Color.BLACK);
    }

    public void buttonHit(PointF pt) {
        OBSectionController cont = viewControllers.get(viewControllers.size() - 1);
        if (topLeftButton.frame().contains(pt.x, pt.y))
            cont.exitEvent();
        else if (topRightButton.frame().contains(pt.x, pt.y))
            cont.replayAudio();
        else if (bottomLeftButton.frame().contains(pt.x, pt.y))
            cont.prevPage();
        else if (bottomRightButton.frame().contains(pt.x, pt.y))
            cont.nextPage();
    }

    public void showButtons(int flags) {
        if (topLeftButton == null)
            addButtons();
        if ((flags & SHOW_TOP_LEFT_BUTTON) == 0)
            topLeftButton.setOpacity(0.0f);
        else
            topLeftButton.setOpacity(1.0f);
        if ((flags & SHOW_TOP_RIGHT_BUTTON) == 0)
            topRightButton.setOpacity(0.0f);
        else
            topRightButton.setOpacity(1.0f);
        if ((flags & SHOW_BOTTOM_LEFT_BUTTON) == 0)
            bottomLeftButton.setOpacity(0.0f);
        else
            bottomLeftButton.setOpacity(1.0f);
        if ((flags & SHOW_BOTTOM_RIGHT_BUTTON) == 0)
            bottomRightButton.setOpacity(0.0f);
        else
            bottomRightButton.setOpacity(1.0f);
    }

    public void showHideButtons(int flags) {
        if (topLeftButton == null)
            addButtons();
        topLeftButton.setHidden((flags & SHOW_TOP_LEFT_BUTTON) == 0);
        topRightButton.setHidden((flags & SHOW_TOP_RIGHT_BUTTON) == 0);
        bottomLeftButton.setHidden((flags & SHOW_BOTTOM_LEFT_BUTTON) == 0);
        bottomRightButton.setHidden((flags & SHOW_BOTTOM_RIGHT_BUTTON) == 0);
        invalidateView(0, 0, glView().getRight(), (int) topLeftButton.height());
    }

    public void viewWasLaidOut(boolean changed, int l, int t, int r, int b) {
        if (!inited) {
            prepare();
            inited = true;
        }
    }

    public void drawControls(Canvas canvas) {
        canvas.drawColor(Color.WHITE);
    }

    public void highlightButton(OBControl but) {
        but.highlight();
        glView().requestRender();
        downButton = but;
    }

    OBControl buttonForPoint(float x, float y) {
        for (OBControl but : Arrays.asList(topLeftButton, topRightButton, bottomLeftButton, bottomRightButton))
        {
            if ((!but.hidden) && but.frame().contains(x, y))
                return but;
        }
        return null;
    }

    public void setTouchTime() {
        lastTouchActivity = System.currentTimeMillis();
    }

    public void touchDownAtPoint(float x, float y, OBGLView v) {
        setTouchTime();
        OBControl but = buttonForPoint(x, y);
        if (but == null) {
            if (topController() != null) {
                topController().touchDownAtPoint(new PointF(x, y), v);
            }
        } else {
            highlightButton(but);

        }
    }

    void scheduleLowLightButton(final OBControl button) {
        Runnable runnable = (Runnable) button.propertyValue("lowlightrunnable");
        if (runnable == null) {
            runnable = () -> {
                button.lowlight();
                glView().requestRender();
            };
            button.setProperty("lowlightrunnable", runnable);
        }
        lowlightButtonHandler.removeCallbacks(runnable);
        lowlightButtonHandler.postDelayed(runnable, 300);
    }

    public void touchUpAtPoint(float x, float y, OBGLView v) {
        if (topController() == null) {
            return;
        }

        setTouchTime();
        final OBControl db = downButton;
        if (db != null)
            scheduleLowLightButton(db);
        else {
            topController().touchUpAtPoint(new PointF(x, y), v);
            return;
        }
        OBControl but = buttonForPoint(x, y);
        if (db != but)
            topController().touchUpAtPoint(new PointF(x, y), v);
        else {
            downButton = null;
            if (but == topLeftButton) {
                OBSectionController previousSection = topController();
                topController().goBack();
                if (onBackButtonClickListener != null)
                    onBackButtonClickListener.onBackButtonClicked(previousSection, topController());
            } else if (but == topRightButton) {
                // todo-rewrite
//                MainActivity.mainActivity.fatController.onReplayAudioButtonPressed();
                topController().replayAudio();
            } else if (but == bottomLeftButton)
                topController().prevPage();
            else if (but == bottomRightButton)
                topController().nextPage();
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void prepare() {
        addButtons();
        glView().setOnTouchListener(this::onTouch);
        if (onPrepareListener != null)
            onPrepareListener.onPrepared();
    }

    public OBGLView glView() {
        return glSurfaceView;
    }

    public boolean glMode() {
        return glView().getParent() != null;
    }

    public void enterGLMode() {
//        if (!glMode()) {
//            addView(glView());
//        }
    }

    public void exitGLMode() {
//        if (glMode()) {
//            removeView(glView());
//        }
    }

    public void addView(View v) {
        rootView.addView(v, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    public void removeView(View v) {
        rootView.removeView(v);
    }

    public Class controllerClass(String name, String configPath) {
        try {
            String config = "";
            if (configPath != null) {
                String[] sarr = configPath.split(",");
                configPath = sarr[0];
                String[] paths = configPath.split("/");
                config = paths[0];
                config = config.replace("-", "_");
                config += ".";
            }
            Class cnm = Class.forName((config.startsWith("oc") ? "org.onebillion.onecourse.unit.":"org.onebillion.onecourse.mainui.menu." )+ config + name);
            return cnm;
        } catch (ClassNotFoundException e) {
            if (configPath != null)
                return controllerClass(name, null);
        }
        return null;
    }


    public boolean pushViewControllerWithNameConfig(String nm, String configPath, boolean animate, boolean fromRight, Object _params) {
        return pushViewControllerWithNameConfig(nm, configPath, animate, fromRight, _params, false);
    }


    public boolean pushViewControllerWithNameConfig(String nm, String configPath, boolean animate, boolean fromRight, Object _params, boolean pop) {
        Class cnm = controllerClass(nm, configPath);
        if (cnm == null)
            return false;

        pushViewController(cnm, animate, fromRight, _params, pop);
        return true;
    }

    public boolean pushViewControllerWithName(String nm, boolean animate, boolean fromRight, Object _params) {
        try {
            Class cnm = Class.forName("org.onebillion.onecourse.mainui.unit." + nm);
            pushViewController(cnm, animate, fromRight, _params, false);
            return true;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void pushViewController(Class<?> vcClass, Boolean animate, boolean fromRight, Object _params, boolean pop) {
        pushViewController(vcClass, animate, fromRight, _params, pop, false, null);
    }

    public void pushViewController(Class<?> vcClass, Boolean animate, boolean fromRight, Object _params, boolean pop, boolean zoom, RectF zoomRect) {
        Constructor<?> cons;
        OBSectionController controller;
        try {
            cons = vcClass.getConstructor();
            controller = (OBSectionController) cons.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        if (renderer != null) {
            controller.setViewPort(0, 0, renderer.w, renderer.h);
        }

        controller.params = _params;
        if (zoom)
            controller.setPopAnimationZoom(zoomRect);
        controller.viewWillAppear(animate);
        controller.prepare();
        if (viewControllers.size() >= 1 && animate) {
            if (fromRight) {
                if (!zoom)
                    transition(topController(), controller, fromRight, 0.6);
                else
                    transitionZoom(topController(), controller, fromRight, zoomRect, 0.4);
            } else {
                if (!zoom)
                    transition(controller, topController(), fromRight, 0.6);
                else
                    transitionZoom(controller, topController(), fromRight, zoomRect, 0.4);
            }
        }
        viewControllers.add(controller);
        if (pop && viewControllers.size() > 1) {
            viewControllers.remove(viewControllers.size() - 2);
        }
        if (controller.requiresOpenGL) {
            enterGLMode();
            showButtons(controller.buttonFlagsWithSessionController());
            showHideButtons(controller.buttonFlagsWithSessionController());
        } else {
            ViewGroup vg = (ViewGroup) glView().getParent();
            if (vg != null) {
                vg.removeView(glView());
            }
        }
        final OBSectionController vc = controller;
        if (onSectionStartListener != null)
            onSectionStartListener.onSectionStarted(controller);
        new Handler().post(vc::start);
    }

    public void pushViewControllerWithInstance(OBSectionController controller, Boolean animate, boolean fromRight, Object _params, boolean pop) {
        pushViewControllerWithInstance(controller, animate, fromRight, _params, pop, false, null);
    }

    public void pushViewControllerWithInstance(OBSectionController controller, Boolean animate, boolean fromRight, Object _params, boolean pop, boolean zoom, RectF zoomRect) {
        if (renderer != null) {
            controller.setViewPort(0, 0, renderer.w, renderer.h);
        }

        controller.params = _params;
        if (zoom)
            controller.setPopAnimationZoom(zoomRect);
        controller.viewWillAppear(animate);
        controller.prepare();
        if (viewControllers.size() >= 1 && animate) {
            if (fromRight) {
                if (!zoom)
                    transition(topController(), controller, fromRight, 0.6);
                else
                    transitionZoom(topController(), controller, fromRight, zoomRect, 0.4);
            } else {
                if (!zoom)
                    transition(controller, topController(), fromRight, 0.6);
                else
                    transitionZoom(controller, topController(), fromRight, zoomRect, 0.4);
            }
        }
        viewControllers.add(controller);
        if (pop && viewControllers.size() > 1) {
            viewControllers.remove(viewControllers.size() - 2);
        }
        if (controller.requiresOpenGL) {
            enterGLMode();
            showButtons(controller.buttonFlagsWithSessionController());
            showHideButtons(controller.buttonFlagsWithSessionController());
        } else {
            ViewGroup vg = (ViewGroup) glView().getParent();
            if (vg != null) {
                vg.removeView(glView());
            }
        }
        if (onSectionStartListener != null)
            onSectionStartListener.onSectionStarted(controller);
        new Handler().post(controller::start);
    }


    public void transition(OBSectionController l, OBSectionController r, boolean fromRight, double duration) {
        renderer.transitionFrac = 0;
        renderer.transitionScreenL = l;
        renderer.transitionScreenR = r;
        renderer.transitionType = OBRenderer.TRANSITION_SLIDE;
        GLSurfaceView glv = glView();

        long startms = SystemClock.uptimeMillis();
        double frac = 0;
        while (frac <= 1.0) {
            long currtime = SystemClock.uptimeMillis();
            frac = (currtime - startms) / (duration * 1000);
            float f = (float) OB_Maths.clamp01(frac);
            if (fromRight)
                f = 1 - f;
            renderer.transitionFrac = f;
            glv.requestRender();
            if (l == null)
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                }
            else
                l.waitForSecsNoThrow(0.01);
        }
        renderer.transitionScreenR.setViewPort(0, 0, renderer.w, renderer.h);
        renderer.transitionScreenL.setViewPort(0, 0, renderer.w, renderer.h);
        glv.requestRender();
        renderer.transitionScreenR = renderer.transitionScreenL = null;
        renderer.resetViewport();
    }

    public void transitionZoom(OBSectionController l, OBSectionController r, boolean fromRight, RectF zoomRect, double duration) {
        renderer.transitionFrac = 0;
        renderer.transitionScreenL = l;
        renderer.transitionScreenR = r;
        renderer.transitionType = OBRenderer.TRANSITION_ZOOM;
        renderer.zoomRect = zoomRect;
        GLSurfaceView glv = glView();

        long startms = SystemClock.uptimeMillis();
        double frac = 0;
        while (frac <= 1.0) {
            long currtime = SystemClock.uptimeMillis();
            frac = (currtime - startms) / (duration * 1000);
            float f = (float) OB_Maths.clamp01(frac);
            if (fromRight)
                f = 1 - f;
            renderer.transitionFrac = f;
            glv.requestRender();
            if (l == null)
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                }
            else
                l.waitForSecsNoThrow(0.01);
        }
        renderer.transitionScreenR.setViewPort(0, 0, renderer.w, renderer.h);
        renderer.transitionScreenL.setViewPort(0, 0, renderer.w, renderer.h);
        glv.requestRender();
        renderer.transitionScreenR = renderer.transitionScreenL = null;
        renderer.resetViewport();
    }

    public void popViewController() {
//        OBSectionController topvc = viewControllers.get(viewControllers.size() - 1);
//        OBSectionController nextvc = viewControllers.get(viewControllers.size() - 2);
//        nextvc.viewWillAppear(false);
//        if (glMode() && !nextvc.requiresOpenGL) {
//            exitGLMode();
//        } else
//            transition(nextvc, topvc, false, 0.5);
//        viewControllers.remove(viewControllers.size() - 1);
//        showButtons(nextvc.buttonFlagsWithSessionController());
//        showHideButtons(nextvc.buttonFlagsWithSessionController());
//        if (onSectionPopListener != null)
//            onSectionPopListener.onSectionPopped(topvc, nextvc);
//        nextvc.start();
    }

    public void popViewControllerZoom(RectF zoomRect) {
        OBSectionController topvc = viewControllers.get(viewControllers.size() - 1);
        OBSectionController nextvc = viewControllers.get(viewControllers.size() - 2);
        nextvc.viewWillAppear(false);
        transitionZoom(nextvc, topvc, false, zoomRect, 0.4);
        viewControllers.remove(viewControllers.size() - 1);
        showButtons(nextvc.buttonFlagsWithSessionController());
        showHideButtons(nextvc.buttonFlagsWithSessionController());
        if (onSectionPopListener != null)
            onSectionPopListener.onSectionPopped(topvc, nextvc);
        nextvc.start();
    }

    public void cleanUpAll() {
        List<OBSectionController> controllers = viewControllers;
        for (int i = controllers.size() - 1; i >= 0; i--) {
            OBSectionController sectionController = controllers.get(i);
            if (!sectionController._aborting) {
                sectionController.cleanUp();
            }
        }
        showButtons(0);
        showHideButtons(0);
        viewControllers.clear();
    }

    public OBSectionController topController() {
        if (viewControllers.size() > 0)
            return viewControllers.get(viewControllers.size() - 1);
        return null;

    }

    public void render(OBRenderer renderer) {
        TextureShaderProgram textureShader = (TextureShaderProgram) renderer.textureProgram;
        textureShader.useProgram();
        if (topLeftButton != null) topLeftButton.render(renderer, this, renderer.projectionMatrix);
        if (topRightButton != null) topRightButton.render(renderer, this, renderer.projectionMatrix);
        if (bottomRightButton != null) bottomRightButton.render(renderer, this, renderer.projectionMatrix);
        if (bottomLeftButton != null) bottomLeftButton.render(renderer, this, renderer.projectionMatrix);
        if (topLabel != null) {
            topLabel.render(renderer, this, renderer.projectionMatrix);
        }
        if (bottomLeftLabel != null) {
            bottomLeftLabel.render(renderer, this, renderer.projectionMatrix);
        }
    }

    public void onResume() {
        modelRenderer.onResume();
        if (viewControllers != null && viewControllers.size() > 0) {
            OBSectionController controller = viewControllers.get(viewControllers.size() - 1);
            if (controller != null) {
                controller.onResume();
            }
        }
        currentTouchID = null;
    }

    public void onPause() {
        modelRenderer.onPause();
        if (viewControllers != null && viewControllers.size() > 0) {
            OBSectionController controller = viewControllers.get(viewControllers.size() - 1);
            if (controller != null) {
                controller.onPause();
                controller.playAudio(null);
                controller.stopAllAudio();
            }
        }
    }

    public void onDestroy() {
        modelRenderer.onDestroy();

        if (viewControllers != null && viewControllers.size() > 0) {
            OBSectionController controller = viewControllers.get(viewControllers.size() - 1);
            if (controller != null) {
                controller._aborting = true;
                controller.playAudio(null);
                controller.stopAllAudio();
            }
        }
    }

    public void onBatteryStatusReceived() {
        if (onBatteryStatusListener != null)
            onBatteryStatusListener.onBatteryStatusReceived();
    }

    private boolean onTouch(View v, MotionEvent event) {
        int pointerIndex = event.getActionIndex();
        int pointerID = event.getPointerId(pointerIndex);
        int action = event.getAction() & MotionEvent.ACTION_MASK;
        //
        if (currentTouchID == null && (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN)) {
            currentTouchID = pointerID;
            touchDownAtPoint(event.getX(), event.getY(), (OBGLView) v);
        } else if (action == MotionEvent.ACTION_MOVE && currentTouchID != null && currentTouchID == pointerID) {
            OBGLView ov = (OBGLView) v;
            if (topController() != null) {
                topController().touchMovedToPoint(new PointF(event.getX(), event.getY()), ov);
            }
        } else if (currentTouchID != null && currentTouchID == pointerID && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP)) {
            currentTouchID = null;
            touchUpAtPoint(event.getX(), event.getY(), (OBGLView) v);
        }
        return true;
    }

    public interface OnPrepareListener {
        void onPrepared();
    }

    public interface OnSectionStartListener {
        void onSectionStarted(OBSectionController sectionController);
    }

    public interface OnBackButtonClickListener {
        void onBackButtonClicked(OBSectionController previousSectionController,
                                 OBSectionController currentSectionController);
    }

    public interface OnSectionPopListener {
        void onSectionPopped(OBSectionController currentSectionController,
                             OBSectionController nextSectionController);
    }

    public interface OnSectionFinListener {
        void onSectionFin(OBSectionController sectionController);
    }

    public interface OnSectionFinWithAdditionalDataListener {
        void onSectionFin(OBSectionController sectionController, Bundle additionalData);
    }

    public interface OnBatteryStatusListener {
        void onBatteryStatusReceived();
    }
}
