package com.hcn.autocan.SimpleSoft.KIA;

import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TableLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class KiaBluelinkFragment extends BaseFragment {

    private TableLayout mPageInfo = null;
    private TextView mCurInfo = null;
    private TextView mDesAddress = null;
    private TextView mDesName = null;
    private TextView mDesTel = null;

    private RelativeLayout mPageCall = null;
    private TextView mCallStatus = null;
    private TextView mCallTime = null;
    private TextView mCancelBtn = null;

    private KiaCanbusData mKiaData = null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.kia_bluelink;
    }

    @Override
    protected void initView() {
        mPageInfo = findViewById(R.id.page_info);
        mCurInfo = findViewById(R.id.info);
        mDesAddress = findViewById(R.id.address);
        mDesName = findViewById(R.id.name);
        mDesTel = findViewById(R.id.tel);

        mPageCall = findViewById(R.id.page_call);
        mPageCall.setVisibility(View.GONE);
        mCallStatus = findViewById(R.id.status);
        mCallTime = findViewById(R.id.time);
        mCancelBtn = findViewById(R.id.cancel_btn);
        mCancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mActivity.getCanService() != null) {
                    ((Kia_SorentoDataDecorder) mActivity.getCanService().getBaseDecorder()).SendBluelinkData(0x04, 0x00);
                }
                mPageInfo.setVisibility(View.VISIBLE);
                mPageCall.setVisibility(View.GONE);
            }
        });
        if (mActivity.getCanService() != null) {
            mKiaData = (KiaCanbusData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
    }

    @Override
    protected void initData(Bundle arguments) {
        UpdatePage();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            if (mActivity.getCanService() != null) {
                ((Kia_SorentoDataDecorder) mActivity.getCanService().getBaseDecorder()).SendBluelinkData(0x01, 0x00);
                ((Kia_SorentoDataDecorder) mActivity.getCanService().getBaseDecorder()).SendBluelinkData(0x02, 0x00);
            }
        }
    }

    public void UpdatePage() {
        if (mActivity.getCanService() != null) {
            switch (mKiaData.mDeviceStatus) {
                case 0x01://dial
                    mPageInfo.setVisibility(View.GONE);
                    mPageCall.setVisibility(View.VISIBLE);
                    mCallTime.setText(mKiaData.mTime);
                    mCallStatus.setText("Dialing...");
                    if (mKiaData.mSpeakOrListen == 0x01) {
                        mCallStatus.setText("Dialing...  listening");
                    } else if (mKiaData.mSpeakOrListen == 0x02) {
                        mCallStatus.setText("Dialing...  speaking");
                    }
                    break;
                case 0x02://talking
                    mPageInfo.setVisibility(View.GONE);
                    mPageCall.setVisibility(View.VISIBLE);
                    mCallTime.setText(mKiaData.mTime);
                    mCallStatus.setText("Connecting...");
                    if (mKiaData.mSpeakOrListen == 0x01) {
                        mCallStatus.setText("Connecting...  listening");
                    } else if (mKiaData.mSpeakOrListen == 0x02) {
                        mCallStatus.setText("Connecting...  speaking");
                    }
                    break;
                case 0x03://Nav info
                    mPageInfo.setVisibility(View.GONE);
                    mPageCall.setVisibility(View.VISIBLE);
                    mCallTime.setText(mKiaData.mTime);
                    mCallStatus.setText("Receive navi info...");
                    if (mKiaData.mSpeakOrListen == 0x01) {
                        mCallStatus.setText("Receive navi info...  listening");
                    } else if (mKiaData.mSpeakOrListen == 0x02) {
                        mCallStatus.setText("Receive navi info...  speaking");
                    }
                    break;
                case 0x04://normal
                    mPageInfo.setVisibility(View.VISIBLE);
                    mPageCall.setVisibility(View.GONE);
                    mCallStatus.setText("");
                    mCallTime.setText("");
                    break;
                case 0x05://busy
                    mPageInfo.setVisibility(View.GONE);
                    mPageCall.setVisibility(View.VISIBLE);
                    mCallTime.setText(mKiaData.mTime);
                    mCallStatus.setText("Busy,dial later pls...");
                    if (mKiaData.mSpeakOrListen == 0x01) {
                        mCallStatus.setText("Busy,dial later pls...  listening");
                    } else if (mKiaData.mSpeakOrListen == 0x02) {
                        mCallStatus.setText("Busy,dial later pls...  speaking");
                    }

                    break;
                case 0x06://exit
                    mPageInfo.setVisibility(View.VISIBLE);
                    mPageCall.setVisibility(View.GONE);
                    mCallStatus.setText("");
                    mCallTime.setText("");
                    break;
                default:
                    break;
            }
            mCurInfo.setText(mKiaData.mInfo);
            mDesAddress.setText(mKiaData.mAddress);
            mDesName.setText(mKiaData.mName);
            mDesTel.setText(mKiaData.mTel);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (CanBaseData.CanDriveInfo == type) {
            UpdatePage();
        } else if (CanBaseData.ServiceConnected == type) {
            if (mActivity.getCanService() != null) {
                mKiaData = (KiaCanbusData) mActivity.getCanService().getBaseDecorder().getCanbusData();
                UpdatePage();
            }
        }
    }
}
