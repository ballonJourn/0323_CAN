package com.hcn.autocan.dogen.BYD;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class DogenBYDInfoFragment extends BaseFragment implements OnClickListener{

    DogenBYDCanData mCanbusData = null;
    
    TextView tvSpeed = null;
    TextView tvRotation = null;
    Button btnMcu = null;
    Button btnFlash = null;
    Button btnDigitalEq = null;
    Button btnAuxButton = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dogen_byd_s6sr_info;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (DogenBYDCanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        tvSpeed = findViewById(R.id.tv_speed);
        tvRotation = findViewById(R.id.tv_rotation);
        
        btnMcu = findViewById(R.id.btn_mcu);
        btnMcu.setOnClickListener(this);
        btnFlash = findViewById(R.id.btn_flash);
        btnFlash.setOnClickListener(this);
        btnDigitalEq = findViewById(R.id.btn_digital_eq);
        btnDigitalEq.setOnClickListener(this);
        btnAuxButton = findViewById(R.id.btn_aux_control);
        btnAuxButton.setOnClickListener(this);
        
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DJ_BYD_SR){
            btnDigitalEq.setVisibility(View.GONE);
            btnAuxButton.setVisibility(View.GONE);
            tvSpeed.setVisibility(View.GONE);
            tvRotation.setVisibility(View.GONE);
        }
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (DogenBYDCanData.CanCarInfo==type) {
            if(tvSpeed != null){
                tvSpeed.setText(""+mCanbusData.mSpeed);
            }
            if(tvRotation != null){
                tvRotation.setText(""+mCanbusData.mRotation);
            }
        }
    }

    
    private int mDigitalEq = 0;
    private int mAuxControl = 0;
    @Override
    public void onClick(View arg0) {
        // TODO Auto-generated method stub
        byte[] data = null;
        switch (arg0.getId()) {
            case R.id.btn_mcu:
                data = new byte[18];
                data[0] = (byte) 0x70;
                data[1] = (byte) 0x10;
                data[2] = (byte) 0x00;
                for(int i = 3; i <= 17;i++)
                    data[i] = (byte) (i-2);
                break;
            case R.id.btn_flash:
                data = new byte[18];
                data[0] = (byte) 0x70;
                data[1] = (byte) 0x10;
                data[2] = (byte) 0x01;
                for(int i = 3; i <= 17;i++)
                    data[i] = (byte) (i-2);
                break;
            case R.id.btn_digital_eq:
                data = new byte[4];
                data[0] = (byte) 0x85;
                data[1] = (byte) 0x02;
                data[2] = (byte) 0x01;
                if(mDigitalEq == 0){
                    data[3] = (byte) 0x01;
                    btnDigitalEq.setBackgroundResource(R.drawable.air_btn_bg_1);
                    mDigitalEq = 1;
                }else{
                    data[3] = (byte) 0x00;
                    btnDigitalEq.setBackgroundResource(R.drawable.air_btn_bg);
                    mDigitalEq = 0;
                }
                break;
            case R.id.btn_aux_control:
                data = new byte[4];
                data[0] = (byte) 0x85;
                data[1] = (byte) 0x02;
                data[2] = (byte) 0x02;
                if(mAuxControl == 0){
                    data[3] = (byte) 0x01;
                    btnAuxButton.setBackgroundResource(R.drawable.air_btn_bg_1);
                    mAuxControl = 1;
                }else{
                    data[3] = (byte) 0x00;
                    btnAuxButton.setBackgroundResource(R.drawable.air_btn_bg);
                    mAuxControl = 0;
                }
                break;
            default:
                
                break;
        }
        if(data != null){
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            data = null;
        }
        
    }
    

    

}
