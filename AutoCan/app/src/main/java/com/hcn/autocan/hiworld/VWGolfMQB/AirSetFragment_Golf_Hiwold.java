package com.hcn.autocan.hiworld.VWGolfMQB;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import android.R.integer;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.support.v4.app.Fragment;
import android.text.StaticLayout;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ProgressBar;
import android.widget.TextView;

public class AirSetFragment_Golf_Hiwold extends BaseFragment implements OnTouchListener,OnClickListener,IAirSetInterface{
	ImageButton mAir_set_left_t_add = null;
	TextView mAir_set_left_t_show = null;
	ImageButton mAir_set_left_t_dec = null;
	ImageButton mAir_set_fan_dec = null;
	ImageView mAir_set_fan_view = null;
	ImageButton mAir_set_fan_add = null;
	
	ImageButton mAir_set_fan_dec_7 = null;
	ProgressBar mAir_set_fan_view_7 = null;
	ImageButton mAir_set_fan_add_7 = null;
	
	ImageButton mAir_set_left_heat = null;
	ImageButton mAir_set_cycle_btn = null;
	ImageButton mAir_set_right_heat = null;
	
	ImageButton mAir_set_right_t_add = null;
	TextView mAir_set_right_t_show = null;
	ImageButton mAir_set_right_t_dec = null;
	ImageButton mAir_set_air_off_on = null;
	ImageButton mAir_set_dual = null;
	ImageButton mAir_set_auto = null;
	ImageButton mAir_set_ac = null;
	
	
	ImageButton mAir_set_up_btn = null;
	ImageButton mAir_set_horizontal_btn = null;
	ImageButton mAir_set_down_btn = null;

	ImageButton mAir_set_dec_rear_t = null;
	TextView mAir_set_rear_t_show = null;
	ImageButton mAir_set_add_rear_t = null;
	
	
	ImageButton mAir_set_RearLock = null;
	ImageButton mAir_set_ac_cycle = null;
	ImageButton mAir_set_fen_level = null;

	ImageButton mAir_set_Auto2 = null;
	ImageButton mAir_set_heat_dialog = null;
	ImageButton mAir_set_left_heat_show = null;
	ImageButton mAir_set_Aeration_dialog = null;
	ImageButton mAir_set_right_heat_show = null;
	
	ImageButton mAir_set_heat_dialog_rear = null;
	ImageButton mAir_set_left_heat_show_rear = null;
	ImageButton mAir_set_right_heat_show_rear = null;
	
	ImageButton mAir_set_clean_air = null;
	
	ImageButton mAir_set_steering_wheel_heating = null;
	
	ImageButton mAir_set_steering_wheel_heatingSync = null;
	
	ImageButton mAir_set_Auto_MaxFront = null;
	
	ImageButton mAir_set_RightAeration = null;
	
	ImageButton mAir_set_leftAeration = null;

	ImageButton mRear = null;
	ImageButton mFront = null;
	
    ProgressBar mAir_set_progressBar_7_Rear = null;
    ImageButton mAir_set_fan_add_7_Rear = null;
    ImageButton mAir_set_fan_dec_7_Rear = null;
	
    ImageButton mAir_set_air_off_on_rear = null;
    ImageButton mAir_set_auto_rear = null;
    
    ImageButton mAir_set_par_btn_rear = null;
    ImageButton mAir_set_down_btn_Rear = null;
   
    View mForntView = null;
    View mRearView = null;
    
    View mAir_set_up_down_4_layout = null;
    ImageButton mAir_set_up_down_btn_1 = null;
    ImageButton mAir_set_up_down_btn_2 = null;
    ImageButton mAir_set_up_down_btn_3 = null;
    ImageButton mAir_set_up_down_btn_4 = null;
    ImageButton mAir_set_ac_max = null;
    ImageButton mAir_set_fornt_heat = null;
    ImageButton mAir_set_back_heat = null;
   
	int mCurBtnIndexType = 0;

	View mFan_7 = null;
	View mFan_8 = null;
	ImageButton mBtn_1 = null;
	ImageButton mBtn_2 = null;
	CanDataBaseDecorder mCanDataBaseDecorder = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		if (CanApp.GetInstance() != null && CanApp.GetInstance().getCanService() != null) {
			mCanDataBaseDecorder = CanApp.GetInstance().getCanService().getBaseDecorder();
            }

		if(Util.getAirReverseFlag()!=0){
			return R.layout.air_set_golf_reverse;
		}
		return R.layout.air_set_golf;
	}
	
	@Override
	public void onStart() {
		// TODO Auto-generated method stub
		super.onStart();
	}

	@Override
	public void onResume(){
		super.onResume();
		CanAirWindow proData = CanApp.GetInstance().getAirWindow();
		mCanDataBaseDecorder.setAirSetShow(true);
		if (proData != null) {
			proData.mCanShowAirWindow = false;
			proData.HideMsg();
			updateUI();
		}
	}

	@Override
	public void onPause(){
		super.onPause();
		CanAirWindow proData = CanApp.GetInstance().getAirWindow();
		if (proData != null) {
			proData.mCanShowAirWindow = true;
		}
	}
	
	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (mCanDataBaseDecorder != null) {
			mCanDataBaseDecorder.fragmentHidden(AirSetFragment_Golf_Hiwold.class.getName(),hidden);
		}
		CanAirWindow proData = CanApp.GetInstance().getAirWindow();
		if (!hidden) {
			if (proData != null) {
				proData.mCanShowAirWindow = false;
				proData.HideMsg();
				updateUI();
			}
			mCanDataBaseDecorder.setAirSetShow(true);
		} else {
			mCanDataBaseDecorder.setAirSetShow(false);
			if (proData != null) {
				proData.mCanShowAirWindow = true;
				
			}
		}
	}
	
	@Override
	 public void update_Open(int value){
		if (mAir_set_air_off_on  != null ) {
			if (value != 1) {
				setImageBtViewBg(mAir_set_air_off_on, R.drawable.air_btn_n);
				if (mAir_set_fen_level != null) {
					setImageBtViewBg(mAir_set_fen_level, R.drawable.air_btn_n);
				}
				setImageBtViewSrc(mAir_set_air_off_on, R.drawable.air_off);
			} else {
				setImageBtViewBg(mAir_set_air_off_on,R.drawable.air_btn_1_n);
				if (mAir_set_fen_level != null) {
					setImageBtViewBg(mAir_set_fen_level, R.drawable.air_btn_1_n);
				}
				setImageBtViewSrc(mAir_set_air_off_on,R.drawable.air_on);
			}
		}
	 }
	
	@Override
	 public void update_Dual(int value){
		 if (mAir_set_dual != null) {
			 if (value != 1) {
				 setImageBtViewBg(mAir_set_dual,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(mAir_set_dual,R.drawable.air_btn_1_n);
			}
            }
	 }
	 
	@Override
	 public void update_RearLock(int value){
		 if (mAir_set_RearLock != null) {
			if (value  != 1) {
				setImageBtViewBg(mAir_set_RearLock,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(mAir_set_RearLock,R.drawable.air_btn_1_n);
			}
            }
	 }
	 
	@Override
	 public void update_AC(int value){
		if (mAir_set_ac  != null) {
		 	if (value != 1) {
				setImageBtViewBg(mAir_set_ac,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(mAir_set_ac,R.drawable.air_btn_1_n);
			}
            }
	 }

	@Override
	 public void update_AQS(int aqsValue,int cycleValue){
		if (mAir_set_cycle_btn  != null) {
			if (aqsValue == 1) {
				setImageBtViewBg(mAir_set_cycle_btn,R.drawable.ait_btn_small_n);
				setImageBtViewSrc(mAir_set_cycle_btn, R.drawable.raise_cycle_in_auto);
				
			}
			else {
				if (cycleValue != 1) {
					setImageBtViewBg(mAir_set_cycle_btn,R.drawable.ait_btn_small_n);
					setImageBtViewSrc(mAir_set_cycle_btn, R.drawable.raise_cycle_out);
				}
				else {
					setImageBtViewBg(mAir_set_cycle_btn,R.drawable.ait_btn_small_n);
					setImageBtViewSrc(mAir_set_cycle_btn, R.drawable.raise_cycle_in);
				}
			}
            }
	 }
	 
	@Override
	 public void update_AirOnProfile(int Value){
		 if (mAir_set_fen_level  != null) {
			if (Value == 0) {
				setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
				setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_low);
			}
			else if (Value == 1){
				setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
				setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_m);
			}
			else if (Value == 2){
				setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
				setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_s);
			}
		}
	 }
		
	@Override
	public void update_leftTemperature (String Value){
		if (mAir_set_left_t_show  != null) {
			mAir_set_left_t_show.setText(Value);
		}
	}
	
	@Override
	public void update_RightTemperature (String Value){
		if (mAir_set_right_t_show  != null) {
			mAir_set_right_t_show.setText(Value);
		}
	}
	
	@Override
	public void update_WindSpeed_7 (int value){
		if (mAir_set_fan_view_7 != null) {
			mAir_set_fan_view_7.setMax(7);
			mAir_set_fan_view_7.setProgress(value);
		}
	}
	
	@Override
	public void update_WindMod (int upValue,int horizontalValue,int downValue){
		if (mAir_set_up_btn != null) {
			if (upValue == 0x01) {
				  setImageBtViewBg(mAir_set_up_btn,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_up_btn,R.drawable.air_btn_n);
			}
            }
		
		if (mAir_set_horizontal_btn != null) {
			if (horizontalValue == 0x01) {
				  setImageBtViewBg(mAir_set_horizontal_btn,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_horizontal_btn,R.drawable.air_btn_n);
			}
            }
		
		if (mAir_set_down_btn != null) {
			if (downValue == 0x01) {
				  setImageBtViewBg(mAir_set_down_btn,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_down_btn,R.drawable.air_btn_n);
			}
            }
	}
	 
	@Override
	public void update_AutoSmall_ACMax_MaxFront(int autoSmallvalue, int ACMaxValue ,int MaxFrontValue){
		if (mAir_set_Auto2 != null) {
			if (autoSmallvalue == 1) {
				mCurBtnIndexType = 0;
			}
			else if(ACMaxValue == 1){
				mCurBtnIndexType = 1;
			}
			else if(MaxFrontValue == 1){
				mCurBtnIndexType = 2;
			}
			else {
				mCurBtnIndexType = 3;
			}
			
			if (mCurBtnIndexType == 0) {
				setImageBtViewSrc(mAir_set_Auto2,R.drawable.air_auto);
				 setImageBtViewBg(mAir_set_Auto2,R.drawable.air_btn_1_n);
			}
			else if (mCurBtnIndexType == 1){
				setImageBtViewSrc(mAir_set_Auto2,R.drawable.raise_vvv_acmax);
				setImageBtViewBg(mAir_set_Auto2,R.drawable.air_btn_1_n);
			}
			else if (mCurBtnIndexType == 2){
				setImageBtViewSrc(mAir_set_Auto2,R.drawable.raise_vvv_fornt1);
				setImageBtViewBg(mAir_set_Auto2,R.drawable.air_btn_1_n);
			}
			else {
				setImageBtViewBg(mAir_set_Auto2,R.drawable.air_btn_n);
			}    
            }
	}
	
	@Override
	public void update_Left_Heat (int value){
		if (mAir_set_left_heat_show != null) {
			mAir_set_left_heat_show.setImageResource(getheatleftSrcId(value));
            }
	}
	
	@Override
	public void update_Right_Heat (int value){
		if (mAir_set_right_heat_show != null) {
			mAir_set_right_heat_show.setImageResource(getheatRightSrcId(value));
            }
	}
	
	@Override
	public void update_CleanAir (int value){
		if (mAir_set_clean_air != null) {
			if (value == 0x01) {
				  setImageBtViewBg(mAir_set_clean_air,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_clean_air,R.drawable.air_btn_n);
			}
            }
	}
	
	@Override
	public void update_Rear_WindSpeed_7 (int value){
		  if (mAir_set_progressBar_7_Rear != null) {
			   mAir_set_progressBar_7_Rear.setProgress(value);
		    } 
	}
	
	@Override
	public void update_Rear_Open (int value){
		if (mAir_set_air_off_on_rear != null) {
		    	if (value == 1) {
		    			setImageBtViewBg(mAir_set_air_off_on_rear,R.drawable.air_btn_1_n);
					setImageBtViewSrc(mAir_set_air_off_on_rear, R.drawable.air_on);
			} else {
		    			setImageBtViewBg(mAir_set_air_off_on_rear,R.drawable.air_btn_n);
					setImageBtViewSrc(mAir_set_air_off_on_rear, R.drawable.air_off);
			}
		}
	}
	
	@Override
	public void update_Rear_auto (int value){
		if (mAir_set_auto_rear != null) {
			if (value == 1) {
		    	setImageBtViewBg(mAir_set_auto_rear,R.drawable.air_btn_1_n);
					
			} else {
		    	setImageBtViewBg(mAir_set_auto_rear,R.drawable.air_btn_n);
					
			}
		}
	}
	
	@Override
	public void update_Steering_Wheel_Heating (int value){
		if (mAir_set_steering_wheel_heating != null) {
			
			if (value == 0x01) {
	    		setImageBtViewBg(mAir_set_steering_wheel_heating,R.drawable.air_btn_1_n);
			}
			else {
				setImageBtViewBg(mAir_set_steering_wheel_heating,R.drawable.air_btn_n);
			}
			
		}
	}
	
	@Override
	public void update_Steering_Wheel_HeatingSycn (int value){
		if (mAir_set_steering_wheel_heatingSync != null) {
			
			if (value == 0x01) {
	    		setImageBtViewBg(mAir_set_steering_wheel_heatingSync,R.drawable.air_btn_1_n);
			}
			else {
				setImageBtViewBg(mAir_set_steering_wheel_heatingSync,R.drawable.air_btn_n);
			}
			
		}
	}
	
	
	@Override
	public void update_Rear_ParallelWind (int value){
		  if (mAir_set_par_btn_rear != null) {
			  if (value == 0x01) {
				  setImageBtViewBg(mAir_set_par_btn_rear,R.drawable.air_btn_1_n);
			  }
			  else {
				  setImageBtViewBg(mAir_set_par_btn_rear,R.drawable.air_btn_n);
			  }
		}
	}
	
	@Override
	public void update_Rear_DownWind (int value){
		  if (mAir_set_down_btn_Rear != null) {
			  if (value == 0x01) {
				  setImageBtViewBg(mAir_set_down_btn_Rear,R.drawable.air_btn_1_n);
			  }
			  else {
				  setImageBtViewBg(mAir_set_down_btn_Rear,R.drawable.air_btn_n);
			  }
		}
	}
	
	//迈腾
	void updateUI(){
		if (mCanDataBaseDecorder != null) {
			mCanDataBaseDecorder.callBackAirUpdate(this);
		}
	}
	
	//获取左座椅加热
	private int getheatleftSrcId(int index){
		int id = R.drawable.raise_vvv_heat_left0;
		switch (index) {
		case 0:
			id = R.drawable.raise_vvv_heat_left0;
			break;
		case 1:
			id = R.drawable.raise_vvv_heat_left1;
			break;
		case 2:
			id = R.drawable.raise_vvv_heat_left2;
			break;
		case 3:
			id = R.drawable.raise_vvv_heat_left3;
			break;
		default:
			break;
		}
		return id;
	}
	//获取右座椅加热
		private int getheatRightSrcId(int index){
			int id = R.drawable.raise_vvv_heat_right0;
			switch (index) {
			case 0:
				id = R.drawable.raise_vvv_heat_right0;
				break;
			case 1:
				id = R.drawable.raise_vvv_heat_right1;
				break;
			case 2:
				id = R.drawable.raise_vvv_heat_right2;
				break;
			case 3:
				id = R.drawable.raise_vvv_heat_right3;
				break;
			default:
				break;
			}
			return id;
		}
	
	
	Handler handler = new Handler() {
		@Override
        public void handleMessage(Message msg) {  
          Log.i("whj", "handleMessage");
      	  updateUI();
      	  super.handleMessage(msg);  
       }
    };
    
    /******
     **设置左边温度值   isHaveCleanAir 是否存在清除按钮
     */
    @Override
    public void initViewLeftT(boolean isHaveCleanAir){
    	View view = findViewById(R.id.air_set_left_t_Layview_1);
		if (view != null) {
			view.setVisibility(View.VISIBLE);
		}
		mAir_set_left_t_add = (ImageButton) findViewById(R.id.air_set_left_t_add_1);
		mAir_set_left_t_show =  (TextView) findViewById(R.id.air_set_left_t_show_1);
		mAir_set_left_t_dec = (ImageButton) findViewById(R.id.air_set_left_t_dec_1);
		
		if (mAir_set_left_t_add != null) {
			mAir_set_left_t_add.setOnClickListener(this);
			mAir_set_left_t_add.setOnTouchListener(this);
			if(Util.isPort()){
				setImageBtViewSrc(mAir_set_left_t_add,R.drawable.air_t_add_btn_port);				
			}else{
				setImageBtViewSrc(mAir_set_left_t_add,R.drawable.air_t_add_btn_2);
			}
		}
		if (!isHaveCleanAir ) {
			LayoutParams layoutParams = (LayoutParams) mAir_set_left_t_add.getLayoutParams();
			layoutParams.topMargin = 40;
			mAir_set_left_t_add.setLayoutParams(layoutParams);
		
		}
		
		
		if (mAir_set_left_t_show != null) {
			mAir_set_left_t_show.setText("20");
		}
		
		if (mAir_set_left_t_dec != null) {
			mAir_set_left_t_dec.setOnClickListener(this);	
			mAir_set_left_t_dec.setOnTouchListener(this);
			if(Util.isPort()){
				setImageBtViewSrc(mAir_set_left_t_dec,R.drawable.air_t_dec_btn_port);
			}else{
				setImageBtViewSrc(mAir_set_left_t_dec,R.drawable.air_t_dec_btn_2);
			}
		}
		
		mAir_set_clean_air = (ImageButton) findViewById(R.id.air_set_clean_air);
		if (mAir_set_clean_air != null) {
			if (isHaveCleanAir) {
				mAir_set_clean_air.setVisibility(View.VISIBLE);
				mAir_set_clean_air.setOnClickListener(this);
				mAir_set_clean_air.setOnTouchListener(this);
				setImageBtViewBg(mAir_set_clean_air, R.drawable.air_btn_bg_2);
			}
			else {
				mAir_set_clean_air.setVisibility(View.GONE);
			}
		}
    }
    /*******
     * 右边温度控制区域  是否存在方向盘加热
     * @param isHavewheelHeating
     */
    @Override
    public void initViewRightT(boolean isHavewheelHeating){
    	View view = findViewById(R.id.air_set_right_t_Layview_1);
		if (view != null) {
			view.setVisibility(View.VISIBLE);
		}
		mAir_set_right_t_add = (ImageButton) findViewById(R.id.air_set_right_t_add_1);
		mAir_set_right_t_show = (TextView) findViewById(R.id.air_set_right_t_show_1);
		mAir_set_right_t_dec = (ImageButton) findViewById(R.id.air_set_right_t_dec_1);
		
		if (mAir_set_right_t_add != null) {
			mAir_set_right_t_add.setOnClickListener(this);
			mAir_set_right_t_add.setOnTouchListener(this);
			if(Util.isPort()){
				setImageBtViewSrc(mAir_set_right_t_add,R.drawable.air_t_add_btn_port);
			}else{
				setImageBtViewSrc(mAir_set_right_t_add,R.drawable.air_t_add_btn_2);
			}
		}
		if (!isHavewheelHeating ) {
			LayoutParams layoutParams = (LayoutParams) mAir_set_right_t_add.getLayoutParams();
			layoutParams.topMargin = 40;
			mAir_set_right_t_add.setLayoutParams(layoutParams);
		
		}
		
		
		if (mAir_set_right_t_show!= null) {
			mAir_set_right_t_show.setText("20");
		}
		
		if (mAir_set_right_t_dec != null) {
			mAir_set_right_t_dec.setOnClickListener(this);
			mAir_set_right_t_dec.setOnTouchListener(this);
			if(Util.isPort()){
				setImageBtViewSrc(mAir_set_right_t_dec,R.drawable.air_t_dec_btn_port);
			}else{
				setImageBtViewSrc(mAir_set_right_t_dec,R.drawable.air_t_dec_btn_2);
			}
		}
		
		mAir_set_steering_wheel_heating = (ImageButton) findViewById(R.id.air_set_steering_wheel_heating);
		if (mAir_set_steering_wheel_heating != null) {
			if (isHavewheelHeating) {
				mAir_set_steering_wheel_heating.setVisibility(View.VISIBLE);
				mAir_set_steering_wheel_heating.setOnClickListener(this);
				mAir_set_steering_wheel_heating.setOnTouchListener(this);
				setImageBtViewBg(mAir_set_steering_wheel_heating, R.drawable.air_btn_bg_2);
			}
			else {
				mAir_set_steering_wheel_heating.setVisibility(View.GONE);
			}
		}
		
		
    }
    
    /**********
     * 7级风速
     */
    @Override
    public void initWind_7(){
    	mAir_set_fan_add_7 = (ImageButton) findViewById(R.id.air_set_fan_add_7);
		if (mAir_set_fan_add_7 != null) {
			mAir_set_fan_add_7.setOnClickListener(this);
			mAir_set_fan_add_7.setOnTouchListener(this);
			setImageBtViewSrc(mAir_set_fan_add_7,R.drawable.air_fan_add_btn_2);
		}
		mAir_set_fan_dec_7 = (ImageButton) findViewById(R.id.air_set_fan_dec_7);
		if (mAir_set_fan_dec_7 != null) {
			mAir_set_fan_dec_7.setOnClickListener(this);
			mAir_set_fan_dec_7.setOnTouchListener(this);
			setImageBtViewSrc(mAir_set_fan_dec_7,R.drawable.air_fan_dec_btn_2);
		}
		mAir_set_fan_view_7 =  (ProgressBar) findViewById(R.id.air_set_progressBar_7);
		
		mFan_7 = findViewById(R.id.air_set_fun_layout_7);
		if (mFan_7 != null) {
			mFan_7.setVisibility(View.VISIBLE);
		}
    }
    /**********
     * 8级风速
     */
    @Override
    public void initWind_8(){
   	 	mAir_set_fan_dec = (ImageButton) findViewById(R.id.air_set_fan_dec);
   		if (mAir_set_fan_dec != null) {
   			mAir_set_fan_dec.setOnClickListener(this);
   			setImageBtViewSrc(mAir_set_fan_dec,R.drawable.air_fan_dec_btn_2);
   		}
   		mAir_set_fan_view = (ImageView) findViewById(R.id.air_set_fan_view);
   		
   		mAir_set_fan_add = (ImageButton) findViewById(R.id.air_set_fan_add);
   		if (mAir_set_fan_add != null) {
   			mAir_set_fan_add.setOnClickListener(this);
   			setImageBtViewSrc(mAir_set_fan_add,R.drawable.air_fan_add_btn_2);
   		}
    }
    
    /**************
     * 初始化内外循环
     */
    @Override
    public void initCycle(boolean haveheat){
    	View view = findViewById(R.id.air_set_heat_cycle_layout);
		if (view != null) {
			view.setVisibility(View.VISIBLE);
		}

		mAir_set_heat_dialog = (ImageButton) findViewById(R.id.air_set_heat);
		if (mAir_set_heat_dialog != null) {
			if (haveheat) {
				mAir_set_heat_dialog.setVisibility(View.VISIBLE);
			}
			else {
				mAir_set_heat_dialog.setVisibility(View.INVISIBLE);
			}
			//mAir_set_left_heat_show.setOnTouchListener(this);
			mAir_set_heat_dialog.setOnClickListener(this);
		}
		mAir_set_cycle_btn = (ImageButton) findViewById(R.id.air_set_cycle_btn);
		if (mAir_set_cycle_btn != null) {
			mAir_set_cycle_btn.setVisibility(View.VISIBLE);
			mAir_set_cycle_btn.setOnTouchListener(this);
			mAir_set_cycle_btn.setOnClickListener(this);
		}
		mAir_set_Aeration_dialog = (ImageButton) findViewById(R.id.air_set_Aeration);
		if (mAir_set_Aeration_dialog != null) {
			if (haveheat) {
				mAir_set_Aeration_dialog.setVisibility(View.VISIBLE);
			}
			else {
				mAir_set_Aeration_dialog.setVisibility(View.INVISIBLE);
			}
			//mAir_set_Aeration_dialog.setOnTouchListener(this);
			mAir_set_Aeration_dialog.setOnClickListener(this);
		}
		
		
    }
    
    @Override
    public void initCycle_2(){
	View view = findViewById(R.id.air_set_heat_cycle_layout);
	if (view != null) {
		view.setVisibility(View.GONE);
	}
	view = findViewById(R.id.air_set_heat_cycle_layout_jeep);
	if (view != null) {
		view.setVisibility(View.VISIBLE);
	}
	mAir_set_cycle_btn = (ImageButton) findViewById(R.id.air_set_cycle_btn_jeep);
	if (mAir_set_cycle_btn != null) {
		mAir_set_cycle_btn.setVisibility(View.VISIBLE);
		mAir_set_cycle_btn.setOnTouchListener(this);
		mAir_set_cycle_btn.setOnClickListener(this);
	}
	
	mAir_set_left_heat_show = (ImageButton) findViewById(R.id.air_set_left_heat);
	if (mAir_set_left_heat_show != null) {
	    mAir_set_left_heat_show.setOnClickListener(this);
	    mAir_set_left_heat_show.setOnTouchListener(this);
	}
	mAir_set_right_heat_show = (ImageButton) findViewById(R.id.air_set_right_heat);
	if (mAir_set_right_heat_show != null) {
	    mAir_set_right_heat_show.setOnClickListener(this);
	    mAir_set_right_heat_show.setOnTouchListener(this);
	}
	
    }
    
    /**************
     * 初始化座椅通风 dialog显示
     */
    @Override
    public void initAerationDialog(int lvalue,int rvalue){
		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
		
		View view = mInflater.inflate(R.layout.air_dialog_aeration, null);
		mAir_set_leftAeration = (ImageButton) view.findViewById(R.id.air_set_LeftAeration);
		if (mAir_set_leftAeration != null) {
			mAir_set_leftAeration.setOnClickListener(this);
		}
		mAir_set_RightAeration = (ImageButton) view.findViewById(R.id.air_set_RightAeration);
		if (mAir_set_RightAeration != null) {
			mAir_set_RightAeration.setOnClickListener(this);
		}
		builder.setView(view);
		builder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener() {
			
			@Override
			public void onClick(DialogInterface dialog, int which) {
				// TODO Auto-generated method stub
				mAir_set_leftAeration = null;
				mAir_set_RightAeration = null;
			}
		});
		builder.show();
		updateAerationDialog(lvalue,rvalue);
    }
    
    /**************
     * 更新座椅通风 dialog显示
     */
    @Override
    public void updateAerationDialog(int lvalue,int rvalue){
		
		if (mAir_set_RightAeration != null) {
			if (rvalue == 0) {
				setImageBtViewSrc(mAir_set_RightAeration, R.drawable.aerationright_0);
			}
			else if (rvalue == 1)
			{
				setImageBtViewSrc(mAir_set_RightAeration, R.drawable.aerationright_1);
			}
			else if (rvalue == 2)
			{
				setImageBtViewSrc(mAir_set_RightAeration, R.drawable.aerationright_2);
			}
			else if (rvalue == 3)
			{
				setImageBtViewSrc(mAir_set_RightAeration, R.drawable.aerationright_3);
			}
			
		}
		
		if (mAir_set_leftAeration != null) {
			if (lvalue == 0) {
				setImageBtViewSrc(mAir_set_leftAeration, R.drawable.aerationleft_0);
			}
			else if (lvalue == 1)
			{
				setImageBtViewSrc(mAir_set_leftAeration, R.drawable.aerationleft_1);
			}
			else if (lvalue == 2)
			{
				setImageBtViewSrc(mAir_set_leftAeration, R.drawable.aerationleft_2);
			}
			else if (lvalue == 3)
			{
				setImageBtViewSrc(mAir_set_leftAeration, R.drawable.aerationleft_3);
			}
		}
	}
    
    /**************
     * 初始化座椅加热 dialog显示
     */
    @Override
    public void initHeatDialog(int lvalue,int rvalue){
 		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
 		
 		View view = mInflater.inflate(R.layout.air_dialog_heat, null);
 		mAir_set_left_heat_show = (ImageButton) view.findViewById(R.id.air_set_left_heat);
 		if (mAir_set_left_heat_show != null) {
 			mAir_set_left_heat_show.setOnClickListener(this);
 		}
 		mAir_set_right_heat_show = (ImageButton) view.findViewById(R.id.air_set_right_heat);
 		if (mAir_set_right_heat_show != null) {
 			mAir_set_right_heat_show.setOnClickListener(this);
 		}
 		builder.setView(view);
 		builder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener() {
 			
 			@Override
 			public void onClick(DialogInterface dialog, int which) {
 				// TODO Auto-generated method stub
 				mAir_set_left_heat_show = null;
 				mAir_set_right_heat_show = null;
 			}
 		});
 		builder.show();
 		updateHeatDialog(lvalue,rvalue);
     }
    
    /**************
     * 跟新座椅加热 dialog显示
     */
    @Override
    public void updateHeatDialog(int lvalue,int rvalue){
  		update_Left_Heat (lvalue);
  		update_Right_Heat (rvalue);
      }
	
    
    /**************
     * 初始化上中下吹风
     */
    @Override
    public void initUpHorizontalDown(){
    	View view = findViewById(R.id.air_set_up_down_layout);
		if (view != null) {
			view.setVisibility(View.VISIBLE);
		}
		mAir_set_up_btn = (ImageButton) findViewById(R.id.air_set_up_btn);
		if (mAir_set_up_btn != null) {
			mAir_set_up_btn.setOnClickListener(this);
			mAir_set_up_btn.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_up_btn, R.drawable.air_btn_bg_2);
		}
		mAir_set_horizontal_btn = (ImageButton) findViewById(R.id.air_set_horizontal_btn);
		if (mAir_set_horizontal_btn != null) {
			mAir_set_horizontal_btn.setOnClickListener(this);
			mAir_set_horizontal_btn.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_horizontal_btn, R.drawable.air_btn_bg_2);
		}
		mAir_set_down_btn = (ImageButton) findViewById(R.id.air_set_down_btn);
		if (mAir_set_down_btn != null) {
			mAir_set_down_btn.setOnClickListener(this);
			mAir_set_down_btn.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_down_btn, R.drawable.air_btn_bg_2);
		}
    }
    
    @Override
    public void initUpHorizontalDown_4(){
    		View view = findViewById(R.id.air_set_up_down_layout);
		if (view != null) {
			view.setVisibility(View.GONE);
		}
		view = findViewById(R.id.air_set_up_down_4_layout);
		if (view != null) {
			view.setVisibility(View.VISIBLE);
		}
		mAir_set_up_down_btn_1 = (ImageButton) findViewById(R.id.air_set_up_down_btn_1);
		if (mAir_set_up_down_btn_1 != null) {
		    mAir_set_up_down_btn_1.setOnClickListener(this);
		    mAir_set_up_down_btn_1.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_up_down_btn_1, R.drawable.air_btn_bg_2);
		}
		mAir_set_up_down_btn_2 = (ImageButton) findViewById(R.id.air_set_up_down_btn_2);
		if (mAir_set_up_down_btn_2 != null) {
		    mAir_set_up_down_btn_2.setOnClickListener(this);
		    mAir_set_up_down_btn_2.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_up_down_btn_2, R.drawable.air_btn_bg_2);
		}
		mAir_set_up_down_btn_3 = (ImageButton) findViewById(R.id.air_set_up_down_btn_3);
		if (mAir_set_up_down_btn_3 != null) {
		    mAir_set_up_down_btn_3.setOnClickListener(this);
		    mAir_set_up_down_btn_3.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_up_down_btn_3, R.drawable.air_btn_bg_2);
		}
		mAir_set_up_down_btn_4 = (ImageButton) findViewById(R.id.air_set_up_down_btn_4);
		if (mAir_set_up_down_btn_4 != null) {
		    mAir_set_up_down_btn_4.setOnClickListener(this);
		    mAir_set_up_down_btn_4.setOnTouchListener(this);
		    setImageBtViewBg(mAir_set_up_down_btn_4, R.drawable.air_btn_bg_2);
		}
    }
    
    @Override
	public void update_UpHorizontalDown_4(int upValue,int horizontalValue,int downValue){
		if (mAir_set_up_down_btn_1 != null) {
			if (upValue == 0x00 && horizontalValue == 1 && downValue == 0) {
				  setImageBtViewBg(mAir_set_up_down_btn_1,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_up_down_btn_1,R.drawable.air_btn_n);
			}
		}
		if (mAir_set_up_down_btn_2 != null) {
			if (upValue == 0x00 && horizontalValue == 0 && downValue == 1) {
				  setImageBtViewBg(mAir_set_up_down_btn_2,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_up_down_btn_2,R.drawable.air_btn_n);
			}
		}
		
		if (mAir_set_up_down_btn_3 != null) {
			if (upValue == 0x01 && horizontalValue == 0 && downValue == 1) {
				  setImageBtViewBg(mAir_set_up_down_btn_3,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_up_down_btn_3,R.drawable.air_btn_n);
			}
		}
		
		if (mAir_set_up_down_btn_4 != null) {
			if (upValue == 0x00 && horizontalValue == 1 && downValue == 1) {
				  setImageBtViewBg(mAir_set_up_down_btn_4,R.drawable.air_btn_1_n);
			}
			else {
				  setImageBtViewBg(mAir_set_up_down_btn_4,R.drawable.air_btn_n);
			}
		}
	}
    
    /**************
     * 初始化下排按钮
     * 
     */
    @Override
    public void initBelowBtn(boolean visible){
    	View 	view = findViewById(R.id.air_set_btn_layout);
    	if (view != null) {
    		if (visible) {
    			view.setVisibility(View.VISIBLE);
			}
    		else {
    			view.setVisibility(View.GONE);
			}
    	}
    }
    
    /**************
     * 初始化air off on
     */
    @Override
    public void initAirOffOn(){
    	mAir_set_air_off_on = (ImageButton) findViewById(R.id.air_set_air_off_on);
		if (mAir_set_air_off_on != null) {
			mAir_set_air_off_on.setVisibility(View.VISIBLE);
			mAir_set_air_off_on.setOnClickListener(this);
			mAir_set_air_off_on.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_air_off_on, R.drawable.air_btn_bg_2);
		}
    }
    
    @Override
    public void initACMax(){
	mAir_set_ac_max = (ImageButton) findViewById(R.id.air_set_ac_max);
		if (mAir_set_ac_max != null) {
		    mAir_set_ac_max.setVisibility(View.VISIBLE);
		    mAir_set_ac_max.setOnClickListener(this);
		    mAir_set_ac_max.setOnTouchListener(this);
		    setImageBtViewBg(mAir_set_ac_max, R.drawable.air_btn_bg_2);
		}
    }
    
    @Override
    public void update_ACMax(int value){
		 if (mAir_set_ac_max != null) {
			 if (value != 1) {
				 setImageBtViewBg(mAir_set_ac_max,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(mAir_set_ac_max,R.drawable.air_btn_1_n);
			}
		 }
	}
    
    @Override
    public void initFrontHeat(){
	mAir_set_fornt_heat = (ImageButton) findViewById(R.id.air_set_fornt_heat);
		if (mAir_set_fornt_heat != null) {
		    mAir_set_fornt_heat.setVisibility(View.VISIBLE);
		    mAir_set_fornt_heat.setOnClickListener(this);
		    mAir_set_fornt_heat.setOnTouchListener(this);
		    setImageBtViewBg(mAir_set_fornt_heat, R.drawable.air_btn_bg_2);
		}
    }
    
	@Override
    	public void update_FrontHeat(int value){
		 if (mAir_set_fornt_heat != null) {
			 if (value != 1) {
				 setImageBtViewBg(mAir_set_fornt_heat,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(mAir_set_fornt_heat,R.drawable.air_btn_1_n);
			}
		 }
    	}
    
    @Override
    public void initBackHeat(){
	mAir_set_back_heat = (ImageButton) findViewById(R.id.air_set_back_heat);
		if (mAir_set_back_heat != null) {
		    mAir_set_back_heat.setVisibility(View.VISIBLE);
		    mAir_set_back_heat.setOnClickListener(this);
		    mAir_set_back_heat.setOnTouchListener(this);
		    setImageBtViewBg(mAir_set_back_heat, R.drawable.air_btn_bg_2);
		}
    }
    
    	@Override
    	public void update_BackHeat(int value){
		 if (mAir_set_back_heat != null) {
			 if (value != 1) {
				 setImageBtViewBg(mAir_set_back_heat,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(mAir_set_back_heat,R.drawable.air_btn_1_n);
			}
		 }
    	}

    
    /**************
     * 初始化air Dual or Sync
     * 
     */
    @Override
    public void initDualOrSync(){
    	mAir_set_dual = (ImageButton) findViewById(R.id.air_set_dual);
		if (mAir_set_dual != null) {
			mAir_set_dual.setVisibility(View.VISIBLE);
			mAir_set_dual.setOnClickListener(this);
			mAir_set_dual.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_dual, R.drawable.air_btn_bg_2);
		}
    }
    
    /**************
     * 初始化air AC
     * 
     */
    @Override
    public void initAirAc(){
    	mAir_set_ac = (ImageButton) findViewById(R.id.air_set_ac);
		if (mAir_set_ac != null) {
			mAir_set_ac.setVisibility(View.VISIBLE);
			mAir_set_ac.setOnClickListener(this);
			mAir_set_ac.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_ac, R.drawable.air_btn_bg_2);
		}
    }  
    
    @Override
    public void initAir_set_steering_wheel_heatingSync(boolean show){
    	mAir_set_steering_wheel_heatingSync = (ImageButton) findViewById(R.id.air_set_steering_wheel_heatingsync);
    	if (mAir_set_steering_wheel_heatingSync != null) {

    		mAir_set_steering_wheel_heatingSync.setOnClickListener(this);
    		mAir_set_steering_wheel_heatingSync.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_steering_wheel_heatingSync, R.drawable.air_btn_bg_2);
			if (show) {
				mAir_set_steering_wheel_heatingSync.setVisibility(View.VISIBLE);
			}
			else {
				mAir_set_steering_wheel_heatingSync.setVisibility(View.GONE);
			}
    	}
    }  
    
    
    
    /**************
     * 初始化自动化风速auto 
     * 
     */
    @Override
    public void initAirFenLevel(boolean isShow){
    	mAir_set_fen_level = (ImageButton) findViewById(R.id.air_set_fen_level);
		if (mAir_set_fen_level != null) {
			if (isShow) {
				mAir_set_fen_level.setOnClickListener(this);
				mAir_set_fen_level.setOnTouchListener(this);
				setImageBtViewBg(mAir_set_fen_level, R.drawable.air_btn_bg_2);
				mAir_set_fen_level.setVisibility(View.VISIBLE);
                  }
			else {
				mAir_set_fen_level.setVisibility(View.GONE);
			}
		
		}
    }
    
    
    /**************
     * 初始化风速自动化AUTO 前窗加热 ac Max
     * 
     */
    @Override
    public void initAirFenLow(boolean show){
    	mAir_set_Auto2 = (ImageButton) findViewById(R.id.air_set_Auto);
		if (mAir_set_Auto2 != null) {
			if (show) {
				mAir_set_Auto2.setOnClickListener(this);
				mAir_set_Auto2.setOnTouchListener(this);
				setImageBtViewBg(mAir_set_Auto2, R.drawable.air_btn_bg_2);
				setImageBtViewSrc(mAir_set_Auto2,R.drawable.air_auto);
				mAir_set_Auto2.setVisibility(View.VISIBLE);
			}
			else {
				mAir_set_Auto2.setVisibility(View.GONE);
			}
		
		}

    }
    
    
    /**************
     * 初始化后座空调按钮
     * 
     */
    @Override
    public void initRearBtn(){
    	mRear = (ImageButton) findViewById(R.id.air_Set_Rear_view);
		if (mRear != null) {
			mRear.setVisibility(View.VISIBLE);
			mRear.setOnClickListener(this);
			mRear.setOnTouchListener(this);
			setImageBtViewBg(mRear, R.drawable.air_btn_bg_2);
		}
    }
    
    /**************
     * 初始化前座空调按钮
     * 
     */
    @Override
    public void initFrontBtn(){
    	mFront = (ImageButton) findViewById(R.id.air_set_Front);
		if (mFront != null) {
			mFront.setVisibility(View.VISIBLE);
			mFront.setOnClickListener(this);
			mFront.setOnTouchListener(this);
			setImageBtViewBg(mFront, R.drawable.air_btn_bg_2);
		}
    }
    
    /**************
     * 初始化后座锁
     * 
     */
    @Override
    public void initRearLockBtn(){
	    mAir_set_RearLock = (ImageButton) findViewById(R.id.air_set_RearLock);
		if (mAir_set_RearLock != null) {
			mAir_set_RearLock.setVisibility(View.VISIBLE);
			mAir_set_RearLock.setOnClickListener(this);
			mAir_set_RearLock.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_RearLock, R.drawable.air_btn_bg_2);
		}
    }
    
    /**************
     * goto前座界面
     * 
     */
    
    public void GotoFrontView(){
    	mForntView = findViewById(R.id.air_front);
		if (mForntView != null) {
			mForntView.setVisibility(View.VISIBLE);
		}
		mRearView = findViewById(R.id.air_rear);
		if (mRearView != null) {
			mRearView.setVisibility(View.GONE);
		}
    }
    
    /**************
     * goto后座座界面
     * 
     */
    public void GotoRearView(){
    	mForntView = findViewById(R.id.air_front);
		if (mForntView != null) {
			mForntView.setVisibility(View.GONE);
		}
		mRearView = findViewById(R.id.air_rear);
		if (mRearView != null) {
			mRearView.setVisibility(View.VISIBLE);
		}
    }
    
    /**************
     * 初始化后座开关
     * 
     */
    @Override
    public void initRearOpen(){
    	mAir_set_air_off_on_rear = (ImageButton) findViewById(R.id.air_set_air_off_on_rear);
        if (mAir_set_air_off_on_rear != null) {
        	mAir_set_air_off_on_rear.setVisibility(View.VISIBLE);
        	mAir_set_air_off_on_rear.setOnTouchListener(this);
        	mAir_set_air_off_on_rear.setOnClickListener(this);
    	}
    }
    
    
    /**************
     * 初始化后座Auto
     * 
     */
    @Override
    public void initRearAuto(){
    	 mAir_set_auto_rear = (ImageButton) findViewById(R.id.air_set_auto_rear);
 	    if (mAir_set_auto_rear != null) {
 	    	mAir_set_auto_rear.setVisibility(View.VISIBLE);
 	    	mAir_set_auto_rear.setOnTouchListener(this);
 	    	mAir_set_auto_rear.setOnClickListener(this);
 		}
    }
    
    /**************
     * 初始化后座温度 显示在中间只有温度调节
     * 
     */
    @Override
    public void initRearTemperature_2(boolean visible){
    	View view = findViewById(R.id.air_rear_t_layout2);
		if (view!= null) {
			if (visible) {
				view.setVisibility(View.VISIBLE);
				mAir_set_dec_rear_t = (ImageButton) findViewById(R.id.air_set_rear_t_dec_1);
				if (mAir_set_dec_rear_t != null) {
					mAir_set_dec_rear_t.setOnClickListener(this);
					setImageBtViewSrc(mAir_set_dec_rear_t, R.drawable.air_t_rear_dec_t_bt);
					//mAir_set_dec_rear_t.setOnTouchListener(this);
				}
				mAir_set_rear_t_show =  (TextView) findViewById(R.id.air_set_rear_t_show_1);
				if (mAir_set_rear_t_show != null) {
					mAir_set_rear_t_show.setText("--");
				}
				mAir_set_add_rear_t = (ImageButton) findViewById(R.id.air_set_rear_t_add_1);
				if (mAir_set_add_rear_t != null) {
					//mAir_set_add_rear_t.setOnTouchListener(this);
					mAir_set_add_rear_t.setOnClickListener(this);
					setImageBtViewSrc(mAir_set_add_rear_t, R.drawable.air_t_rear_add_t_bt);
				}
			}
			else {
				view.setVisibility(View.GONE);
			}
		}
    }
    
    /**************
     * 初始化后座温度 显示在左边
     * 
     */
    @Override
    public void initRearTemperature(boolean visible){
    	View view = findViewById(R.id.air_rear_t_layout);
		if (view != null) {
			if (visible) {
				view.setVisibility(View.VISIBLE);
				mAir_set_dec_rear_t = (ImageButton) findViewById(R.id.air_set_rear_t_dec);
				if (mAir_set_dec_rear_t != null) {
					mAir_set_dec_rear_t.setOnClickListener(this);
					setImageBtViewSrc(mAir_set_dec_rear_t, R.drawable.air_t_dec_btn_2);
					//mAir_set_dec_rear_t.setOnTouchListener(this);
				}
				mAir_set_rear_t_show =  (TextView) findViewById(R.id.air_set_rear_t_show);
				if (mAir_set_rear_t_show != null) {
					mAir_set_rear_t_show.setText("--");
				}
				mAir_set_add_rear_t = (ImageButton) findViewById(R.id.air_set_rear_t_add);
				if (mAir_set_add_rear_t != null) {
					//mAir_set_add_rear_t.setOnTouchListener(this);
					mAir_set_add_rear_t.setOnClickListener(this);
					setImageBtViewSrc(mAir_set_add_rear_t, R.drawable.air_t_add_btn_2);
				}
			}
			else {
				view.setVisibility(View.INVISIBLE);
			}
		}
    }
    
    /**************
     * 初始化后座右边按钮
     * 
     */
    @Override
    public void initRearBelowRigthBtn(boolean visible){
    	View 	  view = findViewById(R.id.air_rear_par_layout);
    	if (view != null) {
    		if (visible) {
    			view.setVisibility(View.VISIBLE);
    			mAir_set_par_btn_rear = (ImageButton) findViewById(R.id.air_set_par_btn_rear);
    	  	    	if (mAir_set_par_btn_rear != null) {
	    	  	    	mAir_set_par_btn_rear.setOnTouchListener(this);
	    	  	    	mAir_set_par_btn_rear.setOnClickListener(this);
    	  		}
    	  	    
	  	    	mAir_set_down_btn_Rear = (ImageButton) findViewById(R.id.air_set_down_btn_Rear);
	  	    	if (mAir_set_down_btn_Rear != null) {
    	  	    	mAir_set_down_btn_Rear.setOnTouchListener(this);
    	  	    	mAir_set_down_btn_Rear.setOnClickListener(this);
	  	    	}
	    	    mAir_set_heat_dialog_rear = (ImageButton) findViewById(R.id.air_set_heat_rear);
				if (mAir_set_heat_dialog_rear != null) {
					mAir_set_heat_dialog_rear.setVisibility(View.VISIBLE);
					mAir_set_heat_dialog_rear.setOnClickListener(this);
				}
		}
    		else {
    			view.setVisibility(View.INVISIBLE);
			}
    	}
    }

    /**************
     * 初始化后座风速
     * 
     */
    @Override
    public void initRearWindSpeed(boolean visible){
    	View 	 view = findViewById(R.id.air_set_fun_layout_7_Rear);
    	if (view != null) {
    		if (visible) {
    				view.setVisibility(View.VISIBLE);
    			   mAir_set_progressBar_7_Rear = (ProgressBar) findViewById(R.id.air_set_progressBar_7_Rear);;
    			    mAir_set_fan_add_7_Rear = (ImageButton) findViewById(R.id.air_set_fan_add_7_Rear);
    			    if (mAir_set_fan_add_7_Rear != null) {
    			    	mAir_set_fan_add_7_Rear.setOnTouchListener(this);
    			    	mAir_set_fan_add_7_Rear.setOnClickListener(this);
    				}
    			    mAir_set_fan_dec_7_Rear = (ImageButton) findViewById(R.id.air_set_fan_dec_7_Rear);
    			    if (mAir_set_fan_dec_7_Rear != null) {
    			    	mAir_set_fan_dec_7_Rear.setOnTouchListener(this);
    			    	mAir_set_fan_dec_7_Rear.setOnClickListener(this);
    				}
			}
    		else {
    			view.setVisibility(View.GONE);
			}
    		
    	}
    }

	void setImageBtViewSrc(View v,int id){
		
		((ImageButton)v).setImageResource(id);
	}
	
	void setImageBtViewBg(View v,int id){
		((ImageButton)v).setBackgroundResource(id);
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		if (mCanDataBaseDecorder != null) {
			mCanDataBaseDecorder.callBackOnTouch(v, event);
		}
		return false;
	}

	@Override
	public void onClick(View arg0) {
		// TODO Auto-generated method stub
		Log.i("whj", "air onclick :" + arg0.getId());
		switch (arg0.getId()) {
		case R.id.air_Set_Rear_view:
			GotoRearView();
			break;
		case R.id.air_set_Front:
			GotoFrontView();
			break;
		default:
			if (mCanDataBaseDecorder != null) {
				mCanDataBaseDecorder.callBackOnClick(arg0);
			}
			break;
		}
	}
	int type_temp = 0;
	@Override
	public void  initAutoModeDialog( int type) {
		Dialog dialog = null;      
		type_temp = type;
		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
		builder.setTitle(R.string.Preset);
	   	int[] valueArrayId = {R.string.Auto,R.string.acmax,R.string.maxfront,R.string.Manual};
	   	final String[] strings = new String[4];
	   	for (int i = 0; i < 4; i++) {
	   		strings[i] = getResources().getString(valueArrayId[i]);
	   	}
	   	builder.setSingleChoiceItems(strings, mCurBtnIndexType, new DialogInterface.OnClickListener()
	   	{
	   		@Override
	   		public void onClick(DialogInterface dialog, int which)
	   		{
	   			if (mCanDataBaseDecorder != null) {
	   				mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusAir_Set, type_temp, which);
	   			}
   				dialog.cancel();
	   		}
	   	});
	   	builder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener()
	   	{
	   		@Override
	   		public void onClick(DialogInterface dialog, int which)
	   		{
	             
	   		}
	   	});
	   	builder.show();
	}
	
//	protected Dialog onCreateDialog2() {
//    	Dialog dialog = null;        
//		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
//	    builder.setTitle(R.string.Preset);
//	    int[] valueArrayId = {R.string.Manual,R.string.Auto};
//	    final String[] strings = new String[2];
//	    for (int i = 0; i < 2; i++) {
//	    	 strings[i] = getResources().getString(valueArrayId[i]);
//		}
//	    builder.setSingleChoiceItems(strings, mCurBtnIndexType, new DialogInterface.OnClickListener()
//	    {
//	         @Override
//	         public void onClick(DialogInterface dialog, int which)
//	         {
//	        	 CanbusProcessProxy.getInstance().getProtocol().SendData(CanProtocol.canBusAir_Set, 0xBB, which);
//	             dialog.cancel();
//	         }
//	     });
//	     builder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener()
//	     {
//	         @Override
//	         public void onClick(DialogInterface dialog, int which)
//	         {
//	             
//	         }
//	     });
//	     builder.show();
//    	return dialog;    
//    	
//    	
//   }

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mCanDataBaseDecorder != null) {
			mCanDataBaseDecorder.callBackAirInit(this);
		}
		
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mCanDataBaseDecorder != null) {
			mCanDataBaseDecorder.callBackAirUpdate(this);
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		Log.i("whj", "Refresh type = "+type);
		if (CanBaseData.CanAirType == type) {
			handler.sendEmptyMessage(canID);
        }
	}

	@Override
      public void initAutoMaxFront(boolean isShow) {
	      // TODO Auto-generated method stub
		//mAir_set_Auto_MaxFront = (ImageButton)findViewById(R.id.air_auto_maxfront);
		if (mAir_set_Auto_MaxFront != null) {
			if (isShow) {
				mAir_set_Auto_MaxFront.setVisibility(View.VISIBLE);
				mAir_set_Auto_MaxFront.setOnTouchListener(this);
				mAir_set_Auto_MaxFront.setOnClickListener(this);
                  }
			else {
				mAir_set_Auto_MaxFront.setVisibility(View.GONE);
			}
			
            }
      }

	@Override
      public void updateAutoMaxFront(int value) {
	      // TODO Auto-generated method stub
	      if (mAir_set_Auto_MaxFront != null) {
	      	 if (value != 1) {
				 setImageBtViewBg(mAir_set_Auto_MaxFront,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(mAir_set_Auto_MaxFront,R.drawable.air_btn_1_n);
			}
            }
      }
	
	/**************
	     * 初始化后座座椅加热 dialog显示
	     */
	    @Override
	    public void initHeatDialog_Rear(int lvalue,int rvalue){
	 		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
	 		
	 		View view = mInflater.inflate(R.layout.air_dialog_heat_rear, null);
	 		mAir_set_left_heat_show_rear = (ImageButton) view.findViewById(R.id.air_set_left_heat_rear);
	 		if (mAir_set_left_heat_show_rear != null) {
	 			mAir_set_left_heat_show_rear.setOnClickListener(this);
	 		}
	 		mAir_set_right_heat_show_rear = (ImageButton) view.findViewById(R.id.air_set_right_heat_rear);
	 		if (mAir_set_right_heat_show_rear != null) {
	 			mAir_set_right_heat_show_rear.setOnClickListener(this);
	 		}
	 		builder.setView(view);
	 		builder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener() {
	 			
	 			@Override
	 			public void onClick(DialogInterface dialog, int which) {
	 				// TODO Auto-generated method stub
	 				mAir_set_right_heat_show_rear = null;
	 				mAir_set_left_heat_show_rear = null;
	 			}
	 		});
	 		builder.show();
	 		updateHeatDialog_rear(lvalue,rvalue);
	     }
	    
	    /**************
	     * 跟新后座座椅加热 dialog显示
	     */
	    @Override
	    public void updateHeatDialog_rear(int lvalue,int rvalue){
			if (mAir_set_left_heat_show_rear  != null) {
				mAir_set_left_heat_show_rear.setImageResource(getheatleftSrcId(lvalue));
	            }
			if (mAir_set_right_heat_show_rear != null) {
				mAir_set_right_heat_show_rear.setImageResource(getheatRightSrcId(rvalue));
	            }
	      }
	    
	    @Override
	      public void update_RearTemperature(String temp) {
		      // TODO Auto-generated method stub
	  		if (mAir_set_rear_t_show != null) {
	  			mAir_set_rear_t_show.setText(temp);
	  		}
	      }
	    @Override
	    public void initBtn_1(int srcImge){
		mBtn_1 = findViewById(R.id.air_set_btn_1);
		if(mBtn_1 != null){
		    mBtn_1.setVisibility(View.VISIBLE);
		    mBtn_1.setOnTouchListener(this);
		    mBtn_1.setOnClickListener(this);
		    mBtn_1.setImageResource(srcImge);
		}
		
		
	    }
	    @Override
	    public void initBtn_2(int srcImge){
		mBtn_2 = findViewById(R.id.air_set_btn_2);
		if(mBtn_2 != null){
		    mBtn_2.setVisibility(View.VISIBLE);
		    mBtn_2.setOnTouchListener(this);
		    mBtn_2.setOnClickListener(this);
		    mBtn_2.setImageResource(srcImge);
		}
	    }
	    
	    @Override
    public void updateBtn_1(int value) {
		if (mBtn_1 != null) {
		    if (value != 1) {
			setImageBtViewBg(mBtn_1, R.drawable.air_btn_n);
		    } else {
			setImageBtViewBg(mBtn_1, R.drawable.air_btn_1_n);
		    }
		}
    }
	    
    @Override
    public void updateBtn_2(int value) {
		if (mBtn_2 != null) {
		    if (value != 1) {
			setImageBtViewBg(mBtn_2, R.drawable.air_btn_n);
		    } else {
			setImageBtViewBg(mBtn_2, R.drawable.air_btn_1_n);
		    }
		}
    }
	@Override
	public void update_AirFenLevel(int isShow) {
		if (mAir_set_fen_level != null) {
		    if (isShow != 1) {
		    	setImageBtViewBg(mAir_set_fen_level, R.drawable.air_btn_n);
		    } else {
		    	setImageBtViewBg(mAir_set_fen_level, R.drawable.air_btn_1_n);
		    }
		}
	}
}
