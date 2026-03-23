package com.hcn.autocan.hechi.buick.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;

/**
 * Created by xieyuguang
 * Date: 2020/5/8
 * Description:
 */
public class LcdView extends View {

    //描点坐标数组
    private int[][] points;
    //点的像素值
    private int px = 5;

    private Paint mPaint;

    public LcdView(Context context) {
        this(context,null);
    }

    public LcdView(Context context,
            @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LcdView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaint();
    }

    private void initPaint(){
        mPaint = new Paint();
        //设置画笔颜色
        mPaint.setColor(Color.BLACK);
        //STROKE                //描边
        //FILL                  //填充
        //FILL_AND_STROKE       //描边加填充
        //设置画笔模式
        mPaint.setStyle(Paint.Style.FILL);
        //设置画笔宽度为px
        mPaint.setStrokeWidth(px);

    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.GRAY);
        if(points == null){
            return;
        }
        for(int i=0; i<points[0].length; i++){
            for(int j=0; j<points.length; j++){
                if(points[j][i] == 1){
                    canvas.drawPoint(j*px+2, i*px+2, mPaint);
                }
            }
        }
        /*测试标出200x10边界点
        mPaint.setColor(Color.RED);
        canvas.drawPoint(199*px, 9*px, mPaint);
        mPaint.setColor(Color.BLACK);
        */
    }

    public void setPointArray(int[][] array){
        points = array;
    }

    public void setPointPx(int px){
        this.px = px;
    }

    public void updateLCD(){
        invalidate();//View的刷新函数
    }
}
