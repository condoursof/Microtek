package com.csplmrepair.microtek.ui.utils;

import android.content.Context;
import android.content.res.TypedArray;
import androidx.appcompat.widget.AppCompatImageView;
import android.util.AttributeSet;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import com.csplmrepair.microtek.R;


public class ProgressView extends AppCompatImageView {

    public ProgressView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        setAnimation(attrs);
    }

    public ProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setAnimation(attrs);
    }

    public ProgressView(Context context) {
        super(context);
    }

    private void setAnimation(AttributeSet attrs) {
        TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.ProgressView);
        int frameCount = a.getInt(R.styleable.ProgressView_frameCount, 8);
        int duration = a.getInt(R.styleable.ProgressView_duration, 600);
        a.recycle();

        setAnimation(frameCount, duration);
    }

    public void setAnimation(final int frameCount, final int duration) {
        Animation a = AnimationUtils.loadAnimation(getContext(), R.anim.progress_anim);
        a.setDuration(duration);
       /* a.setInterpolator(new Interpolator() {
            @Override
            public float getInterpolation(float input) {
                float i =(float)Math.floor(input*frameCount)/frameCount;

                if (i == 8f){
                    i=1f;
                }

                return i;
            }
        });*/


        startAnimation(a);
    }

    @Override
    public void startAnimation(Animation animation) {
        super.startAnimation(animation);
    }
}