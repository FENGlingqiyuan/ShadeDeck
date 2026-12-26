package com.shadedeck.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.Collections;

/**
 * Small semi-transparent fullscreen handle.
 *
 * Tap = exit fullscreen. Hold for a moment, then drag = reposition. The view
 * lives inside the fullscreen deck window (no overlay permission required).
 */
final class FloatingHandleView extends ImageView {
    interface Listener {
        void onDragStart();
        void onMoved(int left, int top);
    }

    private static final float REST_ALPHA = 0.68f;
    private static final long HOLD_TO_DRAG_MS = 320L;

    private final Listener listener;
    private final int touchSlop;
    private float downRawX;
    private float downRawY;
    private int startLeft;
    private int startTop;
    private boolean dragging;
    private boolean clickEligible;

    private final Runnable longPress;

    FloatingHandleView(Context context, int iconRes, Listener listener) {
        super(context);
        this.listener = listener;
        longPress = () -> {
            if (!clickEligible || dragging) return;
            dragging = true;
            clickEligible = false;
            setPressed(true);
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            animate().scaleX(1.08f).scaleY(1.08f).alpha(0.96f).setDuration(90).start();
            if (this.listener != null) this.listener.onDragStart();
        };
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setImageResource(iconRes);
        setImageTintList(ColorStateList.valueOf(Color.WHITE));
        setScaleType(ScaleType.CENTER_INSIDE);
        int pad = Ui.dp(context, 12);
        setPadding(pad, pad, pad, pad);
        setBackground(Ui.roundStroke(0xFF11203A, Ui.dp(context, 24), Ui.dp(context, 1), 0xCCFFFFFF));
        setAlpha(REST_ALPHA);
        setClickable(true);
        setFocusable(true);
        setElevation(Ui.dp(context, 6));
        setContentDescription("退出全屏；长按后拖动可移动悬浮球");
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (Build.VERSION.SDK_INT >= 29) {
            // Keep edge back-gestures from stealing a drag that starts near the side.
            setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, w, h)));
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!(getParent() instanceof View)) return false;
                if (getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) getLayoutParams();
                    startLeft = lp.leftMargin;
                    startTop = lp.topMargin;
                }
                downRawX = ev.getRawX();
                downRawY = ev.getRawY();
                dragging = false;
                clickEligible = true;
                removeCallbacks(longPress);
                postDelayed(longPress, HOLD_TO_DRAG_MS);
                return true;

            case MotionEvent.ACTION_MOVE:
                float dx = ev.getRawX() - downRawX;
                float dy = ev.getRawY() - downRawY;
                if (dragging) {
                    moveTo(startLeft + dx, startTop + dy);
                    return true;
                }
                if (clickEligible && Math.hypot(dx, dy) > touchSlop) {
                    // A normal swipe was not the click gesture we accept, and
                    // holding after moving is not a long-press-to-drag either.
                    clickEligible = false;
                    removeCallbacks(longPress);
                }
                return true;

            case MotionEvent.ACTION_UP:
                removeCallbacks(longPress);
                boolean wasDragging = dragging;
                dragging = false;
                boolean wasClick = clickEligible && !wasDragging;
                clickEligible = false;
                resetVisual();
                if (wasDragging && listener != null
                        && getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) getLayoutParams();
                    listener.onMoved(lp.leftMargin, lp.topMargin);
                } else if (wasClick) {
                    performClick();
                }
                return true;

            case MotionEvent.ACTION_CANCEL:
                removeCallbacks(longPress);
                dragging = false;
                clickEligible = false;
                resetVisual();
                return true;

            default:
                return super.onTouchEvent(ev);
        }
    }

    private void moveTo(float rawLeft, float rawTop) {
        if (!(getParent() instanceof View)) return;
        View parent = (View) getParent();
        if (!(getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        int parentW = parent.getWidth();
        int parentH = parent.getHeight();
        if (parentW <= 0 || parentH <= 0) return;
        int edge = Ui.dp(getContext(), 2);
        int maxLeft = Math.max(0, parentW - getWidth());
        int maxTop = Math.max(0, parentH - getHeight());
        int left = Math.max(Math.min(edge, maxLeft), Math.min(maxLeft - edge, Math.round(rawLeft)));
        int top = Math.max(Math.min(edge, maxTop), Math.min(maxTop - edge, Math.round(rawTop)));
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) getLayoutParams();
        if (lp.leftMargin == left && lp.topMargin == top) return;
        lp.leftMargin = left;
        lp.topMargin = top;
        setLayoutParams(lp);
    }

    private void resetVisual() {
        setPressed(false);
        animate().scaleX(1f).scaleY(1f).alpha(REST_ALPHA).setDuration(90).start();
    }
}
