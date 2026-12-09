package com.asdc.fushi.ui.album;

import java.io.Serializable;

/* loaded from: classes.dex */
public class AlbumFolder implements Serializable {
    private String bucketId;
    private Integer count;
    private String folderName;
    private String thumbnail;

    public AlbumFolder(String str, String str2, Integer num) {
        this.bucketId = str;
        this.folderName = str2;
        this.count = num;
    }

    public String getBucketId() {
        return this.bucketId;
    }

    public void setBucketId(String str) {
        this.bucketId = str;
    }

    public String getFolderName() {
        return this.folderName;
    }

    public void setFolderName(String str) {
        this.folderName = str;
    }

    public Integer getCount() {
        return this.count;
    }

    public void setCount(Integer num) {
        this.count = num;
    }

    public String getThumbnail() {
        return this.thumbnail;
    }

    public void setThumbnail(String str) {
        this.thumbnail = str;
    }
}
