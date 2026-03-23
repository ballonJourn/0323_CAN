package com.hcn.autocan.View;

import android.view.Gravity;
import android.view.WindowManager.LayoutParams;

import com.hcn.autocan.R;
/**
 * 竖向前雷达，不接受点击事件
 */
public class FrontRadarWindow extends CanWindowBase {
	
	private static final String TAG = "CanRadarWindow";
	
	public int mFrontLeft = 8;
	public int mFrontRight = 8;
	public int mFrontMidLeft = 8;
	public int mFrontMidRight = 8;
	public int mFrontLeftWide = 8;
	public int mFrontRightWide = 8;
	
	public int mRearLeft = 8;
	public int mRearRight = 8;
	public int mRearMidLeft = 8;
	public int mRearMidRight = 8;
	public int mRearLeftWide = 8;
	public int mRearRightWide = 8;
	public int mRadarPark = 0; ////
	


	int mChangLayout = 1; //竖直显示
	boolean mChangFirst = true;
	
	public FrontRadarWindow(int resource) {
		super();
		SetLayout(resource,Gravity.RIGHT|Gravity.CENTER_VERTICAL ,0,LayoutParams.TYPE_PHONE,false);	
	}
	
	
	
	@Override
	protected void Update() {
		//// TODO Auto-generated method stub
		RadarView mRadarview = (RadarView) mLayout.findViewById(R.id.radarview1);
		if (mRadarview != null){
			if (mChangFirst) {
				mRadarview.setTYPE(mChangLayout);
				mChangFirst = false;
			}
			
			byte[] data = {(byte) mFrontLeftWide,(byte) mFrontLeft,(byte) mFrontMidLeft,(byte) mFrontMidRight,(byte) mFrontRight,(byte) mFrontRightWide,
					(byte) mRearLeftWide,(byte) mRearLeft,(byte) mRearMidLeft,(byte) mRearMidRight,(byte) mRearRight,(byte) mRearRightWide};
			mRadarview.setRadarData(data);
			
		};
	}

}
