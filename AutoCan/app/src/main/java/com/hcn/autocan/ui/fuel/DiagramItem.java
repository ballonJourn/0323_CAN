package com.hcn.autocan.ui.fuel;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.View.VerticalProgress;

public class DiagramItem extends FrameLayout {

	TextView tvValue;
	TextView tvTitle;
	VerticalProgress mProgressBar;

	public DiagramItem(@NonNull Context context) {
		super(context);
		initView();
	}

	public DiagramItem(@NonNull Context context,
			@Nullable AttributeSet attrs) {
		super(context, attrs);
		initView();
	}

	public DiagramItem(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		initView();
	}

	public DiagramItem(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr,
			int defStyleRes) {
		super(context, attrs, defStyleAttr, defStyleRes);
		initView();
	}

	private void initView(){
		LayoutInflater.from(getContext()).inflate(R.layout.item_diagram, this, true);
		tvValue = (TextView) findViewById(R.id.tv_value);
		mProgressBar = (VerticalProgress)findViewById(R.id.progress);
		mProgressBar.setMax(100);
		mProgressBar.setMin(0);
		mProgressBar.setProgress(0);
		tvTitle = (TextView) findViewById(R.id.tv_title);
	}

	public void setValue(String value){
		tvValue.setText(value);
	}


	public void setTitle(String title){
		tvTitle.setText(title);
	}

	public void setProgress(int progress){
		mProgressBar.setProgress(progress);
	}

}
