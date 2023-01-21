package org.onebillion;

import android.view.Choreographer;
import android.view.SurfaceView;

import com.google.android.filament.Colors;
import com.google.android.filament.Engine;
import com.google.android.filament.LightManager;
import com.google.android.filament.Renderer;
import com.google.android.filament.TransformManager;
import com.google.android.filament.View;
import com.google.android.filament.android.UiHelper;
import com.google.android.filament.utils.Float3;
import com.google.android.filament.utils.ModelViewer;
import com.google.android.filament.utils.Utils;

import org.onebillion.utils.OBUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public class FilamentModelRenderer implements ModelRenderer {
    private final SurfaceView surfaceView;
    private Choreographer choreographer;
    private ModelViewer modelViewer;
    private TransformManager transformManager;

    private final FrameCallback frameCallback = new FrameCallback();

    public FilamentModelRenderer(SurfaceView surfaceView) {
        this.surfaceView = surfaceView;
    }

    @Override
    public void initialize() {
        Utils.INSTANCE.init();

        choreographer = Choreographer.getInstance();

        UiHelper uiHelper = new UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK);
        uiHelper.setOpaque(false);

        modelViewer = new ModelViewer(
                surfaceView,
                Engine.create(),
                uiHelper,
                null
        );
        modelViewer.getView().setBlendMode(View.BlendMode.TRANSLUCENT);
        modelViewer.getScene().setSkybox(null);

        Renderer.ClearOptions options = modelViewer.getRenderer().getClearOptions();
        options.clear = true;
        modelViewer.getRenderer().setClearOptions(options);

        float[] tempColor = Colors.cct(5_500.0f);
        new LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(tempColor[0], tempColor[1], tempColor[2])
                .intensity(110_000.0f)
                .direction(0.0f, -0.5f, -1.0f)
                .castShadows(true)
                .build(modelViewer.getEngine(), modelViewer.getLight());
        modelViewer.getScene().addEntity(modelViewer.getLight());
        modelViewer.getCamera().setExposure(16.0f,
                1.0f / 125.0f,
                100.0f);

        transformManager = modelViewer.getEngine().getTransformManager();
    }

    @Override
    public void onPause() {
        if (choreographer != null) {
            choreographer.removeFrameCallback(frameCallback);
        }
        surfaceView.setVisibility(android.view.View.GONE);
    }

    @Override
    public void onResume() {
        if (choreographer != null) {
            choreographer.postFrameCallback(frameCallback);
        }
        surfaceView.setVisibility(android.view.View.VISIBLE);
    }

    @Override
    public void onDestroy() {
        if (choreographer != null) {
            choreographer.removeFrameCallback(frameCallback);
        }
        surfaceView.setVisibility(android.view.View.GONE);
    }

    @Override
    public void renderModel(String modelFilePath, float x, float y, float z) {
        try {
            InputStream inputStream = OBUtils.getInstance().getInputStreamForPath(modelFilePath);
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            modelViewer.loadModelGlb(buffer);
            modelViewer.transformToUnitCube(new Float3(x, y, z));
            choreographer.postFrameCallback(frameCallback);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void destroyModel() {
        modelViewer.destroyModel();
    }

    @Override
    public float[] getCurrentTransformMatrix() {
        if (modelViewer.getAsset() == null) {
            return null;
        }
        int entity = transformManager.getInstance(
                modelViewer.getAsset().getRenderableEntities()[0]);
        float[] transformMatrix = new float[16];
        transformManager.getTransform(entity, transformMatrix);
        return transformMatrix;
    }

    @Override
    public void transformModel(float[] transformMatrix) {
        if (modelViewer.getAsset() == null) {
            return;
        }
        int entity = transformManager.getInstance(
                modelViewer.getAsset().getRenderableEntities()[0]);
        transformManager.setTransform(entity, transformMatrix);
    }

    class FrameCallback implements Choreographer.FrameCallback {
        @Override
        public void doFrame(long frameTimeNanos) {
            choreographer.postFrameCallback(this);
            modelViewer.render(frameTimeNanos);
        }
    }
}
