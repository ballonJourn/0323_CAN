package com.hcn.autocan.RSW.Mazda;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

public class RSW_Mazda_DVD_Fragment extends BaseFragment implements
        View.OnClickListener {

    public static final String TAG = RSW_Mazda_DVD_Fragment.class
            .getSimpleName();

    private RSW_Mazda_Data rsw_mazda_data;
    private RSW_Mazda_Decoder rsw_mazda_decoder;

    private Button dvd_double_btn, dvd_single_btn, radio_decimal_btn;
    private Button rdm_btn, rpt_btn, st_btn, usb_btn, disc_in_btn;

    @Override
    protected int setLayoutResouceId() {
        rsw_mazda_decoder = (RSW_Mazda_Decoder) mActivity.getCanService()
                .getBaseDecorder();
        rsw_mazda_data = (RSW_Mazda_Data) rsw_mazda_decoder.getCanbusData();
        return R.layout.rsw_mazda_cd_fragment;
    }

    @Override
    protected void initView() {
        dvd_double_btn = (Button) findViewById(R.id.display_double_quotes);
        dvd_single_btn = (Button) findViewById(R.id.display_single_quotes);
        radio_decimal_btn = (Button) findViewById(R.id.display_decimal_point);
        rdm_btn = (Button) findViewById(R.id.display_RDM);
        rpt_btn = (Button) findViewById(R.id.display_RPT);
        st_btn = (Button) findViewById(R.id.display_ST);
        usb_btn = (Button) findViewById(R.id.display_USB);
        disc_in_btn = (Button) findViewById(R.id.display_DISC_IN);

        dvd_double_btn.setOnClickListener(this);
        dvd_single_btn.setOnClickListener(this);
        radio_decimal_btn.setOnClickListener(this);
        rdm_btn.setOnClickListener(this);
        rpt_btn.setOnClickListener(this);
        st_btn.setOnClickListener(this);
        usb_btn.setOnClickListener(this);
        disc_in_btn.setOnClickListener(this);
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            updateUI();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (type == CanBaseData.CanCDType) {
            updateUI();
        }
    }

    @Override
    public void onClick(View v) {

        byte [] cmd = new byte[4];
        cmd[0] = (byte) 0x82;
        cmd[1] = (byte) 0x02;
        cmd[3] = (byte) 0x00;

        byte [] temp = new byte [8];
        temp[0] = (byte) rsw_mazda_data.getDoubleQuotationMarks();
        temp[1] = (byte) rsw_mazda_data.getSingleQuotationMarks();
        temp[2] = (byte) rsw_mazda_data.getRadioPoint();
        temp[3] = (byte) rsw_mazda_data.getRdm();
        temp[4] = (byte) rsw_mazda_data.getRpt();
        temp[5] = (byte) rsw_mazda_data.getSt();
        temp[6] = (byte) rsw_mazda_data.getUsb();
        temp[7] = (byte) rsw_mazda_data.getDiscIn();

        switch (v.getId()) {

            case R.id.display_double_quotes:

                if (getString(R.string.not_show).contentEquals(dvd_double_btn.getText())) {
                    temp[0] = 1;
                } else {
                    temp[0] = 0;
                }
                rsw_mazda_data.setDoubleQuotationMarks(temp[0]);

                break;

            case R.id.display_single_quotes:


                if (getString(R.string.not_show).contentEquals(dvd_single_btn.getText())) {
                    temp[1] = 1;
                } else {
                    temp[1] = 0;
                }
                rsw_mazda_data.setSingleQuotationMarks(temp[1]);
                break;


            case R.id.display_decimal_point:

                if (getString(R.string.not_show).contentEquals(radio_decimal_btn.getText())) {
                    temp[2] = 1;
                } else {
                    temp[2] = 0;
                }
                rsw_mazda_data.setRadioPoint( temp[2]);
                break;

            case R.id.display_RDM:

                if (getString(R.string.not_show).contentEquals(rdm_btn.getText())) {
                    temp[3] = 1;
                } else {
                    temp[3] = 0;
                }
                rsw_mazda_data.setRdm(temp[3]);
                break;

            case R.id.display_RPT:

                if (getString(R.string.not_show).contentEquals(rpt_btn.getText())) {
                    temp[4] = 1;
                } else {
                    temp[4] = 0;
                }
                rsw_mazda_data.setRpt(temp[4]);
                break;


            case R.id.display_ST:

                if (getString(R.string.not_show).contentEquals(st_btn.getText())) {
                    temp[5] = 1;
                } else {
                    temp[5] = 0;
                }
                rsw_mazda_data.setSt(temp[5]);
                break;

            case R.id.display_USB:

                if (getString(R.string.not_show).contentEquals(usb_btn.getText())) {
                    temp[6] = 1;
                } else {
                    temp[6] = 0;
                }
                rsw_mazda_data.setUsb(temp[6]);
                break;

            case R.id.display_DISC_IN:

                if (getString(R.string.not_show).contentEquals(disc_in_btn.getText())) {
                    temp[7] = 1;
                } else {
                    temp[7] = 0;
                }
                rsw_mazda_data.setDiscIn(temp[7]);
                break;

            default:
                return;
        }
        String tempStr = ConvertHelper.byte2HexString(temp);
        Log.d(TAG, "onClick: tempStr==="+tempStr);

        cmd[2] = getCmd2(temp);
        Log.d(TAG, "onClick: cmd[2]==="+String.valueOf(cmd[2]& 0xFF));
        rsw_mazda_decoder.send(cmd);


        updateUI();
    }

    private byte  getCmd2 (byte [] temp ){
        byte cmd2 = 0;
        for (int i = 0; i <temp.length; i++) {
            if(i != 0) cmd2 = (byte) (cmd2 <<1);
            cmd2 = (byte) (cmd2 | temp[i]);

        }
        return cmd2;
    }

    private void updateUI() {

        Log.d(TAG, "updateUI: ");

        if (rsw_mazda_data.getDoubleQuotationMarks() == 0) {
            dvd_double_btn.setText(getString(R.string.not_show));
        } else {
            dvd_double_btn.setText(getString(R.string.show));
        }

        if (rsw_mazda_data.getSingleQuotationMarks() == 0) {
            dvd_single_btn.setText(getString(R.string.not_show));
        } else {
            dvd_single_btn.setText(getString(R.string.show));
        }

        if (rsw_mazda_data.getRadioPoint() == 0) {
            radio_decimal_btn.setText(getString(R.string.not_show));
        } else {
            radio_decimal_btn.setText(getString(R.string.show));
        }

        if (rsw_mazda_data.getRdm() == 0) {
            rdm_btn.setText(getString(R.string.not_show));
        } else {
            rdm_btn.setText(getString(R.string.show));
        }

        if (rsw_mazda_data.getRpt() == 0) {
            rpt_btn.setText(getString(R.string.not_show));
        } else {
            rpt_btn.setText(getString(R.string.show));
        }

        if (rsw_mazda_data.getSt() == 0) {
            st_btn.setText(getString(R.string.not_show));
        } else {
            st_btn.setText(getString(R.string.show));
        }

        if (rsw_mazda_data.getUsb() == 0) {
            usb_btn.setText(getString(R.string.not_show));
        } else {
            usb_btn.setText(getString(R.string.show));
        }

        if (rsw_mazda_data.getDiscIn() == 0) {
            disc_in_btn.setText(getString(R.string.not_show));
        } else {
            disc_in_btn.setText(getString(R.string.show));
        }

    }




}
