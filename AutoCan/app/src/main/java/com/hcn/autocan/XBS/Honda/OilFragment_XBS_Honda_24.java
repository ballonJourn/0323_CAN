/**
 * 
 */
package com.hcn.autocan.XBS.Honda;
import com.hcn.autocan.activity.CanActivity; 
import com.hcn.autocan.hiworld.gm.setting.MyContants; 
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.ConvertHelper;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * @author lhr
 *2018-10-31
 */
public class OilFragment_XBS_Honda_24  extends BaseFragment implements OnClickListener {

	private String TAG= MyContants.TAG+"Fragment_R_Honda->";
	private ProgressBar curoilbar;
	private ProgressBar curaverageoilbar;
	private ProgressBar lastaverageoilbar;
	private ProgressBar avrageoilBar; 
	
	private TextView curoilunittext;
	private TextView curaverageoilunittext;
	private TextView lastaverageoilunittext;
	private TextView avrageoilUnit;
	private TextView remainmialunittext;
	private TextView TripAUnit;
	
	private Button btnhistory;
	private Button btnupdate;
	
	   private XBSHondaYage9_24Decoder myDecoder;
	    private XBSHondaYage9CanData mCanData;
			
			@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
				 myDecoder= (XBSHondaYage9_24Decoder)CanApp.GetInstance().getCanService().getBaseDecorder();
				 mCanData=( XBSHondaYage9CanData )myDecoder.getCanbusData();
		return R.layout.honda_oil_r;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		curoilbar=(ProgressBar)findViewById(R.id.curoilbar);
		curaverageoilbar=(ProgressBar)findViewById(R.id.curaverageoilbar);
		lastaverageoilbar=(ProgressBar)findViewById(R.id.lastaverageoilbar);
		avrageoilBar=(ProgressBar)findViewById(R.id.avrageoilBar);
		 curoilunittext=(TextView)findViewById(R.id.curoilunittext);
		 curaverageoilunittext=(TextView)findViewById(R.id.curaverageoilunittext);
		 lastaverageoilunittext=(TextView)findViewById(R.id.lastaverageoilunittext);
		 avrageoilUnit=(TextView)findViewById(R.id.avrageoilUnit);
		 remainmialunittext=(TextView)findViewById(R.id.remainmialunittext);
		 TripAUnit=(TextView)findViewById(R.id.TripAUnit);
		 btnhistory=(Button)findViewById(R.id.btnhistory);
		 btnupdate=(Button)findViewById(R.id.btnupdate);
		 btnupdate.setVisibility(View.GONE);
		 btnhistory.setOnClickListener(this);
		 btnupdate.setOnClickListener(this);
		 updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if(!hidden) {
			updateUI();
		}
	}
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (type == CanBaseData.CanOilType) {
			updateUI();
		}
		  
	}

	private void updateUI()
	{
		 curoilbar.setMax(getMaxPro(mCanData.getRange()));
		  curaverageoilbar.setMax(getMaxPro(mCanData.getRange()));
		  lastaverageoilbar.setMax(getMaxPro(mCanData.getRange()));
		 avrageoilBar.setMax(getMaxPro(mCanData.getRange()));
		 
		 curoilbar.setProgress((int)mCanData.getInstant_oil());
		 curaverageoilbar.setProgress((int)mCanData.getIntstant_avg_oil());
		 lastaverageoilbar.setProgress((int)mCanData.getHistory_avg_oil());
		 avrageoilBar.setProgress((int)mCanData.getAvg_oil());
		 
		 if(mCanData.getUnit_instant()==0) {
			 curoilunittext.setText(mCanData.getInstant_oil()+" mpg");
		 }else if(mCanData.getUnit_instant()==1) {
			 curoilunittext.setText(mCanData.getInstant_oil()+" km/l");
		 }else if(mCanData.getUnit_instant()==2) {
			 curoilunittext.setText(mCanData.getInstant_oil()+" l/100km");
		 }
			
		 if(mCanData.getUnit_inst_avg_oil()==0) {
			 curaverageoilunittext.setText(mCanData.getIntstant_avg_oil()+" mpg");
			 lastaverageoilunittext.setText(mCanData.getHistory_avg_oil()+" mpg");
		 }else if(mCanData.getUnit_inst_avg_oil()==1) {
			 curaverageoilunittext.setText(mCanData.getIntstant_avg_oil()+" km/l");
			 lastaverageoilunittext.setText(mCanData.getHistory_avg_oil()+" km/l");
		 }else if(mCanData.getUnit_inst_avg_oil()==2) {
			 curaverageoilunittext.setText(mCanData.getIntstant_avg_oil()+" l/100km");
			 lastaverageoilunittext.setText(mCanData.getHistory_avg_oil()+" l/100km");
		 }
		
		 if(mCanData.getUnit_avg_oil()==0) {
			 avrageoilUnit.setText(mCanData.getAvg_oil()+" mpg");
		 }else if(mCanData.getUnit_avg_oil()==1) {
			 avrageoilUnit.setText(mCanData.getAvg_oil()+" km/l");
		 }else if(mCanData.getUnit_avg_oil()==2) {
			 avrageoilUnit.setText(mCanData.getAvg_oil()+" l/100km");
		 }
			
		 if(mCanData.getUnit_endu_dis()==1) {
			 remainmialunittext.setText(mCanData.getEndurance_dis()+" mil");
		 }else if(mCanData.getUnit_endu_dis()==0) {
			 remainmialunittext.setText(mCanData.getEndurance_dis()+" km");
		 } 
			  
		 if(mCanData.getUnit_tripA()==1) {
			 TripAUnit.setText(mCanData.getTrip_A()+" mil");
		 }else if(mCanData.getUnit_tripA()==0) {
			 TripAUnit.setText(mCanData.getTrip_A()+" km");
		 } 
			  
	}
	private int getMaxPro(int range)
	{
		int range_temp=60;
		switch(range)
		{
		case 0:
			range_temp=60;
			break;
		case 1:
			range_temp=10;
			break;
		case 2:
			range_temp=12;
			break;
		case 3:
			range_temp=20;
			break;
		case 4:
			range_temp=30;
			break;
		case 5:
			range_temp=40;
			break;
		case 6:
			range_temp=50;
			break;
		case 7:
			range_temp=60;
			break;
		case 8:
			range_temp=70;
			break;
		case 9:
			range_temp=80;
			break;
		case 10:
			range_temp=90;
			break;
		case 11:
			range_temp=100;
			break;
			
		}
		return range_temp;
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch(v.getId()) {
		case R.id.btnupdate:
			sendStringCmd("90023301"); 
			break;
		case R.id.btnhistory:
			((CanActivity) mActivity)
			.switchFragment(OilFragment_History_XBS_Honda_24.class
					.getName());
			Log.i(TAG, "click");
			break;
		}
	}
	
	public void sendStringCmd(String str)
	{
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		if(myDecoder!=null) {
		myDecoder.sendCmdToCan(cmdArr,cmdArr.length);
		}
		cmdArr=null;
	}
}
