/**
 * 
 */
package com.hcn.autocan.hiworld.peugeot;

import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener; 
import android.widget.NumberPicker;
import android.widget.NumberPicker.OnValueChangeListener;
import android.widget.Spinner;

/**
 * @author lhr
 *2018-09-25
 */
public class AudioCtrlFragment  extends BaseFragment implements OnClickListener{
		private String TAG=MyContants.TAG+"audioCtrl-->";
		String [] voice_str= {"-7","-6","-5","-4","-3","-2","-1","0","1","2","3","4","5","6","7"};
		
		
		private CanDataBaseDecorder myDecoder;
	    private CanBusDataHW_Peugeot mCanbusData;
	    private NumberPicker pkn_balance;
	    private NumberPicker pkn_fade;
	    private NumberPicker pkn_high;
	    private NumberPicker pkn_low;
	    
	    private CheckBox ckb_lound;
	    private CheckBox ckb_speed;
	    
	    private Button btn_audio_dist;
	    private Spinner spn_audio;
	    private ArrayAdapter audio_adapter;
	    
	  

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= mActivity.getCanService().getBaseDecorder();
		mCanbusData=(CanBusDataHW_Peugeot) myDecoder.getCanbusData();
		return R.layout.audio_ctrl;
	}

	private int minValue=-7;
	private int maxValue=7; 
	
	
	@Override
	protected void initView() { 
		pkn_balance=(NumberPicker)findViewById(R.id.pkn_balance);
		pkn_fade=(NumberPicker)findViewById(R.id.pkn_fade);
		pkn_high=(NumberPicker)findViewById(R.id.pkn_high);
		pkn_low=(NumberPicker)findViewById(R.id.pkn_low);
		pkn_balance.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
		pkn_fade.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
		pkn_high.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
		pkn_low.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
		
		pkn_balance.setMinValue(0);
	     pkn_balance.setMaxValue(maxValue-minValue);
	     pkn_balance.setValue(7);
	     pkn_balance.setDisplayedValues(voice_str);
 
	     pkn_fade.setMinValue(0);
	     pkn_fade.setMaxValue(maxValue-minValue);
	     pkn_fade.setValue(7);
	     pkn_fade.setDisplayedValues(voice_str);
	     
	     pkn_high.setMinValue(0);
	     pkn_high.setMaxValue(maxValue-minValue);
	     pkn_high.setValue(7);
	     pkn_high.setDisplayedValues(voice_str);
	     
	     pkn_low.setMinValue(0);
	     pkn_low.setMaxValue(maxValue-minValue);
	     pkn_low.setValue(7);
	     pkn_low.setDisplayedValues(voice_str);
	     
	     
		ckb_lound=(CheckBox)findViewById(R.id.ckb_lound);
		ckb_speed=(CheckBox)findViewById(R.id.ckb_speed);
		
		btn_audio_dist=(Button)findViewById(R.id.btn_audio_dist);
		spn_audio=(Spinner)findViewById(R.id.spn_audio);
		
		btn_audio_dist.setOnClickListener(this);
		
		pkn_balance.setOnValueChangedListener(new OnValueChangeListener() {
			
			@Override
			public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
				Log.i(TAG, "value "+newVal);
				 mCanbusData.setCur_balance(newVal);
				 sendCmd(0x02,newVal);
			}
		});
		pkn_fade.setOnValueChangedListener(new OnValueChangeListener() {
			
			@Override
			public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
				mCanbusData.setCur_fade(newVal);
				sendCmd(0x03,newVal);
			}
		});
		pkn_high.setOnValueChangedListener(new OnValueChangeListener() {
	
	@Override
	public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
		// TODO Auto-generated method stub
		mCanbusData.setCur_high(newVal);
		sendCmd(0x0F,newVal);
	}
		});
		pkn_low.setOnValueChangedListener(new OnValueChangeListener() {
	
	@Override
	public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
		// TODO Auto-generated method stub
		mCanbusData.setCru_low(newVal);
		sendCmd(0x10,newVal);
	}
		});
		 
		  audio_adapter = ArrayAdapter.createFromResource(CanApp.GetInstance().getApplicationContext(), R.array.audio, android.R.layout.simple_spinner_item);
		  audio_adapter.setDropDownViewResource(R.layout.spinner_style);
		  
	        spn_audio.setAdapter(audio_adapter);
	        spn_audio.setOnItemSelectedListener(new OnItemSelectedListener() {
				
				@Override
				public void onNothingSelected(AdapterView<?> parent) {
					// TODO Auto-generated method stub
					
				}
				
				@Override
				public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
					// TODO Auto-generated method stub
					mCanbusData.setVoice_choice(position);
					sendCmd(0x0E,position);
					//send cmd
				}
			});
	        
	        ckb_lound.setOnCheckedChangeListener(new OnCheckedChangeListener() {
				
				@Override
				public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
					// TODO Auto-generated method stub
					if(isChecked)
					{
						mCanbusData.setVoice_lound(1);
					}else
					{
						mCanbusData.setVoice_lound(0);
					}
					
					sendCmd(0x0C,mCanbusData.getVoice_lound());
				}
			});
	        ckb_speed.setOnCheckedChangeListener(new OnCheckedChangeListener() {
				
				@Override
				public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
					// TODO Auto-generated method stub
					if(isChecked)
					{
						mCanbusData.setVoice_speed(1);
					}else
					{
						mCanbusData.setVoice_speed(0);
					}
					
					sendCmd(0x0D,mCanbusData.getVoice_speed());
				}
			});
	        
	        initUI();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
	// TODO Auto-generated method stub
	super.onHiddenChanged(hidden);
	if(!hidden)
	{
		 initUI();
	}
	}
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		
	}
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch(v.getId())
		{
		case R.id.btn_audio_dist:
			if(mCanbusData.getVoice_dist()==0)
			{
				mCanbusData.setVoice_dist(1);
				btn_audio_dist.setText(R.string.hw_bk_audio_all);
			}else
			{
				mCanbusData.setVoice_dist(0);
				btn_audio_dist.setText(R.string.hw_bk_audio_driver);
			}
			sendCmd(0x0B, mCanbusData.getVoice_dist());
			break;
		}
	}
	
	public void initUI()
	{
		pkn_balance.setValue(mCanbusData.getCur_balance());
		pkn_fade.setValue(mCanbusData.getCur_fade());
		pkn_high.setValue(mCanbusData.getCur_high());
		pkn_low.setValue(mCanbusData.getCru_low());
		 
	     if(mCanbusData.getVoice_lound()==1)
	     {
	    	 ckb_lound.setChecked(true);
	     }else
	     {
	    	 ckb_lound.setChecked(false);
	     }
	     if(mCanbusData.getVoice_speed()==1)
	     {
	    	 ckb_speed.setChecked(true);
	     }else
	     {
	    	 ckb_speed.setChecked(false);
	     }
	 
	     if(mCanbusData.getVoice_dist()==1)
	     {
	    	 btn_audio_dist.setText(R.string.hw_bk_audio_all);
	     }else
	     {
	    	 btn_audio_dist.setText(R.string.hw_bk_audio_driver);
	     }
		 
	     Log.i(TAG, "select tion "+mCanbusData.getVoice_choice());
	     	spn_audio.setSelection(mCanbusData.getVoice_choice(),true);
	     	 
//	     	audio_adapter = ArrayAdapter.createFromResource(CanApp.GetInstance().getApplicationContext(), R.array.audio, android.R.layout.simple_spinner_item);
//		  	audio_adapter.setDropDownViewResource(R.layout.spinner_style);
//	        spn_audio.setAdapter(audio_adapter);
		
	}
	
	private void sendCmd(int cmd,int para)
	{
		byte cmdArr[]=new byte[4];
		cmdArr[0]=0x02;
		cmdArr[1]=(byte) 0xAD;
		cmdArr[2]=(byte)cmd;
		cmdArr[3]=(byte)para;
		
		if(myDecoder!=null)
		{
		myDecoder.sendCmdToCan(cmdArr, cmdArr.length);
		}
		
		cmdArr=null;
	}
}
