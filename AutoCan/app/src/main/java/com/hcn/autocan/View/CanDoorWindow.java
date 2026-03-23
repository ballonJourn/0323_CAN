package com.hcn.autocan.View;

import android.Configures.HConfig;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.HCNConstants;
import com.hcn.util.SetUpData;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;

public class CanDoorWindow extends CanWindowBase {

	private static final String TAG =MyContants.TAG+ "CanDoorWindow->";

	//// Data0
	public int mFront = 0;
	public int mRear = 0;
	public int mFrontLeft = 0;
	public int mFrontRight = 0;
	public int mRearLeft = 0;
	public int mRearRight = 0;
	public int mLouver = 0;//天窗

    public CanDoorWindow(int resource) {
        super();
        SetLayout(resource, Gravity.CENTER);

        ImageButton closedoorBtn = (ImageButton) mLayout.findViewById(R.id.closedoor);
        if (closedoorBtn != null) {
            closedoorBtn.setOnClickListener(new OnClickListener() {

                @Override
                public void onClick(View v) {
                    //// TODO Auto-generated method stub
                    HideMsg();
                }
            });
        }

	}

	public boolean isOpenDoor(){
		if(mFront == 1
		|| mRear == 1
		|| mFrontLeft == 1
		|| mFrontRight == 1
		|| mRearLeft == 1
		|| mRearRight == 1) {
			return true;
		}
		return false;
	}

	int mFrontLeft_study;
	int mFrontRight_study;
	int mRearLeft_study;
	int mRearRight_study;
	int mFront_study;
	int mRear_study;

	int mFrontLeft_id=R.id.leftfrontdoor;
	int mFrontRight_id=R.id.rightfrontdoor;
	int mRearLeft_id=R.id.leftreardoor;
	int mRearRight_id=R.id.rightreardoor;
	int mFront_id=R.id.frontdoor;
	int mRear_id=R.id.reardoor;

	/**
	 还原车门 ID
	 */
	public void cleanData(){
		mFrontLeft_id=R.id.leftfrontdoor;
		mFrontRight_id=R.id.rightfrontdoor;
		mRearLeft_id=R.id.leftreardoor;
		mRearRight_id=R.id.rightreardoor;
		mFront_id=R.id.frontdoor;
		mRear_id=R.id.reardoor;
	}
	@Override
	protected void Update() {
		//// TODO Auto-generated method stub
		//add lhr shield door func:the default value is false.
		shieldDoorInfo();

		//8257 360 车门适配
		Log.i(TAG,"door mRear "+mRear);
		Log.i(TAG,"door mFrontLeft "+mFrontLeft);
		Log.i(TAG,"door mFrontRight "+mFrontRight);
		Log.i(TAG,"door mRearLeft "+mRearLeft);
		Log.i(TAG,"door mRearRight "+mRearRight);
		if(SystemInfo.getInstance().isAC8257()
				||SystemInfo.getInstance().isAC8227L()
				||SystemInfo.getInstance().isMT8163()
				||SystemInfo.getInstance().isUIS8581()
				||SystemInfo.getInstance().isMT8321()
				||SystemInfo.getInstance().isSM6225()){
			dealDoorInfo();
		}
		//读取是否学习过车门
        mFrontLeft_study=(Integer) CanApp.GetInstance().GetSharedPreference().get("door_"+MyContants.DOOT_MAP[0][1],-1);
        mFrontRight_study=(Integer) CanApp.GetInstance().GetSharedPreference().get("door_"+MyContants.DOOT_MAP[1][1],-1);
        mRearLeft_study=(Integer) CanApp.GetInstance().GetSharedPreference().get("door_"+MyContants.DOOT_MAP[2][1],-1);
        mRearRight_study=(Integer) CanApp.GetInstance().GetSharedPreference().get("door_"+MyContants.DOOT_MAP[3][1],-1);
        mFront_study=(Integer) CanApp.GetInstance().GetSharedPreference().get("door_"+MyContants.DOOT_MAP[4][1],-1);
        mRear_study=(Integer) CanApp.GetInstance().GetSharedPreference().get("door_"+MyContants.DOOT_MAP[5][1],-1);

        if(mFront_study!=-1){
            mFront_id=changeDoor(R.id.frontdoor,mFront_study);
            Log.i(TAG,"mFront_id "+mFront_id);
        }

        if(mRear_study!=-1){
            mRear_id=changeDoor(R.id.reardoor,mRear_study);
            Log.i(TAG,"mRear_id "+mRear_id);
        }

        if(mFrontLeft_study!=-1) {
            mFrontLeft_id = changeDoor(R.id.leftfrontdoor,mFrontLeft_study);
            Log.i(TAG,"mFrontLeft_id "+mFrontLeft_id);
        }

        if(mFrontRight_study!=-1){
            mFrontRight_id=changeDoor(R.id.rightfrontdoor,mFrontRight_study);
            Log.i(TAG,"mFrontRight_id "+mFrontRight_id);
        }

       if(mRearLeft_study!=-1) {
           mRearLeft_id = changeDoor(R.id.leftreardoor,mRearLeft_study);
           Log.i(TAG,"mRearLeft_id "+mRearLeft_id);
       }

       if(mRearRight_study!=-1) {
           mRearRight_id = changeDoor(R.id.rightreardoor,mRearRight_study);
           Log.i(TAG,"mRearRight_id "+mRearRight_id);
       }

        
        SetViewVisible(mFront_id, (mFront == 1));
        SetViewVisible(mRear_id, (mRear == 1));
        SetViewVisible(mFrontLeft_id, (mFrontLeft == 1));
        SetViewVisible(mFrontRight_id, (mFrontRight == 1));
        SetViewVisible(mRearLeft_id, (mRearLeft == 1));
        SetViewVisible(mRearRight_id, (mRearRight == 1));
        SetViewVisible(R.id.louverdoor, (mLouver == 1));
        TextView waringView = (TextView) mLayout.findViewById(R.id.warningtext);
        if (waringView == null) {
            return;
        }
        if (mFrontLeft == 1 || mFrontRight == 1 || mRearLeft == 1 || mRearRight == 1) {

            waringView.setText(R.string.door_notclose);
        } else if (mFront == 1 && mRear != 1) {
            waringView.setText(R.string.door_fornt);
        } else if (mRear == 1 && mFront != 1) {
            waringView.setText(R.string.door_rearBox);
        } else if (mFront == 1 && mRear == 1) {
            waringView.setText(R.string.door_forntandrear);
        } else if (mLouver == 1) {
            waringView.setText(R.string.door_louver);
        } else {
            waringView.setText(R.string.door_closeOk);
        }
    }

    private void dealDoorInfo() {
        //加个屏蔽360  车门的开关。
         if(Util.getAvmCloseDoors()==1){
             Util.cleanAvmDoor();
             return;
         }

        if(mFront==0){

        }else if(mFront==1){

        }

        if(mRear==0){
            Utility.setSystemProperty(HCNConstants.DOOR_REAR,1+"");
        }else if(mRear==1){
            Utility.setSystemProperty(HCNConstants.DOOR_REAR,2+"");
        }
        if(mFrontLeft==0){
            Utility.setSystemProperty(HCNConstants.DOOR_LEFT_FRONT,1+"");
        }else if(mFrontLeft==1){
            Utility.setSystemProperty(HCNConstants.DOOR_LEFT_FRONT,2+"");
        }

        if(mFrontRight==0){
            Utility.setSystemProperty(HCNConstants.DOOR_RIGHT_FRONT,1+"");
        }else if(mFrontRight==1){
            Utility.setSystemProperty(HCNConstants.DOOR_RIGHT_FRONT,2+"");
        }

        if(mRearLeft==0){
            Utility.setSystemProperty(HCNConstants.DOOR_LEFT_REAR,1+"");
        }else if(mRearLeft==1){
            Utility.setSystemProperty(HCNConstants.DOOR_LEFT_REAR,2+"");
        }
        if(mRearRight==0){
            Utility.setSystemProperty(HCNConstants.DOOR_RIGHT_REAR,1+"");
        }else if(mRearRight==1){
            Utility.setSystemProperty(HCNConstants.DOOR_RIGHT_REAR,2+"");
        }
        Util.setProperties();
    }

	/**
	 根据学习的标志位 改变车门ID
	 */
	private  int changeDoor(int id_temp,int door_study){
		switch(door_study){
			case MyContants.DOOR_FRONT_LEFT: {
				mFrontLeft_id=id_temp;
				return R.id.leftfrontdoor;
			}
			case MyContants.DOOR_FRONT_RIGHT: {
				mFrontRight_id=id_temp;
				return R.id.rightfrontdoor;
			}
			case MyContants.DOOR_REAR_RIGHT: {
				mRearRight_id=id_temp;
				return R.id.rightreardoor;
			}
			case MyContants.DOOR_REAR_LEFT: {
				mRearLeft_id=id_temp;
				return R.id.leftreardoor;
			}
			case MyContants.DOOR_FRONT: {
				mFront_id=id_temp;
				return R.id.frontdoor;
			}
			case MyContants.DOOR_REAR: {
				mRear_id=id_temp;
				return R.id.reardoor;
			}
		}
		return -1;
	}
	public void shieldDoorInfo() {
		//0 屏蔽车门    1 显示车门
		try {
			int mode = Settings.System.getInt(CanApp.GetInstance().getContentResolver(), HConfig.can_ignore_doorinfo, 0);
			int mDrivingStatus = Settings.System.getInt(CanApp.GetInstance().getContentResolver(), CanDataBaseDecorder.DRIVING_APP_STATUS, 0);

			if( mDrivingStatus == 1) {
				mLayout.setVisibility(View.INVISIBLE);
			}else {
				if (mode == 0) {
					mLayout.setVisibility(View.INVISIBLE);
				} else {
					mLayout.setVisibility(View.VISIBLE);
				}
			}
		} catch (Exception e) {
			Log.e(TAG, "e:" + e.getMessage());
			mLayout.setVisibility(View.INVISIBLE);
		}
	}
	//end
	public void HideMsg() {
		//隐藏车门时 调用一次 车门属性设置 ，避免车门关闭时未设置车门属性
		dealDoorInfo();
		synchronized (this) {
			isCanReUpdata = false;
			handler.removeMessages(MessageUpdata);
			handler.removeMessages(MessageShowWithoutTimeout);
			handler.removeMessages(MessageShow);
			handler.sendEmptyMessage(MessageHide);
		}
	}
}
