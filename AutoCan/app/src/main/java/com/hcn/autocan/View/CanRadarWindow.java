package com.hcn.autocan.View;

import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager.LayoutParams;
import android.widget.ImageButton;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanDataBaseDecorder;

/**
 * 横向前雷达
 */
public class CanRadarWindow extends CanWindowBase {

	private static final String TAG = "Can_CanRadarWindow";

	public int mFrontLeft = 8;
	public int mFrontRight = 8;
	public int mFrontMidLeft = 8;
	public int mFrontMidRight = 8;
	public int mFrontLeftWide = 8;
	public int mFrontRightWide = 8;
	public int mFrontLeftMidWide = 8;
	public int mFrontRightMidWide = 8;

	public int mRearLeft = 8;
	public int mRearRight = 8;
	public int mRearMidLeft = 8;
	public int mRearMidRight = 8;
	public int mRearLeftWide = 8;
	public int mRearRightWide = 8;
	public int mRearLeftMidWide = 8;
	public int mRearRightMidWide = 8;
	public int mRadarPark = 0; ////

	public String radarText;



	int mChangLayout = 2;
	boolean mChangFirst = true;

	ImageButton closeBtn = null;
	public TextView radarTextView = null;
	/**
	 * 是否手动关闭雷达界面
	 */
	public  boolean isManualClosed = false;
	public void clearData() {
		if (RadarView.getIsRardar_16()) {
			mFrontLeft = 0;
			mFrontRight = 0;
			mFrontMidLeft = 0;
			mFrontMidRight = 0;
			mFrontLeftWide = 0;
			mFrontRightWide = 0;
			mFrontLeftMidWide = 0;
			mFrontRightMidWide = 0;

			mRearLeft = 0;
			mRearRight = 0;
			mRearMidLeft = 0;
			mRearMidRight = 0;
			mRearLeftWide = 0;
			mRearRightWide = 0;
			mRearLeftMidWide = 0;
			mRearRightMidWide = 0;
		}
		else {
			mFrontLeft = 8;
			mFrontRight = 8;
			mFrontMidLeft = 8;
			mFrontMidRight = 8;
			mFrontLeftWide = 8;
			mFrontRightWide = 8;

			mRearLeft = 8;
			mRearRight = 8;
			mRearMidLeft = 8;
			mRearMidRight = 8;
			mRearLeftWide = 8;
			mRearRightWide = 8;
		}
	}

	public CanRadarWindow(int resource) {
		super();
		clearData();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360){
			SetLayout(resource, Gravity.CENTER, 2, LayoutParams.TYPE_SYSTEM_ERROR);
		}else {
			SetLayout(resource, Gravity.CENTER, 2, LayoutParams.TYPE_PHONE);
		}
		closeBtn = (ImageButton) mLayout.findViewById(R.id.closeradar);
		radarTextView = mLayout.findViewById(R.id.radar_text);
		if (closeBtn != null) {
			closeBtn.setOnClickListener(new OnClickListener() {

				@Override
				public void onClick(View v) {
					//// TODO Auto-generated method stub
					isManualClosed = true;
					HideMsg();
				}
			});
		}
	}

	/**
	 * 0 默认
	 * 1 关闭
	 * @return
	 */
	public int getParkRadarFlag(){
		int park_radar_flag= Settings.System.getInt(CanApp.GetInstance()
				.getContentResolver(), CanDataBaseDecorder.PARK_RADAR, CanDataBaseDecorder.default_park_radar_value) ;
		return park_radar_flag;
	}

	@Override
	protected void Show(int Millis) {
		if (getParkRadarFlag() != 1){
			ShowWithoutTimeout();
			if (Millis == 0x00) {
				handler.sendEmptyMessageDelayed(MessageHide, 3000);
			} else {
				handler.sendEmptyMessageDelayed(MessageHide, Millis);
			}
		}
	}

	@Override
	protected void Update() {
		//// TODO Auto-generated method stub
		if( getParkRadarFlag()==1){
			HideMsg();
			return;
		}
		radarTextView.setText(radarText);
		Log.i("RadarView", "RadarView Update");
		RadarView mRadarview = (RadarView) mLayout.findViewById(R.id.radarview1);
		if (mRadarview != null){
			if (mChangFirst) {
				mRadarview.setTYPE(mChangLayout);
				mChangFirst = false;
			}
			if (RadarView.getIsRardar_16()) {
				byte[] data = { (byte) mFrontLeftMidWide,(byte) mFrontLeftWide,
						(byte) mFrontLeft,(byte) mFrontRight,
						(byte) mFrontRightWide,(byte) mFrontRightMidWide,
						(byte) mFrontMidLeft, (byte) mFrontMidRight,
						(byte) mRearRightWide,(byte) mRearRightMidWide,
						(byte) mRearRight,(byte) mRearLeft,
						(byte) mRearLeftWide, (byte)mRearLeftMidWide,
						(byte) mRearMidLeft, (byte) mRearMidRight,
				};
				mRadarview.setRadarData_16(data);
			} else {
				byte[] data = {(byte) mFrontLeftWide,(byte) mFrontLeft,(byte) mFrontMidLeft,(byte) mFrontMidRight,(byte) mFrontRight,(byte) mFrontRightWide,
						(byte) mRearLeftWide,(byte) mRearLeft,(byte) mRearMidLeft,(byte) mRearMidRight,(byte) mRearRight,(byte) mRearRightWide};
				mRadarview.setRadarData(data);
			}
			//对于非16雷达 当雷达等级都为8-无 隐藏弹窗 20250303售后添加 会影响泊车雷达功能屏蔽
//			if (!RadarView.getIsRardar_16() && (mFrontLeft+mFrontMidLeft+mFrontMidRight+mFrontRight +mRearLeft+mRearMidLeft+mRearMidRight+mRearRight) == 64){
//				HideMsg();
//			}
		};
	}

	public void setCloseRadarVisible(boolean visible){
		if(closeBtn!=null){
			if(visible){
				closeBtn.setVisibility(View.VISIBLE);
			}else{
				closeBtn.setVisibility(View.GONE);
			}
		}
	}
}
