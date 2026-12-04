package com.abdelrahman.filemanager;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

/**
 * Pull-to-refresh container for the file list.
 *
 * Drag down while the list is already at its top: a spinner follows the finger.
 * Releasing past the threshold keeps the spinner up and asks the owner to reload
 * the folder that is currently open; releasing earlier snaps back.
 */
public class PullRefresh extends FrameLayout {

    public interface Listener { void onRefresh(Runnable done); }

    private final FrameLayout indicator;
    private final ProgressBar spinner;

    private AbsListView list;
    private Listener listener;

    private final int hideOffset, trigger, max, slop;
    private float startY;
    private float pull;
    private boolean refreshing;
    private boolean atTopOnDown;

    public PullRefresh(Context ctx, int accent, int glass, int stroke) {
        super(ctx);
        float d = ctx.getResources().getDisplayMetrics().density;
        hideOffset = (int) (60 * d + 0.5f);
        trigger = (int) (72 * d + 0.5f);
        max = (int) (132 * d + 0.5f);
        slop = ViewConfiguration.get(ctx).getScaledTouchSlop();

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(glass);
        bg.setStroke((int) (1 * d + 0.5f), stroke);

        indicator = new FrameLayout(ctx);
        indicator.setBackground(bg);
        if (Build.VERSION.SDK_INT >= 21) indicator.setElevation(6 * d);

        spinner = new ProgressBar(ctx);
        spinner.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= 21) {
            Drawable pb = spinner.getIndeterminateDrawable();
            if (pb != null) pb.setTint(accent);
        }
        int sp = (int) (24 * d + 0.5f);
        indicator.addView(spinner, new FrameLayout.LayoutParams(sp, sp, Gravity.CENTER));

        int box = (int) (44 * d + 0.5f);
        LayoutParams lp = new LayoutParams(box, box, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        lp.topMargin = (int) (8 * d + 0.5f);
        addView(indicator, lp);
        indicator.setTranslationY(-hideOffset);
        indicator.setAlpha(0f);
        indicator.setVisibility(View.GONE);
    }

    public void setList(AbsListView l) { list = l; }

    public void setListener(Listener l) { listener = l; }

    private boolean canPull() {
        if (list == null || list.getChildCount() == 0) return true;
        return list.getFirstVisiblePosition() == 0
                && list.getChildAt(0).getTop() >= list.getPaddingTop() - 1;
    }

    private void show(float p) {
        pull = p;
        if (indicator.getVisibility() != View.VISIBLE) {
            indicator.setVisibility(View.VISIBLE);
            indicator.bringToFront();
        }
        float k = Math.min(1f, p / hideOffset);
        indicator.setTranslationY(-hideOffset + p);
        indicator.setAlpha(k);
        indicator.setScaleX(0.7f + 0.3f * k);
        indicator.setScaleY(0.7f + 0.3f * k);
    }

    private void snapBack() {
        pull = 0;
        indicator.animate().translationY(-hideOffset).alpha(0f).setDuration(170).start();
    }

    private void startRefresh() {
        refreshing = true;
        indicator.animate().translationY(-hideOffset + trigger).alpha(1f).setDuration(120).start();
        if (listener == null) { finish(); return; }
        listener.onRefresh(this::finish);
    }

    /** Called by the owner when the reload is done (immediately or after a background read). */
    public void finish() {
        if (!refreshing) return;
        refreshing = false;
        pull = 0;
        indicator.animate().translationY(-hideOffset).alpha(0f).setDuration(180).start();
    }

    public boolean isRefreshing() { return refreshing; }

    @Override public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (list == null || listener == null || refreshing) return false;
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startY = ev.getY();
                pull = 0;
                atTopOnDown = canPull();
                break;
            case MotionEvent.ACTION_MOVE:
                float dy = ev.getY() - startY;
                if (dy > slop && atTopOnDown && canPull()) {
                    startY = ev.getY() - slop;
                    show(0);
                    return true;
                }
                break;
        }
        return false;
    }

    @Override public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startY = ev.getY();
                return true;
            case MotionEvent.ACTION_MOVE: {
                float dy = ev.getY() - startY;
                if (dy < 0) dy = 0;
                show(Math.min(max, dy * 0.8f));
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (pull >= trigger) startRefresh(); else snapBack();
                return true;
        }
        return super.onTouchEvent(ev);
    }
}
