package com.hcn.autocan.bnr.Toyota;

import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.LogUtil;

import android.content.Context;
import android.view.View;
import android.view.View.OnClickListener;

import android.widget.ImageView;

public class CanRadarVedioWindow_360camera_toyota {
	private static final  String TAG = "AutoCan_360camera_toyota";
	View mLayout = null;
	Context mContext = null;
    private ImageView mPanorama_left_top = null;
    private ImageView mPanorama_left_bottom = null;
    private ImageView mPanorama_leftmid_bottom = null;
    private ImageView mPanorama_right_bottom = null;
    private ImageView mPanorama_right_top = null;
	
	private View mView = null;
    private CanDataBaseDecorder mCanDataBaseDecorder = null;
    
	public void initView_Toyota(View layout,Context context,CanDataBaseDecorder canbusData){
		LogUtil.i(TAG, "initView_Toyota");
		mLayout = layout;
		mContext = context;
		mCanDataBaseDecorder = canbusData;
		ToyotaOnClickListener toyotaOnClickListener = new ToyotaOnClickListener();
		
		mView = layout.findViewById(R.id.videoPanorama_toyota);
		if (mView != null) {
			mView.setVisibility(View.GONE);
			LogUtil.i(TAG, "initView_Toyota mView show GONE 1 ");
		}
		mPanorama_left_top = (ImageView)layout.findViewById(R.id.panorama_left_top);
		if (mPanorama_left_top != null) {
			mPanorama_left_top.setOnClickListener(toyotaOnClickListener);
		}
		
		mPanorama_left_bottom = (ImageView)layout.findViewById(R.id.panorama_left_bottom);
		if (mPanorama_left_bottom != null) {
			mPanorama_left_bottom.setOnClickListener(toyotaOnClickListener);
		}
		
		mPanorama_leftmid_bottom = (ImageView)layout.findViewById(R.id.panorama_leftmid_bottom);
		if (mPanorama_leftmid_bottom != null) {
			mPanorama_leftmid_bottom.setOnClickListener(toyotaOnClickListener);
		}
		
		mPanorama_right_bottom = (ImageView)layout.findViewById(R.id.panorama_right_bottom);
		if (mPanorama_right_bottom != null) {
			mPanorama_right_bottom.setOnClickListener(toyotaOnClickListener);
		}
		
		mPanorama_right_top = (ImageView)layout.findViewById(R.id.panorama_right_top);
		if (mPanorama_right_top != null) {
			mPanorama_right_top.setOnClickListener(toyotaOnClickListener);
		}
	}
	
	public void update(){
		LogUtil.i(TAG, "update_Toyota");
		CanbusData_Raise_Toyota data_Raise_Toyota = (CanbusData_Raise_Toyota)(mCanDataBaseDecorder.getCanbusData());
		if (data_Raise_Toyota == null) {
			return;
		}
		if (data_Raise_Toyota.m_bHaveAVM == 1) {
			if (mView != null) {
				mView.setVisibility(View.VISIBLE);
				LogUtil.i(TAG, "initView_Toyota mView show VISIBLE");
			}
		}
		else {
			if (mView != null) {
				mView.setVisibility(View.GONE);
				LogUtil.i(TAG, "initView_Toyota mView show GONE");
			}
		}
		
		
	}
	
	class ToyotaOnClickListener implements OnClickListener{

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			LogUtil.i(TAG, "ToyotaOnClickListener v id:" + v.getId());
			byte[] data = new byte[4];
			data[0] = (byte) 0x83;
			data[1] = (byte) 0x02;
			data[2] = (byte) 0x21;
			data[3] = (byte) 0x00;
			switch (v.getId()) {
			case R.id.panorama_right_top:
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_06) {
					data[3] = 6;
					mCanDataBaseDecorder.sendCmdToCan(data, 4);
				}
				break;
			case R.id.panorama_right_bottom:
				data[3] = 3;
				mCanDataBaseDecorder.sendCmdToCan(data, 4);
				break;
			case R.id.panorama_leftmid_bottom:
				if (CanApp.getCanBusType() != AutoCanBusType.eCBT_BNR_TOYOTA_06) {
					data[3] = 7;
					mCanDataBaseDecorder.sendCmdToCan(data, 4);
				}
				break;
			case R.id.panorama_left_top:
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_TOYOTA_06) {
					data[3] = 1;
					mCanDataBaseDecorder.sendCmdToCan(data, 4);
				}
				break;
			case R.id.panorama_left_bottom:
				data[3] = 2;
				mCanDataBaseDecorder.sendCmdToCan(data, 4);
				break;
			default:
				break;
			}
			
		}
	 }


}
