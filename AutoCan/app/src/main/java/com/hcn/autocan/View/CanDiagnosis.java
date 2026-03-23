package com.hcn.autocan.View;

import android.view.Gravity;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;

public class CanDiagnosis extends CanWindowBase{

	private static final String TAG = "CanDiagnosis";
	public String strDiags ="";
	public int strID;
	public int totalNum=0;
	public int curNum=0;
	Button mBtn = null;
	public CanDiagnosis(int resource) {
		super();
		SetLayout(resource,Gravity.CENTER);
		
	}
	
	@Override
	protected void Update() {
		//// TODO Auto-generated method stub
		TextView waringView = (TextView) mLayout.findViewById(R.id.DiagtextView);
		waringView.setText(strDiags);
	}

}
