package com.hcn.autocan.oudi.changan;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class ChanganTPMSFragment extends BaseFragment {

	ChangAnData canbusData = null;

	private TextView flpaTextView = null;
	private TextView fltempTextView = null;

	private TextView frpaTextView = null;
	private TextView frtempTextView = null;

	private TextView rlpaTextView = null;
	private TextView rltempTextView = null;

	private TextView rrpaTextView = null;
	private TextView rrtempTextView = null;

	private TextView flTempAbnomal = null;
	private TextView frTempAbnomal = null;
	private TextView rlTempAbnomal = null;
	private TextView rrTempAbnomal = null;

	private TextView flPressAbnomal = null;
	private TextView frPressAbnomal = null;
	private TextView rlPressAbnomal = null;
	private TextView rrPressAbnomal = null;

	private TextView flLowPress = null;
	private TextView frLowPress = null;
	private TextView rlLowPress = null;
	private TextView rrLowPress = null;

	private TextView flHighPress = null;
	private TextView frHighPress = null;
	private TextView rlHighPress = null;
	private TextView rrHighPress = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.oudi_changan_tpms_fragment;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		Refresh(CanBaseData.CanTPMSType, 0x00);
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		canbusData = (ChangAnData) CanApp.GetInstance().getCanService()
				.getBaseDecorder().getCanbusData();

		flpaTextView = findViewById(R.id.flpa);
		fltempTextView = findViewById(R.id.fltemp);

		frpaTextView = findViewById(R.id.frpa);
		frtempTextView = findViewById(R.id.frtemp);

		rlpaTextView = findViewById(R.id.rlpa);
		rltempTextView = findViewById(R.id.rltemp);

		rrpaTextView = findViewById(R.id.rrpa);
		rrtempTextView = findViewById(R.id.rrtemp);

		flTempAbnomal = findViewById(R.id.flTempAbnomal);
		frTempAbnomal = findViewById(R.id.frTempAbnomal);
		rlTempAbnomal = findViewById(R.id.rlTempAbnomal);
		rrTempAbnomal = findViewById(R.id.rrTempAbnomal);

		flPressAbnomal = findViewById(R.id.flPressAbnomal);
		frPressAbnomal = findViewById(R.id.frPressAbnomal);
		rlPressAbnomal = findViewById(R.id.rlPressAbnomal);
		rrPressAbnomal = findViewById(R.id.rrPressAbnomal);

		flLowPress = findViewById(R.id.flLowPress);
		frLowPress = findViewById(R.id.frLowPress);
		rlLowPress = findViewById(R.id.rlLowPress);
		rrLowPress = findViewById(R.id.rrLowPress);

		flHighPress = findViewById(R.id.flHighPress);
		frHighPress = findViewById(R.id.frHighPress);
		rlHighPress = findViewById(R.id.rlHighPress);
		rrHighPress = findViewById(R.id.rrHighPress);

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

		if (CanBaseData.CanTPMSType == type) {
			flpaTextView.setText(canbusData.m_bFLpres + getString(R.string.bar));
			frpaTextView.setText(canbusData.m_bFRpres + getString(R.string.bar));
			rlpaTextView.setText(canbusData.m_bRLpres + getString(R.string.bar));
			rrpaTextView.setText(canbusData.m_bRRpres + getString(R.string.bar));
			fltempTextView.setText(canbusData.m_bFLtemp + getString(R.string.Centigrade));
			frtempTextView.setText(canbusData.m_bFRtemp + getString(R.string.Centigrade));
			rltempTextView.setText(canbusData.m_bRLtemp + getString(R.string.Centigrade));
			rrtempTextView.setText(canbusData.m_bRRtemp + getString(R.string.Centigrade));

			setViewVisibility(flTempAbnomal, canbusData.flTempAbnomal, R.string.TempAbnomal);
			setViewVisibility(frTempAbnomal, canbusData.frTempAbnomal, R.string.TempAbnomal);
			setViewVisibility(rlTempAbnomal, canbusData.rlTempAbnomal, R.string.TempAbnomal);
			setViewVisibility(rrTempAbnomal, canbusData.rrTempAbnomal, R.string.TempAbnomal);

			setViewVisibility(flPressAbnomal, canbusData.flPressAbnomal, R.string.PressAbnomal);
			setViewVisibility(frPressAbnomal, canbusData.frPressAbnomal, R.string.PressAbnomal);
			setViewVisibility(rlPressAbnomal, canbusData.rlPressAbnomal, R.string.PressAbnomal);
			setViewVisibility(rrPressAbnomal, canbusData.rrPressAbnomal, R.string.PressAbnomal);

			setViewVisibility(flLowPress, canbusData.flLowPressAlarm, R.string.LowerPressAlarm);
			setViewVisibility(frLowPress, canbusData.frLowPressAlarm, R.string.LowerPressAlarm);
			setViewVisibility(rlLowPress, canbusData.rlLowPressAlarm, R.string.LowerPressAlarm);
			setViewVisibility(rrLowPress, canbusData.rrLowPressAlarm, R.string.LowerPressAlarm);

			setViewVisibility(flHighPress, canbusData.flHighPressAlarm, R.string.HighPressAlarm);
			setViewVisibility(frHighPress, canbusData.frHighPressAlarm, R.string.HighPressAlarm);
			setViewVisibility(rlHighPress, canbusData.rlHighPressAlarm, R.string.HighPressAlarm);
			setViewVisibility(rrHighPress, canbusData.rrHighPressAlarm, R.string.HighPressAlarm);
		}
	}

	private void setViewVisibility(TextView view, int i, int stringId) {
		if (i == 0) {
			view.setVisibility(View.GONE);
		} else {
			view.setText(stringId);
			view.setVisibility(View.VISIBLE);
		}
	}

}
