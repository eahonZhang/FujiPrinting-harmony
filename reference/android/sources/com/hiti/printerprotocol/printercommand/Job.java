package com.hiti.printerprotocol.printercommand;

/* loaded from: classes.dex */
public class Job {
    public int mID = 0;
    private int mAlbumId = 0;
    private int mStorageId = 0;
    private int mThumbnailId = 0;
    public String AlbumName = null;
    public int[] AlbumDate = null;
    public int[] PhotoDate = null;
    public int PhotoNumber = 0;
    private String mThumbnailPath = null;
    public String ThumbnailName = null;
    private String originalPath = null;
    public int imageSize = 0;
    public String IP = null;
    public int port = 0;
    public String SSID = null;
    public String Password = null;
    public boolean isTexture = false;
    public boolean isFine = false;
    public int sharpenValue = 4;
    public int copies = 1;
    public byte[] imageData = null;

    public void setAlbumId(int i) {
        this.mAlbumId = i;
    }

    public int getAlbumId() {
        return this.mAlbumId;
    }

    public void setStorageId(int i) {
        this.mStorageId = i;
    }

    public int getStorageId() {
        return this.mStorageId;
    }

    public void setThumbnailId(int i) {
        this.mThumbnailId = i;
    }

    public int getThumbnailId() {
        return this.mThumbnailId;
    }

    public void setThumbnailPath(String str) {
        this.mThumbnailPath = str;
    }

    public String getThumbnailPath() {
        return this.mThumbnailPath;
    }

    public void setPhotoPath(String str) {
        this.originalPath = str;
    }

    public String getPhotoPath() {
        return this.originalPath;
    }
}
