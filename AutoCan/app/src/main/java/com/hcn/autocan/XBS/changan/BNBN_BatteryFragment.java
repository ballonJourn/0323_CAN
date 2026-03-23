package com.hcn.autocan.XBS.changan;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

public class BNBN_BatteryFragment extends BaseFragment implements OnClickListener{
	
	private String TAG="lwl->BNBN_BatteryFragment"; 
	private View mLayerView = null;
	private ProgressBar bar_volt_value=null;
	private ProgressBar bar_current_value=null;
	private ProgressBar bar_soc_battery=null;
	private ProgressBar bar_mile=null;
	private ProgressBar bar_avg_energy=null;
	private ProgressBar bar_machine=null;
	private ProgressBar bar_air_power=null;
	
	private TextView tv_volt_info;
	private TextView tv_current_info;
	private TextView tv_soc_info;
	private TextView tv_mile_info;
	private TextView tv_energy_info;
	private TextView tv_mechine_info;
	private TextView tv_air_info;

	private  XBSBNBN_Decoder mDecoder;
	private  XBSCanBusData_changan mCanbusData_BNBN;
	
	@Override
	public void onStart() 
	{
		super.onStart(); 
		updateUI();
      
	}
	 
	
	private void updateUI() {
		Log.d(TAG, "updateUI !!!!");
		if(mCanbusData_BNBN != null) {
			tv_volt_info.setText(String.format("%.2f",mCanbusData_BNBN.bnbn_volt_value) +"V");
			tv_current_info.setText(String.format("%.2f",mCanbusData_BNBN.bnbn_current_value)+"A");
			tv_soc_info.setText(String.format("%.2f",mCanbusData_BNBN.bnbn_soc_value)+"%");
			tv_mile_info.setText(String.format("%.2f",mCanbusData_BNBN.bnbn_mile)+"km");
			tv_energy_info.setText(String.format("%.2f",mCanbusData_BNBN.bnbn_energy)+"kW-h/100km");
			tv_mechine_info.setText(String.format("%.2f",mCanbusData_BNBN.bnbn_mechine)+"KW");
			tv_air_info.setText(String.format("%.2f",mCanbusData_BNBN.bnbn_air_power)+"KW");
			bar_volt_value.setProgress((int)mCanbusData_BNBN.bnbn_volt_value);
			bar_current_value.setProgress((int)(600+mCanbusData_BNBN.bnbn_current_value));
			bar_soc_battery.setProgress((int)mCanbusData_BNBN.bnbn_soc_value);
			bar_mile.setProgress((int)mCanbusData_BNBN.bnbn_mile);
		    bar_avg_energy.setProgress((int)mCanbusData_BNBN.bnbn_energy);
		    bar_machine.setProgress((int)(120+mCanbusData_BNBN.bnbn_mechine));
		    bar_air_power.setProgress((int)mCanbusData_BNBN.bnbn_air_power);
		    if(mCanbusData_BNBN.bnbn_air_power>2)  {
		    	bar_air_power.setMax(50);
		    }else  {
		    	bar_air_power.setMax(20);
		    }
		    bar_air_power.setProgress((int)(mCanbusData_BNBN.bnbn_air_power*10));
		}
	}
 

	@Override
	protected int setLayoutResouceId() {
		return R.layout.battery_xbs_benben;
	}


	@Override
	protected void initView() {
		View rootView = findViewById(R.id.hondajiedeoilpage);
		View oilbackgrundView = findViewById(R.id.hondajiedeoilbackground);
		oilbackgrundView.setBackgroundResource(R.drawable.kmrodbbg); 
		
		bar_volt_value=(ProgressBar)findViewById(R.id.bar_volt_value);
		bar_current_value=(ProgressBar)findViewById(R.id.bar_current_value);
		bar_soc_battery=(ProgressBar)findViewById(R.id.bar_soc_battery);
		bar_mile=(ProgressBar)findViewById(R.id.bar_mile);
		bar_avg_energy=(ProgressBar)findViewById(R.id.bar_avg_energy);
		bar_machine=(ProgressBar)findViewById(R.id.bar_machine);
		bar_air_power=(ProgressBar)findViewById(R.id.bar_air_power);
		
		tv_volt_info=(TextView)findViewById(R.id.tv_volt_info);
		tv_current_info=(TextView)findViewById(R.id.tv_current_info);
		tv_soc_info=(TextView)findViewById(R.id.tv_soc_info);
		tv_mile_info=(TextView)findViewById(R.id.tv_mile_info);
		tv_energy_info=(TextView)findViewById(R.id.tv_energy_info);
		tv_mechine_info=(TextView)findViewById(R.id.tv_mechine_info);
		tv_air_info=(TextView)findViewById(R.id.tv_air_info);
	 
        Button btnupdate = (Button)findViewById(R.id.btnupdate);
        btnupdate.setOnClickListener(this);
//        btnupdate.setOnClickListener(new View.OnClickListener() {
//			
//		@Override
//			public void onClick(View v) {
////				CanbusProcessProxy.getInstance().getProtocol().SendData(0xff, 0x10,0);
//			}
//		});
	}


	@Override
	protected void initData(Bundle arguments) {
		if (mActivity.getCanService()!=null) {
			mDecoder = (XBSBNBN_Decoder) mActivity.getCanService().getBaseDecorder();
			mCanbusData_BNBN = (XBSCanBusData_changan)mDecoder.getCanbusData();
		}
		
	}


	@Override
	public void Refresh(int type, int canID) {
		Log.i(TAG, "Refresh id "+type);
		 if(type==CanBaseData.CanBattery) {
			 updateUI() ; 
		 }
	}


	@Override
	public void onClick(View v) {
		mDecoder.callBackOnClick(v);
	}
	
	

}
