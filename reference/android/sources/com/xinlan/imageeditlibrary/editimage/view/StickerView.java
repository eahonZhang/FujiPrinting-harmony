package com.xinlan.imageeditlibrary.editimage.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.internal.view.SupportMenu;
import java.util.Iterator;
import java.util.LinkedHashMap;

/* loaded from: classes.dex */
public class StickerView extends View {
    private static int STATUS_DELETE = 2;
    private static int STATUS_IDLE = 0;
    private static int STATUS_MOVE = 1;
    private static int STATUS_ROTATE = 3;
    public static float oldx;
    public static float oldy;
    private LinkedHashMap<Integer, StickerItem> bank;
    private Paint boxPaint;
    private StickerItem currentItem;
    private int currentStatus;
    private int imageCount;
    private Context mContext;
    private Paint rectPaint;

    public StickerView(Context context) {
        super(context);
        this.rectPaint = new Paint();
        this.boxPaint = new Paint();
        this.bank = new LinkedHashMap<>();
        init(context);
    }

    public StickerView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.rectPaint = new Paint();
        this.boxPaint = new Paint();
        this.bank = new LinkedHashMap<>();
        init(context);
    }

    public StickerView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.rectPaint = new Paint();
        this.boxPaint = new Paint();
        this.bank = new LinkedHashMap<>();
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        this.currentStatus = STATUS_IDLE;
        this.rectPaint.setColor(SupportMenu.CATEGORY_MASK);
        this.rectPaint.setAlpha(100);
    }

    public void addBitImage(Bitmap bitmap) {
        StickerItem stickerItem = new StickerItem(getContext());
        stickerItem.init(bitmap, this);
        StickerItem stickerItem2 = this.currentItem;
        if (stickerItem2 != null) {
            stickerItem2.isDrawHelpTool = false;
        }
        LinkedHashMap<Integer, StickerItem> linkedHashMap = this.bank;
        int i = this.imageCount + 1;
        this.imageCount = i;
        linkedHashMap.put(Integer.valueOf(i), stickerItem);
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Iterator<Integer> it = this.bank.keySet().iterator();
        while (it.hasNext()) {
            this.bank.get(it.next()).draw(canvas);
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        StickerItem stickerItem;
        boolean onTouchEvent = super.onTouchEvent(motionEvent);
        int action = motionEvent.getAction();
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        int i = action & 255;
        if (i == 0) {
            for (Integer num : this.bank.keySet()) {
                StickerItem stickerItem2 = this.bank.get(num);
                if (stickerItem2.detectDeleteRect.contains(x, y)) {
                    num.intValue();
                    this.currentStatus = STATUS_DELETE;
                } else {
                    if (stickerItem2.detectRotateRect.contains(x, y)) {
                        StickerItem stickerItem3 = this.currentItem;
                        if (stickerItem3 != null) {
                            stickerItem3.isDrawHelpTool = false;
                        }
                        this.currentItem = stickerItem2;
                        stickerItem2.isDrawHelpTool = true;
                        this.currentStatus = STATUS_ROTATE;
                        oldx = x;
                        oldy = y;
                    } else if (stickerItem2.dstRect.contains(x, y)) {
                        StickerItem stickerItem4 = this.currentItem;
                        if (stickerItem4 != null) {
                            stickerItem4.isDrawHelpTool = false;
                        }
                        this.currentItem = stickerItem2;
                        stickerItem2.isDrawHelpTool = true;
                        this.currentStatus = STATUS_MOVE;
                        oldx = x;
                        oldy = y;
                    }
                    onTouchEvent = true;
                }
            }
            if (onTouchEvent || (stickerItem = this.currentItem) == null || this.currentStatus != STATUS_IDLE) {
                return onTouchEvent;
            }
            stickerItem.isDrawHelpTool = false;
            this.currentItem = null;
            invalidate();
            return onTouchEvent;
        }
        if (i != 1) {
            if (i == 2) {
                int i2 = this.currentStatus;
                if (i2 == STATUS_MOVE) {
                    float f = x - oldx;
                    float f2 = y - oldy;
                    StickerItem stickerItem5 = this.currentItem;
                    if (stickerItem5 != null) {
                        stickerItem5.updatePos(f, f2);
                        invalidate();
                    }
                    oldx = x;
                    oldy = y;
                } else if (i2 == STATUS_ROTATE) {
                    System.out.println("旋转");
                    float f3 = oldx;
                    float f4 = x - f3;
                    float f5 = oldy;
                    float f6 = y - f5;
                    StickerItem stickerItem6 = this.currentItem;
                    if (stickerItem6 != null) {
                        stickerItem6.updateRotateAndScale(f3, f5, f4, f6);
                        invalidate();
                    }
                    oldx = x;
                    oldy = y;
                }
                return true;
            }
            if (i != 3) {
                return onTouchEvent;
            }
        }
        this.currentStatus = STATUS_IDLE;
        return false;
    }

    public LinkedHashMap<Integer, StickerItem> getBank() {
        return this.bank;
    }

    public void clear() {
        this.bank.clear();
        this.imageCount = 0;
        invalidate();
    }
}
