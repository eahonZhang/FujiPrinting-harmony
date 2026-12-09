package com.asdc.fushi.base;

import android.app.Activity;
import android.util.Log;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Stack;

/* loaded from: classes.dex */
public class ActivityStackManager {
    private static Stack<Activity> mActivityStack;
    private static ActivityStackManager mInstance;

    public static ActivityStackManager getInstance() {
        if (mInstance == null) {
            mInstance = new ActivityStackManager();
        }
        return mInstance;
    }

    private ActivityStackManager() {
        mActivityStack = new Stack<>();
    }

    public void addActivity(Activity activity) {
        mActivityStack.push(activity);
    }

    public void removeActivity(Activity activity) {
        mActivityStack.remove(activity);
        Log.d("ActivityStackManager", "size:" + mActivityStack.size());
        String str = "";
        for (int i = 0; i < mActivityStack.size(); i++) {
            str = str + mActivityStack.get(i).getLocalClassName() + ", ";
        }
        Log.d("ActivityStackManager", "list:" + str);
    }

    public void finishAllActivity() {
        while (!mActivityStack.empty()) {
            Activity pop = mActivityStack.pop();
            if (pop != null) {
                pop.finish();
            }
        }
    }

    public void finishActivity(Class<?> cls) {
        Iterator<Activity> it = mActivityStack.iterator();
        while (it.hasNext()) {
            Activity next = it.next();
            if (next.getClass().equals(cls)) {
                finishActivity(next);
            }
        }
    }

    public boolean checkActivity(Class<?> cls) {
        Iterator<Activity> it = mActivityStack.iterator();
        while (it.hasNext()) {
            if (it.next().getClass().equals(cls)) {
                return true;
            }
        }
        return false;
    }

    public static <T extends Activity> T getActivity(Class<T> cls) {
        Iterator<Activity> it = mActivityStack.iterator();
        while (it.hasNext()) {
            T t = (T) it.next();
            if (t.getClass().equals(cls)) {
                return t;
            }
        }
        return null;
    }

    public void finishActivity(Activity activity) {
        if (activity != null) {
            mActivityStack.remove(activity);
            activity.finish();
        }
    }

    public boolean finishToActivity(Class<? extends Activity> cls, boolean z) {
        ArrayList arrayList = new ArrayList();
        int size = mActivityStack.size() - 1;
        for (int i = size; i >= 0; i--) {
            Activity activity = mActivityStack.get(i);
            if (activity.getClass().isAssignableFrom(cls)) {
                Iterator it = arrayList.iterator();
                while (it.hasNext()) {
                    ((Activity) it.next()).finish();
                }
                return true;
            }
            if (i == size && z) {
                arrayList.add(activity);
            } else if (i != size) {
                arrayList.add(activity);
            }
        }
        return false;
    }

    public void popActivityExceptOne(Activity activity) {
        Log.d("ActivityStackManager", "popActivityExceptOne");
        if (activity != null) {
            for (int size = mActivityStack.size() - 1; size >= 0; size--) {
                Activity activity2 = mActivityStack.get(size);
                if (!activity2.getClass().getName().equals(activity.getClass().getName())) {
                    finishActivity(activity2);
                }
            }
        }
        Log.d("ActivityStackManager", "size:" + mActivityStack.size());
    }
}
