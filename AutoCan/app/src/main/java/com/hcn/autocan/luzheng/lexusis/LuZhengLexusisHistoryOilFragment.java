package com.hcn.autocan.luzheng.lexusis;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaOilFragment;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;


import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

public class LuZhengLexusisHistoryOilFragment extends BaseFragment {

    ProgressBar[] progressBar = new ProgressBar[6];

    private TextView vTextView = null;
    private TextView textView30 = null;
    private TextView textView20 = null;
    private TextView textView10 = null;
    private CanbusData_Raise_Toyota cToyota = null;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.kmrhistoryoil_toyota;
    }

    @Override
    protected void initView() {
        if (mActivity.getCanService() != null) {
            cToyota = (CanbusData_Raise_Toyota) mActivity.getCanService()
                    .getBaseDecorder().getCanbusData();
        }
        // TODO Auto-generated method stub
        View rootView = findViewById(R.id.kmrhistoryoilpage);
        // //Drawable drawable = getActivity().getWallpaper();
        rootView.setBackgroundResource(R.drawable.kmrodbbg);

        progressBar[0] = (ProgressBar) findViewById(R.id.oilprogressex1);
        progressBar[1] = (ProgressBar) findViewById(R.id.oilprogressex2);
        progressBar[2] = (ProgressBar) findViewById(R.id.oilprogressex3);
        progressBar[3] = (ProgressBar) findViewById(R.id.oilprogressex4);
        progressBar[4] = (ProgressBar) findViewById(R.id.oilprogressex5);
        progressBar[5] = (ProgressBar) findViewById(R.id.oilprogressex6);
        vTextView = (TextView) findViewById(R.id.agouint);
        textView30 = (TextView) findViewById(R.id.agonumthree);
        textView20 = (TextView) findViewById(R.id.agonumtwo);
        textView10 = (TextView) findViewById(R.id.agonumone);

        Button btnButton = (Button) findViewById(R.id.minuteoil);

        btnButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                ((CanActivity) mActivity)
                        .switchFragment(Raise_ToyotaOilFragment.class.getName());

            }
        });

        Button btnBtn = (Button) findViewById(R.id.agoupdate);

        btnBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                if (mActivity.getCanService() != null) {
                    byte[] data = {(byte) 0x83, 0x02, 0x08, 0x00};
                    mActivity.getCanService().getBaseDecorder()
                            .sendCmdToCan(data, data.length);
                }
            }
        });

        Button btnBtnex = (Button) findViewById(R.id.agoclear);

        btnBtnex.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                if (mActivity.getCanService() != null) {
                    byte[] data = {(byte) 0x83, 0x02, 0x09, 0x00};
                    mActivity.getCanService().getBaseDecorder()
                            .sendCmdToCan(data, data.length);
                }

            }
        });
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        if (mActivity.getCanService() != null) {
            mActivity.getCanService().getBaseDecorder().SendData(1, 0, 0x23);
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            UpdateOilUI();
        }
    }

    @Override
    public boolean OnSystemKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            ((CanActivity) mActivity).switchFragment(Raise_ToyotaOilFragment.class
                    .getName());
            return true;
        }
        return false;
    }

    public void updateprogress(int proindex, int data) {

        if (data * 10 == 0xffff) {
            data = 0;
        }
        if (progressBar[proindex] != null) {
            progressBar[proindex].setProgress(data);
            progressBar[proindex].invalidate();
        }
    }

    public void updateprogressMaxValue(int proindex, int data) {

        if (progressBar[proindex] != null) {
            progressBar[proindex].setMax(data);
        }
    }

    public void updateunit(byte unit) {

        if (unit == 0) {
            vTextView.setText("MPG");
        } else if (unit == 1) {
            vTextView.setText("KM/L");
        } else if (unit == 2) {
            vTextView.setText("L/100KM");
        }
    }

    public void updatekedu(byte unit) {

        if (unit == 0) {
            textView30.setText("60");
            textView20.setText("40");
            textView10.setText("20");
            for (int i = 0; i < 6; i++) {
                updateprogressMaxValue(i, 60);
            }
        } else if (unit == 1 || unit == 2) {
            textView30.setText("30");
            textView20.setText("20");
            textView10.setText("10");
            for (int i = 0; i < 6; i++) {
                updateprogressMaxValue(i, 30);
            }
        }

    }

    public void UpdateOilUI() {

        updateunit(cToyota.m_unit);
        updatekedu(cToyota.m_unit);

        updateprogress(0, (int) cToyota.m_fTrip1Oil);
        updateprogress(1, (int) cToyota.m_fTrip2Oil);
        updateprogress(2, (int) cToyota.m_fTrip3Oil);
        updateprogress(3, (int) cToyota.m_fTrip4Oil);
        updateprogress(4, (int) cToyota.m_fTrip5Oil);
        updateprogress(5, (int) cToyota.m_fCurOil);

    }

    protected void SetViewImageByID(int id, int nResID) {
        ImageView view = (ImageView) findViewById(id);
        if (view != null) {
            view.setImageResource(nResID);
        }
    }

    protected void SetViewTextByID(int id, int nResID) {
        TextView view = (TextView) findViewById(id);
        if (view != null) {
            view.setText(nResID);
        }
    }

    protected void SetViewTextByID(int id, String textsource) {
        TextView view = (TextView) findViewById(id);
        if (view != null) {
            view.setText(textsource);
        }
    }

    protected void SetViewVisible(int id, boolean bVisible) {
        View view = (View) findViewById(id);
        if (view != null) {
            if (bVisible) {
                view.setVisibility(View.VISIBLE);
            } else {
                view.setVisibility(View.INVISIBLE);
            }
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (type == CanBaseData.CanOilType) {
            UpdateOilUI();
        }
    }
}
