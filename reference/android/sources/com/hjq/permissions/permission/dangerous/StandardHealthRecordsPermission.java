package com.hjq.permissions.permission.dangerous;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* loaded from: classes.dex */
public final class StandardHealthRecordsPermission extends HealthDataBasePermission {
    public static final Parcelable.Creator<StandardHealthRecordsPermission> CREATOR = new Parcelable.Creator<StandardHealthRecordsPermission>() { // from class: com.hjq.permissions.permission.dangerous.StandardHealthRecordsPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StandardHealthRecordsPermission createFromParcel(Parcel parcel) {
            return new StandardHealthRecordsPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StandardHealthRecordsPermission[] newArray(int i) {
            return new StandardHealthRecordsPermission[i];
        }
    };
    private final int mFromAndroidVersion;
    private final String mPermissionName;

    public StandardHealthRecordsPermission(String str, int i) {
        this.mPermissionName = str;
        this.mFromAndroidVersion = i;
    }

    private StandardHealthRecordsPermission(Parcel parcel) {
        this((String) Objects.requireNonNull(parcel.readString()), parcel.readInt());
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, i);
        parcel.writeString(this.mPermissionName);
        parcel.writeInt(this.mFromAndroidVersion);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return this.mPermissionName;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return this.mFromAndroidVersion;
    }
}
