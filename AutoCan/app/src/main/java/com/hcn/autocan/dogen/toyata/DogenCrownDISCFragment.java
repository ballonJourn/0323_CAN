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

public class DogenCrownDISCFragment extends BaseFragment implements OnClickListener{

    DogenToyataCrownCandata mCanbusData = null;
    
    TextView disk1, disk2, disk3, disk4, disk5, disk6, cdNum, curNum, min, sec = null;
    Button btnRPT, btnRAND, btnSCAN, btnDISC_RPT, btnDISCRAND = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dogen_crown_disc;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (DogenToyataCrownCandata) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        
        disk1  = findViewById(R.id.dogen_disk1_state);
        disk2  = findViewById(R.id.dogen_disk2_state);
        disk3  = findViewById(R.id.dogen_disk3_state);
        disk4  = findViewById(R.id.dogen_disk4_state);
        disk5  = findViewById(R.id.dogen_disk5_state);
        disk6  = findViewById(R.id.dogen_disk6_state);
        cdNum = findViewById(R.id.dogen_cd_num);
        curNum = findViewById(R.id.dogen_cur_num);
        min = findViewById(R.id.dogen_minute);
        sec = findViewById(R.id.dogen_second);
        
        btnRPT = findViewById(R.id.dogen_rpt);
        btnRPT.setOnClickListener(this);
        btnRAND = findViewById(R.id.dogen_rand);
        btnRAND.setOnClickListener(this);
        btnSCAN = findViewById(R.id.dogen_scan);
        btnSCAN.setOnClickListener(this);
        btnDISC_RPT = findViewById(R.id.dogen_disc_rpt);
        btnDISC_RPT.setOnClickListener(this);
        btnDISCRAND = findViewById(R.id.dogen_disc_rand);
        btnDISCRAND.setOnClickListener(this);
        
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanCDType==type) {
            if (disk1 != null) {
                String status = getStatus(mCanbusData.mDisk1);
                disk1.setText(status);
            }
            if (disk2 != null) {
                String status = getStatus(mCanbusData.mDisk2);
                disk2.setText(status);
            }
            if (disk3 != null) {
                String status = getStatus(mCanbusData.mDisk3);
                disk3.setText(status);
            }
            if (disk4 != null) {
                String status = getStatus(mCanbusData.mDisk4);
                disk4.setText(status);
            }
            if (disk5 != null) {
                String status = getStatus(mCanbusData.mDisk5);
                disk5.setText(status);
            }
            if (disk6 != null) {
                String status = getStatus(mCanbusData.mDisk6);
                disk6.setText(status);
            }

            if (cdNum != null) {
                cdNum.setText(mCanbusData.mDISCnum + "");
            }
            if (curNum != null) {
                curNum.setText(mCanbusData.mCurrentNum + "/"+mCanbusData.mTotalNum);
            }
            if (min != null) {
                min.setText(mCanbusData.mCurrentMinute + "");
            }
            if (sec != null) {
                sec.setText(mCanbusData.mCurrentSecond + "");
            }

            if (btnRPT != null) {
                if (mCanbusData.mRPT == 1) {
                    btnRPT.setBackgroundResource(R.drawable.air_btn_bg_1);
                } else {
                    btnRPT.setBackgroundResource(R.drawable.air_btn_bg);
                }
            }
            if (btnRAND != null) {
                if (mCanbusData.mRAND == 1) {
                    btnRAND.setBackgroundResource(R.drawable.air_btn_bg_1);
                } else {
                    btnRAND.setBackgroundResource(R.drawable.air_btn_bg);
                }
            }
            if (btnSCAN != null) {
                if (mCanbusData.mSCAN == 1) {
                    btnSCAN.setBackgroundResource(R.drawable.air_btn_bg_1);
                } else {
                    btnSCAN.setBackgroundResource(R.drawable.air_btn_bg);
                }
            }
            if (btnDISC_RPT != null) {
                if (mCanbusData.mDISC_RPT == 1) {
                    btnDISC_RPT.setBackgroundResource(R.drawable.air_btn_bg_1);
                } else {
                    btnDISC_RPT.setBackgroundResource(R.drawable.air_btn_bg);
                }
            }
            if (btnDISCRAND != null) {
                if (mCanbusData.mDISC_RAND == 1) {
                    btnDISCRAND.setBackgroundResource(R.drawable.air_btn_bg_1);
                } else {
                    btnDISCRAND.setBackgroundResource(R.drawable.air_btn_bg);
                }
            }
        }
    }
    
    private String getStatus(int data){
        String status = "";
        switch(data){
            case 0:
                status = getString(R.string.dogen_crown_no_disk);
                break;
            case 1:
                status = getString(R.string.dogen_crown_cd);
                break;
            case 2:
                status = getString(R.string.dogen_crown_dvd);
                break;
            case 3:
                status = getString(R.string.dogen_crown_loading);
                break;
        }
        return status;
    }

    

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        byte[] data = new byte[4];
        data[0] = (byte) 0x8a;
        data[1] = (byte) 0x02;
        switch(v.getId()){
            case R.id.dogen_rpt:
                data[2] = (byte) 0x11;
                data[3] = (byte) (1 - mCanbusData.mRPT);
                break;
            case R.id.dogen_rand:
                data[2] = (byte) 0x12;
                data[3] = (byte) (1 - mCanbusData.mRAND);
                break;
            case R.id.dogen_scan:
                data[2] = (byte) 0x13;
                data[3] = (byte) (1 - mCanbusData.mSCAN);
                break;
            case R.id.dogen_disc_rpt:
                data[2] = (byte) 0x08;
                data[3] = (byte) (1 - mCanbusData.mDISC_RPT);
                break;
            case R.id.dogen_disc_rand:
                data[2] = (byte) 0x09;
                data[3] = (byte) (1 - mCanbusData.mDISC_RAND);
                break;
                default:
                    data[2] = (byte) 0x00;
                    data[3] = (byte) 0x00;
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
