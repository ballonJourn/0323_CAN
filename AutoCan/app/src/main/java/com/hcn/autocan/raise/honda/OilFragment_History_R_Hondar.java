/**
 * 
 */
package com.hcn.autocan.raise.honda;
import com.hcn.autocan.activity.CanActivity; 
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.ConvertHelper;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * @author lhr
 *2018-10-31
 */
public class OilFragment_History_R_Hondar  extends BaseFragment  implements OnClickListener{

	private String TAG=MyContants.TAG+"Fragment_history_r";
	private ProgressBar firsttimebar;
	private ProgressBar secondtimebar;
	private ProgressBar thirdtimebar;
	private TextView oil1unittext;
	private TextView oil2unittext;
	private TextView oil3unittext;
	
	private TextView trip1unittext;
	private TextView trip2unittext;
	private TextView trip3unittext;
	private TextView textTrip;

	private Button btnTrip;
	
	private Button curinfo;
	private Button agoupdate;
	private Button agoclear;

	private boolean isTripA = true;

    private Decoder_Raise_Honda myDecoder;
    private CanData_Raise_Honda mCanData;
	    
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		 myDecoder= (Decoder_Raise_Honda)CanApp.GetInstance().getCanService().getBaseDecorder();
		 mCanData=( CanData_Raise_Honda )myDecoder.getCanbusData();
		return  R.layout.honda_oil_history_r;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		firsttimebar=(ProgressBar)findViewById(R.id.firsttimebar);
		secondtimebar=(ProgressBar)findViewById(R.id.secondtimebar);
		thirdtimebar=(ProgressBar)findViewById(R.id.thirdtimebar);
		
		oil1unittext=(TextView)findViewById(R.id.oil1unittext);
		oil2unittext=(TextView)findViewById(R.id.oil2unittext);
		oil3unittext=(TextView)findViewById(R.id.oil3unittext);
		
		trip1unittext=(TextView)findViewById(R.id.trip1unittext);
		trip2unittext=(TextView)findViewById(R.id.trip2unittext);
		trip3unittext=(TextView)findViewById(R.id.trip3unittext);
		
		curinfo=(Button)findViewById(R.id.curinfo);
		agoupdate=(Button)findViewById(R.id.agoupdate);
		agoclear=(Button)findViewById(R.id.agoclear);
		textTrip=findViewById(R.id.text_trip);
		textTrip.setText( isTripA? getString(R.string.TRIPA) : getString(R.string.TRIPB));
		btnTrip = (Button)findViewById(R.id.btnTrip);
		btnTrip.setText( isTripA? getString(R.string.TRIPB) : getString(R.string.TRIPA));
		btnTrip.setOnClickListener(this);
		curinfo.setOnClickListener(this);
		agoupdate.setOnClickListener(this);
		agoclear.setOnClickListener(this);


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
		if( isTripA ){
			firsttimebar.setMax(getMaxPro(mCanData.getRange()));
			secondtimebar.setMax(getMaxPro(mCanData.getRange()));
			thirdtimebar.setMax(getMaxPro(mCanData.getRange()));

			firsttimebar.setProgress((int)mCanData.getOilA_one());
			secondtimebar.setProgress((int)mCanData.getOilA_two());
			thirdtimebar.setProgress((int)mCanData.getOilA_three());

			if(mCanData.getUnit_avg_oil()==0) {
				oil1unittext.setText(mCanData.getOilA_one()+" mpg");
				oil2unittext.setText(mCanData.getOilA_two()+" mpg");
				oil3unittext.setText(mCanData.getOilA_three()+" mpg");
			}else if(mCanData.getUnit_avg_oil()==1) {
				oil1unittext.setText(mCanData.getOilA_one()+" km/l");
				oil2unittext.setText(mCanData.getOilA_two()+" km/l");
				oil3unittext.setText(mCanData.getOilA_three()+" km/l");
			}else if(mCanData.getUnit_avg_oil()==2) {
				oil1unittext.setText(mCanData.getOilA_one()+" l/100km");
				oil2unittext.setText(mCanData.getOilA_two()+" l/100km");
				oil3unittext.setText(mCanData.getOilA_three()+" l/100km");
			}

			if(mCanData.getUnit_tripA()==0) {
				trip1unittext.setText(mCanData.getTripA_one()+" km");
				trip2unittext.setText(mCanData.getTripA_two()+" km");
				trip3unittext.setText(mCanData.getTripA_three()+" km");
			}else if(mCanData.getUnit_tripA()==1) {
				trip1unittext.setText(mCanData.getTripA_one()+" mil");
				trip2unittext.setText(mCanData.getTripA_two()+"mil");
				trip3unittext.setText(mCanData.getTripA_three()+" mil");
			}
		}else {
			firsttimebar.setMax(getMaxPro(mCanData.getRangeB()));
			secondtimebar.setMax(getMaxPro(mCanData.getRangeB()));
			thirdtimebar.setMax(getMaxPro(mCanData.getRangeB()));

			firsttimebar.setProgress((int)mCanData.getOilB_one());
			secondtimebar.setProgress((int)mCanData.getOilB_two());
			thirdtimebar.setProgress((int)mCanData.getOilB_three());

			if(mCanData.getUnit_avg_oilB()==0) {
				oil1unittext.setText(mCanData.getOilB_one()+" mpg");
				oil2unittext.setText(mCanData.getOilB_two()+" mpg");
				oil3unittext.setText(mCanData.getOilB_three()+" mpg");
			}else if(mCanData.getUnit_avg_oilB()==1) {
				oil1unittext.setText(mCanData.getOilB_one()+" km/l");
				oil2unittext.setText(mCanData.getOilB_two()+" km/l");
				oil3unittext.setText(mCanData.getOilB_three()+" km/l");
			}else if(mCanData.getUnit_avg_oilB()==2) {
				oil1unittext.setText(mCanData.getOilB_one()+" l/100km");
				oil2unittext.setText(mCanData.getOilB_two()+" l/100km");
				oil3unittext.setText(mCanData.getOilB_three()+" l/100km");
			}

			if(mCanData.getUnit_tripB()==0) {
				trip1unittext.setText(mCanData.getTripB_one()+" km");
				trip2unittext.setText(mCanData.getTripB_two()+" km");
				trip3unittext.setText(mCanData.getTripB_three()+" km");
			}else if(mCanData.getUnit_tripB()==1) {
				trip1unittext.setText(mCanData.getTripB_one()+" mil");
				trip2unittext.setText(mCanData.getTripB_two()+"mil");
				trip3unittext.setText(mCanData.getTripB_three()+" mil");
			}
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
		default:
			break;
		}
		return range_temp;
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch(v.getId())
		{
		case R.id.curinfo:
			((CanActivity) mActivity)
			.switchFragment(OilFragment_R_Honda.class.getName());
			break;
		case R.id.agoupdate:
			sendStringCmd("90023302"); 
			break;
		case R.id.agoclear:
			sendStringCmd("90023303");
			if (isTripA){
				sendStringCmd("C6026201");
			}else {
				sendStringCmd("C6026202");
			}
			break;
		case R.id.btnTrip:
			isTripA = !isTripA;
			initView();
			break;
		default:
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
