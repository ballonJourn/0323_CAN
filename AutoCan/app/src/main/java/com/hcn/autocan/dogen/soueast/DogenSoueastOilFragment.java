package com.hcn.autocan.dogen.soueast;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DogenSoueastOilFragment extends BaseFragment {
    private DogenSoueastCanbusData mCanbusData = null;
    private ProgressBar ProgressInnAge;
    private TextView CanDriveDistanceValue;
    private TextView AvgOilValue;
    private TextView MileAgeValue;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.northeast_oil_layout;
    }

    @Override
    protected void initView() {
        mCanbusData =
                (DogenSoueastCanbusData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        ProgressInnAge = findViewById(R.id.ProgressInnAge);
        CanDriveDistanceValue = findViewById(R.id.CanDriveDistanceValue);
        AvgOilValue = findViewById(R.id.AvgOilValue);
        MileAgeValue = findViewById(R.id.MileAgeValue);

    }

    @Override
    protected void initData(Bundle arguments) {
        UpdatePage();
    }

    public void UpdatePage() {
        AvgOilValue.setText(mCanbusData.m_bAvgOil + "L");
        ProgressInnAge.setProgress(mCanbusData.m_bInnAge);
        CanDriveDistanceValue.setText(mCanbusData.m_bCandriveDistance + "KM");

        MileAgeValue.setText(mCanbusData.m_bMileAge + "KM");

    }

    protected void SetViewTextByID(int id, String textsource) {
        TextView view = findViewById(id);
        if (view != null) {
            view.setText(textsource);
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            UpdatePage();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (CanBaseData.CanOilType == type) {
            UpdatePage();
        }
    }
}
