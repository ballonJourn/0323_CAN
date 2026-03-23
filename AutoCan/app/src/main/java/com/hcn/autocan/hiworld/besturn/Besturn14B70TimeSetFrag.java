package com.hcn.autocan.hiworld.besturn;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class Besturn14B70TimeSetFrag extends BaseFragment implements OnClickListener{

    Button btn_add_hour = null;
    Button btn_dec_hour = null;
    Button btn_add_min = null;
    Button btn_dec_min = null;
    Button btn_mode_24 = null;
    Button btn_mode_12 = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.besturn_14b70_time;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        
        btn_add_hour = findViewById(R.id.btn_add_hour);
        btn_dec_hour = findViewById(R.id.btn_dec_hour);
        btn_add_min = findViewById(R.id.btn_add_min);
        btn_dec_min = findViewById(R.id.btn_dec_min);
        btn_mode_24 = findViewById(R.id.btn_mode24);
        btn_mode_12 = findViewById(R.id.btn_mode12);
        
        btn_add_hour.setOnClickListener(this);
        btn_dec_hour.setOnClickListener(this);
        btn_add_min.setOnClickListener(this);
        btn_dec_min.setOnClickListener(this);
        btn_mode_24.setOnClickListener(this);
        btn_mode_12.setOnClickListener(this);
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void onClick(View button) {
        // TODO Auto-generated method stub
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0x6E;
        switch(button.getId()){
            case R.id.btn_add_hour:
                data[2] = (byte) 0x06;
                data[3] = (byte) 0x01;
                break;
            case R.id.btn_dec_hour:
                data[2] = (byte) 0x06;
                data[3] = (byte) 0x02;
                break;
            case R.id.btn_add_min:
                data[2] = (byte) 0x07;
                data[3] = (byte) 0x01;
                break;
            case R.id.btn_dec_min:
                data[2] = (byte) 0x07;
                data[3] = (byte) 0x02;
                break;
            case R.id.btn_mode24:
                data[2] = (byte) 0x08;
                data[3] = (byte) 0x01;
                break;
            case R.id.btn_mode12:
                data[2] = (byte) 0x08;
                data[3] = (byte) 0x02;
                break;
                default:
                    data[2] = (byte) 0x00;
                    data[3] = (byte) 0x00;
                    break;
        }
        
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }

}
