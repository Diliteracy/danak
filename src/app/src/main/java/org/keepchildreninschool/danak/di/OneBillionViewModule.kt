package org.keepchildreninschool.danak.di

import android.content.Context
import android.hardware.camera2.CameraManager
import android.opengl.GLSurfaceView
import android.renderscript.RenderScript
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.FragmentComponent
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.scopes.FragmentScoped
import org.onebillion.controller.OBMainViewController
import org.onebillion.opengl.OBGLView
import org.onebillion.opengl.OBRenderer
import java.util.concurrent.locks.ReentrantLock

@Module
@InstallIn(FragmentComponent::class)
object OneBillionViewModule {
    @Provides
    @FragmentScoped
    fun provideOBMainViewController(
        @ActivityContext context: Context,
        glSurfaceView: OBGLView,
        renderer: OBRenderer,
        suspendLock: ReentrantLock
    ): OBMainViewController {
        return OBMainViewController(
            glSurfaceView,
            renderer,
            RenderScript.create(context),
            context.getSystemService(Context.CAMERA_SERVICE) as CameraManager?,
            suspendLock)
    }

    @Provides
    @FragmentScoped
    fun provideOBGLView(@ActivityContext context: Context, renderer: OBRenderer): OBGLView {
        val glSurfaceView = OBGLView(context)
        glSurfaceView.preserveEGLContextOnPause = true
        glSurfaceView.setEGLContextClientVersion(2)
        glSurfaceView.setRenderer(renderer)
        glSurfaceView.renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
        return glSurfaceView
    }

    @Provides
    @FragmentScoped
    fun provideOBRenderer(): OBRenderer {
        return OBRenderer()
    }

    @Provides
    @FragmentScoped
    fun provideReentrantLock(): ReentrantLock {
        return ReentrantLock()
    }
}