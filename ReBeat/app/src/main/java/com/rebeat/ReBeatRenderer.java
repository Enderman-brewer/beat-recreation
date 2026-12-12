package com.rebeat;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.opengles.GL10;
import android.opengl.GLSurfaceView.Renderer;

public class ReBeatRenderer implements Renderer {

    @Override
    public void onSurfaceCreated(GL10 gl, EGL10 egl, EGLConfig config) {
        // Set background color to black
        gl.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        // Enable depth testing
        gl.glEnable(GL10.GL_DEPTH_TEST);
        // Setup perspective correction
        gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION, GL10.GL_NICEST);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        // Set the viewport (display area)
        gl.glViewport(0, 0, width, height);
        // Set up a perspective projection matrix
        final float ratio = (float) width / height;
        final float left = -ratio;
        final float right = ratio;
        final float bottom = -1.0f;
        final float top = 1.0f;
        final float near = 1.0f;
        final float far = 100.0f;
        gl.glMatrixMode(GL10.GL_PROJECTION);
        gl.glLoadIdentity();
        gl.glFrustumf(left, right, bottom, top, near, far);
        gl.glMatrixMode(GL10.GL_MODELVIEW);
        gl.glLoadIdentity();
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // Clear the color and depth buffers
        gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
        // Reset the modelview matrix
        gl.glLoadIdentity();
        // TODO: Add game rendering here - sabers, notes, environment
    }
}