package org.onebillion;

import android.content.res.AssetFileDescriptor;
import android.view.Choreographer;
import android.view.SurfaceView;

import com.google.android.filament.Colors;
import com.google.android.filament.Engine;
import com.google.android.filament.LightManager;
import com.google.android.filament.Material;
import com.google.android.filament.MaterialInstance;
import com.google.android.filament.Renderer;
import com.google.android.filament.TransformManager;
import com.google.android.filament.View;
import com.google.android.filament.android.UiHelper;
import com.google.android.filament.utils.Float3;
import com.google.android.filament.utils.ModelViewer;
import com.google.android.filament.utils.Utils;

import org.danakapp.danak.core.asset.AssetUtils;
import org.onebillion.utils.OBUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.Objects;

public class FilamentModelRenderer implements ModelRenderer {
    private final SurfaceView surfaceView;
    private Choreographer choreographer;
    private ModelViewer modelViewer;
    private TransformManager transformManager;
    private Material material;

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

        ByteBuffer buffer = Objects.requireNonNull(
                readUncompressedAsset("oc-3dshapes/img/shared_3/simple.filamat"));
        material = new Material.Builder()
                .payload(buffer, buffer.remaining())
                .build(modelViewer.getEngine());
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
            InputStream inputStream = AssetUtils.INSTANCE.getInputStreamForPath(modelFilePath);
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
        int parentEntityInstance = transformManager.getInstance(
                modelViewer.getAsset().getFirstEntityByName("Parent")
        );
        float[] transformMatrix = new float[16];
        transformManager.getTransform(parentEntityInstance, transformMatrix);
        return transformMatrix;
    }

    @Override
    public void transformModel(float[] transformMatrix) {
        if (modelViewer.getAsset() == null) {
            return;
        }
        int parentEntityInstance = transformManager.getInstance(
                modelViewer.getAsset().getFirstEntityByName("Parent")
        );
        for (int entity : modelViewer.getAsset().getRenderableEntities()) {
            int entityInstance = transformManager.getInstance(entity);
            transformManager.setParent(entityInstance, parentEntityInstance);
        }
        transformManager.setTransform(parentEntityInstance, transformMatrix);
    }

    @Override
    public void setModelColor(float r, float g, float b) {
        MaterialInstance materialInstance = material.createInstance();
        materialInstance.setParameter("baseColor", Colors.RgbType.SRGB, r, g, b);
        materialInstance.setParameter("metallic", 0.0f);
        materialInstance.setParameter("roughness", 0.3f);

        for (int entity :
                Objects.requireNonNull(modelViewer.getAsset()).getRenderableEntities()) {
            int entityInstance =
                    modelViewer.getEngine().getRenderableManager().getInstance(entity);
            modelViewer.getEngine().getRenderableManager()
                    .setMaterialInstanceAt(entityInstance, 0, materialInstance);
        }
    }

    @Override
    public void setModelColor(String entityName, float r, float g, float b) {
        MaterialInstance materialInstance = material.createInstance();
        materialInstance.setParameter("baseColor", Colors.RgbType.SRGB, r, g, b);
        materialInstance.setParameter("metallic", 0.0f);
        materialInstance.setParameter("roughness", 0.3f);

        int entity =
                Objects.requireNonNull(modelViewer.getAsset()).getFirstEntityByName(entityName);
        int entityInstance =
                modelViewer.getEngine().getRenderableManager().getInstance(entity);
        modelViewer.getEngine().getRenderableManager()
                .setMaterialInstanceAt(entityInstance, 0, materialInstance);
    }

    private ByteBuffer readUncompressedAsset(String assetName) {
        try {
            AssetFileDescriptor fd =
                    AssetUtils.INSTANCE.getAssetFileDescriptorForPath(assetName);
            InputStream inputStream = fd.createInputStream();
            ByteBuffer dst = ByteBuffer.allocate((int) fd.getLength());
            ReadableByteChannel src = Channels.newChannel(inputStream);
            src.read(dst);
            src.close();
            dst.rewind();
            return dst;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    class FrameCallback implements Choreographer.FrameCallback {
        @Override
        public void doFrame(long frameTimeNanos) {
            choreographer.postFrameCallback(this);
            modelViewer.render(frameTimeNanos);
        }
    }
}
