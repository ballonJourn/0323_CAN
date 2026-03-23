/**
 * 
 */
package com.hcn.autocan.hiworld.gm.tpms;

import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import java.util.ArrayList;

/**
 * @author lhr
 *2018-07-20
 */
public class TpmsFragment extends BaseFragment{

	private String TAG=MyContants.TAG+"tpms->";
	
	private TextView tv_commontMsg;
	
	private TextView tv_front_l_temp;
	private TextView tv_front_l_pressure;
	private TextView tv_front_l_temp_msg;
	private TextView tv_front_l_pressure_msg; 
	
	private TextView tv_front_r_temp;
	private TextView tv_front_r_pressure;
	private TextView tv_front_r_temp_msg;
	private TextView tv_front_r_pressure_msg; 
	
	private TextView tv_rear_l_temp;
	private TextView tv_rear_l_pressure;
	private TextView tv_rear_l_temp_msg;
	private TextView tv_rear_l_pressure_msg; 
	
	private TextView tv_rear_r_temp;
	private TextView tv_rear_r_pressure;
	private TextView tv_rear_r_temp_msg;
	private TextView tv_rear_r_pressure_msg; 
	private TextView tv_bk_press;

	public static boolean hasBK = true;//是否有备胎

    private CanDataBaseDecorder myDecoder;
    private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.tpms_hw_gm;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		tv_commontMsg = (TextView)findViewById(R.id.commont_msg); 
		tv_front_l_temp =(TextView)findViewById(R.id.tv_front_l_temp); 
		tv_front_l_pressure=(TextView)findViewById(R.id.tv_front_l_pressure); 
		tv_front_l_temp_msg =(TextView)findViewById(R.id.tv_front_l_temp_msg); 
		tv_front_l_pressure_msg =(TextView)findViewById(R.id.tv_front_l_pressure_msg);  
		
		tv_front_r_temp =(TextView)findViewById(R.id.tv_front_r_temp); 
		tv_front_r_pressure=(TextView)findViewById(R.id.tv_front_r_pressure); 
		tv_front_r_temp_msg =(TextView)findViewById(R.id.tv_front_r_temp_msg); 
		tv_front_r_pressure_msg =(TextView)findViewById(R.id.tv_front_r_pressure_msg);  
		
		tv_rear_l_temp =(TextView)findViewById(R.id.tv_rear_l_temp); 
		tv_rear_l_pressure=(TextView)findViewById(R.id.tv_rear_l_pressure); 
		tv_rear_l_temp_msg =(TextView)findViewById(R.id.tv_rear_l_temp_msg); 
		tv_rear_l_pressure_msg =(TextView)findViewById(R.id.tv_rear_l_pressure_msg);  
		
		tv_rear_r_temp =(TextView)findViewById(R.id.tv_rear_r_temp); 
		tv_rear_r_pressure=(TextView)findViewById(R.id.tv_rear_r_pressure); 
		tv_rear_r_temp_msg =(TextView)findViewById(R.id.tv_rear_r_temp_msg); 
		tv_rear_r_pressure_msg =(TextView)findViewById(R.id.tv_rear_r_pressure_msg);  
		
		tv_bk_press=(TextView)findViewById(R.id.tv_bk_press);
	     myDecoder= mActivity.getCanService().getBaseDecorder();
	     
	     freshUI();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if(!hidden)
		{ 
				freshUI(); 
		}
	}
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
	}
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		 if(type==CanBaseData.CanTPMSType)
		 {
			 freshUI();
		 }
	}

	public void freshUI()
	{
		if(!hasBK){
			findViewById(R.id.linearLayout_rear).setVisibility(View.INVISIBLE);
		}

		 tpmsList=myDecoder.getTpms();
		 if(tpmsList.size()==0)
		 {
			 tv_front_l_pressure.setText("_._");
			 tv_front_r_pressure.setText("_._");
			 tv_rear_l_pressure.setText("_._");
			 tv_rear_r_pressure.setText("_._");
			 tv_bk_press.setText("_._");
			 return;
		 }
			
			 if(!tpmsList.get(MyContants.TYRE_FRONT_LEFT).getTempStr().equals(""))
			 {
				 tv_front_l_temp.setText(tpmsList.get(MyContants.TYRE_FRONT_LEFT).getTempStr());
			 }
			 
			 if (tv_commontMsg != null) {
				 tv_commontMsg.setText(TPMS.getCommontMsg());
				 tv_commontMsg.setVisibility(View.VISIBLE);
			}
			 
			 if(!tpmsList.get(MyContants.TYRE_FRONT_RIGHT).getTempStr().equals(""))
			 {
				 tv_front_r_temp.setText(tpmsList.get(MyContants.TYRE_FRONT_RIGHT).getTempStr());
			 }
			 
			 if(!tpmsList.get(MyContants.TYRE_REAR_LEFT).getTempStr().equals(""))
			 {
				 tv_rear_l_temp.setText(tpmsList.get(MyContants.TYRE_REAR_LEFT).getTempStr());
			 }
			 
			 if(!tpmsList.get(MyContants.TYRE_REAR_RIGHT).getTempStr().equals(""))
			 {
				 tv_rear_r_temp.setText(tpmsList.get(MyContants.TYRE_REAR_RIGHT).getTempStr());
			 }
			 
			 tv_front_l_pressure.setText(tpmsList.get(MyContants.TYRE_FRONT_LEFT).getPressureStr());
			 if(tpmsList.get(MyContants.TYRE_FRONT_LEFT).getTyrePressMsg() != null)
			 {				 
				 tv_front_l_pressure_msg.setVisibility(View.VISIBLE);
				 int mColorid = tpmsList.get(MyContants.TYRE_FRONT_LEFT).getTyrePressMsgColor();
				 if( mColorid != 0 ) {
					 tv_front_l_pressure_msg.setTextColor(ContextCompat.getColor(mActivity,mColorid));
				 }
				 tv_front_l_pressure_msg.setText(tpmsList.get(MyContants.TYRE_FRONT_LEFT).getTyrePressMsg());
			 }
			 //------------------------------------------------------------
			 tv_front_r_pressure.setText(tpmsList.get(MyContants.TYRE_FRONT_RIGHT).getPressureStr());
			 if(tpmsList.get(MyContants.TYRE_FRONT_RIGHT).getTyrePressMsg() != null)
			  {
				  tv_front_r_pressure_msg.setVisibility(View.VISIBLE);
				  int mColorid = tpmsList.get(MyContants.TYRE_FRONT_RIGHT).getTyrePressMsgColor();
				  if (mColorid != 0) {
					  tv_front_r_pressure_msg.setTextColor(ContextCompat.getColor(mActivity, mColorid));
				  }
				  tv_front_r_pressure_msg.setText(tpmsList.get(MyContants.TYRE_FRONT_RIGHT).getTyrePressMsg());
			 }
			 //------------------------------------------------------------
			 tv_rear_l_pressure.setText(tpmsList.get(MyContants.TYRE_REAR_LEFT).getPressureStr());
			 if(tpmsList.get(MyContants.TYRE_REAR_LEFT).getTyrePressMsg() != null)
			{
				tv_rear_l_pressure_msg.setVisibility(View.VISIBLE);
				int mColorid = tpmsList.get(MyContants.TYRE_REAR_LEFT).getTyrePressMsgColor();
				if (mColorid != 0) {
					tv_rear_l_pressure_msg.setTextColor(ContextCompat.getColor(mActivity, mColorid));
				}
				tv_rear_l_pressure_msg.setText(tpmsList.get(MyContants.TYRE_REAR_LEFT).getTyrePressMsg());
			 }
			 //------------------------------------------------------------
			 tv_rear_r_pressure.setText(tpmsList.get(MyContants.TYRE_REAR_RIGHT).getPressureStr());
			 if(tpmsList.get(MyContants.TYRE_REAR_RIGHT).getTyrePressMsg() != null)
			  {
				  tv_rear_r_pressure_msg.setVisibility(View.VISIBLE);
				  int mColorid = tpmsList.get(MyContants.TYRE_REAR_RIGHT).getTyrePressMsgColor();
				  if (mColorid != 0) {
					  tv_rear_r_pressure_msg.setTextColor(ContextCompat.getColor(mActivity, mColorid));
				  }
				  tv_rear_r_pressure_msg.setText(tpmsList.get(MyContants.TYRE_REAR_RIGHT).getTyrePressMsg());
			 }
			 if (tpmsList.size() >= 5) {
				 tv_bk_press.setText(tpmsList.get(MyContants.TYRE_BK).getPressureStr()); 
			 }
			 else {
				 View view = findViewById(R.id.linearLayout_rear);
				 if (view != null) {
					 view.setVisibility(View.INVISIBLE);
				}
				
			}
			 
	}
}
