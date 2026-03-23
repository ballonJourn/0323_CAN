package com.hcn.autocan.RSW.BYD;


import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import org.w3c.dom.Text;


public class RSW_BYD_Fully_PM25_Fragment extends BaseFragment implements View.OnClickListener {

    private Button car_in_check_btn, car_out_check_btn, acc_check_btn,
            door_check_btn, rsw_30min_check_btn;

    private TextView value_in_txt, value_out_txt, rank_in_txt, rank_out_txt,
            super_high_alarm_txt,warning_status_txt;

    private RSW_BYD_Fully_Compatible_Data data;
    private RSW_BYD_Fully_Compatible_Decoder decoder;


    @Override
    protected int setLayoutResouceId() {
        if (mActivity != null && mActivity.getCanService() != null) {
            decoder = (RSW_BYD_Fully_Compatible_Decoder) mActivity.getCanService().getBaseDecorder();
            data = (RSW_BYD_Fully_Compatible_Data) decoder.getCanbusData();
        }
        return R.layout.fragment_rsw_byd_fully_pm25;
    }

    @Override
    protected void initView() {

        car_in_check_btn = findViewById(R.id.car_in_check_btn);
        car_out_check_btn = findViewById(R.id.car_out_check_btn);
        acc_check_btn = findViewById(R.id.acc_check_btn);
        door_check_btn = findViewById(R.id.door_check_btn);
        rsw_30min_check_btn = findViewById(R.id.rsw_30min_check_btn);

        value_in_txt = findViewById(R.id.value_in_txt);
        value_out_txt = findViewById(R.id.value_out_txt);
        rank_in_txt = findViewById(R.id.rank_in_txt);
        rank_out_txt = findViewById(R.id.rank_out_txt);
        super_high_alarm_txt = findViewById(R.id.super_high_alarm_txt);
        warning_status_txt = findViewById(R.id.warning_status_txt);


        car_in_check_btn.setOnClickListener(this);
        car_out_check_btn.setOnClickListener(this);
        acc_check_btn.setOnClickListener(this);
        door_check_btn.setOnClickListener(this);
        rsw_30min_check_btn.setOnClickListener(this);

    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            updateUI();
        }
    }

    @Override
    protected void initData(Bundle arguments) {
        updateUI();
    }

    @Override
    public void Refresh(int type, int canID) {
        if (type == CanBaseData.CanPM) {
            updateUI();
        }
    }

    private void updateUI() {

        if (data == null) return;

        car_in_check_btn.setText(data.getCar_int_check() == 1 ?
                getString(R.string.rsw_open) : getString(R.string.rsw_close));
        car_out_check_btn.setText(data.getCar_out_check() == 1 ?
                getString(R.string.rsw_open) : getString(R.string.rsw_close));
        acc_check_btn.setText(data.getAcc_check() == 1 ?
                getString(R.string.rsw_open) : getString(R.string.rsw_close));
        door_check_btn.setText(data.getOpen_door_check() == 1 ?
                getString(R.string.rsw_open) : getString(R.string.rsw_close));
        rsw_30min_check_btn.setText(data.getRsw_30min_check() == 1 ?
                getString(R.string.rsw_open) : getString(R.string.rsw_close));

        value_in_txt.setText(String.valueOf(data.getCar_in_value()));
        value_out_txt.setText(String.valueOf(data.getCar_out_value()));
        rank_in_txt.setText(getLevel(data.getCar_in_level()));
        rank_out_txt.setText(getLevel(data.getCar_out_level()));


        super_high_alarm_txt = findViewById(R.id.super_high_alarm_txt);
        warning_status_txt = findViewById(R.id.warning_status_txt);

        if(data.getSuper_high_alarm() == 0){
            super_high_alarm_txt.setText(getString(R.string.super_high_alarm_0));
        }else if(data.getSuper_high_alarm() == 1){
            super_high_alarm_txt.setText(getString(R.string.super_high_alarm_1));
        }

        if(data.getWarning_status() == 0){
            warning_status_txt.setText(getString(R.string.warning_status_0));
        }else if(data.getWarning_status() == 1){
            warning_status_txt.setText(getString(R.string.warning_status_1));
        }else if(data.getWarning_status() == 2){
            warning_status_txt.setText(getString(R.string.warning_status_2));
        }
    }


    @Override
    public void onClick(View v) {

        String cmd = "";

        switch (v.getId()) {

            case R.id.car_in_check_btn:

                if (getString(R.string.rsw_open).contentEquals(car_in_check_btn.getText())) {
                    cmd = "93020100";
                } else {
                    cmd = "93020101";
                }
                break;
            case R.id.car_out_check_btn:

                if (getString(R.string.rsw_open).contentEquals(car_in_check_btn.getText())) {
                    cmd = "93020200";
                } else {
                    cmd = "93020201";
                }

                break;

            case R.id.acc_check_btn:

                if (getString(R.string.rsw_open).contentEquals(car_in_check_btn.getText())) {
                    cmd = "93020300";
                } else {
                    cmd = "93020301";
                }

                break;

            case R.id.door_check_btn:

                if (getString(R.string.rsw_open).contentEquals(car_in_check_btn.getText())) {
                    cmd = "93020400";
                } else {
                    cmd = "93020401";
                }

                break;

            case R.id.rsw_30min_check_btn:

                if (getString(R.string.rsw_open).contentEquals(car_in_check_btn.getText())) {
                    cmd = "93020500";
                } else {
                    cmd = "93020501";
                }

                break;
        }

        if (!TextUtils.isEmpty(cmd))
            decoder.sendStringCmd(cmd);

    }

    private String getLevel(int level) {

        switch (level) {
            case 0:
                return getString(R.string.rsw_pm25_level_0);
            case 1:
                return getString(R.string.rsw_pm25_level_1);
            case 2:
                return getString(R.string.rsw_pm25_level_2);
            case 3:
                return getString(R.string.rsw_pm25_level_3);
            case 4:
                return getString(R.string.rsw_pm25_level_4);
            case 5:
                return getString(R.string.rsw_pm25_level_5);
            case 6:
                return getString(R.string.rsw_pm25_level_6);
            default:
                return getString(R.string.rsw_pm25_level_0);
        }
    }
}
