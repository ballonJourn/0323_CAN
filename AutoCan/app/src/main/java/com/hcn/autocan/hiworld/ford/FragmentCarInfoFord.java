/**
 * 
 */
package com.hcn.autocan.hiworld.ford;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment; 
import com.hcn.base.CanBaseData;

import android.os.Bundle;
import android.widget.TextView;

/**
 * @author lhr
 *2018-07-30
 */
public class FragmentCarInfoFord extends BaseFragment{

    TextView tvOil = null;
    TextView tvRotation = null;
    TextView tvSpeed = null;
    HWCanBusData_ford mCanData = null;
    
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.carinfo_ford;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
	    if (mActivity.getCanService() != null) {
            mCanData = (HWCanBusData_ford) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
		tvOil = findViewById(R.id.tv_oil);
		tvRotation = findViewById(R.id.tv_rotation);
		tvSpeed = findViewById(R.id.tv_speed);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
	    if (CanBaseData.CanSetUIType1 == type) {
            if(tvOil != null){
                tvOil.setText(mCanData.mOilTrip);
            }
            if(tvSpeed != null){
                tvSpeed.setText(mCanData.mSpeed);
            }
            if(tvRotation != null){
                tvRotation.setText(mCanData.mRotation);
            }
        }
	}

}
