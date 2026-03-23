package com.hcn.autocan.hiworld.zotye;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class ZotyeTPMSFragment extends BaseFragment {

	CanbusData_Zotye canbusData = null;
	
	private TextView flpaTextView = null;
	private TextView fltempTextView = null;

	private TextView frpaTextView = null;
	private TextView frtempTextView = null;

	private TextView rlpaTextView = null;
	private TextView rltempTextView = null;

	private TextView rrpaTextView = null;
	private TextView rrtempTextView = null;

	private TextView flHPressAlarm = null;
	private TextView frHPressAlarm = null;
	private TextView rlHPressAlarm = null;
	private TextView rrHPressAlarm = null;
	
	private TextView flLPressAlarm = null;
	private TextView frLPressAlarm = null;
	private TextView rlLPressAlarm = null;
	private TextView rrLPressAlarm = null;
	
	private TextView flWorkStatusAlarm = null;
	private TextView frWorkStatusAlarm = null;
	private TextView rlWorkStatusAlarm = null;
	private TextView rrWorkStatusAlarm = null;
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.zotye_tpms_fragment;
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

        Refresh(CanBaseData.CanTPMSType, 0x00);
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
    	canbusData =(CanbusData_Zotye) mActivity.getCanService().getBaseDecorder().getCanbusData();

        flpaTextView = findViewById(R.id.flpa);
        fltempTextView = findViewById(R.id.fltemp);

        frpaTextView = findViewById(R.id.frpa);
        frtempTextView = findViewById(R.id.frtemp);

        rlpaTextView = findViewById(R.id.rlpa);
        rltempTextView = findViewById(R.id.rltemp);

        rrpaTextView = findViewById(R.id.rrpa);
        rrtempTextView = findViewById(R.id.rrtemp);
        
        flHPressAlarm = findViewById(R.id.flHPressAlarm);
        frHPressAlarm = findViewById(R.id.frHPressAlarm);
        rlHPressAlarm = findViewById(R.id.rlHPressAlarm);
        rrHPressAlarm = findViewById(R.id.rrHPressAlarm);
        
        flLPressAlarm = findViewById(R.id.flLPressAlarm);
        frLPressAlarm = findViewById(R.id.frLPressAlarm);
        rlLPressAlarm = findViewById(R.id.rlLPressAlarm);
        rrLPressAlarm = findViewById(R.id.rrLPressAlarm);
        
        flWorkStatusAlarm = findViewById(R.id.flWorkStatusAlarm);
        frWorkStatusAlarm = findViewById(R.id.frWorkStatusAlarm);
        rlWorkStatusAlarm = findViewById(R.id.rlWorkStatusAlarm);
        rrWorkStatusAlarm = findViewById(R.id.rrWorkStatusAlarm);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        Refresh(CanBaseData.CanTPMSType, 0x00);
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub

    	if(canbusData.m_bFLpres == 0xFFFF){
			flpaTextView.setText("--" + getString(R.string.kPa));
		}else{
			flpaTextView.setText(canbusData.m_bFLpres + getString(R.string.kPa));
		}
		
		if(canbusData.m_bFRpres == 0xFFFF){
			frpaTextView.setText("--" + getString(R.string.kPa));
		}else{
			frpaTextView.setText(canbusData.m_bFRpres + getString(R.string.kPa));
		}
		
		if(canbusData.m_bRLpres == 0xFFFF){
			rlpaTextView.setText("--" + getString(R.string.kPa));
		}else{
			rlpaTextView.setText(canbusData.m_bRLpres + getString(R.string.kPa));
		}
		
		if(canbusData.m_bRRpres == 0xFFFF){
			rrpaTextView.setText("--" + getString(R.string.kPa));
		}else{
			rrpaTextView.setText(canbusData.m_bRRpres + getString(R.string.kPa));
		}
		
		if(canbusData.m_bFLtemp == 0xFFFF){
			fltempTextView.setText("--" + getString(R.string.Centigrade));
		}else{
			fltempTextView.setText(canbusData.m_bFLtemp + getString(R.string.Centigrade));
		}
		
		if(canbusData.m_bFRtemp == 0xFFFF){
			frtempTextView.setText("--" + getString(R.string.Centigrade));
		}else{
			frtempTextView.setText(canbusData.m_bFRtemp + getString(R.string.Centigrade));
		}
		
		if(canbusData.m_bRLtemp == 0xFFFF){
			rltempTextView.setText("--" + getString(R.string.Centigrade));
		}else{
			rltempTextView.setText(canbusData.m_bRLtemp + getString(R.string.Centigrade));
		}
		
		if(canbusData.m_bRRtemp == 0xFFFF){
			rrtempTextView.setText("--" + getString(R.string.Centigrade));
		}else{
			rrtempTextView.setText(canbusData.m_bRRtemp + getString(R.string.Centigrade));
		}
    	
        if (CanBaseData.CanTPMSType == type) {
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ZOTYE_T600) {

				// 左前
				if (canbusData.flHAlarm == 1) {
					flHPressAlarm.setVisibility(View.VISIBLE);
					flHPressAlarm.setText(R.string.high_pressure);
				} else {
					flHPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.flLAlarm == 1) {
					flLPressAlarm.setVisibility(View.VISIBLE);
					flLPressAlarm.setText(R.string.low_pressure);
				} else {
					flLPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.flWorkStatusAlarm == 1) {
					flWorkStatusAlarm.setVisibility(View.VISIBLE);
					flWorkStatusAlarm
							.setText(R.string.sensor_work_status_invalid);
				} else {
					flWorkStatusAlarm.setVisibility(View.GONE);
				}

				// 右前
				if (canbusData.frHAlarm == 1) {
					frHPressAlarm.setVisibility(View.VISIBLE);
					frHPressAlarm.setText(R.string.high_pressure);
				} else {
					frHPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.frLAlarm == 1) {
					frLPressAlarm.setVisibility(View.VISIBLE);
					frLPressAlarm.setText(R.string.low_pressure);
				} else {
					frLPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.frWorkStatusAlarm == 1) {
					frWorkStatusAlarm.setVisibility(View.VISIBLE);
					frWorkStatusAlarm
							.setText(R.string.sensor_work_status_invalid);
				} else {
					frWorkStatusAlarm.setVisibility(View.GONE);
				}

				// 左后
				if (canbusData.rlHAlarm == 1) {
					rlHPressAlarm.setVisibility(View.VISIBLE);
					rlHPressAlarm.setText(R.string.high_pressure);
				} else {
					rlHPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.rlLAlarm == 1) {
					rlLPressAlarm.setVisibility(View.VISIBLE);
					rlLPressAlarm.setText(R.string.low_pressure);
				} else {
					rlLPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.rlWorkStatusAlarm == 1) {
					rlWorkStatusAlarm.setVisibility(View.VISIBLE);
					rlWorkStatusAlarm
							.setText(R.string.sensor_work_status_invalid);
				} else {
					rlWorkStatusAlarm.setVisibility(View.GONE);
				}

				// 右后
				if (canbusData.rrHAlarm == 1) {
					rrHPressAlarm.setVisibility(View.VISIBLE);
					rrHPressAlarm.setText(R.string.high_pressure);
				} else {
					rrHPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.rrLAlarm == 1) {
					rrLPressAlarm.setVisibility(View.VISIBLE);
					rrLPressAlarm.setText(R.string.low_pressure);
				} else {
					rrLPressAlarm.setVisibility(View.GONE);
				}

				if (canbusData.rrWorkStatusAlarm == 1) {
					rrWorkStatusAlarm.setVisibility(View.VISIBLE);
					rrWorkStatusAlarm
							.setText(R.string.sensor_work_status_invalid);
				} else {
					rrWorkStatusAlarm.setVisibility(View.GONE);
				}
			}else {
				
				if (canbusData.flWorkStatusAlarm == 1) {
					flHPressAlarm.setVisibility(View.GONE);
					flWorkStatusAlarm.setVisibility(View.VISIBLE);
					flWorkStatusAlarm
							.setText(canbusData.alarms[0]);
				} else {
					flWorkStatusAlarm.setVisibility(View.GONE);
					if (canbusData.flWorkStatusAlarm != 0 && canbusData.flWorkStatusAlarm < 9) {
						flHPressAlarm.setVisibility(View.VISIBLE);
						flHPressAlarm.setText(canbusData.alarms[canbusData.flWorkStatusAlarm - 1]);
					}
				}
				
				if (canbusData.frWorkStatusAlarm == 1) {
					frHPressAlarm.setVisibility(View.GONE);
					frWorkStatusAlarm.setVisibility(View.VISIBLE);
					frWorkStatusAlarm
							.setText(canbusData.alarms[0]);
				} else {
					frWorkStatusAlarm.setVisibility(View.GONE);
					if (canbusData.frWorkStatusAlarm != 0 && canbusData.frWorkStatusAlarm < 9) {
						frHPressAlarm.setVisibility(View.VISIBLE);
						frHPressAlarm.setText(canbusData.alarms[canbusData.frWorkStatusAlarm - 1]);
					}
				}
				
				if (canbusData.rlWorkStatusAlarm == 1) {
					rlHPressAlarm.setVisibility(View.GONE);
					rlWorkStatusAlarm.setVisibility(View.VISIBLE);
					rlWorkStatusAlarm
							.setText(canbusData.alarms[0]);
				} else {
					rlWorkStatusAlarm.setVisibility(View.GONE);
					if (canbusData.rlWorkStatusAlarm != 0 && canbusData.rlWorkStatusAlarm < 9) {
						rlHPressAlarm.setVisibility(View.VISIBLE);
						rlHPressAlarm.setText(canbusData.alarms[canbusData.rlWorkStatusAlarm - 1]);
					}
				}
				
				if (canbusData.rrWorkStatusAlarm == 1) {
					rrHPressAlarm.setVisibility(View.GONE);
					rrWorkStatusAlarm.setVisibility(View.VISIBLE);
					rrWorkStatusAlarm
							.setText(canbusData.alarms[0]);
				} else {
					rrWorkStatusAlarm.setVisibility(View.GONE);
					if (canbusData.rrWorkStatusAlarm != 0 && canbusData.rrWorkStatusAlarm < 9) {
						rrHPressAlarm.setVisibility(View.VISIBLE);
						rrHPressAlarm.setText(canbusData.alarms[canbusData.rrWorkStatusAlarm - 1]);
					}
				}
			}
        }
    }

}
