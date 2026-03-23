package com.hcn.autocan.SimpleSoft.VWGolfMQB;

import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Message;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;

public class CanDrivingModeSelect extends CanWindowBase {
	
	private static final String TAG = "golf";
	VW_Golf7DataDecorder mDataDecorder=null;
	CanbusData_VWGolfMQB mdata=null;
	//normal 0x02   Sport 0x03   Eco 0x04  Individual 0x05
	private int m_selectMode=-1;
	//pagemode
	private RelativeLayout m_pageMode=null;
	private ImageView m_IvClose=null;
	private ImageView m_IvInfo=null;
	private ImageView m_IvEco=null;
	private ImageView m_IvNormal=null;
	private ImageView m_IvSport=null;
	private ImageView m_IvIndividual=null;
	private TextView m_TvChange=null;
	//pageinfo
	private RelativeLayout m_pageInfo=null;
	private ImageView m_IvPageInfoReturn=null;
	private TextView m_TvPageInfoTitle=null;
	private TextView m_TvPageInfoSteerValue=null;
	private TextView m_TvPageInfoTuringValue=null;
	private TextView m_TvPageInfoDynTuringLightValue=null;
	private TextView m_TvPageInfoAirValue=null;
	//pageIndividual
	private LinearLayout m_pageIndividual=null;
	private ImageView m_IvPage_individual_Return=null;
	private LinearLayout mLine1=null;
	private LinearLayout mLine2=null;
	private LinearLayout mLine3=null;
	private LinearLayout mLine4=null;
	private LinearLayout mLine5=null;
	private Spinner m_Spinner1=null;
	private Spinner m_Spinner2=null;
	private Spinner m_Spinner3=null;
	private Spinner m_Spinner4=null;
	private AlertDialog dialog=null;
	
	
	
	private View.OnClickListener onClickListener=new OnClickListener() {
		
		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			if (v==m_IvClose) {
				HideMsg();
				SetMode();
			}else if (v==m_IvInfo) {
				if (mdata.m_bDriveMode==0x02) {//normal
					m_TvPageInfoTitle.setText(R.string.NormalMode);
					m_TvPageInfoSteerValue.setText(R.string.NormalMode);
					m_TvPageInfoTuringValue.setText(R.string.NormalMode);
					m_TvPageInfoDynTuringLightValue.setText(R.string.NormalMode);
					m_TvPageInfoAirValue.setText(R.string.NormalMode);
				}else if (mdata.m_bDriveMode==0x03) {//sport
					m_TvPageInfoTitle.setText(R.string.SportMode);
					m_TvPageInfoSteerValue.setText(R.string.SportMode);
					m_TvPageInfoTuringValue.setText(R.string.SportMode);
					m_TvPageInfoDynTuringLightValue.setText(R.string.SportMode);
					m_TvPageInfoAirValue.setText(R.string.NormalMode);
				}else if (mdata.m_bDriveMode==0x04) {//eco
					m_TvPageInfoTitle.setText(R.string.ECOMode);
					m_TvPageInfoSteerValue.setText(R.string.NormalMode);
					m_TvPageInfoTuringValue.setText(R.string.ECOMode);
					m_TvPageInfoDynTuringLightValue.setText(R.string.ECOMode);
					m_TvPageInfoAirValue.setText(R.string.ECOMode);
				}
				m_pageMode.setVisibility(View.INVISIBLE);
				m_pageIndividual.setVisibility(View.INVISIBLE);
				m_pageInfo.setVisibility(View.VISIBLE);	
				RefreshWithoutTimeout();
			}else if (v==m_TvChange) {
				updateIndividualPage();
				
				m_pageMode.setVisibility(View.INVISIBLE);
				m_pageInfo.setVisibility(View.INVISIBLE);	
				m_pageIndividual.setVisibility(View.VISIBLE);
				RefreshWithoutTimeout();
			}else if (v==m_IvEco) {
				m_selectMode=0x04;
				mDataDecorder.SendData(0x90,0x01,m_selectMode);
				RefreshWithoutTimeout();
			}else if(v==m_IvNormal){
				m_selectMode=0x02;
				mDataDecorder.SendData(0x90,0x01,m_selectMode);
				RefreshWithoutTimeout();
			}else if(v==m_IvSport){
				m_selectMode=0x03;
				mDataDecorder.SendData(0x90,0x01,m_selectMode);
				RefreshWithoutTimeout();
			}else if(v==m_IvIndividual){
				m_selectMode=0x05;
				mDataDecorder.SendData(0x90,0x01,m_selectMode);
				RefreshWithoutTimeout();
			}else if (v==m_IvPageInfoReturn) {
				m_pageMode.setVisibility(View.VISIBLE);
				m_pageInfo.setVisibility(View.INVISIBLE);
				m_pageIndividual.setVisibility(View.INVISIBLE);
				RefreshWithoutTimeout();
			}else if (v==m_IvPage_individual_Return) {
				m_pageMode.setVisibility(View.VISIBLE);
				m_pageInfo.setVisibility(View.INVISIBLE);
				m_pageIndividual.setVisibility(View.INVISIBLE);
				RefreshWithoutTimeout();
			}else if(v==mLine5){
				
				RefreshWithoutTimeout();
				Builder builder=new Builder(CanApp.GetInstance().getApplicationContext());
				builder.setMessage(R.string.ResetTip);
				builder.setPositiveButton(R.string.Reset,new DialogInterface.OnClickListener() {
					
					@Override
					public void onClick(DialogInterface arg0, int arg1) {
						// TODO Auto-generated method stub
						mDataDecorder.SendData(0x90, 0x0C,0x01);
					}
				});
				builder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener(){

					@Override
					public void onClick(DialogInterface arg0, int arg1) {
						// TODO Auto-generated method stub
						
					}
					
				});
				dialog=builder.create();
				dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
				dialog.show();
			}
		}
	};
	
	OnItemSelectedListener itemSelectedListener=new OnItemSelectedListener() {

		@Override
		public void onItemSelected(AdapterView<?> parent, View arg1, int position,
				long arg3) {
			// TODO Auto-generated method stub
			if (parent==m_Spinner1) {
				mDataDecorder.SendData(0x90, 0x06,position);
				RefreshWithoutTimeout();
			}else if (parent==m_Spinner2) {
				mDataDecorder.SendData(0x90, 0x04,position);
				RefreshWithoutTimeout();
			}else if (parent==m_Spinner3) {
				mDataDecorder.SendData(0x90, 0x03,position);
				RefreshWithoutTimeout();
			}else if (parent==m_Spinner4) {
				mDataDecorder.SendData(0x90, 0x08,position);
				RefreshWithoutTimeout();
			}
		}

		@Override
		public void onNothingSelected(AdapterView<?> arg0) {
			// TODO Auto-generated method stub
			
		}
	};
	
	private Handler handler=new Handler(){

		@Override
		public void handleMessage(Message msg) {
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			if (msg.what==0x01) {
				if(dialog!=null && dialog.isShowing()){
					dialog.dismiss();
					dialog=null;
				}
				HideMsg();
				SetMode();
			}
		}
	};

	public CanDrivingModeSelect(int resource,VW_Golf7DataDecorder dataDecorder) {
		
		super();
		SetLayout(resource,Gravity.CENTER);
		mDataDecorder=dataDecorder;
		mdata=(CanbusData_VWGolfMQB) dataDecorder.getCanbusData();
		m_pageMode=(RelativeLayout) mLayout.findViewById(R.id.page_driver_mode);
		m_IvClose=(ImageView) mLayout.findViewById(R.id.btn_close);
		m_IvInfo=(ImageView) mLayout.findViewById(R.id.btn_info);
		m_IvEco= (ImageView) mLayout.findViewById(R.id.iv_eco);
		m_IvNormal= (ImageView) mLayout.findViewById(R.id.iv_normal);
		m_IvSport= (ImageView) mLayout.findViewById(R.id.iv_sport);
		m_IvIndividual= (ImageView) mLayout.findViewById(R.id.iv_individual);
		m_TvChange=(TextView) mLayout.findViewById(R.id.btn_change);
		//pageinfo
		m_pageInfo=(RelativeLayout) mLayout.findViewById(R.id.page_info);
		m_IvPageInfoReturn=(ImageView) mLayout.findViewById(R.id.page_info_return);
		m_TvPageInfoTitle=(TextView) mLayout.findViewById(R.id.page_info_title);
		m_TvPageInfoSteerValue=(TextView) mLayout.findViewById(R.id.steervalue);
		m_TvPageInfoTuringValue=(TextView) mLayout.findViewById(R.id.turningvalue);
		m_TvPageInfoDynTuringLightValue=(TextView) mLayout.findViewById(R.id.dynamic_turn_light_value);
		m_TvPageInfoAirValue=(TextView) mLayout.findViewById(R.id.airvalue);
		//pageIndividual
		m_pageIndividual=(LinearLayout) mLayout.findViewById(R.id.page_individual);
		m_IvPage_individual_Return=(ImageView) mLayout.findViewById(R.id.page_individual_return);
		mLine1=(LinearLayout) mLayout.findViewById(R.id.line1);
		mLine2=(LinearLayout) mLayout.findViewById(R.id.line2);
		mLine3=(LinearLayout) mLayout.findViewById(R.id.line3);
		mLine4=(LinearLayout) mLayout.findViewById(R.id.line4);
		mLine5=(LinearLayout) mLayout.findViewById(R.id.line5);
		m_Spinner1=(Spinner) mLayout.findViewById(R.id.spinner1);
		m_Spinner2=(Spinner) mLayout.findViewById(R.id.spinner2);
		m_Spinner3=(Spinner) mLayout.findViewById(R.id.spinner3);
		m_Spinner4=(Spinner) mLayout.findViewById(R.id.spinner4);
		m_IvClose.setOnClickListener(onClickListener);
		m_IvInfo.setOnClickListener(onClickListener);
		m_IvEco.setOnClickListener(onClickListener);
		m_IvNormal.setOnClickListener(onClickListener);
		m_IvSport.setOnClickListener(onClickListener);
		m_IvIndividual.setOnClickListener(onClickListener);
		m_TvChange.setOnClickListener(onClickListener);
		
		m_IvPageInfoReturn.setOnClickListener(onClickListener);
		
		m_IvPage_individual_Return.setOnClickListener(onClickListener);
		
		ArrayAdapter<CharSequence> adapter1 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                 R.array.modearray1,
                 R.layout.spinner_layout );
        adapter1.setDropDownViewResource(R.layout.spinner_layout);
        m_Spinner1.setAdapter(adapter1);
        m_Spinner1.setOnItemSelectedListener(itemSelectedListener);
        
        ArrayAdapter<CharSequence> adapter2 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.modearray2,
                R.layout.spinner_layout );
        adapter2.setDropDownViewResource(R.layout.spinner_layout);
        m_Spinner2.setAdapter(adapter2);
        m_Spinner2.setOnItemSelectedListener(itemSelectedListener);
        m_Spinner3.setAdapter(adapter2);
        m_Spinner3.setOnItemSelectedListener(itemSelectedListener);
        
        ArrayAdapter<CharSequence> adapter3 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.modearray3,
                R.layout.spinner_layout );
        adapter3.setDropDownViewResource(R.layout.spinner_layout);
        m_Spinner4.setAdapter(adapter3);
        m_Spinner4.setOnItemSelectedListener(itemSelectedListener);
		
		mLine1.setOnClickListener(onClickListener);
		mLine2.setOnClickListener(onClickListener);
		mLine3.setOnClickListener(onClickListener);
		mLine4.setOnClickListener(onClickListener);
		mLine5.setOnClickListener(onClickListener);
	}
	
	public void updateIndividualPage(){
		if (mdata.m_bSteeringSet>=0 && mdata.m_bSteeringSet<=1) {
			m_Spinner1.setSelection(mdata.m_bSteeringSet);
		}
		
		if (mdata.m_bDrivingDeviceSet>=0 && mdata.m_bDrivingDeviceSet<=2) {
			m_Spinner2.setSelection(mdata.m_bDrivingDeviceSet);
		}
		
		if (mdata.m_bDynamicHeadlightSet>=0 && mdata.m_bDynamicHeadlightSet<=2) {
			m_Spinner3.setSelection(mdata.m_bDynamicHeadlightSet);
		}
		
		if (mdata.m_bAirSet>=0 && mdata.m_bAirSet<=1) {
			m_Spinner4.setSelection(mdata.m_bAirSet);
		}
	}
	
	public void prepareForUpdate(){
		m_selectMode=mdata.m_bDriveMode;
		
		m_pageMode.setVisibility(View.VISIBLE);
		m_pageInfo.setVisibility(View.INVISIBLE);
		m_pageIndividual.setVisibility(View.INVISIBLE);
		if(dialog!=null && dialog.isShowing()){
			dialog.dismiss();
			dialog=null;
		}
	}
	
	@Override
	protected void Update() {
		//if (m_selectMode!=mdata.m_bDriveMode) {
		//	prepareForUpdate();
		//}
		
		if (m_selectMode==0x04) {
			m_IvEco.setImageResource(R.drawable.drive_mode_selected);
		}else{
			m_IvEco.setImageResource(0);
		}
		
		if (m_selectMode==0x02) {
			m_IvNormal.setImageResource(R.drawable.drive_mode_selected);
		}else{
			m_IvNormal.setImageResource(0);
		}
		
		if (m_selectMode==0x03) {
			m_IvSport.setImageResource(R.drawable.drive_mode_selected);
		}else{
			m_IvSport.setImageResource(0);
		}
		
		if (m_selectMode==0x05) {
			m_TvChange.setVisibility(View.VISIBLE);
			m_IvInfo.setVisibility(View.INVISIBLE);
			m_IvIndividual.setImageResource(R.drawable.drive_mode_selected);
		}else{
			m_TvChange.setVisibility(View.INVISIBLE);
			m_IvInfo.setVisibility(View.VISIBLE);
			m_IvIndividual.setImageResource(0);
		}
		handler.removeMessages(0x01);
		handler.sendEmptyMessageDelayed(0x01, 6000);
	}
	public void NextMode(){
		if (m_selectMode==0x02) {
			m_selectMode=0x03;
		}else if (m_selectMode==0x03){
			m_selectMode=0x05;
		}else if (m_selectMode==0x04){
			m_selectMode=0x02;
		}else if (m_selectMode==0x05){
			m_selectMode=0x04;
		}
	}
	
	public void SetMode(){
		if (m_selectMode == 0x02) {// normal
			mDataDecorder.SendData(0x90, 0x01, 0x02);
		} else if (m_selectMode == 0x03) {// sport
			mDataDecorder.SendData(0x90, 0x01, 0x03);
		} else if (m_selectMode == 0x04) {// ECO
			mDataDecorder.SendData(0x90, 0x01, 0x04);
		} else if (m_selectMode == 0x05) {// Individual
			mDataDecorder.SendData(0x90, 0x01, 0x05);
		}
	}
}
