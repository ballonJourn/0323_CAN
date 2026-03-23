package com.hcn.autocan.hiworld.jeep;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class JeepChargeFragment extends BaseFragment implements OnClickListener, OnLongClickListener{

	TextView tvOnOff;
	TextView tvFullyCharge;
	Button btnWorkDayStartHourAdd, btnWorkDayStartMinAdd, btnWorkDayEndHourAdd, btnWorkDayEndMinAdd;
	Button btnWorkDayStartHourSub, btnWorkDayStartMinSub, btnWorkDayEndHourSub, btnWorkDayEndMinSub;
	Button btnWeekDayStartHourAdd, btnWeekDayStartMinAdd, btnWeekDayEndHourAdd, btnWeekDayEndMinAdd;
	Button btnWeekDayStartHourSub, btnWeekDayStartMinSub, btnWeekDayEndHourSub, btnWeekDayEndMinSub;
	TextView tvWorkDayStartHour, tvWorkDayStartMin, tvWorkDayEndHour, tvWorkDayEndMin;
	TextView tvWeekDayStartHour, tvWeekDayStartMin, tvWeekDayEndHour, tvWeekDayEndMin;

	CanbusData_Jeep_Hiwold mCanbusData = null;
	jeep_CherokeeveDataDecorder_Hiwold mDecoder = null;

	@Override
	protected int setLayoutResouceId() {
	    // TODO Auto-generated method stub
	    return R.layout.can_charge_layout;
	}

	@Nullable
	@Override
	public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
		mDecoder = (jeep_CherokeeveDataDecorder_Hiwold) CanApp.GetInstance().getCanService().getBaseDecorder();
		mCanbusData = (CanbusData_Jeep_Hiwold) mDecoder.getCanbusData();
		return super.onCreateView(inflater, container, savedInstanceState);
	}

	@Override
	protected void initView() {

		tvOnOff = (TextView)findViewById(R.id.tv_charge_onOff);
		tvFullyCharge = (TextView)findViewById(R.id.tv_fully_charge);

		btnWorkDayStartHourAdd = (Button) findViewById(R.id.btn_work_star_hour_add);
		btnWorkDayStartHourSub = (Button) findViewById(R.id.btn_work_star_hour_sub);
		btnWorkDayStartMinAdd = (Button) findViewById(R.id.btn_work_star_minute_add);
		btnWorkDayStartMinSub = (Button) findViewById(R.id.btn_work_star_minute_sub);

		btnWorkDayEndHourAdd = (Button) findViewById(R.id.btn_work_end_hour_add);
		btnWorkDayEndHourSub = (Button) findViewById(R.id.btn_work_end_hour_sub);
		btnWorkDayEndMinAdd = (Button) findViewById(R.id.btn_work_end_minute_add);
		btnWorkDayEndMinSub = (Button) findViewById(R.id.btn_work_end_minute_sub);

		btnWeekDayStartHourAdd = (Button) findViewById(R.id.btn_week_start_hour_add);
		btnWeekDayStartHourSub = (Button) findViewById(R.id.btn_week_start_hour_sub);
		btnWeekDayStartMinAdd = (Button) findViewById(R.id.btn_week_start_minute_add);
		btnWeekDayStartMinSub = (Button) findViewById(R.id.btn_week_start_minute_sub);

		btnWeekDayEndHourAdd = (Button) findViewById(R.id.btn_week_end_hour_add);
		btnWeekDayEndHourSub = (Button) findViewById(R.id.btn_week_end_hour_sub);
		btnWeekDayEndMinAdd = (Button) findViewById(R.id.btn_week_end_minute_add);
		btnWeekDayEndMinSub = (Button) findViewById(R.id.btn_week_end_minute_sub);

		tvWorkDayStartHour = (TextView) findViewById(R.id.tv_workday_star_hour);
		tvWorkDayStartMin = (TextView) findViewById(R.id.tv_workday_star_minute);
		tvWorkDayEndHour = (TextView) findViewById(R.id.tv_workday_end_hour);
		tvWorkDayEndMin = (TextView) findViewById(R.id.tv_workday_end_minute);

		tvWeekDayStartHour = (TextView) findViewById(R.id.tv_week_star_hour);
		tvWeekDayStartMin = (TextView) findViewById(R.id.tv_week_star_minute);
		tvWeekDayEndHour = (TextView) findViewById(R.id.tv_week_end_hour);
		tvWeekDayEndMin = (TextView) findViewById(R.id.tv_week_end_minute);

		tvOnOff.setOnClickListener(this);
		tvFullyCharge.setOnClickListener(this);
		btnWorkDayStartHourAdd.setOnClickListener(this);
		btnWorkDayStartHourSub.setOnClickListener(this);
		btnWorkDayStartMinAdd.setOnClickListener(this);
		btnWorkDayStartMinSub.setOnClickListener(this);

		btnWorkDayEndHourAdd.setOnClickListener(this);
		btnWorkDayEndHourSub.setOnClickListener(this);
		btnWorkDayEndMinAdd.setOnClickListener(this);
		btnWorkDayEndMinSub.setOnClickListener(this);

		btnWeekDayStartHourAdd.setOnClickListener(this);
		btnWeekDayStartHourSub.setOnClickListener(this);
		btnWeekDayStartMinAdd.setOnClickListener(this);
		btnWeekDayStartMinSub.setOnClickListener(this);

		btnWeekDayEndHourAdd.setOnClickListener(this);
		btnWeekDayEndHourSub.setOnClickListener(this);
		btnWeekDayEndMinAdd.setOnClickListener(this);
		btnWeekDayEndMinSub.setOnClickListener(this);

		updateCharge();
	}

	public void updateCharge(){
		if(getActivity() == null
				|| mCanbusData == null
				|| CanApp.GetInstance().getCanService() == null){
			return;
		}

		Drawable tmpDrawable = null;
		Drawable tmpOnOffDrawable = null;
		if (mCanbusData.mChargeOnOff == 0x01){
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
		}else{
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
		}
		tvOnOff.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);

		if (mCanbusData.mFullCharge == 0x01){
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
		}else{
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
		}
		tvFullyCharge.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);

		tvWorkDayStartHour.setText(String.format("%02d", mCanbusData.mWorkStartHour));
		tvWorkDayStartMin.setText(String.format("%02d", mCanbusData.mWorkStartMin));
		tvWorkDayEndHour.setText(String.format("%02d", mCanbusData.mWorkEndHour));
		tvWorkDayEndMin.setText(String.format("%02d", mCanbusData.mWorkEndMin));

		tvWeekDayStartHour.setText(String.format("%02d", mCanbusData.mWeekStartHour));
		tvWeekDayStartMin.setText(String.format("%02d", mCanbusData.mWeekStartMin));
		tvWeekDayEndHour.setText(String.format("%02d", mCanbusData.mWeekEndHour));
		tvWeekDayEndMin.setText(String.format("%02d", mCanbusData.mWeekEndMin));

	}

	@Override
	protected void initData(Bundle arguments) {
	    // TODO Auto-generated method stub
	    
	}
	@Override
	public void Refresh(int type, int canID) {
	    // TODO Auto-generated method stub
	    if (type == CanBaseData.CanChargePlan) {
		    updateCharge();
	    }
	}
	
	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (!hidden) {
		    if ( CanApp.GetInstance().getCanService() != null) {
			    //mICBMManager.request(AppMode.AUX);//LBW
		    }
		}
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()){
			case R.id.tv_charge_onOff:
				if( mCanbusData.mChargeOnOff == 0){
					mCanbusData.mChargeOnOff = 1;
				}else {
					mCanbusData.mChargeOnOff = 0;
				}
				break;
			case R.id.tv_fully_charge:
				if( mCanbusData.mFullCharge == 0){
					mCanbusData.mFullCharge = 1;
				}else {
					mCanbusData.mFullCharge = 0;
				}
				break;
			case R.id.btn_work_star_hour_add:
				if(mCanbusData.mWorkStartHour < 23){
					mCanbusData.mWorkStartHour ++;
				}
				break;
			case R.id.btn_work_star_hour_sub:
				if(mCanbusData.mWorkStartHour > 0){
					mCanbusData.mWorkStartHour --;
				}
				break;
			case R.id.btn_work_star_minute_add:
				if(mCanbusData.mWorkStartMin < 59){
					mCanbusData.mWorkStartMin ++;
				}
				break;
			case R.id.btn_work_star_minute_sub:
				if(mCanbusData.mWorkStartMin > 0){
					mCanbusData.mWorkStartMin --;
				}
				break;
			case R.id.btn_work_end_hour_add:
				if(mCanbusData.mWorkEndHour < 23){
					mCanbusData.mWorkEndHour ++;
				}
				break;
			case R.id.btn_work_end_hour_sub:
				if(mCanbusData.mWorkEndHour > 0){
					mCanbusData.mWorkEndHour --;
				}
				break;
			case R.id.btn_work_end_minute_add:
				if(mCanbusData.mWorkEndMin < 59){
					mCanbusData.mWorkEndMin ++;
				}
				break;
			case R.id.btn_work_end_minute_sub:
				if(mCanbusData.mWorkEndMin > 0){
					mCanbusData.mWorkEndMin --;
				}
				break;
			case R.id.btn_week_start_hour_add:
				if(mCanbusData.mWeekStartHour < 23){
					mCanbusData.mWeekStartHour ++;
				}
				break;
			case R.id.btn_week_start_hour_sub:
				if(mCanbusData.mWeekStartHour > 0){
					mCanbusData.mWeekStartHour --;
				}
				break;
			case R.id.btn_week_start_minute_add:
				if(mCanbusData.mWeekStartMin < 59){
					mCanbusData.mWeekStartMin ++;
				}
				break;
			case R.id.btn_week_start_minute_sub:
				if(mCanbusData.mWeekStartMin > 0){
					mCanbusData.mWeekStartMin --;
				}
				break;
			case R.id.btn_week_end_hour_add:
				if(mCanbusData.mWeekEndHour < 23){
					mCanbusData.mWeekEndHour ++;
				}
				break;
			case R.id.btn_week_end_hour_sub:
				if(mCanbusData.mWeekEndHour > 0){
					mCanbusData.mWeekEndHour --;
				}
				break;
			case R.id.btn_week_end_minute_add:
				if(mCanbusData.mWeekEndMin < 59){
					mCanbusData.mWeekEndMin ++;
				}
				break;
			case R.id.btn_week_end_minute_sub:
				if(mCanbusData.mWeekEndMin > 0){
					mCanbusData.mWeekEndMin --;
				}
				break;
		}
		mDecoder.MessageType(CanBaseData.CanChargePlan);
		updateCharge();
	}

	@Override
	public boolean onLongClick(View v) {
		return false;
	}
}
