package com.hcn.autocan.bnr.zotye;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class BnrPM25Fragment extends BaseFragment implements OnClickListener {
	private BnrZotyeCanData mCanbusData = null;
	private TextView mViaq;
	private TextView mViaqValue;
	private TextView mOutsideAirQuality;
	private TextView mOutsideAirQualityValue;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.zotye_pm25_layout;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mCanbusData = (BnrZotyeCanData) mActivity.getCanService()
				.getBaseDecorder().getCanbusData();
		mViaq = (TextView) findViewById(R.id.viaq);
		mViaqValue = (TextView) findViewById(R.id.viaq_value);
		mOutsideAirQuality = (TextView) findViewById(R.id.outside_air_quality);
		mOutsideAirQualityValue = (TextView) findViewById(R.id.outside_air_quality_value);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		// ShowPage();
		UpdatePage();
	}

	protected void SetViewTextByID(int id, String textsource) {
		TextView view = findViewById(id);
		if (view != null) {
			view.setText(textsource);
		}
	}

	public void UpdatePage() {
		if (0 <= mCanbusData.viaq_value && 35 >= mCanbusData.viaq_value) {
			mViaq.setText(getResources().getString(R.string.bnr_jp_you));
			mViaq.setTextColor(getResources().getColor(R.color.green));
			mViaqValue.setText(mCanbusData.viaq_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (36 <= mCanbusData.viaq_value && 75 >= mCanbusData.viaq_value) {
			mViaq.setText(getResources().getString(R.string.bnr_jp_liang));
			mViaq.setTextColor(getResources().getColor(R.color.yellow));
			mViaqValue.setText(mCanbusData.viaq_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (76 <= mCanbusData.viaq_value
				&& 115 >= mCanbusData.viaq_value) {
			mViaq.setText(getResources().getString(R.string.bnr_jp_qd_worst));
			mViaq.setTextColor(getResources().getColor(R.color.orange));
			mViaqValue.setText(mCanbusData.viaq_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (116 <= mCanbusData.viaq_value
				&& 150 >= mCanbusData.viaq_value) {
			mViaq.setText(getResources().getString(R.string.bnr_jp_mid_worst));
			mViaq.setTextColor(getResources().getColor(R.color.red));
			mViaqValue.setText(mCanbusData.viaq_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (151 <= mCanbusData.viaq_value
				&& 250 >= mCanbusData.viaq_value) {
			mViaq.setText(getResources().getString(R.string.bnr_jp_zd_worst));
			mViaq.setTextColor(getResources().getColor(R.color.purple));
			mViaqValue.setText(mCanbusData.viaq_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (250 <= mCanbusData.viaq_value) {
			mViaq.setText(getResources().getString(R.string.bnr_jp_yz_worst));
			mViaq.setTextColor(getResources().getColor(R.color.brownness));
			mViaqValue.setText(mCanbusData.viaq_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		}
		
		if (0 <= mCanbusData.outside_air_quality_value && 35 >= mCanbusData.outside_air_quality_value) {
			mOutsideAirQuality.setText(getResources().getString(R.string.bnr_jp_you));
			mOutsideAirQuality.setTextColor(getResources().getColor(R.color.green));
			mOutsideAirQualityValue.setText(mCanbusData.viaq_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (36 <= mCanbusData.outside_air_quality_value && 75 >= mCanbusData.outside_air_quality_value) {
			mOutsideAirQuality.setText(getResources().getString(R.string.bnr_jp_liang));
			mOutsideAirQuality.setTextColor(getResources().getColor(R.color.yellow));
			mOutsideAirQualityValue.setText(mCanbusData.outside_air_quality_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (76 <= mCanbusData.outside_air_quality_value
				&& 115 >= mCanbusData.outside_air_quality_value) {
			mOutsideAirQuality.setText(getResources().getString(R.string.bnr_jp_qd_worst));
			mOutsideAirQuality.setTextColor(getResources().getColor(R.color.orange));
			mOutsideAirQualityValue.setText(mCanbusData.outside_air_quality_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (116 <= mCanbusData.outside_air_quality_value
				&& 150 >= mCanbusData.outside_air_quality_value) {
			mOutsideAirQuality.setText(getResources().getString(R.string.bnr_jp_mid_worst));
			mOutsideAirQuality.setTextColor(getResources().getColor(R.color.red));
			mOutsideAirQualityValue.setText(mCanbusData.outside_air_quality_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (151 <= mCanbusData.outside_air_quality_value
				&& 250 >= mCanbusData.outside_air_quality_value) {
			mOutsideAirQuality.setText(getResources().getString(R.string.bnr_jp_zd_worst));
			mOutsideAirQuality.setTextColor(getResources().getColor(R.color.purple));
			mOutsideAirQualityValue.setText(mCanbusData.outside_air_quality_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
		} else if (250 <= mCanbusData.outside_air_quality_value) {
			mOutsideAirQuality.setText(getResources().getString(R.string.bnr_jp_yz_worst));
			mOutsideAirQuality.setTextColor(getResources().getColor(R.color.brownness));
			mOutsideAirQualityValue.setText(mCanbusData.outside_air_quality_value
					+ getResources().getString(R.string.bnr_zotye_pm_unit));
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
		if (CanBaseData.CanPM == type) {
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
