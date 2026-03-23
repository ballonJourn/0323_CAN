/**
 * 
 */
package com.hcn.autocan.hiworld.haval;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * @author lhr
 *2018-09-30
 */
public class CarInfoFragment_haval extends BaseFragment{

	    private  CanDataBaseDecorder myDecoder;
	    private CanData_Haval mCanData;
	    private TextView tv_value_volt;
	    private TextView tv_value_liquid_temp;
	    private TextView tv_value_gear_temp;
	    
	    private TextView tv_value_rotation;
	    private TextView tv_value_speed;
	    private LinearLayout layout_rotation;
	    private LinearLayout layout_speed;
	    private TextView tv_value_slop;
	    private TextView tv_value_angle;
	    private LinearLayout layout_slop;
	    private LinearLayout layout_angle;
	    private LinearLayout layout_link;
	    private TextView tv_value_front;
	    private LinearLayout layout_front_wheel_perc;
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_17
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_18_SPORT
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18_M6
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_19_CP
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7_NO_SEAT
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GREAT_WALL_CANNON
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_15_16H6_Coupe
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2S
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_H4
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_17_18H6_Coupe
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_21JOLION
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_19F7X
				) {
			 myDecoder= (Decoder_HW_ALL)mActivity.getCanService().getBaseDecorder();
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H9_P
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H9_360_P) {
			 myDecoder= (Decoder_HW_H9_P)mActivity.getCanService().getBaseDecorder();
		}else {
		 myDecoder= (Decoder_HW_H2)mActivity.getCanService().getBaseDecorder();
		}
		 mCanData=( CanData_Haval )myDecoder.getCanbusData();
		 
		return R.layout.car_info_haval;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		tv_value_volt=(TextView)findViewById(R.id.tv_value_volt);
		tv_value_liquid_temp=(TextView)findViewById(R.id.tv_value_liquid_temp);
		tv_value_gear_temp=(TextView)findViewById(R.id.tv_value_gear_temp);
		layout_rotation=(LinearLayout)findViewById(R.id.layout_rotation);
		layout_speed=(LinearLayout)findViewById(R.id.layout_speed);
		tv_value_rotation=(TextView)findViewById(R.id.tv_value_rotation);
		tv_value_speed=(TextView)findViewById(R.id.tv_value_speed);
		layout_slop=(LinearLayout)findViewById(R.id.layout_slop);
		layout_angle=(LinearLayout)findViewById(R.id.layout_angle);
		layout_link=(LinearLayout)findViewById(R.id.layout_link);
		tv_value_slop=(TextView)findViewById(R.id.tv_value_slop);
		tv_value_angle=(TextView)findViewById(R.id.tv_value_angle);
		layout_front_wheel_perc=(LinearLayout)findViewById(R.id.layout_front_wheel_perc);
		tv_value_front=(TextView)findViewById(R.id.tv_value_front);
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H9_P
			|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H9_360_P)
		{
			layout_slop.setVisibility(View.VISIBLE);
			layout_angle.setVisibility(View.VISIBLE);
			layout_speed.setVisibility(View.VISIBLE);
			layout_rotation.setVisibility(View.VISIBLE);
			layout_front_wheel_perc.setVisibility(View.VISIBLE);
			layout_link.setVisibility(View.GONE);
		}
		
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_17
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_H6_18_SPORT
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_18_M6
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_HAVAL_19_CP
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_19_F7_NO_SEAT
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GREAT_WALL_CANNON) {
			layout_rotation.setVisibility(View.VISIBLE);
			layout_speed.setVisibility(View.VISIBLE);
		}
		
		updateUI();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if(!hidden)
		{
			updateUI();
		}
	}
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type==CanBaseData.CanCarInfo)
		{
			updateUI();
		}
	}

	private void updateUI()
	{
		if(mCanData.getVolt()==-1)
		{ 
			tv_value_volt.setText("_._");
		}else
		{
			tv_value_volt.setText(""+mCanData.getVolt()+" V");
		}
		
		if(mCanData.getLiquid_temp()==-1)
		{ 
			tv_value_liquid_temp.setText("_._");
		}else
		{
			tv_value_liquid_temp.setText(""+mCanData.getLiquid_temp()+" ℃");
		}
		
		if(mCanData.getGear_temp()==-1)
		{ 
			tv_value_gear_temp.setText("_._");
		}else
		{
			tv_value_gear_temp.setText(""+mCanData.getGear_temp()+" ℃");
		}
		
		if(mCanData.getRotation()==-1)
		{ 
			tv_value_rotation.setText("_._");
		}else
		{
			tv_value_rotation.setText(""+mCanData.getRotation()+" rmp");
		}
		
		if(mCanData.getSpeed()==-1)
		{ 
			tv_value_speed.setText("_._");
		}else
		{
			tv_value_speed.setText(""+mCanData.getSpeed()+" Km/h");
		}
		
		String slopDerec = "";
		String angleDerec = "";
		String angleUnit = getResources().getString(R.string.hw_haval_angle_unit);
		if(mCanData.getSlopDerection()==0) {
			slopDerec = getResources().getString(R.string.hw_haval_slop_up);
		}else {
			slopDerec = getResources().getString(R.string.hw_haval_slop_down);
		}
		tv_value_slop.setText(slopDerec+mCanData.getSlop()+angleUnit);
		if(mCanData.getAngleDerection()==0) {
			angleDerec = getResources().getString(R.string.hw_haval_angle_left);
		}else {
			angleDerec = getResources().getString(R.string.hw_haval_angle_right);
		}
		tv_value_angle.setText(angleDerec+mCanData.getAngle()+angleUnit);
		if(mCanData.getFrontPerc()==-1) { 
			tv_value_front.setText("_._");
		}else {
			tv_value_front.setText(""+mCanData.getFrontPerc()+"%");
		}
	}
}
