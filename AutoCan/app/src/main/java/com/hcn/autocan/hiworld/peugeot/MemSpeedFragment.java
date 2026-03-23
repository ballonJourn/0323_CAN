/**
 * 
 */
package com.hcn.autocan.hiworld.peugeot;

import java.util.ArrayList;

import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener; 
import android.widget.NumberPicker;
import android.widget.NumberPicker.OnValueChangeListener; 

/**
 * @author lhr
 *2018-09-18
 *
 *在该界面不刷UI
 *后台才刷UI
 */
public class MemSpeedFragment  extends BaseFragment implements OnClickListener{

	private String TAG=MyContants.TAG+"speedFragment->";  
	private Button btn_mem_reset;    
	private Button btn_mem_set;
	private Button btn_cru_set;
	private CheckBox ckb_mem1;
	private CheckBox ckb_mem2;
	private CheckBox ckb_mem3;
	private CheckBox ckb_mem4;
	private CheckBox ckb_mem5;
	private CheckBox ckb_mem6;
	private CheckBox ckb_on_off;
	
	private NumberPicker num_pk_mem1;
	private NumberPicker num_pk_mem2;
	private NumberPicker num_pk_mem3;
	private NumberPicker num_pk_mem4;
	private NumberPicker num_pk_mem5;
	private NumberPicker num_pk_mem6;
	private int checkFunc;
	private CanDataBaseDecorder myDecoder;
	   private CanBusDataHW_Peugeot mCanbusData;
	   
	   int mem_speed1=0;
	   int mem_speed2=0;
	   int mem_speed3=0;
	   int mem_speed4=0;
	   int mem_speed5=0;
	   int mem_speed6=0; 
	   
	   boolean mem_check1=false;
	   boolean mem_check2=false;
	   boolean mem_check3=false;
	   boolean mem_check4=false;
	   boolean mem_check5=false;
	   boolean mem_check6=false;
	   boolean on_off=false;
	   
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= mActivity.getCanService().getBaseDecorder();
		mCanbusData=(CanBusDataHW_Peugeot) myDecoder.getCanbusData();
		return R.layout.speed_setting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		ckb_on_off=(CheckBox)findViewById(R.id.ckb_on_off);
		num_pk_mem1=(NumberPicker)findViewById(R.id.num_pk_mem1);
		num_pk_mem2=(NumberPicker)findViewById(R.id.num_pk_mem2);
		num_pk_mem3=(NumberPicker)findViewById(R.id.num_pk_mem3);
		num_pk_mem4=(NumberPicker)findViewById(R.id.num_pk_mem4);
		num_pk_mem5=(NumberPicker)findViewById(R.id.num_pk_mem5);
		num_pk_mem6=(NumberPicker)findViewById(R.id.num_pk_mem6);
		
		ckb_mem1=(CheckBox)findViewById(R.id.ckb_mem1);
		ckb_mem2=(CheckBox)findViewById(R.id.ckb_mem2);
		ckb_mem3=(CheckBox)findViewById(R.id.ckb_mem3);
		ckb_mem4=(CheckBox)findViewById(R.id.ckb_mem4);
		ckb_mem5=(CheckBox)findViewById(R.id.ckb_mem5);
		ckb_mem6=(CheckBox)findViewById(R.id.ckb_mem6);
		
		btn_mem_reset=(Button)findViewById(R.id.btn_mem_reset);
		btn_mem_set=(Button)findViewById(R.id.btn_mem_set);
		btn_cru_set=(Button)findViewById(R.id.btn_cru_set);
		btn_mem_reset.setOnClickListener(this);
		btn_mem_set.setOnClickListener(this);
		btn_cru_set.setOnClickListener(this);

		num_pk_mem1.setMaxValue(255);
		num_pk_mem1.setMinValue(0);
		num_pk_mem2.setMaxValue(255);
		num_pk_mem2.setMinValue(0);
		num_pk_mem3.setMaxValue(255);
		num_pk_mem3.setMinValue(0);
		num_pk_mem4.setMaxValue(255);
		num_pk_mem4.setMinValue(0);
		num_pk_mem5.setMaxValue(255);
		num_pk_mem5.setMinValue(0);
		num_pk_mem6.setMaxValue(255);
		num_pk_mem6.setMinValue(0);
		
		textColor();
		updateUI();
		
		num_pk_mem1.setOnValueChangedListener(new OnValueChangeListener() {
			
			@Override
			public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
				// TODO Auto-generated method stub
				mem_speed1=newVal;
                sendInfoToCan();
			}
		});
		num_pk_mem2.setOnValueChangedListener(new OnValueChangeListener() {
			
			@Override
			public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
				// TODO Auto-generated method stub
				mem_speed2=newVal;
                sendInfoToCan();
			}
		});
		num_pk_mem3.setOnValueChangedListener(new OnValueChangeListener() {
	
	@Override
	public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
		// TODO Auto-generated method stub
		mem_speed3=newVal;
        sendInfoToCan();
	}
		});
		num_pk_mem4.setOnValueChangedListener(new OnValueChangeListener() {
	
	@Override
	public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
		// TODO Auto-generated method stub
		mem_speed4=newVal;
        sendInfoToCan();
	}
		});
		num_pk_mem5.setOnValueChangedListener(new OnValueChangeListener() {
	
	@Override
	public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
		// TODO Auto-generated method stub
		mem_speed5=newVal;
        sendInfoToCan();
	}
		});
		num_pk_mem6.setOnValueChangedListener(new OnValueChangeListener() {
	
	@Override
	public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
		// TODO Auto-generated method stub
		mem_speed6=newVal;
        sendInfoToCan();
	}
		});
		
		ckb_mem1.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check1=isChecked;
				//true bit6 置1  .false bit6 置0
				if(isChecked)
				{
					checkFunc=checkFunc|0x40;
				}else
				{
					checkFunc=checkFunc&0xBF;
				}
				sendInfoToCan();
			}
		});
		ckb_mem2.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check2=isChecked;
				if(isChecked)
				{
					checkFunc=checkFunc|0x20;
				}else
				{
					checkFunc=checkFunc&0xDF;
				}
				sendInfoToCan();
			}
		});

		ckb_mem3.setOnCheckedChangeListener(new OnCheckedChangeListener() {
	
	@Override
	public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		// TODO Auto-generated method stub
		mem_check3=isChecked;
		if(isChecked)
		{
			checkFunc=checkFunc|0x10;
		}else
		{
			checkFunc=checkFunc&0xEF;
		}
		sendInfoToCan();
	}
		});
		ckb_mem4.setOnCheckedChangeListener(new OnCheckedChangeListener() {
	
	@Override
	public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		// TODO Auto-generated method stub
		mem_check4=isChecked;
		if(isChecked)
		{
			checkFunc=checkFunc|0x08;
		}else
		{
			checkFunc=checkFunc&0xF7;
		}
		sendInfoToCan();
	}
		});
		ckb_mem5.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			@Override
		public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		// TODO Auto-generated method stub
		mem_check5=isChecked;
		if(isChecked)
		{
			checkFunc=checkFunc|0x04;
		}else
		{
			checkFunc=checkFunc&0xFB;
		}
		sendInfoToCan();
	}
		});
		ckb_mem6.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			@Override
		public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		// TODO Auto-generated method stub
		mem_check6=isChecked;
		if(isChecked)
		{
			checkFunc=checkFunc|0x02;
		}else
		{
			checkFunc=checkFunc&0xFD;
		}
		sendInfoToCan();
			}
		});

		ckb_on_off.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				on_off=isChecked;
				if(isChecked)
				{
					checkFunc=checkFunc|0x80;
				}else
				{
					checkFunc=checkFunc&0x7F;
				}
				sendInfoToCan();
			}
		});
	}

	void sendInfoToCan() {
		if (mCanbusData.getSpeed_status() == 0) {
			sendMenToCan();
		} else if (mCanbusData.getSpeed_status() == 1) {
			sendCruToCan();
		} else {
//			sendLimitToCan();
		}
	}

	void sendMenToCan() {
		byte memArray[] = new byte[12];
		memArray[0] = 0x0A;
		memArray[1] = (byte) 0x8A;
		memArray[2] = (byte) checkFunc;	
		memArray[3] = (byte) num_pk_mem1.getValue();
		memArray[4] = (byte) num_pk_mem2.getValue();
		memArray[5] = (byte) num_pk_mem3.getValue();
		memArray[6] = (byte) num_pk_mem4.getValue();
		memArray[7] = (byte) num_pk_mem5.getValue();
		memArray[8] = (byte) num_pk_mem6.getValue();
		memArray[9] = 0x00;
		memArray[10] = 0x00;
		memArray[11] = 0x00;
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(memArray, memArray.length);
	}

	void sendCruToCan() {
		byte memArray[] = new byte[12];
		memArray[0] = 0x0A;
		memArray[1] = (byte) 0x8B;
		memArray[2] = (byte) checkFunc;
		memArray[3] = (byte) num_pk_mem1.getValue();
		memArray[4] = (byte) num_pk_mem2.getValue();
		memArray[5] = (byte) num_pk_mem3.getValue();
		memArray[6] = (byte) num_pk_mem4.getValue();
		memArray[7] = (byte) num_pk_mem5.getValue();
		memArray[8] = (byte) num_pk_mem6.getValue();
		memArray[9] = 0x00;
		memArray[10] = 0x00;
		memArray[11] = 0x00;
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(memArray, memArray.length);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		updateUI();
	}
	@Override
	public void Refresh(int type, int canID) {
		if(CanBaseData.CanSpeedType==type){
			updateUI();
		}
	}

	//后台才刷新接收到数据的 UI  
	public void updateUI()
	{
		if(mCanbusData.getSpeedList()==null)
		{
			return;
		}
		int index=-1;
		if(mCanbusData.getSpeed_status()==0)
		{
			 ckb_on_off.setChecked(mCanbusData.isMem_start());
			 
			 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[0]);
			 Log.i(TAG, "index "+index);
			
			if(index!=-1)
			{ 
				num_pk_mem1.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
				ckb_mem1.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
			 
				index=-1;  //使用之后 重置为-1
			}else
			{
				num_pk_mem1.setValue(97);	
			}
			
			 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[1]);
				if(index!=-1)
				{
					num_pk_mem2.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
					ckb_mem2.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
					index=-1;  //使用之后 重置为-1
				}else
				{
					num_pk_mem2.setValue(57);	
				}
				
				 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[2]);
					if(index!=-1)
					{
						num_pk_mem3.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
						ckb_mem3.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
						index=-1;  //使用之后 重置为-1
					}else
					{
						num_pk_mem3.setValue(69);	
					}
				
					 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[3]);
						if(index!=-1)
						{
							num_pk_mem4.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
							ckb_mem4.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
							index=-1;  //使用之后 重置为-1
						}else
						{
							num_pk_mem4.setValue(101);	
						}
						
						 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[4]);
							if(index!=-1)
							{
								num_pk_mem5.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
								ckb_mem5.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
								index=-1;  //使用之后 重置为-1
							}else
							{
								num_pk_mem5.setValue(96);	
							}
							
								index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[5]);
								if(index!=-1)
								{
									num_pk_mem6.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
									ckb_mem6.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
									index=-1;  //使用之后 重置为-1
								}else
								{
									num_pk_mem6.setValue(70);	
								}
		}else
		{
//97 57 69 101 96 70
			 ckb_on_off.setChecked(mCanbusData.isCru_start());
			 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[0]);
			if(index!=-1)
			{
				num_pk_mem1.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
				ckb_mem1.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
				index=-1;  //使用之后 重置为-1
			}else
			{
				num_pk_mem1.setValue(97);	
			}
			
			 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[1]);
				if(index!=-1)
				{
					num_pk_mem2.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
					ckb_mem2.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
					index=-1;  //使用之后 重置为-1
				}else
				{
					num_pk_mem2.setValue(57);	
				}
				
				 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[2]);
					if(index!=-1)
					{
						num_pk_mem3.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
						ckb_mem3.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
						index=-1;  //使用之后 重置为-1
					}else
					{
						num_pk_mem3.setValue(69);	
					}
				
					 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[3]);
						if(index!=-1)
						{
							num_pk_mem4.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
							ckb_mem4.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
							index=-1;  //使用之后 重置为-1
						}else
						{
							num_pk_mem4.setValue(101);	
						}
						
						 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[4]);
							if(index!=-1)
							{
								num_pk_mem5.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
								ckb_mem5.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
								index=-1;  //使用之后 重置为-1
							}else
							{
								num_pk_mem5.setValue(96);	
							}
							
							 index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[5]);
								if(index!=-1)
								{
									num_pk_mem6.setValue(mCanbusData.getSpeedList().get(index).getVaule());	
									ckb_mem6.setChecked(mCanbusData.getSpeedList().get(index).getChecked());
									index=-1;  //使用之后 重置为-1
								}else
								{
									num_pk_mem6.setValue(70);	
								}
		
		}
	}
	
	byte cmdArray[] ;
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		cmdArray=new byte[12];
		switch(v.getId())
		{
		case R.id.btn_mem_reset:
			//区分是 记忆速度 还是巡航速度
//			if(mCanbusData.getSpeedList()==null)
//				return;
			
			if(mCanbusData.getSpeed_status()==0)
			{
				 
				int index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[0]);
				if(index!=-1)
				{
				mCanbusData.getSpeedList().get(index).setValue(num_pk_mem1.getValue());
				mCanbusData.getSpeedList().get(index).setChecked(ckb_mem1.isChecked() );
				index=-1;  //使用之后 重置为-1
				}
				
				index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[1]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem2.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem2.isChecked() );
					index=-1;  //使用之后 重置为-1
					}
					
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[2]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem3.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem3.isChecked() );
					index=-1;  //使用之后 重置为-1
					}
					
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[3]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem4.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem4.isChecked() );
					index=-1;  //使用之后 重置为-1
					}
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[4]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem5.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem5.isChecked() );
					index=-1;  //使用之后 重置为-1
					}
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getMemSpeedTitle()[5]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue( num_pk_mem6.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem6.isChecked() );
					index=-1;  //使用之后 重置为-1
					}
			 
				cmdArray[0]=0x0A;
				cmdArray[1]=(byte) 0x8A;
				cmdArray[2]=(byte) checkFunc;
				cmdArray[3]=(byte) num_pk_mem1.getValue();
				cmdArray[4]=(byte) num_pk_mem2.getValue();
				cmdArray[5]=(byte) num_pk_mem3.getValue();
				cmdArray[6]=(byte) num_pk_mem4.getValue();
				cmdArray[7]=(byte) num_pk_mem5.getValue();
				cmdArray[8]=(byte) num_pk_mem6.getValue();
				cmdArray[9]=0x00;
				cmdArray[10]=0x00;
				cmdArray[11]=0x00;
				myDecoder.sendCmdToCan(cmdArray, cmdArray.length);
			}else
			{
				int index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[0]);
				if(index!=-1)
				{
				mCanbusData.getSpeedList().get(index).setValue(num_pk_mem1.getValue());
				mCanbusData.getSpeedList().get(index).setChecked(ckb_mem1.isChecked());
				index=-1;  //使用之后 重置为-1
				}
				
				index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[1]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem2.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem2.isChecked());
					index=-1;  //使用之后 重置为-1
					}
					
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[2]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem3.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem3.isChecked());
					index=-1;  //使用之后 重置为-1
					}
					
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[3]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem4.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem4.isChecked());
					index=-1;  //使用之后 重置为-1
					}
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[4]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem5.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem5.isChecked());
					index=-1;  //使用之后 重置为-1
					}
					index =findIndex(mCanbusData.getSpeedList(), mCanbusData.getCruSpeedTitle()[5]);
					if(index!=-1)
					{
					mCanbusData.getSpeedList().get(index).setValue(num_pk_mem6.getValue());
					mCanbusData.getSpeedList().get(index).setChecked(ckb_mem6.isChecked());
					index=-1;  //使用之后 重置为-1
					}
			 
				cmdArray[0]=0x0A;
				cmdArray[1]=(byte) 0x8B;
				cmdArray[2]=(byte) checkFunc;
				cmdArray[3]=(byte) num_pk_mem1.getValue();
				cmdArray[4]=(byte) num_pk_mem2.getValue();
				cmdArray[5]=(byte) num_pk_mem3.getValue();
				cmdArray[6]=(byte) num_pk_mem4.getValue();
				cmdArray[7]=(byte) num_pk_mem5.getValue();
				cmdArray[8]=(byte) num_pk_mem6.getValue();
				cmdArray[9]=0x00;
				cmdArray[10]=0x00;
				cmdArray[11]=0x00;
				myDecoder.sendCmdToCan(cmdArray, cmdArray.length);
			}
			
			cmdArray=null;
			break;
		case R.id.btn_mem_set:
			//刷记忆速度
			mCanbusData.setSpeed_status(0);
			textColor();
			updateUI();
			break;
		case R.id.btn_cru_set:
			//刷巡航速度
			mCanbusData.setSpeed_status(1);
			textColor();
			updateUI();
			break;
		}
	}

	public void textColor()
	{
		if(mCanbusData.getSpeed_status()==0)
		{
		btn_mem_set.setTextColor(Color.BLUE);
		btn_cru_set.setTextColor(Color.WHITE);
		}else
		{
			btn_mem_set.setTextColor(Color.WHITE);
			btn_cru_set.setTextColor(Color.BLUE);
		}
	}
	public int findIndex(ArrayList <ISpeedItem> speedList,String title)
	{
		if(speedList==null)
		{
			return -1;
		} 
		for(int index=0;index<speedList.size();index++)
		{ 
			if(speedList.get(index).getTitle().equals(title))
			{
				return  index;
			}
		}
		return -1;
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
}
