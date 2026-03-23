package com.hcn.autocan.View.layout;

import com.hcn.autocan.View.VerticalProgress;
import com.hcn.util.HCNConstants;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.support.annotation.DrawableRes;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import java.lang.reflect.Method;
import java.util.ArrayList;


/**
 * Created by lhr on 2019/11/12.
 */

public class CtrlProgressBars extends CtrlViewsImpl {
    public CtrlProgressBars(){
        setList_view(new ArrayList<View>());
    }
    @Override
    public View getView(Context mContext, View v) {
        BeanParameterProBar paraUI = (BeanParameterProBar) getUIPara();

        for (Integer i = 0; i < paraUI.getItem_number(); i++) {
            LinearLayout layout = new LinearLayout(mContext);
            layout.setTag(i);
            layout.setOrientation(paraUI.getOrientation());
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(paraUI.getWidth(), paraUI.getHeigth());
            if (paraUI.getOrientation() == LinearLayout.VERTICAL) {
                layoutParams.leftMargin = paraUI.getMargin_left() + paraUI.getSeparation() * i;
                layoutParams.topMargin = paraUI.getMargin_top();
            } else if (paraUI.getOrientation() == LinearLayout.HORIZONTAL) {
                layoutParams.leftMargin = paraUI.getMargin_left();
                layoutParams.topMargin = paraUI.getMargin_top() + paraUI.getSeparation() * i;
            }
            layout.setLayoutParams(layoutParams);

            ProgressBar bar;
            if (paraUI.getOrientation() == LinearLayout.HORIZONTAL) {
                bar = new ProgressBar(mContext, null, android.R.attr.progressBarStyleHorizontal);
            } else {
                bar = new VerticalProgress(mContext, null, android.R.attr.progressBarStyleHorizontal);
            }
            bar.setMax(paraUI.getPro_max());
            bar.setTag(i);
             bar.setProgress(paraUI.getPro_progress());

            if (Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.JELLY_BEAN) {
                bar.setBackground(mContext.getResources().getDrawable(paraUI.getPro_bg()));
            }

            setProgressDrawable(bar, paraUI.getPro_progress_bg());

            int pro_width = mContext.getResources().getDrawable(paraUI.getPro_progress_bg()).getIntrinsicWidth();
            if (paraUI.getItemWidth() != -1) {
                pro_width = paraUI.getItemWidth();
            }
            int pro_heigth = mContext.getResources().getDrawable(paraUI.getPro_progress_bg()).getIntrinsicHeight();
            if (paraUI.getItemHeigth() != -1) {
                pro_heigth = paraUI.getItemHeigth();
            }
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(pro_width, pro_heigth);
            bar.setLayoutParams(params);

            layout.addView(bar);
            ((RelativeLayout)v).addView(layout);
            getList_view().add(bar);
        }
        return v;
    }
    @SuppressLint("NewApi")
    public static void setProgressDrawable(@NonNull ProgressBar bar, @DrawableRes int resId) {
        Drawable layerDrawable = bar.getResources().getDrawable(resId);
        if (Build.VERSION.SDK_INT < HCNConstants.VERSION_CODES.LOLLIPOP) {
            Drawable d = getMethod("tileify", bar, new Object[]{layerDrawable, false});
            bar.setProgressDrawable(d);
        } else {
            bar.setProgressDrawableTiled(layerDrawable);
        }
    }
    private static Drawable getMethod(String methodName, Object o, Object[] paras) {
        Drawable newDrawable = null;
        try {
            Class<?> c[] = new Class[2];
            c[0] = Drawable.class;
            c[1] = boolean.class;
            Method method = ProgressBar.class.getDeclaredMethod(methodName, c);
            method.setAccessible(true);
            newDrawable = (Drawable) method.invoke(o, paras);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return newDrawable;
    }
}
