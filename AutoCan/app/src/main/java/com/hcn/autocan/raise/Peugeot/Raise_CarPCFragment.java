/**
 * 
 */
package com.hcn.autocan.raise.Peugeot;

import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * @author lhr
 *2018-09-13
 */
public class Raise_CarPCFragment extends BaseFragment implements OnClickListener{

	private String TAG=MyContants.TAG+"car_pc_fragment-->";
	private TextView tv_instant_oil_one_value;
	private LinearLayout tv_instant_speed_container;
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
	   private CanBusDataRaise_Peugeot mCanbusData;
	   
	   private TextView tv_trip_one;
	   private TextView tv_trip_two;
	   private TextView tv_trip_three;
	private TextView tv_instant_speed;
	private TextView tv_instant_speed_value;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder();
		mCanbusData=(CanBusDataRaise_Peugeot) myDecoder.getCanbusData();
		return R.layout.car_pc_raise;
	}

	@Override
	protected void initView() {
		tv_instant_oil_one_value=(TextView)findViewById(R.id.tv_instant_oil_one_value);
		tv_instant_speed_container=(LinearLayout) findViewById(R.id.tv_instant_speed_container);
		if(mCanbusData.instant_speed_show == 1){
			tv_instant_speed_container.setVisibility(View.VISIBLE);
		}else{
			tv_instant_speed_container.setVisibility(View.GONE);
		}
		tv_conti_mile_one_value=(TextView)findViewById(R.id.tv_conti_mile_one_value);
		tv_instant_speed=(TextView)findViewById(R.id.tv_instant_speed);
		tv_instant_speed_value=(TextView)findViewById(R.id.tv_instant_speed_value);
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
		refreshUI();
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

		if( mCanbusData.getInstant_oil_value() == 0xffff * 0.1f){
			tv_instant_oil_one_value.setText("--"+oil_unit);
		}else {
			tv_instant_oil_one_value.setText(""+Util.floatCutOne(mCanbusData.getInstant_oil_value())+oil_unit);
		}

		if( mCanbusData.getConti_mile_value() == 0xffff){
			tv_conti_mile_one_value.setText("--"+" km");
		}else {
			tv_conti_mile_one_value.setText(""+Util.floatCutOne(mCanbusData.getConti_mile_value())+" km");
		}

		if ( mCanbusData.getset_mile_value() == 0xffff ){
			tv_set_mile_one_value.setText("--"+" km");
		}else {
			tv_set_mile_one_value.setText(""+Util.floatCutOne(mCanbusData.getset_mile_value())+" km");
		}

		if( mCanbusData.getAvg_oil_value_two()  == 0xffff * 0.1f){
			tv_avg_oil_two_value.setText("--" + oil_unit);
		}else {
			tv_avg_oil_two_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_oil_value_two())+oil_unit);
		}

		if( mCanbusData.getAvg_speed_value_two() == 0xffff){
			tv_avg_speed_two_value.setText("--"+" km/h");
		}else {
			tv_avg_speed_two_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_speed_value_two())+" km/h");
		}

		if( mCanbusData.getSum_mile_value_two() == 0xffff){
			tv_avg_sum_mile_two_value.setText("--"+" km");
		}else {
			tv_avg_sum_mile_two_value.setText(""+Util.floatCutOne(mCanbusData.getSum_mile_value_two())+" km");
		}

		if( mCanbusData.getAvg_oil_value_three() == 0xffff * 0.1f){
			tv_avg_oil_three_value.setText("--"+oil_unit);
		}else {
			tv_avg_oil_three_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_oil_value_three())+oil_unit);
		}

		if( mCanbusData.getAvg_speed_value_three() == 0xffff){
			tv_avg_speed_three_value.setText("--"+" km/h");
		}else {
			tv_avg_speed_three_value.setText(""+Util.floatCutOne(mCanbusData.getAvg_speed_value_three())+" km/h");
		}

		if( mCanbusData.getSum_mile_value_three() == 0xffff){
			tv_avg_sum_mile_three_value.setText("--"+" km");
		}else {
			tv_avg_sum_mile_three_value.setText(""+Util.floatCutOne(mCanbusData.getSum_mile_value_three())+" km");
		}

		if(mCanbusData.instant_speed_show == 1){
			tv_instant_speed_container.setVisibility(View.VISIBLE);
			tv_instant_speed_value.setText("" + Util.floatCutOne(mCanbusData.getInstant_speed_value()) + " km/h");
		}else{
			tv_instant_speed_container.setVisibility(View.GONE);
		}

	}

	byte cmdArray[]=null;
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		cmdArray=new byte[5];
		cmdArray[0]=0x06;
		cmdArray[1]=(byte) 0x82;
	
		switch(v.getId())
		{
		case R.id.btn_clear_two:
			cmdArray[2]= 1<<6;
		
			break;
		case R.id.btn_clear_three:
			cmdArray[2]= 1<<5;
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
