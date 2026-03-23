/**
 * 
 */
package com.hcn.autocan.bnr.Peugeot;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

/**
 * @author lhr
 *2018-09-13
 */
public class BNR_CarPCFragment extends BaseFragment implements OnClickListener{

	private String TAG=MyContants.TAG+"car_pc_fragment-->";

	private TextView tv_instant_oil_one_value;
	private TextView tv_conti_mile_one_value;
	private TextView tv_set_mile_one_value; 
	
	private TextView tv_avg_oil_two_value;
	private TextView tv_avg_speed_two_value;
	private TextView tv_avg_sum_mile_two_value;
	private TextView tv_avg_oil_three_value;
	private TextView tv_avg_speed_three_value;
	private TextView tv_avg_sum_mile_three_value;
	
	private Button btn_clear_three;
	private Button btn_clear_two;

	private CanDataBaseDecorder myDecoder;
	private BNR_Peugeot_Data mCanbusData;
	   
	private TextView tv_trip_one;
	private TextView tv_trip_two;
	private TextView tv_trip_three;
 
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder();
		mCanbusData=(BNR_Peugeot_Data) myDecoder.getCanbusData();
		return R.layout.car_pc_raise;
	}

	@Override
	protected void initView() {
		tv_instant_oil_one_value=(TextView)findViewById(R.id.tv_instant_oil_one_value);
		tv_conti_mile_one_value=(TextView)findViewById(R.id.tv_conti_mile_one_value);
		tv_set_mile_one_value =(TextView)findViewById(R.id.tv_set_mile_one_value);
		tv_avg_oil_two_value=(TextView)findViewById(R.id.tv_avg_oil_two_value);
		tv_avg_speed_two_value=(TextView)findViewById(R.id.tv_avg_speed_two_value);
		tv_avg_sum_mile_two_value=(TextView)findViewById(R.id.tv_avg_sum_mile_two_value);
		tv_avg_oil_three_value=(TextView)findViewById(R.id.tv_avg_oil_three_value);
		tv_avg_speed_three_value=(TextView)findViewById(R.id.tv_avg_speed_three_value);
		tv_avg_sum_mile_three_value=(TextView)findViewById(R.id.tv_avg_sum_mile_three_value); 
		
		tv_trip_one=(TextView)findViewById(R.id.tv_trip_one);
		tv_trip_two=(TextView)findViewById(R.id.tv_trip_two);
		tv_trip_three=(TextView)findViewById(R.id.tv_trip_three);
		
		btn_clear_three=(Button)findViewById(R.id.btn_clear_three);
		btn_clear_two=(Button)findViewById(R.id.btn_clear_two);
		btn_clear_two.setOnClickListener(this);
		btn_clear_three.setOnClickListener(this);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if(hidden!=true)
		{
			refreshUI();
		}
	}
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type==CanBaseData.CanCarPC)
		{
			refreshUI();
		}
	}

	/**
	 * 初始化时 为_._
	 */
	private void refreshUI() {
		// TODO Auto-generated method stub
		String oil_unit="L/100km";
		if(mCanbusData.getOil_unit()==0)
		{
			 oil_unit="L/100km";
		}else 	if(mCanbusData.getOil_unit()==1)
		{
			 oil_unit="km/l";
		}else 	if(mCanbusData.getOil_unit()==2)
		{
			 oil_unit="mpg(us)";
		}
		tv_instant_oil_one_value.setText(""+Util.floatCutOne(mCanbusData.getInstant_oil_value())+oil_unit);
		tv_conti_mile_one_value.setText(""+Util.floatCutOne(mCanbusData.getConti_mile_value())+" km");
		tv_set_mile_one_value.setText(""+Util.floatCutOne(mCanbusData.getset_mile_value())+" km");
		tv_avg_oil_two_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_oil_value_two())+oil_unit);
		tv_avg_speed_two_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_speed_value_two())+" km/h");
		tv_avg_sum_mile_two_value.setText(""+Util.floatCutOne(mCanbusData.getSum_mile_value_two())+" km");
		
		tv_avg_oil_three_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_oil_value_three())+oil_unit);
		tv_avg_speed_three_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_speed_value_three())+" km/h");
		tv_avg_sum_mile_three_value.setText(""+Util.floatCutOne(mCanbusData.getSum_mile_value_three())+" km");
	}

	byte cmdArray[]=null;
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		cmdArray = new byte[8];
		cmdArray[0] = (byte) 0x82;
		cmdArray[1] = 0x06;

		switch(v.getId()) {
            case R.id.btn_clear_two:
                cmdArray[2]= 1<<6;
                break;
            case R.id.btn_clear_three:
                cmdArray[2]= 1<<5;
                break;
                default:
                    break;
		}
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdArray, cmdArray.length);
		cmdArray=null;
	}

	@Override
	public void onPause() {
		// TODO Auto-generated method stub
		super.onPause();
	}
}
