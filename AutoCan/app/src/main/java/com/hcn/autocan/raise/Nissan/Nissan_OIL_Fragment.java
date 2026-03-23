package com.hcn.autocan.raise.Nissan;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Nissan_OIL_Fragment extends BaseFragment implements
        OnClickListener {
    private CanbusData_Nissan mCanbusData = null;
    private TextView LeftMile;
    private TextView SumMile;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.nissan_raise_oil_layout;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mCanbusData = (CanbusData_Nissan) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
        LeftMile = findViewById(R.id.LeftMile);
        SumMile = findViewById(R.id.SumMile);
        
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
//        ShowPage();
    	UpdatePage();
    }

    protected void SetViewTextByID(int id, String textsource) {
        TextView view = findViewById(id);
        if (view != null) {
            view.setText(textsource);
        }
    }

	public void UpdatePage() {
		if(mCanbusData.sumMileUnit == 0){
			SumMile.setText(mCanbusData.SumMile + mActivity.getString(R.string.km));
		}else{
			SumMile.setText(mCanbusData.SumMile + mActivity.getString(R.string.mile));
		}
		
		if(mCanbusData.leftMileUnit == 0){
			LeftMile.setText(mCanbusData.LeftMile + mActivity.getString(R.string.km));
		}else{
			LeftMile.setText(mCanbusData.LeftMile + mActivity.getString(R.string.mile));
		}
		

	}

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            UpdatePage();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanOilType == type) {
            UpdatePage();
        }
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        switch (v.getId()) {
        
        }
    }
}

