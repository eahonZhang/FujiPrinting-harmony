package org.opencv.android;

import android.hardware.Camera;
import android.util.Log;
import java.io.IOException;
import java.util.List;

/* loaded from: classes2.dex */
public class CameraRenderer extends CameraGLRendererBase {
    public static final String LOGTAG = "CameraRenderer";
    private Camera mCamera;
    private boolean mPreviewStarted;

    CameraRenderer(CameraGLSurfaceView cameraGLSurfaceView) {
        super(cameraGLSurfaceView);
        this.mPreviewStarted = false;
    }

    @Override // org.opencv.android.CameraGLRendererBase
    protected synchronized void closeCamera() {
        Log.i(LOGTAG, "closeCamera");
        Camera camera = this.mCamera;
        if (camera != null) {
            camera.stopPreview();
            this.mPreviewStarted = false;
            this.mCamera.release();
            this.mCamera = null;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:28:0x0134 A[Catch: all -> 0x017e, TRY_LEAVE, TryCatch #4 {, blocks: (B:4:0x0003, B:6:0x0012, B:8:0x0019, B:9:0x0036, B:12:0x003b, B:14:0x0041, B:16:0x005c, B:19:0x008b, B:24:0x0065, B:26:0x0130, B:28:0x0134, B:32:0x013d, B:34:0x0147, B:36:0x014f, B:37:0x0154, B:39:0x0159, B:44:0x0162, B:47:0x0021, B:48:0x008e, B:50:0x0098, B:51:0x00a4, B:53:0x00aa, B:55:0x00b2, B:60:0x00d9, B:62:0x00e3, B:63:0x00eb, B:65:0x0106, B:68:0x010e, B:70:0x00b5, B:72:0x00b9, B:73:0x00c5, B:75:0x00cb, B:77:0x00d4), top: B:3:0x0003, inners: #0, #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:32:0x013d A[Catch: all -> 0x017e, TRY_ENTER, TryCatch #4 {, blocks: (B:4:0x0003, B:6:0x0012, B:8:0x0019, B:9:0x0036, B:12:0x003b, B:14:0x0041, B:16:0x005c, B:19:0x008b, B:24:0x0065, B:26:0x0130, B:28:0x0134, B:32:0x013d, B:34:0x0147, B:36:0x014f, B:37:0x0154, B:39:0x0159, B:44:0x0162, B:47:0x0021, B:48:0x008e, B:50:0x0098, B:51:0x00a4, B:53:0x00aa, B:55:0x00b2, B:60:0x00d9, B:62:0x00e3, B:63:0x00eb, B:65:0x0106, B:68:0x010e, B:70:0x00b5, B:72:0x00b9, B:73:0x00c5, B:75:0x00cb, B:77:0x00d4), top: B:3:0x0003, inners: #0, #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:60:0x00d9 A[Catch: all -> 0x017e, TryCatch #4 {, blocks: (B:4:0x0003, B:6:0x0012, B:8:0x0019, B:9:0x0036, B:12:0x003b, B:14:0x0041, B:16:0x005c, B:19:0x008b, B:24:0x0065, B:26:0x0130, B:28:0x0134, B:32:0x013d, B:34:0x0147, B:36:0x014f, B:37:0x0154, B:39:0x0159, B:44:0x0162, B:47:0x0021, B:48:0x008e, B:50:0x0098, B:51:0x00a4, B:53:0x00aa, B:55:0x00b2, B:60:0x00d9, B:62:0x00e3, B:63:0x00eb, B:65:0x0106, B:68:0x010e, B:70:0x00b5, B:72:0x00b9, B:73:0x00c5, B:75:0x00cb, B:77:0x00d4), top: B:3:0x0003, inners: #0, #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:61:0x00e1  */
    @Override // org.opencv.android.CameraGLRendererBase
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected synchronized void openCamera(int i) {
        Camera camera;
        Log.i(LOGTAG, "openCamera");
        closeCamera();
        int i2 = 0;
        if (i == -1) {
            Log.d(LOGTAG, "Trying to open camera with old open()");
            try {
                this.mCamera = Camera.open();
            } catch (Exception e) {
                Log.e(LOGTAG, "Camera is not available (in use or does not exist): " + e.getLocalizedMessage());
            }
            if (this.mCamera == null) {
                boolean z = false;
                while (i2 < Camera.getNumberOfCameras()) {
                    Log.d(LOGTAG, "Trying to open camera with new open(" + i2 + ")");
                    try {
                        this.mCamera = Camera.open(i2);
                        z = true;
                    } catch (RuntimeException e2) {
                        Log.e(LOGTAG, "Camera #" + i2 + "failed to open: " + e2.getLocalizedMessage());
                    }
                    if (z) {
                        break;
                    } else {
                        i2++;
                    }
                }
            }
            camera = this.mCamera;
            if (camera == null) {
                Log.e(LOGTAG, "Error: can't open camera");
                return;
            }
            Camera.Parameters parameters = camera.getParameters();
            List<String> supportedFocusModes = parameters.getSupportedFocusModes();
            if (supportedFocusModes != null && supportedFocusModes.contains("continuous-video")) {
                parameters.setFocusMode("continuous-video");
            }
            this.mCamera.setParameters(parameters);
            try {
                this.mCamera.setPreviewTexture(this.mSTexture);
            } catch (IOException e3) {
                Log.e(LOGTAG, "setPreviewTexture() failed: " + e3.getMessage());
            }
            return;
        }
        int i3 = this.mCameraIndex;
        if (this.mCameraIndex == 99) {
            Log.i(LOGTAG, "Trying to open BACK camera");
            Camera.CameraInfo cameraInfo = new Camera.CameraInfo();
            while (i2 < Camera.getNumberOfCameras()) {
                Camera.getCameraInfo(i2, cameraInfo);
                if (cameraInfo.facing == 0) {
                    i3 = i2;
                    break;
                }
                i2++;
            }
            if (i3 != 99) {
                Log.e(LOGTAG, "Back camera not found!");
            } else if (i3 == 98) {
                Log.e(LOGTAG, "Front camera not found!");
            } else {
                Log.d(LOGTAG, "Trying to open camera with new open(" + i3 + ")");
                try {
                    this.mCamera = Camera.open(i3);
                } catch (RuntimeException e4) {
                    Log.e(LOGTAG, "Camera #" + i3 + "failed to open: " + e4.getLocalizedMessage());
                }
            }
            camera = this.mCamera;
            if (camera == null) {
            }
        } else {
            if (this.mCameraIndex == 98) {
                Log.i(LOGTAG, "Trying to open FRONT camera");
                Camera.CameraInfo cameraInfo2 = new Camera.CameraInfo();
                while (i2 < Camera.getNumberOfCameras()) {
                    Camera.getCameraInfo(i2, cameraInfo2);
                    if (cameraInfo2.facing == 1) {
                        i3 = i2;
                        break;
                    }
                    i2++;
                }
            }
            if (i3 != 99) {
            }
            camera = this.mCamera;
            if (camera == null) {
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:52:0x00ff A[Catch: all -> 0x0123, TryCatch #0 {, blocks: (B:4:0x0009, B:6:0x0026, B:10:0x002f, B:12:0x0033, B:14:0x0037, B:15:0x0039, B:17:0x003d, B:19:0x0041, B:20:0x0043, B:22:0x0053, B:23:0x005d, B:25:0x0063, B:34:0x0093, B:49:0x00ae, B:50:0x00fb, B:52:0x00ff, B:53:0x0106, B:54:0x00cd, B:55:0x010d), top: B:3:0x0009 }] */
    @Override // org.opencv.android.CameraGLRendererBase
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public synchronized void setCameraPreviewSize(int i, int i2) {
        int i3 = i;
        int i4 = i2;
        synchronized (this) {
            Log.i(LOGTAG, "setCameraPreviewSize: " + i3 + "x" + i4);
            if (this.mCamera == null) {
                Log.e(LOGTAG, "Camera isn't initialized!");
                return;
            }
            if (this.mMaxCameraWidth > 0 && this.mMaxCameraWidth < i3) {
                i3 = this.mMaxCameraWidth;
            }
            if (this.mMaxCameraHeight > 0 && this.mMaxCameraHeight < i4) {
                i4 = this.mMaxCameraHeight;
            }
            Camera.Parameters parameters = this.mCamera.getParameters();
            List<Camera.Size> supportedPreviewSizes = parameters.getSupportedPreviewSizes();
            if (supportedPreviewSizes.size() > 0) {
                float f = i3 / i4;
                int i5 = 0;
                int i6 = 0;
                for (Camera.Size size : supportedPreviewSizes) {
                    int i7 = size.width;
                    int i8 = size.height;
                    Log.d(LOGTAG, "checking camera preview size: " + i7 + "x" + i8);
                    if (i7 <= i3 && i8 <= i4 && i7 >= i5 && i8 >= i6 && Math.abs(f - (i7 / i8)) < 0.2d) {
                        i6 = i8;
                        i5 = i7;
                    }
                }
                if (i5 > 0 && i6 > 0) {
                    Log.i(LOGTAG, "Selected best size: " + i5 + " x " + i6);
                    if (this.mPreviewStarted) {
                        this.mCamera.stopPreview();
                        this.mPreviewStarted = false;
                    }
                    this.mCameraWidth = i5;
                    this.mCameraHeight = i6;
                    parameters.setPreviewSize(i5, i6);
                }
                i5 = supportedPreviewSizes.get(0).width;
                i6 = supportedPreviewSizes.get(0).height;
                Log.e(LOGTAG, "Error: best size was not selected, using " + i5 + " x " + i6);
                if (this.mPreviewStarted) {
                }
                this.mCameraWidth = i5;
                this.mCameraHeight = i6;
                parameters.setPreviewSize(i5, i6);
            }
            parameters.set("orientation", "landscape");
            this.mCamera.setParameters(parameters);
            this.mCamera.startPreview();
            this.mPreviewStarted = true;
        }
    }
}
