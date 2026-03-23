package com.hcn.autocan.dogen.toyata;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DogenCrownInfoFragment extends BaseFragment implements OnClickListener{

    DogenToyataCrownCandata mCanbusData = null;
    
    TextView mSpeed = null;
    TextView mRotation = null;
    Button mSysLock = null;
    Button mPicture = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dogen_crown_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (DogenToyataCrownCandata) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        mSpeed = findViewById(R.id.tv_speed);
        mRotation = findViewById(R.id.tv_rotation);
        mSysLock = findViewById(R.id.btn_rear_syslock);
        mPicture = findViewById(R.id.btn_rear_pic);
        mSysLock.setOnClickListener(this);
        mPicture.setOnClickListener(this);
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanCarInfo==type) {
            if(mSpeed != null){
                mSpeed.setText(""+mCanbusData.mSpeed);
            }
            if(mRotation != null){
                mRotation.setText(""+mCanbusData.mRotation);
            }
            if(mSysLock != null){
                if(mCanbusData.mRearLock == 1){
                    mSysLock.setBackgroundResource(R.drawable.air_btn_bg_1);
                }else{
                    mSysLock.setBackgroundResource(R.drawable.air_btn_bg);
                }
            }
            if(mPicture != null){
                if(mCanbusData.mRearPicture == 1){
                    mPicture.setBackgroundResource(R.drawable.air_btn_bg_1);
                }else{
                    mPicture.setBackgroundResource(R.drawable.air_btn_bg);
                }
            }
        }
    }

    @Override
    public void onClick(View arg0) {
        // TODO Auto-generated method stub
        byte[] data = new byte[4];
        data[0] = (byte) 0x8b;
        data[1] = (byte) 0x02;
        switch(arg0.getId()){
            case R.id.btn_rear_syslock:
                data[2]= 0x01;
                data[3] = (byte) (1 - mCanbusData.mRearLock);
                break;
            case R.id.btn_rear_pic:
                data[2]= 0x02;
                data[3] =(byte) (1 - mCanbusData.mRearPicture);
                break;
          default:
              data[2]= 0x00;
              data[3] =0x00;
                break;
        }
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        String print = " ";
        for(int i=0; i<data.length; i++){
            print =print+ " "+String.format("%02x",data[i]);
        }
        Log.e("XYG", "sendData  "+print);
    }

}
