/**
 * 
 */
package com.hcn.autocan.hiworld.trumpchi;
  
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * @author lhr
 *2018-09-30
 */
public class CarInfoFragment extends BaseFragment implements OnClickListener{
    
	  private Decoder_trumpchi myDecoder;
	    private CanData_Trumpchi mCanData;
	    private TextView tv_value_com_status;
	    private TextView tv_value_rotation;
	    private TextView tv_value_speed;
	    private LinearLayout layout_link;
	    
	    private TextView tv_EnergyStream = null;
	    private TextView tv_DataText = null;
	    private TextView tv_total_mileage = null;
		private TextView tv_remaining_mileage = null;
	    private Button btnAdd = null;
	    private Button btnSub = null;
	    
	    private int mCompassAngle = 0;
	    
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		 myDecoder= (Decoder_trumpchi)mActivity.getCanService().getBaseDecorder();
		 mCanData=( CanData_Trumpchi )myDecoder.getCanbusData();
		return R.layout.car_info_trumpchi;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		tv_value_com_status=(TextView)findViewById(R.id.tv_value_com_status);
		tv_value_rotation=(TextView)findViewById(R.id.tv_value_rotation);
		tv_value_speed=(TextView)findViewById(R.id.tv_value_speed);
		layout_link=(LinearLayout)findViewById(R.id.layout_link);
		tv_total_mileage = (TextView)findViewById(R.id.tv_energy_total_mileage);
		tv_remaining_mileage = (TextView)findViewById(R.id.tv_energy_remaining_mileage);
		
		tv_EnergyStream = findViewById(R.id.tv_energy_stream);
		tv_DataText = findViewById(R.id.datatext);
		btnAdd = findViewById(R.id.kmradd);
		btnAdd.setOnClickListener(this);
		btnSub = findViewById(R.id.kmrsub);
		btnSub.setOnClickListener(this);
		
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_TRUMPCHI_GS4)
		{
			layout_link.setVisibility(View.VISIBLE);
		}else
		{
			layout_link.setVisibility(View.GONE);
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
		if(mCanData.getLink_status()==0)
		{
			tv_value_com_status.setText(R.string.hw_cq_exit_com);
		}else if(mCanData.getLink_status()==1)
		{
			tv_value_com_status.setText(R.string.hw_cq_link);
		}else if(mCanData.getLink_status()==2)
		{
			tv_value_com_status.setText(R.string.hw_cq_sos);
		}
		 
		tv_value_rotation.setText(""+mCanData.getRotation_rate()+" rpm");
		tv_value_speed.setText(""+mCanData.getSpeed()+" Km/h");
		
		if(mCanData.getRotation_rate()==-1)
		{
			tv_value_rotation.setText(R.string.hw_jh_str_null);
		}
		
		if(mCanData.getSpeed()==-1)
		{
			tv_value_speed.setText(R.string.hw_jh_str_null);
		}

		if(mCanData.mTotalMileage == 0){
			tv_total_mileage.setText(R.string.hw_jh_str_null);
		}else {
			tv_total_mileage.setText(mCanData.mTotalMileage + getString(R.string.km));
		}

		if(mCanData.mRemainingMileage == 0){
			tv_remaining_mileage.setText(R.string.hw_jh_str_null);
		}else {
			tv_remaining_mileage.setText(mCanData.mRemainingMileage + getString(R.string.km));
		}

		tv_DataText.setText(""+mCompassAngle);
		if(mCanData.mEnergyStream == 0){
		    tv_EnergyStream.setText(getString(R.string.hw_energy_00));
		}
		else{
		    tv_EnergyStream.setText(getString(R.string.hw_energy_01));
		}
		
	}

    @Override
    public void onClick(View view) {
        // TODO Auto-generated method stub
        if(view.getId() == R.id.kmradd){
            mCompassAngle += 1;
            if(mCompassAngle > 360) mCompassAngle = 360;
            sendCompassAngle(mCompassAngle);
        }
        else if(view.getId() == R.id.kmrsub){
            mCompassAngle -= 1;
            if(mCompassAngle <0) mCompassAngle = 0;
            sendCompassAngle(mCompassAngle);
        }
        updateUI();
    }
    
    private void sendCompassAngle(int angle){
        byte[] data = new byte[7];
        data[0] = (byte) 0x05;
        data[1] = (byte) 0xE4;
        data[2] = (byte) 0x00;
        data[3] = (byte) 0x00;
        if(angle > 255){
            data[4] = (byte) 0x01;
            data[5] = (byte) (angle - 256);
        }
        else{
            data[4] = (byte) 0x00;
            data[5] = (byte) angle;
        }
        data[6] = (byte) 0x00;

        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }
    
}
