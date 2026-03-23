package com.hcn.autocan.HCY.BYD;

import android.content.Intent;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;

import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.util.Util;

public class BYD_PM25_Window extends CanWindowBase{

	public BYD_PM25_Window(int resource){
		super();
		SetLayout(resource, Gravity.CENTER);
		ImageButton closedoorBtn = (ImageButton) mLayout
				.findViewById(R.id.closedoor);
		if (closedoorBtn != null) {
			closedoorBtn.setOnClickListener(new OnClickListener() {

				@Override
				public void onClick(View v) {
					// // TODO Auto-generated method stub
					HideMsg();

				}
			});
		}
	}
	
	@Override
	protected void Update() {
		// TODO Auto-generated method stub
		
	}

}
