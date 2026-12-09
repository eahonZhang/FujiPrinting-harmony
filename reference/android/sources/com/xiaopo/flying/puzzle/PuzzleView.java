package com.xiaopo.flying.puzzle;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.view.ViewCompat;
import com.xiaopo.flying.puzzle.Line;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class PuzzleView extends View {
    private static final String TAG = "SlantPuzzleView";
    private Drawable bgDrawale;
    private RectF bounds;
    private ActionMode currentMode;
    private int cutLineColor;
    private Paint cutLinePaint;
    private float downX;
    private float downY;
    private int duration;
    private int handleBarColor;
    private Paint handleBarPaint;
    private Line handlingLine;
    private PuzzlePiece handlingPiece;
    private boolean isHalf;
    private boolean isShowCutLine;
    private int lineColor;
    private Paint linePaint;
    private int lineSize;
    private float linelong;
    private PointF midPoint;
    private List<PuzzlePiece> needChangePieces;
    private boolean needDrawLine;
    private boolean needDrawOuterLine;
    private boolean needFillArea;
    private OnPieceSelectedListener onPieceSelectedListener;
    private float piecePadding;
    private float previousDistance;
    private PuzzlePiece previousHandlingPiece;
    private int printType;
    private PuzzleLayout puzzleLayout;
    private List<PuzzlePiece> puzzlePieces;
    private PuzzlePiece replacePiece;
    private float rotate;
    private float saveRotate;
    private Paint selectedAreaPaint;
    private int selectedLineColor;
    private Runnable switchToSwapAction;
    private boolean touchEnable;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public enum ActionMode {
        NONE,
        DRAG,
        ZOOM,
        MOVE,
        SWAP
    }

    /* loaded from: classes.dex */
    public interface OnPieceSelectedListener {
        void onPieceSelectCancel();

        void onPieceSelected(PuzzlePiece puzzlePiece, int i);
    }

    public List<PuzzlePiece> getPuzzlePieces() {
        return this.puzzlePieces;
    }

    public boolean isHalf() {
        return this.isHalf;
    }

    public void setIsHalf(boolean z) {
        this.isHalf = z;
    }

    public boolean isShowCutLine() {
        return this.isShowCutLine;
    }

    public void setShowCutLine(boolean z) {
        this.isShowCutLine = z;
    }

    public PuzzleView(Context context) {
        this(context, null);
    }

    public PuzzleView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public PuzzleView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.currentMode = ActionMode.NONE;
        this.puzzlePieces = new ArrayList();
        this.needChangePieces = new ArrayList();
        this.isHalf = false;
        this.linelong = 40.0f;
        this.lineSize = 4;
        this.duration = 300;
        this.saveRotate = 0.0f;
        this.rotate = 0.0f;
        this.touchEnable = true;
        this.cutLineColor = ViewCompat.MEASURED_STATE_MASK;
        this.lineColor = -1;
        int parseColor = Color.parseColor("#99BBFB");
        this.selectedLineColor = parseColor;
        this.handleBarColor = parseColor;
        this.needFillArea = true;
        this.switchToSwapAction = new Runnable() { // from class: com.xiaopo.flying.puzzle.PuzzleView.1
            @Override // java.lang.Runnable
            public void run() {
                PuzzleView.this.currentMode = ActionMode.SWAP;
                PuzzleView.this.invalidate();
            }
        };
        init();
    }

    public PuzzleView(Context context, List<PuzzlePiece> list, Object obj) {
        this(context, null);
        this.puzzlePieces.addAll(list);
    }

    private void init() {
        this.bounds = new RectF();
        Paint paint = new Paint();
        this.linePaint = paint;
        paint.setAntiAlias(true);
        this.linePaint.setColor(this.lineColor);
        this.linePaint.setStrokeWidth(this.lineSize);
        Paint paint2 = new Paint();
        this.selectedAreaPaint = paint2;
        paint2.setAntiAlias(true);
        this.selectedAreaPaint.setStyle(Paint.Style.STROKE);
        this.selectedAreaPaint.setColor(this.selectedLineColor);
        this.selectedAreaPaint.setStrokeWidth(this.lineSize);
        Paint paint3 = new Paint();
        this.handleBarPaint = paint3;
        paint3.setAntiAlias(true);
        this.handleBarPaint.setStyle(Paint.Style.FILL);
        this.handleBarPaint.setColor(this.handleBarColor);
        this.handleBarPaint.setStrokeWidth(this.lineSize * 3);
        Paint paint4 = new Paint();
        this.cutLinePaint = paint4;
        paint4.setAntiAlias(true);
        this.cutLinePaint.setStyle(Paint.Style.STROKE);
        this.cutLinePaint.setColor(this.cutLineColor);
        this.cutLinePaint.setStrokeWidth(1.0f);
        this.midPoint = new PointF();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        Log.d("bing", "w:" + i + ",hL" + i2);
        int i5 = this.printType;
        if (i5 == 0) {
            int i6 = (i2 * 4) / 6;
            this.bounds.left = getPaddingLeft() + (this.piecePadding * 8.0f);
            this.bounds.top = getPaddingTop() + (this.piecePadding * 8.0f);
            this.bounds.bottom = (i2 - getPaddingBottom()) - (this.piecePadding * 8.0f);
            this.bounds.right = i6 + getPaddingLeft() + (this.piecePadding * 8.0f);
            Log.d("puzzleview", "bounds:" + this.bounds.width() + "x" + this.bounds.height());
        } else if (i5 == 1) {
            this.bounds.left = getPaddingLeft() + (this.piecePadding * 8.0f);
            this.bounds.top = getPaddingTop() + (this.piecePadding * 8.0f);
            this.bounds.bottom = (i2 - getPaddingBottom()) - (this.piecePadding * 8.0f);
            this.bounds.right = (i2 + getPaddingLeft()) - (this.piecePadding * 8.0f);
            Log.d("puzzleview", "bounds:" + this.bounds.width() + "x" + this.bounds.height());
        } else {
            int paddingTop = (int) ((i2 - ((getPaddingTop() + (this.piecePadding * 8.0f)) * 2.0f)) * getPrintScale());
            this.bounds.left = getPaddingLeft() + (this.piecePadding * 8.0f);
            this.bounds.top = getPaddingTop() + (this.piecePadding * 8.0f);
            this.bounds.bottom = (i2 - getPaddingBottom()) - (this.piecePadding * 8.0f);
            this.bounds.right = paddingTop + getPaddingLeft() + (this.piecePadding * 8.0f);
            Log.d("puzzleview", "bounds:" + this.bounds.width() + "x" + this.bounds.height());
        }
        PuzzleLayout puzzleLayout = this.puzzleLayout;
        if (puzzleLayout != null) {
            puzzleLayout.reset();
            this.puzzleLayout.setOuterBounds(this.bounds);
            this.puzzleLayout.layout();
        }
        if (this.puzzlePieces.size() != 0) {
            for (int i7 = 0; i7 < this.puzzlePieces.size(); i7++) {
                PuzzlePiece puzzlePiece = this.puzzlePieces.get(i7);
                puzzlePiece.setArea(this.puzzleLayout.getArea(i7));
                puzzlePiece.set(MatrixUtils.generateMatrix(puzzlePiece, 0.0f));
            }
        }
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.puzzleLayout == null) {
            return;
        }
        this.linePaint.setStrokeWidth(this.lineSize);
        this.selectedAreaPaint.setStrokeWidth(this.lineSize);
        this.handleBarPaint.setStrokeWidth(this.lineSize * 3);
        Drawable drawable = this.bgDrawale;
        if (drawable != null) {
            Bitmap drawableToBitmap = drawableToBitmap(drawable);
            this.bounds.width();
            drawableToBitmap.getWidth();
            this.bounds.height();
            drawableToBitmap.getHeight();
            canvas.drawBitmap(drawableToBitmap, new Rect(0, 0, drawableToBitmap.getWidth(), drawableToBitmap.getHeight()), new Rect(0, 0, (int) this.bounds.width(), (int) this.bounds.height()), (Paint) null);
        }
        for (int i = 0; i < this.puzzleLayout.getAreaCount() && i < this.puzzlePieces.size(); i++) {
            PuzzlePiece puzzlePiece = this.puzzlePieces.get(i);
            if (puzzlePiece != this.handlingPiece || this.currentMode != ActionMode.SWAP) {
                if (this.puzzlePieces.size() > i) {
                    puzzlePiece.draw(canvas);
                }
                if (puzzlePiece != null && this.isShowCutLine) {
                    drawCutLine(canvas, puzzlePiece, i, this.puzzleLayout.getAreaCount());
                }
            }
        }
        if (this.needDrawOuterLine) {
            Iterator<Line> it = this.puzzleLayout.getOuterLines().iterator();
            while (it.hasNext()) {
                drawLine(canvas, it.next());
            }
        }
        if (this.needDrawLine) {
            Iterator<Line> it2 = this.puzzleLayout.getLines().iterator();
            while (it2.hasNext()) {
                drawLine(canvas, it2.next());
            }
        }
        if (this.handlingPiece != null && this.currentMode != ActionMode.SWAP) {
            drawSelectedArea(canvas, this.handlingPiece);
        }
        if (this.handlingPiece == null || this.currentMode != ActionMode.SWAP) {
            return;
        }
        this.handlingPiece.draw(canvas, 128);
        PuzzlePiece puzzlePiece2 = this.replacePiece;
        if (puzzlePiece2 != null) {
            drawSelectedArea(canvas, puzzlePiece2);
        }
    }

    public void setBgDrawale(Drawable drawable) {
        this.bgDrawale = drawable;
    }

    private void drawSelectedArea(Canvas canvas, PuzzlePiece puzzlePiece) {
        Area area = puzzlePiece.getArea();
        canvas.drawPath(area.getAreaPath(), this.selectedAreaPaint);
        for (Line line : area.getLines()) {
            if (this.puzzleLayout.getLines().contains(line)) {
                PointF[] handleBarPoints = area.getHandleBarPoints(line);
                canvas.drawLine(handleBarPoints[0].x, handleBarPoints[0].y, handleBarPoints[1].x, handleBarPoints[1].y, this.handleBarPaint);
                canvas.drawCircle(handleBarPoints[0].x, handleBarPoints[0].y, (this.lineSize * 3) / 2, this.handleBarPaint);
                canvas.drawCircle(handleBarPoints[1].x, handleBarPoints[1].y, (this.lineSize * 3) / 2, this.handleBarPaint);
            }
        }
    }

    private void drawCutLine(Canvas canvas, PuzzlePiece puzzlePiece, int i, int i2) {
        Area area = puzzlePiece.getArea();
        if (i2 == 12) {
            switch (i) {
                case 0:
                    drawLeftTopLine(canvas, area);
                    drawTopLeftLine(canvas, area);
                    drawTopRightLine(canvas, area);
                    drawLeftBottomLine(canvas, area);
                    return;
                case 1:
                    drawTopLeftLine(canvas, area);
                    drawTopRightLine(canvas, area);
                    return;
                case 2:
                    drawTopLeftLine(canvas, area);
                    drawTopRightLine(canvas, area);
                    drawRightTopLine(canvas, area);
                    drawRightBottomLine(canvas, area);
                    return;
                case 3:
                    drawLeftTopLine(canvas, area);
                    drawLeftBottomLine(canvas, area);
                    return;
                case 4:
                case 7:
                default:
                    return;
                case 5:
                    drawRightTopLine(canvas, area);
                    drawRightBottomLine(canvas, area);
                    return;
                case 6:
                    drawLeftTopLine(canvas, area);
                    drawLeftBottomLine(canvas, area);
                    return;
                case 8:
                    drawRightTopLine(canvas, area);
                    drawRightBottomLine(canvas, area);
                    return;
                case 9:
                    drawLeftTopLine(canvas, area);
                    drawLeftBottomLine(canvas, area);
                    drawBottomLeftLine(canvas, area);
                    drawBottomRightLine(canvas, area);
                    return;
                case 10:
                    drawBottomLeftLine(canvas, area);
                    drawBottomRightLine(canvas, area);
                    return;
                case 11:
                    drawRightTopLine(canvas, area);
                    drawRightBottomLine(canvas, area);
                    drawBottomLeftLine(canvas, area);
                    drawBottomRightLine(canvas, area);
                    return;
            }
        }
        if (i2 == 9) {
            switch (i) {
                case 0:
                    drawLeftTopLine(canvas, area);
                    drawTopLeftLine(canvas, area);
                    drawTopRightLine(canvas, area);
                    drawLeftBottomLine(canvas, area);
                    return;
                case 1:
                    drawTopLeftLine(canvas, area);
                    drawTopRightLine(canvas, area);
                    return;
                case 2:
                    drawTopLeftLine(canvas, area);
                    drawTopRightLine(canvas, area);
                    drawRightTopLine(canvas, area);
                    drawRightBottomLine(canvas, area);
                    return;
                case 3:
                    drawLeftTopLine(canvas, area);
                    drawLeftBottomLine(canvas, area);
                    return;
                case 4:
                default:
                    return;
                case 5:
                    drawRightTopLine(canvas, area);
                    drawRightBottomLine(canvas, area);
                    return;
                case 6:
                    drawLeftTopLine(canvas, area);
                    drawLeftBottomLine(canvas, area);
                    drawBottomLeftLine(canvas, area);
                    drawBottomRightLine(canvas, area);
                    return;
                case 7:
                    drawBottomLeftLine(canvas, area);
                    drawBottomRightLine(canvas, area);
                    return;
                case 8:
                    drawRightTopLine(canvas, area);
                    drawRightBottomLine(canvas, area);
                    drawBottomLeftLine(canvas, area);
                    drawBottomRightLine(canvas, area);
                    return;
            }
        }
        if (i2 == 6) {
            if (i == 0) {
                drawLeftTopLine(canvas, area);
                drawTopLeftLine(canvas, area);
                drawTopRightLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                return;
            }
            if (i == 1) {
                drawTopLeftLine(canvas, area);
                drawTopRightLine(canvas, area);
                drawRightTopLine(canvas, area);
                drawRightBottomLine(canvas, area);
                return;
            }
            if (i == 2) {
                drawLeftTopLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                return;
            }
            if (i == 3) {
                drawRightTopLine(canvas, area);
                drawRightBottomLine(canvas, area);
                return;
            }
            if (i == 4) {
                drawLeftTopLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                drawBottomLeftLine(canvas, area);
                drawBottomRightLine(canvas, area);
                return;
            }
            if (i != 5) {
                return;
            }
            drawRightTopLine(canvas, area);
            drawRightBottomLine(canvas, area);
            drawBottomLeftLine(canvas, area);
            drawBottomRightLine(canvas, area);
            return;
        }
        if (i2 == 4) {
            if (i == 0) {
                drawLeftTopLine(canvas, area);
                drawTopLeftLine(canvas, area);
                drawTopRightLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                return;
            }
            if (i == 1) {
                drawTopLeftLine(canvas, area);
                drawTopRightLine(canvas, area);
                drawRightTopLine(canvas, area);
                drawRightBottomLine(canvas, area);
                return;
            }
            if (i == 2) {
                drawLeftTopLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                drawBottomLeftLine(canvas, area);
                drawBottomRightLine(canvas, area);
                return;
            }
            if (i != 3) {
                return;
            }
            drawRightTopLine(canvas, area);
            drawRightBottomLine(canvas, area);
            drawBottomLeftLine(canvas, area);
            drawBottomRightLine(canvas, area);
            return;
        }
        if (i2 == 3) {
            if (i == 0) {
                drawLeftTopLine(canvas, area);
                drawTopLeftLine(canvas, area);
                drawTopRightLine(canvas, area);
                drawRightTopLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                drawRightBottomLine(canvas, area);
                return;
            }
            if (i == 1) {
                drawLeftTopLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                drawRightTopLine(canvas, area);
                drawRightBottomLine(canvas, area);
                return;
            }
            if (i != 2) {
                return;
            }
            drawLeftTopLine(canvas, area);
            drawLeftBottomLine(canvas, area);
            drawRightTopLine(canvas, area);
            drawRightBottomLine(canvas, area);
            drawBottomLeftLine(canvas, area);
            drawBottomRightLine(canvas, area);
            return;
        }
        if (i2 != 2) {
            if (i2 == 1 && i == 0) {
                drawTopLeftLine(canvas, area);
                drawTopRightLine(canvas, area);
                drawLeftTopLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                drawRightTopLine(canvas, area);
                drawRightBottomLine(canvas, area);
                drawBottomLeftLine(canvas, area);
                drawBottomRightLine(canvas, area);
                return;
            }
            return;
        }
        if (this.isHalf) {
            if (i == 0) {
                drawTopLeftLine(canvas, area);
                drawTopRightLine(canvas, area);
                drawLeftTopLine(canvas, area);
                drawLeftBottomLine(canvas, area);
                drawBottomLeftLine(canvas, area);
                drawBottomRightLine(canvas, area);
                return;
            }
            if (i != 1) {
                return;
            }
            drawTopLeftLine(canvas, area);
            drawTopRightLine(canvas, area);
            drawRightTopLine(canvas, area);
            drawRightBottomLine(canvas, area);
            drawBottomLeftLine(canvas, area);
            drawBottomRightLine(canvas, area);
            return;
        }
        if (i == 0) {
            drawTopLeftLine(canvas, area);
            drawTopRightLine(canvas, area);
            drawLeftTopLine(canvas, area);
            drawLeftBottomLine(canvas, area);
            drawRightTopLine(canvas, area);
            drawRightBottomLine(canvas, area);
            return;
        }
        if (i != 1) {
            return;
        }
        drawLeftTopLine(canvas, area);
        drawLeftBottomLine(canvas, area);
        drawRightTopLine(canvas, area);
        drawRightBottomLine(canvas, area);
        drawBottomLeftLine(canvas, area);
        drawBottomRightLine(canvas, area);
    }

    private void drawLeftTopLine(Canvas canvas, Area area) {
        canvas.drawLine(area.left() - (this.linelong / 3.0f), area.top(), area.left() - this.linelong, area.top(), this.cutLinePaint);
    }

    private void drawLeftBottomLine(Canvas canvas, Area area) {
        canvas.drawLine(area.left() - (this.linelong / 3.0f), area.bottom(), area.left() - this.linelong, area.bottom(), this.cutLinePaint);
    }

    private void drawTopLeftLine(Canvas canvas, Area area) {
        canvas.drawLine(area.left(), area.top() - (this.linelong / 3.0f), area.left(), area.top() - this.linelong, this.cutLinePaint);
    }

    private void drawTopRightLine(Canvas canvas, Area area) {
        canvas.drawLine(area.right(), area.top() - (this.linelong / 3.0f), area.right(), area.top() - this.linelong, this.cutLinePaint);
    }

    private void drawRightTopLine(Canvas canvas, Area area) {
        canvas.drawLine(area.right() + (this.linelong / 3.0f), area.top(), area.right() + this.linelong, area.top(), this.cutLinePaint);
    }

    private void drawRightBottomLine(Canvas canvas, Area area) {
        canvas.drawLine(area.right() + (this.linelong / 3.0f), area.bottom(), area.right() + this.linelong, area.bottom(), this.cutLinePaint);
    }

    private void drawBottomLeftLine(Canvas canvas, Area area) {
        canvas.drawLine(area.left(), (this.linelong / 3.0f) + area.bottom(), area.left(), area.bottom() + this.linelong, this.cutLinePaint);
    }

    private void drawBottomRightLine(Canvas canvas, Area area) {
        canvas.drawLine(area.right(), (this.linelong / 3.0f) + area.bottom(), area.right(), area.bottom() + this.linelong, this.cutLinePaint);
    }

    private void drawLine(Canvas canvas, Line line) {
        canvas.drawLine(line.startPoint().x, line.startPoint().y, line.endPoint().x, line.endPoint().y, this.linePaint);
    }

    public void setPuzzleLayout(PuzzleLayout puzzleLayout) {
        this.puzzleLayout = puzzleLayout;
        puzzleLayout.setOuterBounds(this.bounds);
        this.puzzleLayout.layout();
        invalidate();
    }

    public void setNeedFillArea(boolean z) {
        this.needFillArea = z;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!this.touchEnable) {
            return super.onTouchEvent(motionEvent);
        }
        int action = motionEvent.getAction() & 255;
        if (action == 0) {
            this.downX = motionEvent.getX();
            this.downY = motionEvent.getY();
            decideActionMode(motionEvent);
            prepareAction(motionEvent);
        } else {
            if (action != 1) {
                if (action == 2) {
                    performAction(motionEvent);
                    if ((Math.abs(motionEvent.getX() - this.downX) > 10.0f || Math.abs(motionEvent.getY() - this.downY) > 10.0f) && this.currentMode != ActionMode.SWAP) {
                        removeCallbacks(this.switchToSwapAction);
                    }
                } else if (action != 3) {
                    if (action == 5) {
                        this.previousDistance = calculateDistance(motionEvent);
                        calculateMidPoint(motionEvent, this.midPoint);
                        this.saveRotate = calculateRotation(motionEvent);
                        removeCallbacks(this.switchToSwapAction);
                        decideActionMode(motionEvent);
                    }
                }
            }
            finishAction(motionEvent);
            this.currentMode = ActionMode.NONE;
            removeCallbacks(this.switchToSwapAction);
        }
        invalidate();
        return true;
    }

    private void decideActionMode(MotionEvent motionEvent) {
        PuzzlePiece puzzlePiece;
        OnPieceSelectedListener onPieceSelectedListener;
        OnPieceSelectedListener onPieceSelectedListener2;
        Iterator<PuzzlePiece> it = this.puzzlePieces.iterator();
        while (it.hasNext()) {
            if (it.next().isAnimateRunning()) {
                this.currentMode = ActionMode.NONE;
                return;
            }
        }
        if (motionEvent.getPointerCount() == 1) {
            Line findHandlingLine = findHandlingLine();
            this.handlingLine = findHandlingLine;
            if (findHandlingLine != null) {
                this.currentMode = ActionMode.MOVE;
                return;
            }
            PuzzlePiece findHandlingPiece = findHandlingPiece();
            this.handlingPiece = findHandlingPiece;
            if (findHandlingPiece != null && (onPieceSelectedListener2 = this.onPieceSelectedListener) != null) {
                onPieceSelectedListener2.onPieceSelected(findHandlingPiece, this.puzzlePieces.indexOf(findHandlingPiece));
            }
            PuzzlePiece puzzlePiece2 = this.handlingPiece;
            if (puzzlePiece2 == null && (onPieceSelectedListener = this.onPieceSelectedListener) != null) {
                onPieceSelectedListener.onPieceSelected(puzzlePiece2, -1);
                this.handlingPiece = null;
                this.previousHandlingPiece = null;
                this.handlingLine = null;
                this.needChangePieces.clear();
            }
            if (this.handlingPiece != null) {
                this.currentMode = ActionMode.DRAG;
                postDelayed(this.switchToSwapAction, 500L);
                return;
            }
            return;
        }
        if (motionEvent.getPointerCount() <= 1 || (puzzlePiece = this.handlingPiece) == null || !puzzlePiece.contains(motionEvent.getX(1), motionEvent.getY(1)) || this.currentMode != ActionMode.DRAG) {
            return;
        }
        this.currentMode = ActionMode.ZOOM;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.xiaopo.flying.puzzle.PuzzleView$3, reason: invalid class name */
    /* loaded from: classes.dex */
    public static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode;

        static {
            int[] iArr = new int[ActionMode.values().length];
            $SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode = iArr;
            try {
                iArr[ActionMode.NONE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode[ActionMode.DRAG.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode[ActionMode.ZOOM.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode[ActionMode.MOVE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode[ActionMode.SWAP.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    private void prepareAction(MotionEvent motionEvent) {
        int i = AnonymousClass3.$SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode[this.currentMode.ordinal()];
        if (i == 2) {
            this.handlingPiece.record();
            return;
        }
        if (i == 3) {
            this.handlingPiece.record();
            return;
        }
        if (i != 4) {
            return;
        }
        this.handlingLine.prepareMove();
        this.needChangePieces.clear();
        this.needChangePieces.addAll(findNeedChangedPieces());
        for (PuzzlePiece puzzlePiece : this.needChangePieces) {
            puzzlePiece.record();
            puzzlePiece.setPreviousMoveX(this.downX);
            puzzlePiece.setPreviousMoveY(this.downY);
        }
    }

    private void performAction(MotionEvent motionEvent) {
        int i = AnonymousClass3.$SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode[this.currentMode.ordinal()];
        if (i == 2) {
            dragPiece(this.handlingPiece, motionEvent);
            return;
        }
        if (i == 3) {
            zoomPiece(this.handlingPiece, motionEvent);
        } else {
            if (i != 5) {
                return;
            }
            dragPiece(this.handlingPiece, motionEvent);
            this.replacePiece = findReplacePiece(motionEvent);
        }
    }

    private void finishAction(MotionEvent motionEvent) {
        PuzzlePiece puzzlePiece;
        int i = AnonymousClass3.$SwitchMap$com$xiaopo$flying$puzzle$PuzzleView$ActionMode[this.currentMode.ordinal()];
        if (i == 2) {
            PuzzlePiece puzzlePiece2 = this.handlingPiece;
            if (puzzlePiece2 != null && !puzzlePiece2.isFilledArea()) {
                this.handlingPiece.moveToFillArea(this);
            }
            if (this.previousHandlingPiece == this.handlingPiece && Math.abs(this.downX - motionEvent.getX()) < 3.0f && Math.abs(this.downY - motionEvent.getY()) < 3.0f) {
                this.handlingPiece = null;
                this.onPieceSelectedListener.onPieceSelected(null, -1);
            }
            this.previousHandlingPiece = this.handlingPiece;
        } else if (i == 3) {
            PuzzlePiece puzzlePiece3 = this.handlingPiece;
            if (puzzlePiece3 != null && !puzzlePiece3.isFilledArea()) {
                if (this.needFillArea) {
                    if (this.handlingPiece.canFilledArea()) {
                        this.handlingPiece.fillArea(this, false);
                    } else {
                        this.handlingPiece.moveToFillArea(this);
                    }
                } else {
                    this.handlingPiece.moveToFillArea(this);
                }
            }
            this.previousHandlingPiece = this.handlingPiece;
        } else if (i == 5 && (puzzlePiece = this.handlingPiece) != null && this.replacePiece != null) {
            Drawable drawable = puzzlePiece.getDrawable();
            this.handlingPiece.setDrawable(this.replacePiece.getDrawable());
            this.replacePiece.setDrawable(drawable);
            this.handlingPiece.fillArea(this, true);
            this.replacePiece.fillArea(this, true);
            this.onPieceSelectedListener.onPieceSelected(this.handlingPiece, -1);
            this.handlingPiece = null;
            this.replacePiece = null;
            this.previousHandlingPiece = null;
        }
        this.handlingLine = null;
        this.needChangePieces.clear();
    }

    private void moveLine(Line line, MotionEvent motionEvent) {
        boolean move;
        if (line == null || motionEvent == null) {
            return;
        }
        if (line.direction() == Line.Direction.HORIZONTAL) {
            move = line.move(motionEvent.getY() - this.downY, 80.0f);
        } else {
            move = line.move(motionEvent.getX() - this.downX, 80.0f);
        }
        this.puzzleLayout.update();
        if (move) {
            updatePiecesInArea(line, motionEvent);
        }
    }

    private void updatePiecesInArea(Line line, MotionEvent motionEvent) {
        for (PuzzlePiece puzzlePiece : this.needChangePieces) {
            float x = (motionEvent.getX() - puzzlePiece.getPreviousMoveX()) / 2.0f;
            float y = (motionEvent.getY() - puzzlePiece.getPreviousMoveY()) / 2.0f;
            if (!puzzlePiece.canFilledArea()) {
                Area area = puzzlePiece.getArea();
                float minMatrixScale = MatrixUtils.getMinMatrixScale(puzzlePiece) / puzzlePiece.getMatrixScale();
                puzzlePiece.postScale(minMatrixScale, minMatrixScale, area.getCenterPoint());
                puzzlePiece.record();
                puzzlePiece.setPreviousMoveY(motionEvent.getY());
                puzzlePiece.setPreviousMoveX(motionEvent.getX());
            }
            if (line.direction() == Line.Direction.HORIZONTAL) {
                puzzlePiece.translate(0.0f, y);
            } else if (line.direction() == Line.Direction.VERTICAL) {
                puzzlePiece.translate(x, 0.0f);
            }
            RectF currentDrawableBounds = puzzlePiece.getCurrentDrawableBounds();
            Area area2 = puzzlePiece.getArea();
            float pVar = currentDrawableBounds.top > area2.top() ? area2.top() - currentDrawableBounds.top : 0.0f;
            if (currentDrawableBounds.bottom < area2.bottom()) {
                pVar = area2.bottom() - currentDrawableBounds.bottom;
            }
            float left = currentDrawableBounds.left > area2.left() ? area2.left() - currentDrawableBounds.left : 0.0f;
            if (currentDrawableBounds.right < area2.right()) {
                left = area2.right() - currentDrawableBounds.right;
            }
            if (left != 0.0f || pVar != 0.0f) {
                puzzlePiece.setPreviousMoveY(motionEvent.getY());
                puzzlePiece.setPreviousMoveX(motionEvent.getX());
                puzzlePiece.postTranslate(left, pVar);
                puzzlePiece.record();
            }
        }
    }

    private void zoomPiece(PuzzlePiece puzzlePiece, MotionEvent motionEvent) {
        if (puzzlePiece == null || motionEvent == null || motionEvent.getPointerCount() < 2) {
            return;
        }
        float calculateDistance = calculateDistance(motionEvent) / this.previousDistance;
        puzzlePiece.zoomAndTranslate(calculateDistance, calculateDistance, this.midPoint, motionEvent.getX() - this.downX, motionEvent.getY() - this.downY);
    }

    private void dragPiece(PuzzlePiece puzzlePiece, MotionEvent motionEvent) {
        if (puzzlePiece == null || motionEvent == null) {
            return;
        }
        puzzlePiece.translate(motionEvent.getX() - this.downX, motionEvent.getY() - this.downY);
    }

    public void replace(Bitmap bitmap) {
        replace(new BitmapDrawable(getResources(), bitmap));
    }

    public void replace(final Drawable drawable) {
        post(new Runnable() { // from class: com.xiaopo.flying.puzzle.PuzzleView.2
            @Override // java.lang.Runnable
            public void run() {
                if (PuzzleView.this.handlingPiece == null) {
                    return;
                }
                PuzzleView.this.handlingPiece.setDrawable(drawable);
                PuzzleView.this.handlingPiece.set(MatrixUtils.generateMatrix(PuzzleView.this.handlingPiece, 0.0f));
                PuzzleView.this.postInvalidate();
            }
        });
    }

    public void flipVertically() {
        PuzzlePiece puzzlePiece = this.handlingPiece;
        if (puzzlePiece == null) {
            return;
        }
        puzzlePiece.postFlipVertically();
        this.handlingPiece.record();
        invalidate();
    }

    public void flipHorizontally() {
        PuzzlePiece puzzlePiece = this.handlingPiece;
        if (puzzlePiece == null) {
            return;
        }
        puzzlePiece.postFlipHorizontally();
        this.handlingPiece.record();
        invalidate();
    }

    public void rotate(float f) {
        PuzzlePiece puzzlePiece = this.handlingPiece;
        if (puzzlePiece == null) {
            return;
        }
        puzzlePiece.postRotate(f);
        this.handlingPiece.record();
        invalidate();
    }

    private PuzzlePiece findHandlingPiece() {
        for (PuzzlePiece puzzlePiece : this.puzzlePieces) {
            if (puzzlePiece.contains(this.downX, this.downY)) {
                return puzzlePiece;
            }
        }
        return null;
    }

    private Line findHandlingLine() {
        for (Line line : this.puzzleLayout.getLines()) {
            if (line.contains(this.downX, this.downY, 40.0f)) {
                return line;
            }
        }
        return null;
    }

    private PuzzlePiece findReplacePiece(MotionEvent motionEvent) {
        for (PuzzlePiece puzzlePiece : this.puzzlePieces) {
            if (puzzlePiece.contains(motionEvent.getX(), motionEvent.getY())) {
                return puzzlePiece;
            }
        }
        return null;
    }

    private List<PuzzlePiece> findNeedChangedPieces() {
        if (this.handlingLine == null) {
            return new ArrayList();
        }
        ArrayList arrayList = new ArrayList();
        for (PuzzlePiece puzzlePiece : this.puzzlePieces) {
            if (puzzlePiece.contains(this.handlingLine)) {
                arrayList.add(puzzlePiece);
            }
        }
        return arrayList;
    }

    private float calculateRotation(MotionEvent motionEvent) {
        return (float) Math.toDegrees(Math.atan2(motionEvent.getY(0) - motionEvent.getY(1), motionEvent.getX(0) - motionEvent.getX(1)));
    }

    private float calculateDistance(MotionEvent motionEvent) {
        float x = motionEvent.getX(0) - motionEvent.getX(1);
        float y = motionEvent.getY(0) - motionEvent.getY(1);
        return (float) Math.sqrt((x * x) + (y * y));
    }

    private void calculateMidPoint(MotionEvent motionEvent, PointF pointF) {
        pointF.x = (motionEvent.getX(0) + motionEvent.getX(1)) / 2.0f;
        pointF.y = (motionEvent.getY(0) + motionEvent.getY(1)) / 2.0f;
    }

    private void calculateMidPoint(PointF pointF) {
        pointF.x = this.downX / 2.0f;
        pointF.y = this.downY / 2.0f;
    }

    public void reset() {
        clearPieces();
        PuzzleLayout puzzleLayout = this.puzzleLayout;
        if (puzzleLayout != null) {
            puzzleLayout.reset();
        }
    }

    public void clearPieces() {
        this.handlingLine = null;
        this.handlingPiece = null;
        this.replacePiece = null;
        this.needChangePieces.clear();
        this.puzzlePieces.clear();
    }

    public void addPieces(List<Bitmap> list) {
        Iterator<Bitmap> it = list.iterator();
        while (it.hasNext()) {
            addPiece(it.next());
        }
    }

    public void refreshView() {
        postInvalidate();
    }

    public void addPiece(Bitmap bitmap) {
        addPiece(getDrawable(bitmap));
    }

    private Drawable getDrawable(Bitmap bitmap) {
        BitmapDrawable bitmapDrawable = new BitmapDrawable(getResources(), bitmap);
        bitmapDrawable.setTargetDensity(getResources().getDisplayMetrics());
        return bitmapDrawable;
    }

    public void addPiece(Drawable drawable) {
        int size = this.puzzlePieces.size();
        if (size >= this.puzzleLayout.getAreaCount()) {
            Log.e(TAG, "addPiece: can not add more. the current puzzle layout can contains " + this.puzzleLayout.getAreaCount() + " puzzle piece.");
            return;
        }
        Area area = this.puzzleLayout.getArea(size);
        area.setPadding(this.piecePadding);
        PuzzlePiece puzzlePiece = new PuzzlePiece(drawable, area, new Matrix());
        puzzlePiece.set(MatrixUtils.generateMatrix(area, drawable, 0.0f));
        puzzlePiece.setAnimateDuration(this.duration);
        this.puzzlePieces.add(puzzlePiece);
    }

    public void setAnimateDuration(int i) {
        this.duration = i;
        Iterator<PuzzlePiece> it = this.puzzlePieces.iterator();
        while (it.hasNext()) {
            it.next().setAnimateDuration(i);
        }
    }

    public boolean isNeedDrawLine() {
        return this.needDrawLine;
    }

    public void setNeedDrawLine(boolean z) {
        this.needDrawLine = z;
        this.handlingPiece = null;
        this.previousHandlingPiece = null;
        invalidate();
    }

    public boolean isNeedDrawOuterLine() {
        return this.needDrawOuterLine;
    }

    public void setNeedDrawOuterLine(boolean z) {
        this.needDrawOuterLine = z;
        invalidate();
    }

    public int getLineColor() {
        return this.lineColor;
    }

    public void setLineColor(int i) {
        this.lineColor = i;
        this.linePaint.setColor(i);
        invalidate();
    }

    public int getLineSize() {
        return this.lineSize;
    }

    public void setLineSize(int i) {
        this.lineSize = i;
        invalidate();
    }

    public int getSelectedLineColor() {
        return this.selectedLineColor;
    }

    public void setSelectedLineColor(int i) {
        this.selectedLineColor = i;
        this.selectedAreaPaint.setColor(i);
        invalidate();
    }

    public int getHandleBarColor() {
        return this.handleBarColor;
    }

    public void setHandleBarColor(int i) {
        this.handleBarColor = i;
        this.handleBarPaint.setColor(i);
        invalidate();
    }

    public boolean isTouchEnable() {
        return this.touchEnable;
    }

    public void setTouchEnable(boolean z) {
        this.touchEnable = z;
    }

    public void clearHandling() {
        this.handlingPiece = null;
        this.handlingLine = null;
        this.replacePiece = null;
        this.previousHandlingPiece = null;
        this.needChangePieces.clear();
    }

    public void setPiecePadding(float f) {
        this.piecePadding = f;
        Iterator<PuzzlePiece> it = this.puzzlePieces.iterator();
        while (it.hasNext()) {
            it.next().getArea().setPadding(f);
        }
    }

    public void setOnPieceSelectedListener(OnPieceSelectedListener onPieceSelectedListener) {
        this.onPieceSelectedListener = onPieceSelectedListener;
    }

    public void setBounds(RectF rectF) {
        this.bounds = rectF;
    }

    public RectF getBounds() {
        return this.bounds;
    }

    public boolean zoombyButton(float f, PointF pointF) {
        if (this.handlingPiece == null || this.currentMode == ActionMode.SWAP) {
            return false;
        }
        Log.d("jia", "zoomNumber begin:" + this.handlingPiece.getZoomNumber());
        if (f > 1.0f) {
            if (this.handlingPiece.getZoomNumber() >= 10) {
                return false;
            }
            PuzzlePiece puzzlePiece = this.handlingPiece;
            puzzlePiece.setZoomNumber(puzzlePiece.getZoomNumber() + 1);
        } else {
            if (this.handlingPiece.getZoomNumber() <= -10) {
                return false;
            }
            PuzzlePiece puzzlePiece2 = this.handlingPiece;
            puzzlePiece2.setZoomNumber(puzzlePiece2.getZoomNumber() - 1);
        }
        Log.d("jia", "zoomNumber zoom:" + this.handlingPiece.getZoomNumber());
        this.handlingPiece.record();
        this.handlingPiece.zoom(f, f, pointF);
        PuzzlePiece puzzlePiece3 = this.handlingPiece;
        if (puzzlePiece3 != null) {
            puzzlePiece3.moveToFillArea(this);
        }
        this.previousHandlingPiece = this.handlingPiece;
        invalidate();
        return true;
    }

    public void setPrintType(int i) {
        this.printType = i;
    }

    private float getPrintScale() {
        switch (this.printType) {
            case 2535:
                return 0.53571427f;
            case 3139:
                return 0.79392624f;
            case 3238:
                return 0.6317549f;
            case 3248:
            case 4545:
            default:
                return 0.6666667f;
            case 3348:
                return 0.4585538f;
            case 3545:
                return 0.5185185f;
            case 4050:
                return 0.8067158f;
            case 4060:
                return 0.66572636f;
            case 4748:
                return 0.6525573f;
            case 4773:
                return 0.6438515f;
            case 5151:
                return 0.49958506f;
            case 5335:
                return 0.5300593f;
            case 9548:
                return 0.659612f;
            case 9573:
                return 0.6508121f;
        }
    }

    public static Bitmap loadBitmapFromView(View view, int i, int i2, Bitmap.Config config, float f) {
        if (view == null) {
            return null;
        }
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.translate(-view.getScrollX(), -view.getScrollY());
        view.draw(canvas);
        return createBitmap;
    }

    public Bitmap getPuzzleView(int i, int i2, Bitmap.Config config, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.setDensity(getResources().getDisplayMetrics().densityDpi);
        int width = ((i - ((int) ((this.bounds.width() + (this.piecePadding * 16.0f)) * f))) / 2) + 7;
        int height = ((i2 - ((int) ((this.bounds.height() + (this.piecePadding * 16.0f)) * f))) / 2) + 5;
        int size = this.puzzlePieces.size();
        if (size == 0) {
            return null;
        }
        Paint paint = new Paint();
        paint.setFilterBitmap(true);
        paint.setAntiAlias(true);
        for (int i3 = 0; i3 < size; i3++) {
            Matrix matrix = this.puzzlePieces.get(i3).getMatrix();
            Bitmap bitmapInArea = this.puzzlePieces.get(i3).getBitmapInArea();
            if (bitmapInArea == null) {
                return null;
            }
            matrix.postScale(f, f);
            matrix.postTranslate(width, height);
            canvas.drawBitmap(bitmapInArea, matrix, paint);
        }
        return createBitmap;
    }

    public Bitmap getPuzzleViewCenter(int i, int i2, Bitmap.Config config, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.setDensity(getResources().getDisplayMetrics().densityDpi);
        int size = this.puzzlePieces.size();
        if (size == 0) {
            return null;
        }
        Paint paint = new Paint();
        paint.setFilterBitmap(true);
        paint.setAntiAlias(true);
        Matrix[] matrixArr = new Matrix[size];
        Bitmap[] bitmapArr = new Bitmap[size];
        float f2 = Float.MAX_VALUE;
        float f3 = -3.4028235E38f;
        for (int i3 = 0; i3 < size; i3++) {
            Bitmap bitmapInArea = this.puzzlePieces.get(i3).getBitmapInArea();
            if (bitmapInArea == null) {
                return null;
            }
            bitmapArr[i3] = bitmapInArea;
            Matrix matrix = this.puzzlePieces.get(i3).getMatrix();
            matrix.postScale(f, f);
            matrixArr[i3] = matrix;
            RectF areaRect = this.puzzlePieces.get(i3).getArea().getAreaRect();
            if (areaRect.left < f2) {
                f2 = areaRect.left;
            }
            if (areaRect.right > f3) {
                f3 = areaRect.right;
            }
        }
        float f4 = (i / 2.0f) - (((f2 + f3) / 2.0f) * f);
        for (int i4 = 0; i4 < size; i4++) {
            matrixArr[i4].postTranslate(f4, 0.0f);
            canvas.drawBitmap(bitmapArr[i4], matrixArr[i4], paint);
        }
        return createBitmap;
    }

    public Bitmap getHalfPuzzleView(int i, int i2, Bitmap.Config config, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.setDensity(getResources().getDisplayMetrics().densityDpi);
        int size = this.puzzlePieces.size();
        if (size == 0) {
            return null;
        }
        Paint paint = new Paint();
        paint.setFilterBitmap(true);
        paint.setAntiAlias(true);
        for (int i3 = 0; i3 < size; i3++) {
            Matrix matrix = this.puzzlePieces.get(i3).getMatrix();
            Bitmap bitmapInArea = this.puzzlePieces.get(i3).getBitmapInArea();
            if (bitmapInArea == null) {
                return null;
            }
            matrix.postScale(f, f);
            matrix.postTranslate(0, -10);
            canvas.drawBitmap(bitmapInArea, matrix, paint);
        }
        return createBitmap;
    }

    private Bitmap drawableToBitmap(Drawable drawable) {
        Bitmap createBitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        drawable.draw(canvas);
        return createBitmap;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v0 */
    /* JADX WARN: Type inference failed for: r1v1 */
    /* JADX WARN: Type inference failed for: r1v10 */
    /* JADX WARN: Type inference failed for: r1v11 */
    /* JADX WARN: Type inference failed for: r1v12 */
    /* JADX WARN: Type inference failed for: r1v2, types: [java.io.FileOutputStream] */
    /* JADX WARN: Type inference failed for: r1v3 */
    /* JADX WARN: Type inference failed for: r1v4, types: [java.io.FileOutputStream] */
    /* JADX WARN: Type inference failed for: r1v5 */
    /* JADX WARN: Type inference failed for: r1v6 */
    /* JADX WARN: Type inference failed for: r1v7 */
    /* JADX WARN: Type inference failed for: r1v8 */
    /* JADX WARN: Type inference failed for: r1v9 */
    /* JADX WARN: Type inference failed for: r4v0, types: [android.graphics.Bitmap] */
    public static void storeInSD(Bitmap bitmap, String str) {
        FileOutputStream fileOutputStream;
        ?? r1 = 0;
        r1 = 0;
        r1 = 0;
        try {
            try {
                try {
                    File file = new File("/storage/emulated/0/fujifilm/" + str);
                    file.createNewFile();
                    fileOutputStream = new FileOutputStream(file, false);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } catch (Exception e2) {
                e = e2;
            }
        } catch (Throwable th) {
            th = th;
        }
        try {
            r1 = 100;
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream);
            fileOutputStream.flush();
            fileOutputStream.close();
            fileOutputStream.close();
        } catch (Exception e3) {
            e = e3;
            r1 = fileOutputStream;
            e.printStackTrace();
            if (r1 != 0) {
                r1.close();
                r1 = r1;
            }
        } catch (Throwable th2) {
            th = th2;
            r1 = fileOutputStream;
            if (r1 != 0) {
                try {
                    r1.close();
                } catch (Exception e4) {
                    e4.printStackTrace();
                }
            }
            throw th;
        }
    }

    public Bitmap getPuzzleViewsThreeInch(int i, int i2, Bitmap.Config config, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.setDensity(getResources().getDisplayMetrics().densityDpi);
        int size = this.puzzlePieces.size();
        if (size == 0) {
            return null;
        }
        for (int i3 = 0; i3 < size; i3++) {
            Matrix matrix = this.puzzlePieces.get(i3).getMatrix();
            Bitmap bitmapInArea = this.puzzlePieces.get(i3).getBitmapInArea();
            if (bitmapInArea == null) {
                return null;
            }
            matrix.postScale(f, f);
            matrix.postTranslate(235.0f, 334.0f);
            canvas.drawBitmap(bitmapInArea, matrix, null);
        }
        return createBitmap;
    }

    public Bitmap getPuzzleViewFourInch(int i, int i2, Bitmap.Config config, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.setDensity(getResources().getDisplayMetrics().densityDpi);
        int size = this.puzzlePieces.size();
        if (size == 0) {
            return null;
        }
        for (int i3 = 0; i3 < size; i3++) {
            Matrix matrix = this.puzzlePieces.get(i3).getMatrix();
            Bitmap bitmapInArea = this.puzzlePieces.get(i3).getBitmapInArea();
            if (bitmapInArea == null) {
                return null;
            }
            matrix.postScale(f, f);
            matrix.postTranslate(60.0f, 166.0f);
            canvas.drawBitmap(bitmapInArea, matrix, null);
        }
        return createBitmap;
    }

    public Bitmap getPuzzleViewFiveInch(int i, int i2, Bitmap.Config config, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.setDensity(getResources().getDisplayMetrics().densityDpi);
        int size = this.puzzlePieces.size();
        if (size == 0) {
            return null;
        }
        for (int i3 = 0; i3 < size; i3++) {
            Matrix matrix = this.puzzlePieces.get(i3).getMatrix();
            Bitmap bitmapInArea = this.puzzlePieces.get(i3).getBitmapInArea();
            if (bitmapInArea == null) {
                return null;
            }
            matrix.postScale(f, f);
            matrix.postTranslate(20.0f, 15.0f);
            canvas.drawBitmap(bitmapInArea, matrix, null);
        }
        return createBitmap;
    }

    public Bitmap getPuzzleViewLifeFourFold(int i, int i2, Bitmap.Config config, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, config);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.setDensity(getResources().getDisplayMetrics().densityDpi);
        int size = this.puzzlePieces.size();
        if (size == 0) {
            return null;
        }
        Paint paint = new Paint();
        paint.setFilterBitmap(true);
        paint.setAntiAlias(true);
        for (int i3 = 0; i3 < size; i3++) {
            Matrix matrix = this.puzzlePieces.get(i3).getMatrix();
            Bitmap bitmapInArea = this.puzzlePieces.get(i3).getBitmapInArea();
            if (bitmapInArea == null) {
                return null;
            }
            matrix.postScale(f, f);
            matrix.postTranslate(0.0f, 1.0f);
            canvas.drawBitmap(bitmapInArea, matrix, paint);
        }
        return createBitmap;
    }
}
