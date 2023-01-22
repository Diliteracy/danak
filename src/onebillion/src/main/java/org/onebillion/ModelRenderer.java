package org.onebillion;

public interface ModelRenderer {
    void initialize();
    void onPause();
    void onResume();
    void onDestroy();
    void renderModel(String modelFilePath, float x, float y, float z, float r, float g, float b);
    void destroyModel();
    float[] getCurrentTransformMatrix();
    void transformModel(float[] transformMatrix);
}
