package org.onebillion;

public interface ModelRenderer {
    void initialize();
    void onPause();
    void onResume();
    void onDestroy();
    void renderModel(String modelFilePath, float x, float y, float z);
    void destroyModel();
    float[] getCurrentTransformMatrix();
    void transformModel(float[] transformMatrix);
    void setModelColor(float r, float g, float b);
    void setModelColor(String entityName, float r, float g, float b);
}
