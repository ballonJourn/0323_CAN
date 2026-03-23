package com.hcn.autocan.hiworld.Dongfeng;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

public class DFFDMX6CarInfoFragment extends BaseFragment {

    CanbusDataDFFDMX6 mCanbusData = null;
    
    TextView mRotationalSpeed = null;
    TextView mInstantSpeed = null;
    
    Button mCamera = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dffdmx6_car_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (CanbusDataDFFDMX6) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }

        mRotationalSpeed = findViewById(R.id.tv_rotational_speed);
        mInstantSpeed = findViewById(R.id.tv_instance_speed);
        mCamera = findViewById(R.id.btn_camera);
        if(mCamera != null)
            mCamera.setOnClickListener(new OnClickListener() {
                
                @Override
                public void onClick(View arg0) {
                    if(mActivity.getCanService().getBaseDecorder().mbackCarStatus != CanDataBaseDecorder.START){
                        byte[] data = new byte[4];
                        data[0] = (byte) 0x02;
                        data[1] = (byte) 0xFD;
                        data[2] = (byte) 0x02;
                        data[3] = (byte) 0x01;
                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                        
                        byte[] cmd = new byte[1];
                        cmd[0] = 0x01;
                        //OpandoraManager.getInstance().SndCmd4(0x6C, cmd, 0x01);//LBW
                        Log.i("XYG","sndCmd 01");
                    }
                }
            });
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanCarInfo==type) {
            if(mRotationalSpeed != null){
                mRotationalSpeed.setText(""+mCanbusData.mRotationalSpeed);
            }
            if(mInstantSpeed != null){
                mInstantSpeed.setText(""+mCanbusData.mInstantSpeed);
            }
        }
    }

}
