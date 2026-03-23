package com.hcn.autocan.luzheng.lexusis;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;


public class FragmentCDLexusisToyota extends BaseFragment implements View.OnClickListener {

    CanbusData_Raise_Toyota mCanbusData = null;

    TextView current_disk, disk_state, disk1, disk2, disk3, disk4, disk5, disk6,
            repeat_state, radom_state, current_total_track, current_time;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.bnr_12crown_cd_frag;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if (mActivity.getCanService() != null) {
            mCanbusData = (CanbusData_Raise_Toyota) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        current_disk = findViewById(R.id.current_disk);
        disk_state = findViewById(R.id.disk_state);
        disk1 = findViewById(R.id.disk1);
        disk2 = findViewById(R.id.disk2);
        disk3 = findViewById(R.id.disk3);
        disk4 = findViewById(R.id.disk4);
        disk5 = findViewById(R.id.disk5);
        disk6 = findViewById(R.id.disk6);
        repeat_state = findViewById(R.id.repeat_state);
        radom_state = findViewById(R.id.radom_state);
        current_total_track = findViewById(R.id.current_total_track);
        current_time = findViewById(R.id.current_time);
        //
        findViewById(R.id.BtnRadom).setOnClickListener(this);
        findViewById(R.id.BtnRepeat).setOnClickListener(this);
        findViewById(R.id.BtnPrev).setOnClickListener(this);
        findViewById(R.id.BtnNext).setOnClickListener(this);
        findViewById(R.id.BtnBack).setOnClickListener(this);
        findViewById(R.id.BtnForward).setOnClickListener(this);
        findViewById(R.id.BtnPreDisk).setOnClickListener(this);
        findViewById(R.id.BtnNextDisk).setOnClickListener(this);

    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (type == CanBaseData.CanCDType) {

            current_disk.setText("" + mCanbusData.currentDisk);
            switch (mCanbusData.diskState) {
                case 0x00:
                    disk_state.setText(getResources().getString(R.string.idle));
                    break;
                case 0x01:
                    disk_state.setText(getResources().getString(R.string.loading));
                    break;
                case 0x02:
                    disk_state.setText(getResources().getString(R.string.wait));
                    break;
                case 0x03:
                    disk_state.setText(getResources().getString(R.string.reading_disk));
                    break;
                case 0x04:
                    disk_state.setText(getResources().getString(R.string.play));
                    break;
                case 0x05:
                    disk_state.setText(getResources().getString(R.string.eject));
                    break;
                case 0x0F:
                    disk_state.setText("ERROR : " + mCanbusData.errStatus);
                    break;

            }
            if (mCanbusData.disk1Status == 1) {
                disk1.setText(getResources().getString(R.string.have_disc));
            } else {
                disk1.setText(getResources().getString(R.string.no_disc));
            }
            if (mCanbusData.disk2Status == 1) {
                disk2.setText(getResources().getString(R.string.have_disc));
            } else {
                disk2.setText(getResources().getString(R.string.no_disc));
            }
            if (mCanbusData.disk3Status == 1) {
                disk3.setText(getResources().getString(R.string.have_disc));
            } else {
                disk3.setText(getResources().getString(R.string.no_disc));
            }
            if (mCanbusData.disk4Status == 1) {
                disk4.setText(getResources().getString(R.string.have_disc));
            } else {
                disk4.setText(getResources().getString(R.string.no_disc));
            }
            if (mCanbusData.disk5Status == 1) {
                disk5.setText(getResources().getString(R.string.have_disc));
            } else {
                disk5.setText(getResources().getString(R.string.no_disc));
            }
            if (mCanbusData.disk6Status == 1) {
                disk6.setText(getResources().getString(R.string.have_disc));
            } else {
                disk6.setText(getResources().getString(R.string.no_disc));
            }

            if (mCanbusData.repeatState == 0) {
                repeat_state.setText(getResources().getString(R.string.repeat_1));
            } else if (mCanbusData.repeatState == 1) {
                repeat_state.setText(getResources().getString(R.string.repeat_2));
            } else if (mCanbusData.repeatState == 2) {
                repeat_state.setText(getResources().getString(R.string.repeat_3));
            }

            if (mCanbusData.randomState == 0) {
                radom_state.setText(getResources().getString(R.string.random_1));
            } else if (mCanbusData.randomState == 1) {
                radom_state.setText(getResources().getString(R.string.random_2));
            }

            current_total_track.setText(mCanbusData.currentSong + "/" + mCanbusData.totalSong);
            current_time.setText(mCanbusData.currentTimeH + ":" + mCanbusData.currentTimeM + ":" + mCanbusData.currentTimeS);
        }
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        byte[] data = new byte[4];
        data[0] = (byte) 0x83;
        data[1] = 0x02;
        data[2] = 0x00;
        data[3] = 0x00;
        switch (v.getId()) {
            case R.id.BtnRadom:
                data[2] = 0x10;
                break;
            case R.id.BtnRepeat:
                data[2] = 0x11;
                break;
            case R.id.BtnPrev:
                data[2] = 0x14;
                break;
            case R.id.BtnNext:
                data[2] = 0x13;
                break;
            case R.id.BtnBack://实际是上一碟
                data[2] = 0x16;
                break;
            case R.id.BtnForward:
                data[2] = 0x15;
                break;
            case R.id.BtnPreDisk://实际是快退
                data[2] = 0x19;
                break;
            case R.id.BtnNextDisk:
                data[2] = 0x18;
                break;
        }
        if (mActivity.getCanService() != null) {
            mActivity.getCanService().getBaseDecorder()
                    .sendCmdToCan(data, data.length);
        }
    }


}
