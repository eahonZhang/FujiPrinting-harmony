package com.hjq.permissions.permission.dangerous;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* loaded from: classes.dex */
public final class StandardFitnessAndWellnessDataPermission extends HealthDataBasePermission {
    public static final Parcelable.Creator<StandardFitnessAndWellnessDataPermission> CREATOR = new Parcelable.Creator<StandardFitnessAndWellnessDataPermission>() { // from class: com.hjq.permissions.permission.dangerous.StandardFitnessAndWellnessDataPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StandardFitnessAndWellnessDataPermission createFromParcel(Parcel parcel) {
            return new StandardFitnessAndWellnessDataPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StandardFitnessAndWellnessDataPermission[] newArray(int i) {
            return new StandardFitnessAndWellnessDataPermission[i];
        }
    };
    private final int mFromAndroidVersion;
    private final String mPermissionName;

    public StandardFitnessAndWellnessDataPermission(String str, int i) {
        this.mPermissionName = str;
        this.mFromAndroidVersion = i;
    }

    private StandardFitnessAndWellnessDataPermission(Parcel parcel) {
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
