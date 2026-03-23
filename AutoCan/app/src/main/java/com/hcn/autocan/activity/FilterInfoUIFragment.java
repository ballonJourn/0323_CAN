/**
 * 
 */
package com.hcn.autocan.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

public class FilterInfoUIFragment extends BaseFragment implements View.OnClickListener, View.OnTouchListener {

	private String TAG=MyContants.TAG+"warn_fragment-->";
	private CanDataBaseDecorder myDecoder;

	private View mFilterView = null;
	private TextView mOutdoor_air_quality_text = null;
	private TextView mFilterLevel_text = null;
	private TextView mConsumption_rate_text = null;
	private ImageButton mFilter_set_off_on  = null;
	private ImageButton mFilter_set_auto  = null;

	private ImageButton mFilter_level_add = null;
	private ImageButton mFilter_level_dec = null;
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder(); 
		return R.layout.filter_carinfo;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mFilterView = (LinearLayout)findViewById(R.id.filter_layout);
		if (mFilterView != null) {
			//mFilterView.setVisibility(View.GONE);
		}
		mOutdoor_air_quality_text = (TextView) findViewById(R.id.outdoor_air_quality_text);
		mFilterLevel_text = (TextView) findViewById(R.id.filter_level);
		mConsumption_rate_text = (TextView) findViewById(R.id.consumption_rate);
		mFilter_set_off_on = (ImageButton) findViewById(R.id.filter_set_off_on);
		mFilter_set_off_on.setOnClickListener(this);
		mFilter_set_off_on.setOnTouchListener(this);
		mFilter_set_auto = (ImageButton) findViewById(R.id.filter_set_auto);
		mFilter_set_auto.setOnClickListener(this);
		mFilter_set_auto.setOnTouchListener(this);
		mFilter_level_add = (ImageButton) findViewById(R.id.filter_level_add);
		mFilter_level_add.setOnClickListener(this);
		mFilter_level_dec = (ImageButton) findViewById(R.id.filter_level_dec);
		mFilter_level_dec.setOnClickListener(this);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if(!hidden)
		{
		}
	}

	@Override
	public void Refresh(int index, int canID) {
		// TODO Auto-generated method stub
		if(index==CanBaseData.CanFilter)
		{
			getActivity().runOnUiThread(new Runnable() {
				@Override
				public void run() {
					freshUI(canID, index);
				}
			});
		}
	}

	@Override
	public void onClick(View v) {
		myDecoder.callBackOnClick(v);
	}

	private void freshUI(int CanID, int index) {
		if (mActivity.getCanService() == null) {
			Log.d("LBW", "Refresh getCanService=null return");
			return;
		}
		if (mActivity.getCanService().getBaseDecorder() == null) {
			return;
		}
		CanBaseData data;
		data = mActivity.getCanService().getBaseDecorder().getCanbusData();
		if (index == CanBaseData.CanFilter) {
			if (data != null && mFilterView != null && mOutdoor_air_quality_text != null
					&& mFilter_set_off_on != null && mFilter_set_auto != null
					&& mFilterLevel_text != null && mConsumption_rate_text != null) {
				if (data.getmOutdoorAairQuality() != -1) {
					mOutdoor_air_quality_text.setText(Integer.toString(data.getmOutdoorAairQuality()));
				}
				if (data.getmFilterLevel() != -1) {
					mFilterLevel_text.setText(Integer.toString(data.getmFilterLevel()));
				}
				if (data.getmConsumptionRate() != -1) {
					mConsumption_rate_text.setText(Integer.toString(data.getmConsumptionRate()));
				}
				if(data.getFilterAutomode() == 0) {
					mFilter_set_auto.setBackgroundResource(R.drawable.btn_circle_p);
				} else {
					mFilter_set_auto.setBackgroundResource(R.drawable.btn_circle_n);
				}
				if (data.getFilterOnOff() == 0) {
					mFilter_set_off_on.setBackgroundResource(R.drawable.btn_circle_p);
				} else {
					mFilter_set_off_on.setBackgroundResource(R.drawable.btn_circle_n);
				}
			}
		}
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		return myDecoder.callBackOnTouch(v, event);
	}
}
