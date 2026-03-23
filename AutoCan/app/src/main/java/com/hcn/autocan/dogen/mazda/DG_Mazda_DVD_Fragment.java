package com.hcn.autocan.dogen.mazda;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.ConvertHelper;

public class DG_Mazda_DVD_Fragment extends BaseFragment implements
        View.OnClickListener {

    public static final String TAG = DG_Mazda_DVD_Fragment.class.getSimpleName();

    private DG_Mazdda_Data mazda_data;
    private DG_Mazda_Decoder mazda_decoder;
    private TextView display_dvd;
    private Button dvd_double_btn, dvd_single_btn, radio_decimal_btn;
    private Button rdm_btn, rpt_btn, st_btn, md_in_btn, disc_in_btn;
    private Button btn_disc1, btn_disc2, btn_disc3, btn_disc4, btn_disc5,btn_disc6;

    @Override
    protected int setLayoutResouceId() {
        if(mActivity.getCanService() != null) {
            mazda_decoder = (DG_Mazda_Decoder) mActivity.getCanService().getBaseDecorder();
            mazda_data = (DG_Mazdda_Data) mazda_decoder.getCanbusData();
        }
        return R.layout.dg_mazda_dvdfragment;
    }

    @Override
    protected void initView() {
        dvd_double_btn = (Button) findViewById(R.id.display_double_quotes);
        dvd_single_btn = (Button) findViewById(R.id.display_single_quotes);
        radio_decimal_btn = (Button) findViewById(R.id.display_decimal_point);
        rdm_btn = (Button) findViewById(R.id.display_RDM);
        rpt_btn = (Button) findViewById(R.id.display_RPT);
        st_btn = (Button) findViewById(R.id.display_ST);
        md_in_btn = (Button) findViewById(R.id.display_MD_IN);
        disc_in_btn = (Button) findViewById(R.id.display_DISC_IN);

        display_dvd = (TextView) findViewById(R.id.display_dvd);
        btn_disc1 = (Button) findViewById(R.id.display_disc1);
        btn_disc2 = (Button) findViewById(R.id.display_disc2);
        btn_disc3 = (Button) findViewById(R.id.display_disc3);
        btn_disc4 = (Button) findViewById(R.id.display_disc4);
        btn_disc5 = (Button) findViewById(R.id.display_disc5);
        btn_disc6 = (Button) findViewById(R.id.display_disc6);

        dvd_double_btn.setOnClickListener(this);
        dvd_single_btn.setOnClickListener(this);
        radio_decimal_btn.setOnClickListener(this);
        rdm_btn.setOnClickListener(this);
        rpt_btn.setOnClickListener(this);
        st_btn.setOnClickListener(this);
        md_in_btn.setOnClickListener(this);
        disc_in_btn.setOnClickListener(this);
        btn_disc1.setOnClickListener(this);
        btn_disc2.setOnClickListener(this);
        btn_disc3.setOnClickListener(this);
        btn_disc4.setOnClickListener(this);
        btn_disc5.setOnClickListener(this);
        btn_disc6.setOnClickListener(this);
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

        byte [] temp = new byte [8];
        temp[0] = (byte) mazda_data.getDoubleQuotationMarks();
        temp[1] = (byte) mazda_data.getSingleQuotationMarks();
        temp[2] = (byte) mazda_data.getRadioPoint();
        temp[3] = (byte) mazda_data.getRdm();
        temp[4] = (byte) mazda_data.getRpt();
        temp[5] = (byte) mazda_data.getSt();
        temp[6] = (byte) mazda_data.getUsb();
        temp[7] = (byte) mazda_data.getDiscIn();
        byte [] temp1 = new byte [8];
        temp1[0] = 0x00;
        temp1[1] = 0x00;
        temp1[2] = (byte) mazda_data.getDisc1();
        temp1[3] = (byte) mazda_data.getDisc2();
        temp1[4] = (byte) mazda_data.getDisc3();
        temp1[5] = (byte) mazda_data.getDisc4();
        temp1[6] = (byte) mazda_data.getDisc5();
        temp1[7] = (byte) mazda_data.getDisc6();

        switch (v.getId()) {
            case R.id.display_double_quotes:
                if (getString(R.string.not_show).contentEquals(dvd_double_btn.getText())) {
                    temp[0] = 1;
                } else {
                    temp[0] = 0;
                }
                mazda_data.setDoubleQuotationMarks(temp[0]);
                break;
            case R.id.display_single_quotes:
                if (getString(R.string.not_show).contentEquals(dvd_single_btn.getText())) {
                    temp[1] = 1;
                } else {
                    temp[1] = 0;
                }
                mazda_data.setSingleQuotationMarks(temp[1]);
                break;
            case R.id.display_decimal_point:
                if (getString(R.string.not_show).contentEquals(radio_decimal_btn.getText())) {
                    temp[2] = 1;
                } else {
                    temp[2] = 0;
                }
                mazda_data.setRadioPoint( temp[2]);
                break;
            case R.id.display_RDM:
                if (getString(R.string.not_show).contentEquals(rdm_btn.getText())) {
                    temp[3] = 1;
                } else {
                    temp[3] = 0;
                }
                mazda_data.setRdm(temp[3]);
                break;
            case R.id.display_RPT:
                if (getString(R.string.not_show).contentEquals(rpt_btn.getText())) {
                    temp[4] = 1;
                } else {
                    temp[4] = 0;
                }
                mazda_data.setRpt(temp[4]);
                break;
            case R.id.display_ST:
                if (getString(R.string.not_show).contentEquals(st_btn.getText())) {
                    temp[5] = 1;
                } else {
                    temp[5] = 0;
                }
                mazda_data.setSt(temp[5]);
                break;
            case R.id.display_MD_IN:
                if (getString(R.string.not_show).contentEquals(md_in_btn.getText())) {
                    temp[6] = 1;
                } else {
                    temp[6] = 0;
                }
                mazda_data.setUsb(temp[6]);
                break;
            case R.id.display_DISC_IN:
                if (getString(R.string.not_show).contentEquals(disc_in_btn.getText())) {
                    temp[7] = 1;
                } else {
                    temp[7] = 0;
                }
                mazda_data.setDiscIn(temp[7]);
                break;

            case R.id.display_disc1:
                if ("Out".contentEquals(btn_disc1.getText())) {
                    temp1[2] = 1;
                } else {
                    temp1[2] = 0;
                }
                mazda_data.setDis1( temp1[2]);
                break;
            case R.id.display_disc2:
                if ("Out".contentEquals(btn_disc2.getText())) {
                    temp1[2] = 1;
                } else {
                    temp1[2] = 0;
                }
                mazda_data.setDis2( temp1[2]);
                break;
            case R.id.display_disc3:
                if ("Out".contentEquals(btn_disc3.getText())) {
                    temp1[2] = 1;
                } else {
                    temp1[2] = 0;
                }
                mazda_data.setDis3( temp1[2]);
                break;
            case R.id.display_disc4:
                if ("Out".contentEquals(btn_disc4.getText())) {
                    temp1[2] = 1;
                } else {
                    temp1[2] = 0;
                }
                mazda_data.setDis4( temp1[2]);
                break;
            case R.id.display_disc5:
                if ("Out".contentEquals(btn_disc5.getText())) {
                    temp1[2] = 1;
                } else {
                    temp1[2] = 0;
                }
                mazda_data.setDis5( temp1[2]);
                break;
            case R.id.display_disc6:
                if ("Out".contentEquals(btn_disc6.getText())) {
                    temp1[2] = 1;
                } else {
                    temp1[2] = 0;
                }
                mazda_data.setDis6( temp1[2]);
                break;
            default:
                return;
        }
        String tempStr = ConvertHelper.byte2HexString(temp);
        String temp1Str = ConvertHelper.byte2HexString(temp1);
        Log.d(TAG, "onClick: tempStr==="+tempStr);
        Log.d(TAG, "onClick: tempStr1==="+temp1Str);

        cmd[2] = getCmd2(temp);
        cmd[3] = getCmd2(temp1);
        Log.d(TAG, "onClick: cmd[2]==="+String.valueOf(cmd[2]& 0xFF));
        Log.d(TAG, "onClick: cmd[3]==="+String.valueOf(cmd[3]& 0xFF));
        mazda_decoder.send(cmd);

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
        if(display_dvd != null) {
            display_dvd.setText(mazda_data.getDvdInfo());
        }

        if (mazda_data.getDoubleQuotationMarks() == 0) {
            dvd_double_btn.setText(getString(R.string.not_show));
        } else {
            dvd_double_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getSingleQuotationMarks() == 0) {
            dvd_single_btn.setText(getString(R.string.not_show));
        } else {
            dvd_single_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getRadioPoint() == 0) {
            radio_decimal_btn.setText(getString(R.string.not_show));
        } else {
            radio_decimal_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getRdm() == 0) {
            rdm_btn.setText(getString(R.string.not_show));
        } else {
            rdm_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getRpt() == 0) {
            rpt_btn.setText(getString(R.string.not_show));
        } else {
            rpt_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getSt() == 0) {
            st_btn.setText(getString(R.string.not_show));
        } else {
            st_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getUsb() == 0) {
            md_in_btn.setText(getString(R.string.not_show));
        } else {
            md_in_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getDiscIn() == 0) {
            disc_in_btn.setText(getString(R.string.not_show));
        } else {
            disc_in_btn.setText(getString(R.string.show));
        }

        if (mazda_data.getDisc1() == 0) {
            btn_disc1.setText("Out");
        } else {
            btn_disc1.setText("IN");
        }
        if (mazda_data.getDisc2() == 0) {
            btn_disc2.setText("Out");
        } else {
            btn_disc2.setText("IN");
        }
        if (mazda_data.getDisc3() == 0) {
            btn_disc3.setText("Out");
        } else {
            btn_disc3.setText("IN");
        }
        if (mazda_data.getDisc4() == 0) {
            btn_disc4.setText("Out");
        } else {
            btn_disc4.setText("IN");
        }
        if (mazda_data.getDisc5() == 0) {
            btn_disc5.setText("Out");
        } else {
            btn_disc5.setText("IN");
        }
        if (mazda_data.getDisc6() == 0) {
            btn_disc6.setText("Out");
        } else {
            btn_disc6.setText("IN");
        }
    }

}
