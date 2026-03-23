package com.hcn.autocan.dogen.honda;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Daojun7YageInfoFragment extends BaseFragment implements OnClickListener{

    CanbusDataDaogen mCanbusData = null;
    
    Button btnSingle = null;
    Button btnDouble = null;
    TextView tvSpeed = null;
    TextView tvRotation = null;
    
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.daojun7yage_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (CanbusDataDaogen) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        btnSingle = findViewById(R.id.btn_single);
        btnDouble = findViewById(R.id.btn_double);
        btnSingle.setOnClickListener(this);
        btnDouble.setOnClickListener(this);
        
        tvSpeed = findViewById(R.id.tv_speed);
        tvRotation = findViewById(R.id.tv_rotation);
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanCarInfo==type) {
            if(tvSpeed != null){
                tvSpeed.setText(""+mCanbusData.mCarSpeed);
            }
            if(tvRotation != null){
                tvRotation.setText(""+mCanbusData.mCarRotation);
            }
        }
    }

    @Override
    public void onClick(View button) {
        // TODO Auto-generated method stub
        byte[] data = new byte[6];
        data[0] = (byte) 0x72;
        data[1] = (byte) 0x04;
        switch(button.getId()){
            case R.id.btn_single:
                data[2] = (byte) 0x04;
                data[3] = (byte) 0x02;
                data[4] = (byte) 0x01;
                data[5] = (byte) 0x01;
                break;
            case R.id.btn_double:
                data[2] = (byte) 0x04;
                data[3] = (byte) 0x02;
                data[4] = (byte) 0x02;
                data[5] = (byte) 0x01;
                break;
            default:
                data[2] = (byte) 0x00;
                data[3] = (byte) 0x00;
                data[4] = (byte) 0x00;
                data[5] = (byte) 0x00;
                 break;
        }
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }

}
