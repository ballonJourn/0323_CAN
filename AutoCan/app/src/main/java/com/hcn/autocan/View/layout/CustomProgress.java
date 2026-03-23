package com.hcn.autocan.View.layout;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;

public class CustomProgress extends View {

	private Paint paintLine = null;
	private Paint paintValue = null;
	private Paint paintChoiceValue = null;

	private int maxValue = 0;
	private int actualValue = 0;
	private int flag = 0;

	private int viewWidth = 0;
	private int viewHeight = 0;

	public CustomProgress(Context context) {
		super(context);
		init();
	}

	public CustomProgress(Context context, @Nullable AttributeSet attrs) {
		super(context, attrs);
		init();
	}

	public CustomProgress(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		init();
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		super.onMeasure(widthMeasureSpec, heightMeasureSpec);
		viewWidth = getMeasuredWidth();
		viewHeight = getMeasuredHeight();
	}

	private void init(){
		paintLine = new Paint();
		paintLine.setColor(Color.WHITE);
		paintLine.setAntiAlias(true);
		paintLine.setStyle(Paint.Style.STROKE);

		paintValue = new Paint();
		paintValue.setColor(Color.GRAY);
		paintValue.setAntiAlias(true);

		paintChoiceValue = new Paint();
		paintChoiceValue.setColor(Color.BLUE);
		paintChoiceValue.setAntiAlias(true);
	}

	@Override
	protected void onDraw(Canvas canvas) {
		super.onDraw(canvas);

		if(actualValue != 0) {
			if (flag == 0) {
				canvas.drawRect(0, 0, ( actualValue * 1.0f/ maxValue) * viewWidth , viewHeight, paintValue);
			} else {
				canvas.drawRect(0, 0, (actualValue * 1.0f/ maxValue) * viewWidth , viewHeight, paintChoiceValue);
			}
		}

		canvas.drawRect(0, 0, viewWidth, viewHeight, paintLine);

		float averageValue = viewWidth * 1.0f / maxValue;
		for (int i=0;i < maxValue - 1; i++ ){
			canvas.drawLine( averageValue * (i+1),0, averageValue * (i+1), viewHeight, paintLine );
		}
	}

	public void setValue(int max, int value){
		this.maxValue = max;
		this.actualValue = value;
		invalidate();
	}

	public void setFlag(int flag){
		this.flag = flag;
		invalidate();
	}
}
