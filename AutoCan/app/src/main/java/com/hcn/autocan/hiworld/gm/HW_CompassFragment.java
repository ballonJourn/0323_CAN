package com.hcn.autocan.hiworld.gm;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.raise.honda.CanData_Raise_Honda;
import com.hcn.base.BaseFragment;

public class HW_CompassFragment extends BaseFragment implements OnClickListener {
    private LinearLayout mAreaLayout = null;
    private ImageView mDividerLine2 = null;
    private LinearLayout mAngleLayout = null;
    private LinearLayout mCalibrationLayout = null;
    private LinearLayout mCalibrate_state = null;
    private TextView mAreaTextView = null;
    private TextView mAngleTextView = null;
    CanBusData_HW_GM mCanbusData = null;

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mAreaLayout = findViewById(R.id.area_layout);

        mDividerLine2 = findViewById(R.id.divider_line2);
        mAngleLayout = findViewById(R.id.angle_layout);
        mDividerLine2.setVisibility(View.GONE);//隐藏磁场角度
        mAngleLayout.setVisibility(View.VISIBLE);

        mCalibrationLayout = findViewById(R.id.calibration);
        mCalibrate_state = findViewById(R.id.calibrate_state);
        mAreaTextView = findViewById(R.id.area);
        mAngleTextView = findViewById(R.id.angle);
        mAreaLayout.setOnClickListener(this);
        mCalibrationLayout.setOnClickListener(this);
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        if (mActivity.getCanService() != null) {
            mCanbusData = (CanBusData_HW_GM) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        if (mCanbusData != null) {
            Refresh(0x00, 0xD2);
        }
    }

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.civic12compass;
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (canID == 0xD2) {//指南针
            mAreaTextView.setText(String.format("[%s %d]", mActivity.getResources().getString(R.string.Area), mCanbusData.mCompassArea));
            if (mCanbusData.mCompassState == 0x00) {
                mCalibrate_state.setVisibility(View.GONE);
            } else {
                mCalibrate_state.setVisibility(View.VISIBLE);
            }
            mAngleTextView.setText(mCanbusData.mCompassAngle + "");
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            if (mCanbusData != null) {
                Refresh(0x00, 0xD2);
            }
        }
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
//        if (v == mAreaLayout) {
//            String Area = mActivity.getResources().getString(R.string.Area);
//            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
//            builder.setTitle(Area);
//            String[] stringdata = {Area + 1, Area + 2, Area + 3, Area + 4, Area + 5, Area + 6, Area + 7, Area + 8,
//                    Area + 9, Area + 10, Area + 11, Area + 12, Area + 13, Area + 14, Area + 15};
//
//            builder.setSingleChoiceItems(stringdata,
//                    mCanbusData.mCompassArea - 1,
//                    new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            if (mActivity.getCanService() != null) {
//                                byte[] data = new byte[4];
//                                data[0] = (byte) 0xC6;
//                                data[1] = 0x02;
//                                data[2] = (byte) 0xC1;
//                                data[3] = (byte) (which + 1);
//                                mActivity
//                                        .getCanService()
//                                        .getBaseDecorder()
//                                        .sendCmdToCan(data, data.length);
//                            }
//
//                            dialog.cancel();
//                        }
//                    });
//            builder.setNegativeButton(R.string.Cancel,
//                    new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//
//                        }
//                    });
//            builder.show();
//        } else if (v == mCalibrationLayout) {
//            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
//            builder.setTitle(R.string.compass_calibrate);
//            builder.setMessage(R.string.compass_warn);
//            builder.setPositiveButton(R.string.OK,
//                    new DialogInterface.OnClickListener() {
//
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            // // TODO Auto-generated method stub
//                            if (mActivity.getCanService() != null) {
//                                byte[] data = new byte[4];
//                                data[0] = (byte) 0xC6;
//                                data[1] = 0x02;
//                                data[2] = (byte) 0xC0;
//                                data[3] = 0x01;
//                                mActivity
//                                        .getCanService()
//                                        .getBaseDecorder()
//                                        .sendCmdToCan(data, data.length);
//                            }
//                        }
//                    });
//
//            builder.setNegativeButton(R.string.Cancel,
//                    new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//
//                        }
//                    });
//            builder.show();
//        }
    }

}
