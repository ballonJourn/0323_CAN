package com.hcn.autocan.bnr.Toyota; 

import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * @author lhr
 *2018-07-31
 */
public class Fragment_AirSetToyota extends BaseFragment  implements OnTouchListener,OnClickListener{

		private String TAG=MyContants.TAG+"air set all->";
		private CanDataBaseDecorder myDecoder;
	    private CanAirWindowDisp airWin;
	    private CanAirWindowDisp airWin_rear;
	    private LinearLayout air_layout_front;
	    private LinearLayout air_layout_rear;
	    private ImageButton air_set_rear;
		private ImageButton air_set_rear_switch;
	    private ImageButton air_set_front;
	    private IAir air_obj=null; //用于刷新UI
	    private IAir air_obj_rear=null; //用于刷新UI
	 
		TextView mAir_set_left_t_show = null;
		TextView mAir_set_left_t_show_rear = null;
		ImageButton mAir_set_left_t_add = null;
		ImageButton mAir_set_left_t_dec = null;
		ImageButton mAir_set_fan_dec = null;
		ImageView mAir_set_fan_view = null;
		ImageButton mAir_set_fan_add = null; 
		ImageView mAir_set_fan_view_rear = null;
		ImageButton mAir_set_left_t_add_rear = null;
		ImageButton mAir_set_left_t_dec_rear = null;
		ImageButton mAir_set_right_t_add_rear = null;
		ImageButton mAir_set_right_t_dec_rear = null;
		ImageButton mAir_set_fan_dec_rear = null; 
		ImageButton mAir_set_fan_add_rear = null; 
		ImageButton mAir_set_left_heat = null;
		ImageButton air_set_rear_lock=null;
		ImageButton air_set_left_chair_wind=null;
		ImageButton air_set_right_chair_wind=null;
		ImageButton mAir_set_cycle_btn = null;
		ImageButton mAir_set_cycle_btn_rear=null;
		ImageButton mAir_set_WindIntensity=null;
		ImageButton air_set_auto_level=null;
		ImageButton mAir_set_wind_mode=null;
		ImageButton mAir_set_wind_mode_rear=null;
		ImageButton mAir_set_right_heat = null;
		ImageButton mAir_set_up_1_btn = null;
		ImageButton mAir_set_up_2_btn = null;
		ImageButton mAir_set_down_1_btn = null;
		ImageButton mAir_set_down_2_btn = null;
		ImageButton mAir_set_right_t_add = null;
		TextView mAir_set_right_t_show = null;
		ImageButton mAir_set_right_t_dec = null;
		ImageButton mAir_set_air_off_on = null;
		ImageButton mAir_set_dual = null;
		ImageButton air_set_steer=null;
		ImageButton mAir_set_auto = null;
		ImageButton mAir_aqs = null;
		ImageButton mAir_set_ac = null;
		ImageButton mAir_set_ac_rear = null;
		ImageButton mAir_set_ac_max = null;
		ImageButton mAir_autoswing = null;
		ImageButton mAir_quality = null;
		ImageButton mAir_manual_rear = null;
		ImageButton mAir_set_high_rear = null;
		ImageButton mAir_set_low_rear = null;
		ImageButton mAir_set_front_glass = null;
		ImageButton mAir_set_back_mirror = null;
		ImageButton mAir_set_max_front = null;
		ImageButton mAir_set_fornt_heat = null;
		ImageButton air_set_fornt_heat_sp=null;
		ImageButton mAir_set_back_heat = null;
		ImageButton air_set_ion=null;
		ImageButton mAir_set_up_btn = null;
		ImageButton mAir_set_horizontal_btn = null;
		ImageButton mAir_set_down_btn = null;
		
		ImageButton air_set_wind_pall_down=null;
		ImageButton air_set_wind_up_down=null;
		TextView mAir_set_right_t_show_rear = null;
		ImageButton mAir_set_dec_rear_t = null;
		TextView mAir_set_rear_t_show = null;
		ImageButton mAir_set_add_rear_t = null; 
		ImageButton mAir_set_ac_cycle = null;
		ImageButton mAir_set_fen_level = null;
		ImageButton mAir_set_wind_up=null;
		ImageButton mAir_set_wind_down=null;
		ImageButton mAir_set_wind_palle=null; //平行送风
		
		ImageButton mAir_set_air_off_on_rear = null;
		ImageButton mAir_set_lock_rear = null;
		ImageButton mAir_set_dual_rear = null;
		ImageButton mAir_set_auto_rear = null;
//		ImageButton mAir_set_ac_max_rear = null;
//		ImageButton mAir_set_fornt_heat_rear = null; 
//		ImageButton mAir_set_back_heat_rear = null; 
		ImageButton mAir_set_up_btn_rear = null;
		ImageButton mAir_set_horizontal_btn_rear = null;
		ImageButton mAir_set_down_btn_rear = null; 
		ImageButton air_set_wind_pall_down_rear=null;
		ImageButton air_set_wind_up_down_rear=null;
		ImageButton air_set_sync=null;
		ImageButton air_set_eco=null;

		ImageButton mAir_set_fen_level_rear = null;
		ImageButton mAir_set_wind_up_rear=null;
		ImageButton mAir_set_wind_down_rear=null;
		ImageButton mAir_set_wind_palle_rear=null; //平行送风
		View mModeDialog = null;
		ImageButton mModeDialogDec=null;
		ImageButton mModeDialogAdd=null; 
		ImageView mModeDialogView=null; 
		ImageButton btn_temp;
		
		ImageButton mAir_set_wind_auto;
		ImageButton mAir_set_nanoe;
		ImageButton mAir_set_wind_mode_right;
		ImageButton mAir_set_wind_mode_left;
		ImageButton mAir_set_wind_mode_dialog;
		ImageButton mAir_set_auto_swing = null;
		ImageButton mAir_set_upper_vent = null;
		View mFan_8 = null; 
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		 myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder();
		 air_obj=myDecoder.getAirBean();
		 air_obj_rear=myDecoder.getAirBean_rear();
		 airWin=myDecoder.getAirWindow();
		 airWin_rear=myDecoder.getAirWindow_rear();
		return R.layout.air_set_whj;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		//根据ID 隐藏 特定功能

	  if(air_obj.getVisibleID()!=null)
	  {
			 for(int i=0;i<air_obj.getVisibleID().length;i++)
			 {
				 btn_temp= (ImageButton) findViewById(air_obj.getVisibleID()[i]);
				 btn_temp.setVisibility(View.VISIBLE);
			 }
	  }
	  
	  if(air_obj.getInvisibleID()!=null)
	 {
			 for(int i=0;i<air_obj.getInvisibleID().length;i++)
			 {
				 btn_temp= (ImageButton) findViewById(air_obj.getInvisibleID()[i]);
				 btn_temp.setVisibility(View.GONE);
			 }
	 }
	  
	  if(air_obj_rear != null && air_obj_rear.getInvisibleID_REAR()!=null)
	  {
		  for(int i=0;i<air_obj_rear.getInvisibleID_REAR().length;i++){
			  btn_temp= (ImageButton) findViewById(air_obj_rear.getInvisibleID_REAR()[i]);
			  btn_temp.setVisibility(View.GONE);
		  }
	  }
	  
	  if(air_obj_rear != null && air_obj_rear.getVisibleID_REAR()!=null)
	  {
			 for(int i=0;i<air_obj_rear.getVisibleID_REAR().length;i++)
			 {
				 btn_temp= (ImageButton) findViewById(air_obj_rear.getVisibleID_REAR()[i]);
				 btn_temp.setVisibility(View.VISIBLE);
			 }
	  }


	  
		initAir();
		initmodeDialogView();
		UpdateAirUI();
		
		/**
		 * 不为空 则表示有后座空调功能
		 */
		if(air_obj_rear!=null) {
			initRearAir();
			UpdateAirUI_Rear();
		}

	}

	public void initAir() {
		  air_layout_front = (LinearLayout)findViewById(R.id.air_layout_front);
		  air_layout_rear = (LinearLayout)findViewById(R.id.air_layout_rear);
		  air_set_rear= (ImageButton)findViewById(R.id.air_set_rear);
		  air_set_front= (ImageButton)findViewById(R.id.air_set_front);
		  air_set_rear.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) { 
					air_layout_front.setVisibility(View.GONE);
					air_layout_rear.setVisibility(View.VISIBLE);  
			}
		});
		  
		  air_set_front.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				air_layout_front.setVisibility(View.VISIBLE);
				air_layout_rear.setVisibility(View.GONE); 
			}
		});
			mAir_set_left_t_add = (ImageButton) findViewById(R.id.air_set_left_t_add);
			if (mAir_set_left_t_add != null) {
				mAir_set_left_t_add.setOnClickListener(this);
				mAir_set_left_t_add.setOnTouchListener(this);
			}
			mAir_set_left_t_add_rear = (ImageButton) findViewById(R.id.air_set_left_t_add_rear);
			if (mAir_set_left_t_add_rear != null) {
				mAir_set_left_t_add_rear.setOnClickListener(this);
				mAir_set_left_t_add_rear.setOnTouchListener(this);
			}
			mAir_set_left_t_show =  (TextView) findViewById(R.id.air_set_left_t_show); 
			
			mAir_set_left_t_dec = (ImageButton) findViewById(R.id.air_set_left_t_dec);
			if (mAir_set_left_t_dec != null) {
				mAir_set_left_t_dec.setOnClickListener(this);
				mAir_set_left_t_dec.setOnTouchListener(this);
			}
			 mAir_set_fan_dec = (ImageButton) findViewById(R.id.air_set_fan_dec);
			if (mAir_set_fan_dec != null) {
				mAir_set_fan_dec.setOnClickListener(this);
				mAir_set_fan_dec.setOnTouchListener(this);
			}
			mAir_set_left_t_dec_rear = (ImageButton) findViewById(R.id.air_set_left_t_dec_rear);
			if (mAir_set_left_t_dec_rear != null) {
				mAir_set_left_t_dec_rear.setOnClickListener(this);
				mAir_set_left_t_dec_rear.setOnTouchListener(this);
			}
			 mAir_set_fan_dec_rear = (ImageButton) findViewById(R.id.air_set_fan_dec_rear);
			if (mAir_set_fan_dec_rear != null) {
				mAir_set_fan_dec_rear.setOnClickListener(this);
				mAir_set_fan_dec_rear.setOnTouchListener(this);
			}
			mAir_set_fan_view = (ImageView) findViewById(R.id.air_set_fan_view);
			mAir_set_fan_view_rear = (ImageView) findViewById(R.id.air_set_fan_view_rear);
			
			mAir_set_right_t_add_rear = (ImageButton) findViewById(R.id.air_set_right_t_add_rear);
			if (mAir_set_right_t_add_rear != null) {
				mAir_set_right_t_add_rear.setOnClickListener(this);
				mAir_set_right_t_add_rear.setOnTouchListener(this);
			}
			mAir_set_right_t_dec_rear = (ImageButton) findViewById(R.id.air_set_right_t_dec_rear);
			if (mAir_set_right_t_dec_rear != null) {
				mAir_set_right_t_dec_rear.setOnClickListener(this);
				mAir_set_right_t_dec_rear.setOnTouchListener(this);
			}
	
			
			mAir_set_fan_add = (ImageButton) findViewById(R.id.air_set_fan_add);
			if (mAir_set_fan_add != null) {
				mAir_set_fan_add.setOnClickListener(this);
				mAir_set_fan_add.setOnTouchListener(this);
			} 
			 
			mAir_set_fan_add_rear = (ImageButton) findViewById(R.id.air_set_fan_add_rear);
			if (mAir_set_fan_add_rear != null) {
				mAir_set_fan_add_rear.setOnClickListener(this);
				mAir_set_fan_add_rear.setOnTouchListener(this);
			} 
			
			mFan_8 = findViewById(R.id.air_set_fun_layout_8);
			
			mAir_set_left_heat = (ImageButton) findViewById(R.id.air_set_left_heat);
			if (mAir_set_left_heat != null) {
				mAir_set_left_heat.setOnClickListener(this);
				mAir_set_left_heat.setOnTouchListener(this);
			}
			
			air_set_left_chair_wind = (ImageButton) findViewById(R.id.air_set_left_chair_wind);
			if (air_set_left_chair_wind != null) {
				air_set_left_chair_wind.setOnClickListener(this);
				air_set_left_chair_wind.setOnTouchListener(this);
			}
			
			air_set_right_chair_wind = (ImageButton) findViewById(R.id.air_set_right_chair_wind);
			if (air_set_right_chair_wind != null) {
				air_set_right_chair_wind.setOnClickListener(this);
				air_set_right_chair_wind.setOnTouchListener(this);
			}
			 
			
			mAir_set_cycle_btn = (ImageButton) findViewById(R.id.air_set_cycle_btn);
			
			if (mAir_set_cycle_btn != null) {
				mAir_set_cycle_btn.setOnClickListener(this);
				mAir_set_cycle_btn.setOnTouchListener(this);
			}
			
		mAir_set_cycle_btn_rear = (ImageButton) findViewById(R.id.air_set_cycle_btn_rear);
			
			if (mAir_set_cycle_btn_rear != null) {
				mAir_set_cycle_btn_rear.setOnClickListener(this);
				mAir_set_cycle_btn_rear.setOnTouchListener(this);
			}
			
			mAir_set_WindIntensity=(ImageButton) findViewById(R.id.air_set_WindIntensity);
			if (mAir_set_WindIntensity != null) {
				mAir_set_WindIntensity.setOnClickListener(this);
				mAir_set_WindIntensity.setOnTouchListener(this);
			}
			air_set_auto_level=(ImageButton) findViewById(R.id.air_set_auto_level);
			if (air_set_auto_level != null) {
				air_set_auto_level.setOnClickListener(this);
				air_set_auto_level.setOnTouchListener(this);
			}
			
			mAir_set_wind_mode = (ImageButton) findViewById(R.id.air_set_wind_mode);
			 
			if (mAir_set_wind_mode != null) {
				mAir_set_wind_mode.setOnClickListener(this); 
				mAir_set_wind_mode.setOnTouchListener(this);
			}
			
			mAir_set_wind_mode_rear = (ImageButton) findViewById(R.id.air_set_wind_mode_rear);
			if (mAir_set_wind_mode_rear != null) {
				mAir_set_wind_mode_rear.setOnClickListener(this); 
				mAir_set_wind_mode_rear.setOnTouchListener(this);
			}
			air_set_rear_lock = (ImageButton) findViewById(R.id.air_set_rear_lock);
			if (air_set_rear_lock != null) {
				air_set_rear_lock.setOnClickListener(this); 
				air_set_rear_lock.setOnTouchListener(this);
			} 
			
			mAir_set_right_heat = (ImageButton) findViewById(R.id.air_set_right_heat);
			if (mAir_set_right_heat != null) {
				mAir_set_right_heat.setOnClickListener(this);
				mAir_set_right_heat.setOnTouchListener(this);
			}
			mAir_set_up_1_btn = (ImageButton) findViewById(R.id.air_set_up_1_btn);
			if (mAir_set_up_1_btn != null) {
				mAir_set_up_1_btn.setOnClickListener(this);
				mAir_set_up_1_btn.setOnTouchListener(this);
			}
			mAir_set_up_2_btn = (ImageButton) findViewById(R.id.air_set_up_2_btn);
			if (mAir_set_up_2_btn != null) {
				mAir_set_up_2_btn.setOnClickListener(this);
				mAir_set_up_2_btn.setOnTouchListener(this);
			}
			mAir_set_down_1_btn = (ImageButton) findViewById(R.id.air_set_down_1_btn);
			if (mAir_set_down_1_btn != null) {
				mAir_set_down_1_btn.setOnClickListener(this);
				mAir_set_down_1_btn.setOnTouchListener(this);
			}
			mAir_set_down_2_btn = (ImageButton) findViewById(R.id.air_set_down_2_btn);
			if (mAir_set_down_2_btn != null) {
				mAir_set_down_2_btn.setOnClickListener(this);
				mAir_set_down_2_btn.setOnTouchListener(this);
			}
			mAir_set_right_t_add = (ImageButton) findViewById(R.id.air_set_right_t_add);
			if (mAir_set_right_t_add != null) {
				mAir_set_right_t_add.setOnClickListener(this);
				mAir_set_right_t_add.setOnTouchListener(this);
			}
			
			mAir_set_right_t_show = (TextView) findViewById(R.id.air_set_right_t_show);
			
			
			mAir_set_right_t_dec = (ImageButton) findViewById(R.id.air_set_right_t_dec);
			if (mAir_set_right_t_dec != null) {
				mAir_set_right_t_dec.setOnClickListener(this);
				mAir_set_right_t_dec.setOnTouchListener(this);
			}
			mAir_set_air_off_on = (ImageButton) findViewById(R.id.air_set_air_off_on);
			if (mAir_set_air_off_on != null) {
				mAir_set_air_off_on.setOnClickListener(this);
				mAir_set_air_off_on.setOnTouchListener(this);
			}
			
			
			air_set_steer = (ImageButton) findViewById(R.id.air_set_steer);
			if (air_set_steer != null) {
				air_set_steer.setOnClickListener(this);
				air_set_steer.setOnTouchListener(this);
			}
			mAir_set_dual = (ImageButton) findViewById(R.id.air_set_dual);
			if (mAir_set_dual != null) {
				mAir_set_dual.setOnClickListener(this);
				mAir_set_dual.setOnTouchListener(this);
			}
			mAir_set_wind_up = (ImageButton) findViewById(R.id.air_set_wind_up);
			if (mAir_set_wind_up != null) {
				mAir_set_wind_up.setOnClickListener(this);
				mAir_set_wind_up.setOnTouchListener(this);
			}
			
			mAir_set_wind_down = (ImageButton) findViewById(R.id.air_set_wind_down);
			if (mAir_set_wind_down != null) {
				mAir_set_wind_down.setOnClickListener(this);
				mAir_set_wind_down.setOnTouchListener(this);
			}
			 
			mAir_set_wind_palle = (ImageButton) findViewById(R.id.air_set_wind_palle);
			if (mAir_set_wind_palle != null) {
				mAir_set_wind_palle.setOnClickListener(this);
				mAir_set_wind_palle.setOnTouchListener(this);
			}
			
			air_set_wind_pall_down = (ImageButton) findViewById(R.id.air_set_wind_pall_down);
			if (air_set_wind_pall_down != null) {
				air_set_wind_pall_down.setOnClickListener(this);
				air_set_wind_pall_down.setOnTouchListener(this);
			}
			air_set_wind_up_down = (ImageButton) findViewById(R.id.air_set_wind_up_down);
			if (air_set_wind_up_down != null) {
				air_set_wind_up_down.setOnClickListener(this);
				air_set_wind_up_down.setOnTouchListener(this);
			}
			
			mAir_set_auto = (ImageButton) findViewById(R.id.air_set_auto);
			if (mAir_set_auto != null) {
				mAir_set_auto.setOnClickListener(this);
				mAir_set_auto.setOnTouchListener(this);
			}
			mAir_aqs = (ImageButton) findViewById(R.id.air_aqs);
			if (mAir_aqs != null) {
				mAir_aqs.setOnClickListener(this);
				mAir_aqs.setOnTouchListener(this);
			}
			mAir_set_ac = (ImageButton) findViewById(R.id.air_set_ac);
			if (mAir_set_ac != null) {
				mAir_set_ac.setOnClickListener(this);
				mAir_set_ac.setOnTouchListener(this);
			}

			mAir_set_ac_rear = (ImageButton) findViewById(R.id.air_set_ac_rear);
			if (mAir_set_ac_rear != null) {
				mAir_set_ac_rear.setOnClickListener(this);
				mAir_set_ac_rear.setOnTouchListener(this);
			}
			mAir_set_ac_max = (ImageButton) findViewById(R.id.air_set_ac_max);
			if (mAir_set_ac_max != null) {
				mAir_set_ac_max.setOnClickListener(this);
				mAir_set_ac_max.setOnTouchListener(this);
			}

			mAir_autoswing = (ImageButton) findViewById(R.id.air_autoswing);
			if (mAir_autoswing != null) {
				mAir_autoswing.setOnClickListener(this);
				mAir_autoswing.setOnTouchListener(this);
			}
			mAir_quality = (ImageButton) findViewById(R.id.air_quality);
			if (mAir_quality != null) {
				mAir_quality.setOnClickListener(this);
				mAir_quality.setOnTouchListener(this);
			}
			mAir_manual_rear = (ImageButton) findViewById(R.id.air_manual_rear);
			if (mAir_manual_rear != null) {
				mAir_manual_rear.setOnClickListener(this);
				mAir_manual_rear.setOnTouchListener(this);
			}

			mAir_set_high_rear = (ImageButton) findViewById(R.id.air_set_high_rear);
			if (mAir_set_high_rear != null) {
				mAir_set_high_rear.setOnClickListener(this);
				mAir_set_high_rear.setOnTouchListener(this);
			}

			mAir_set_low_rear = (ImageButton) findViewById(R.id.air_set_low_rear);
			if (mAir_set_low_rear != null) {
				mAir_set_low_rear.setOnClickListener(this);
				mAir_set_low_rear.setOnTouchListener(this);
			}

			air_set_rear_switch = (ImageButton) findViewById(R.id.air_set_rear_switch);
			if (air_set_rear_switch != null) {
				air_set_rear_switch.setOnClickListener(this);
				air_set_rear_switch.setOnTouchListener(this);
			}

			mAir_set_front_glass = (ImageButton) findViewById(R.id.air_set_front_glass);
			if (mAir_set_front_glass != null) {
				mAir_set_front_glass.setOnClickListener(this);
				mAir_set_front_glass.setOnTouchListener(this);
			}

			mAir_set_back_mirror = (ImageButton) findViewById(R.id.air_set_back_mirror);
			if (mAir_set_back_mirror != null) {
				mAir_set_back_mirror.setOnClickListener(this);
				mAir_set_back_mirror.setOnTouchListener(this);
			}

			mAir_set_max_front = (ImageButton) findViewById(R.id.air_set_max_front);
			if (mAir_set_max_front != null) {
				mAir_set_max_front.setOnClickListener(this);
				mAir_set_max_front.setOnTouchListener(this);
			}

			air_set_fornt_heat_sp = (ImageButton) findViewById(R.id.air_set_fornt_heat_sp);
			if (air_set_fornt_heat_sp != null) {
				air_set_fornt_heat_sp.setOnClickListener(this);
				air_set_fornt_heat_sp.setOnTouchListener(this);
			}
			
			mAir_set_fornt_heat = (ImageButton) findViewById(R.id.air_set_fornt_heat);
			if (mAir_set_fornt_heat != null) {
				mAir_set_fornt_heat.setOnClickListener(this);
				mAir_set_fornt_heat.setOnTouchListener(this);
			}
			mAir_set_back_heat = (ImageButton) findViewById(R.id.air_set_back_heat);
			if (mAir_set_back_heat != null) {
				mAir_set_back_heat.setOnClickListener(this);
				mAir_set_back_heat.setOnTouchListener(this);
			}
			
			air_set_ion = (ImageButton) findViewById(R.id.air_set_ion);
			if (air_set_ion != null) {
				air_set_ion.setOnClickListener(this);
				air_set_ion.setOnTouchListener(this);
			}
			
			mAir_set_wind_auto = (ImageButton) findViewById(R.id.air_set_wind_auto);
			if (mAir_set_wind_auto != null) {
				mAir_set_wind_auto.setOnClickListener(this);
				mAir_set_wind_auto.setOnTouchListener(this);
			}
			
			mAir_set_nanoe = (ImageButton) findViewById(R.id.air_set_nanoe);
			if (mAir_set_nanoe != null) {
				mAir_set_nanoe.setOnClickListener(this);
				mAir_set_nanoe.setOnTouchListener(this);
			}
			
			mAir_set_auto_swing = (ImageButton) findViewById(R.id.air_set_auto_swing);
			if (mAir_set_auto_swing != null) {
				mAir_set_auto_swing.setOnClickListener(this);
				mAir_set_auto_swing.setOnTouchListener(this);
			}
			
			
			mAir_set_wind_mode_right = (ImageButton) findViewById(R.id.air_set_wind_mode_right);
			if (mAir_set_wind_mode_right != null) {
				mAir_set_wind_mode_right.setOnClickListener(this);
				mAir_set_wind_mode_right.setOnTouchListener(this);
			}
			
			mAir_set_wind_mode_left = (ImageButton) findViewById(R.id.air_set_wind_mode_left);
			if (mAir_set_wind_mode_left != null) {
				mAir_set_wind_mode_left.setOnClickListener(this);
				mAir_set_wind_mode_left.setOnTouchListener(this);
			}
			mAir_set_wind_mode_dialog = (ImageButton) findViewById(R.id.air_set_wind_mode_dialog);
			if (mAir_set_wind_mode_dialog != null) {
				mAir_set_wind_mode_dialog.setOnClickListener(new OnClickListener() {
					
					@Override
					public void onClick(View v) {
						// TODO Auto-generated method stub
						createModeDialog();
					}
				});
				//mAir_set_wind_mode_dialog.setOnTouchListener(this);
			}

		mAir_set_upper_vent = (ImageButton)findViewById(R.id.air_set_auto_upper_vent);
		if(mAir_set_upper_vent != null ){
			mAir_set_upper_vent.setOnClickListener(this);
			mAir_set_upper_vent.setOnTouchListener(this);
		}
	}
	public void initRearAir()
	{	
		
		mAir_set_left_t_add_rear = (ImageButton) findViewById(R.id.air_set_left_t_add_rear);
	if (mAir_set_left_t_add_rear != null) {
		mAir_set_left_t_add_rear.setOnClickListener(this);
		mAir_set_left_t_add_rear.setOnTouchListener(this);
	}
	
	mAir_set_left_t_show_rear =  (TextView) findViewById(R.id.air_set_left_t_show_rear);
	mAir_set_right_t_show_rear=  (TextView) findViewById(R.id.air_set_right_t_show_rear);
	
	mAir_set_left_t_dec_rear = (ImageButton) findViewById(R.id.air_set_left_t_dec_rear);
	if (mAir_set_left_t_dec_rear != null) {
		mAir_set_left_t_dec_rear.setOnClickListener(this);
		mAir_set_left_t_dec_rear.setOnTouchListener(this);
	}
	 mAir_set_fan_dec_rear = (ImageButton) findViewById(R.id.air_set_fan_dec_rear);
	if (mAir_set_fan_dec_rear != null) {
		mAir_set_fan_dec_rear.setOnClickListener(this);
		mAir_set_fan_dec_rear.setOnTouchListener(this);
	} 
	mAir_set_fan_view_rear = (ImageView) findViewById(R.id.air_set_fan_view_rear);
	mAir_set_fan_add_rear = (ImageButton) findViewById(R.id.air_set_fan_add_rear);
	if (mAir_set_fan_add_rear != null) {
		mAir_set_fan_add_rear.setOnClickListener(this);
		mAir_set_fan_add_rear.setOnTouchListener(this);
	} 
	  
mAir_set_cycle_btn_rear = (ImageButton) findViewById(R.id.air_set_cycle_btn_rear);
	if (mAir_set_cycle_btn_rear != null) {
		mAir_set_cycle_btn_rear.setOnClickListener(this);
		mAir_set_cycle_btn_rear.setOnTouchListener(this);
	}
	 
	mAir_set_wind_mode_rear = (ImageButton) findViewById(R.id.air_set_wind_mode_rear);
	if (mAir_set_wind_mode_rear != null) {
		mAir_set_wind_mode_rear.setOnClickListener(this); 
		mAir_set_wind_mode_rear.setOnTouchListener(this);
	}
	 
		mAir_set_air_off_on_rear = (ImageButton) findViewById(R.id.air_set_air_off_on_rear);
		if (mAir_set_air_off_on_rear != null) {
			mAir_set_air_off_on_rear.setOnClickListener(this);
			mAir_set_air_off_on_rear.setOnTouchListener(this);
		}
		
		mAir_set_lock_rear = (ImageButton) findViewById(R.id.air_set_air_lock_rear);
        if (mAir_set_lock_rear != null) {
            mAir_set_lock_rear.setOnClickListener(this);
            mAir_set_lock_rear.setOnTouchListener(this);
        }
		
		mAir_set_dual_rear = (ImageButton) findViewById(R.id.air_set_dual_rear);
		if (mAir_set_dual_rear != null) {
			mAir_set_dual_rear.setOnClickListener(this);
			mAir_set_dual_rear.setOnTouchListener(this);
		}
		mAir_set_wind_up_rear = (ImageButton) findViewById(R.id.air_set_wind_up_rear);
		if (mAir_set_wind_up_rear != null) {
			mAir_set_wind_up_rear.setOnClickListener(this);
			mAir_set_wind_up_rear.setOnTouchListener(this);
		}

		mAir_set_wind_down_rear = (ImageButton) findViewById(R.id.air_set_wind_down_rear);
		if (mAir_set_wind_down_rear != null) {
			mAir_set_wind_down_rear.setOnClickListener(this);
			mAir_set_wind_down_rear.setOnTouchListener(this);
		}
		 
		mAir_set_wind_palle_rear = (ImageButton) findViewById(R.id.air_set_wind_palle_rear);
		if (mAir_set_wind_palle_rear != null) {
			mAir_set_wind_palle_rear.setOnClickListener(this);
			mAir_set_wind_palle_rear.setOnTouchListener(this);
		}
		
		air_set_wind_pall_down_rear = (ImageButton) findViewById(R.id.air_set_wind_pall_down_rear);
		if (air_set_wind_pall_down_rear != null) {
			air_set_wind_pall_down_rear.setOnClickListener(this);
			air_set_wind_pall_down_rear.setOnTouchListener(this);
		}
		air_set_wind_up_down_rear = (ImageButton) findViewById(R.id.air_set_wind_up_down_rear);
		if (air_set_wind_up_down_rear != null) {
			air_set_wind_up_down_rear.setOnClickListener(this);
			air_set_wind_up_down_rear.setOnTouchListener(this);
		}
		air_set_sync = (ImageButton) findViewById(R.id.air_set_sync);
		if (air_set_sync != null) {
			air_set_sync.setOnClickListener(this);
			air_set_sync.setOnTouchListener(this);
		}
		air_set_eco = (ImageButton) findViewById(R.id.air_set_eco);
		if (air_set_eco != null) {
			air_set_eco.setOnClickListener(this);
			air_set_eco.setOnTouchListener(this);
		}

		mAir_set_auto_rear = (ImageButton) findViewById(R.id.air_set_auto_rear);
		if (mAir_set_auto_rear != null) {
			mAir_set_auto_rear.setOnClickListener(this);
			mAir_set_auto_rear.setOnTouchListener(this);
		}
	}
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		  if (airWin != null) {
	            airWin.mCanShowAirWindow = false;
	            airWin.HideMsg();
	        }
		  if (airWin_rear != null) {
			  airWin_rear.mCanShowAirWindow = false;
			  airWin_rear.HideMsg();
	        }
	}

	 @Override
	public void onStart() {
		// TODO Auto-generated method stub
		super.onStart();
		  airWin.mCanShowAirWindow = false;
	        if (airWin.getShow()) {
	            airWin.HideMsg();
	        }
	        if(airWin_rear!=null) {
	        airWin_rear.mCanShowAirWindow = false;
	        if (airWin_rear.getShow()) {
	        	airWin_rear.HideMsg();
	        }
	        }
	}
	 
	   @Override
	    public void onHiddenChanged(boolean hidden) {
	        super.onHiddenChanged(hidden);
	        Log.d("LBW"," onHiddenChanged "+hidden);
	        if (hidden){
	            airWin.mCanShowAirWindow = true;
	            if(airWin_rear!=null) {
	            airWin_rear.mCanShowAirWindow = true;
	            }
			myDecoder.setAirSetShow(false);
	        }else{
			myDecoder.setAirSetShow(true);
	            airWin.mCanShowAirWindow = false;
	            if (airWin.getShow()) {
	                airWin.HideMsg();
	            }
	            if(airWin_rear!=null) {
	            airWin_rear.mCanShowAirWindow = false;
	            if (airWin_rear.getShow()) {
	            	airWin_rear.HideMsg();
	            }
	            }
	        }
	    }
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type==CanBaseData.OutdoorTempType
				|| type==CanBaseData.CanAirType)
		{
			UpdateAirUI();
			if(air_obj_rear!=null) {
				initRearAir();
				UpdateAirUI_Rear();
			}
		}
	
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		myDecoder.callBackOnClick(v);
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		myDecoder.callBackOnTouch(v, event);
		return false;
	}

	  public void UpdateAirUI(){
		  // on off 
		  if(air_obj.getPowerFlag()==0)
		  {
			  mAir_set_air_off_on.setBackgroundResource(R.drawable.air_btn_n);
			  mAir_set_air_off_on.setImageResource (R.drawable.air_off);
		  }else
		  {
			  mAir_set_air_off_on .setBackgroundResource(R.drawable.air_btn_1_n);
			  mAir_set_air_off_on.setImageResource (R.drawable.air_on);
		  }
		  
		  //前除霜
		  if(air_obj.getFrontDisFog()==0)
		  {
			  mAir_set_fornt_heat.setBackgroundResource(R.drawable.air_btn_n);
			  if(air_obj.getMaxFront()==0)
			  {
				  mAir_set_fornt_heat .setBackgroundResource(R.drawable.air_btn_n);
			  }else
			  {
				  mAir_set_fornt_heat .setBackgroundResource(R.drawable.air_btn_1_n);
			  }
		  }else
		  {
			  mAir_set_fornt_heat .setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  if(air_obj.getFrontWindHeatSp()==0) {
			  air_set_fornt_heat_sp.setBackgroundResource(R.drawable.air_btn_n);
		  }else {
			  air_set_fornt_heat_sp.setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		
		  if(air_obj.getIon()==0)
		  {
			  air_set_ion.setBackgroundResource(R.drawable.air_btn_n);
		  }else
		  {
			  air_set_ion .setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		  
		  //后除霜
		  if(air_obj.getRearDisFog()==0)
		  {
			  mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_n);
		  }else
		  {
			  mAir_set_back_heat .setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		  
		  //dual & sync
			Log.i(TAG, "dual "+air_obj.getDual());
		  if(air_obj.getDual()==0)
		  {
			  mAir_set_dual.setBackgroundResource(R.drawable.air_btn_n);
		  }else
		  {
			  mAir_set_dual .setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		  
		  if(air_obj.getHeatSteer()==0)
		  {
			  air_set_steer.setBackgroundResource(R.drawable.air_btn_n);
		  }else
		  {
			  air_set_steer .setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  if (air_obj.getACFlag()==0){
			  mAir_set_ac.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_set_ac.setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  if (air_obj.getRear()==0){
			  air_set_rear_switch.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  air_set_rear_switch.setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  if (air_obj.getGlassFrontFlag()==0){
			  mAir_set_front_glass.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_set_front_glass.setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  if (air_obj.getMirrorBackFlag()==0){
			  mAir_set_back_mirror.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_set_back_mirror.setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  if(air_obj.getCycleMode() == 3)
		  {
			  mAir_aqs.setBackgroundResource(R.drawable.air_btn_1_n);
		  } else
		  {
			  mAir_aqs.setBackgroundResource(R.drawable.air_btn_n);
		  }
	        //显示 已选择，且是ac max 图标。
		  if(air_obj.getACMax()==2)
		  {
			  mAir_set_ac_max.setBackgroundResource(R.drawable.air_btn_1_n);
		  } else
		  {
			  mAir_set_ac_max.setBackgroundResource(R.drawable.air_btn_n);
		  }
		  
		  if(air_obj.getMaxFront()==1)
		  {
			  mAir_set_max_front.setBackgroundResource(R.drawable.air_btn_1_n);
		  } else
		  {
			  mAir_set_max_front.setBackgroundResource(R.drawable.air_btn_n);
		  }
		  
	    	Log.i(TAG, "auto "+air_obj.getBigAutoFlag());
	        if (air_obj.getCycleMode()!=3){
	        	mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
	        }else{
	            mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
	        }

	        if(air_obj.getAutoMode()==0 && air_obj.getBigAutoFlag() == 0 && air_obj.getSmallAutoFlag() == 0)
	        {//Auto, AutoBig, AutoSmall are OFF
	        	mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
	        }else
	        {
	        	   mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
	        }
	    	//循环按钮
			if (air_obj.getCycleMode()== 2) {
				mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_out);
			}
			else if (air_obj.getCycleMode() == 1) {
				mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_in);
			}
			else if (air_obj.getCycleMode()== 3) {
				mAir_set_cycle_btn.setImageResource(R.drawable.cycle_in_auto_gm);
			}
			
			 
			if(air_obj.getAutoLevel()==1)
			{
				air_set_auto_level.setImageResource(R.drawable.autof_low);
			}else if(air_obj.getAutoLevel()==2)
			{
				air_set_auto_level.setImageResource(R.drawable.autof_m);
			}else if(air_obj.getAutoLevel()==3)
			{
				air_set_auto_level.setImageResource(R.drawable.autof_s);
			}
			
			if(air_obj.getWindIntensity()==1)
			{
				mAir_set_WindIntensity.setImageResource(R.drawable.autof_low_1);
			}else if(air_obj.getWindIntensity()==2)
			{
				mAir_set_WindIntensity.setImageResource(R.drawable.autof_m_1);
			}else if(air_obj.getWindIntensity()==3)
			{
				mAir_set_WindIntensity.setImageResource(R.drawable.autof_s_1);
			}
			//风速UI刷新
			mAir_set_fan_view.setImageResource(getWindSrcId(air_obj.getWind_level()));
			
	        mAir_set_left_t_show.setText(air_obj.getLeftTempNum());
	     //   Log.i(TAG, "right temp"+air_obj.getRightTempNum());
	        mAir_set_right_t_show.setText(air_obj.getRightTempNum());
	        Log.i(TAG, "wind mode "+air_obj.getWindMode());
	       // UpdateDirection(air_obj.getWindMode());
	      if(air_obj.getWindMode()==MyContants.WM_DOWN
	    		  ||air_obj.getWindMode()==MyContants.WM_UP_DOWN
	    		  ||air_obj.getWindMode()==MyContants.WM_PARALLEL_DOWN
	    		  ||air_obj.getWindMode()==MyContants.WM_UP_PARALLEL_DOWN )
	    	  
	      {
	    	  mAir_set_wind_down.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {  
	    	  mAir_set_wind_down.setBackgroundResource(R.drawable.air_btn_n);
	      } 
	       
	      if(air_obj.getWindMode()==MyContants.WM_UP
	    		  ||air_obj.getWindMode()==MyContants.WM_UP_DOWN
	    		  ||air_obj.getWindMode()==MyContants.WM_UP_PARALLEL_DOWN
	    		  ||air_obj.getWindMode()==MyContants.WM_UP_PARALLEL
	    		  )
	      {
	    	  mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_n);
	      }
	      
	      if(air_obj.getWindMode()==MyContants.WM_UP_PARALLEL_DOWN
	    		  ||air_obj.getWindMode()==MyContants.WM_UP_PARALLEL 
	    		  ||air_obj.getWindMode()==MyContants.WM_PARALLEL_DOWN
	    		  ||air_obj.getWindMode()==MyContants.WM_PARALLEL )
	      {
	    	  mAir_set_wind_palle.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  mAir_set_wind_palle.setBackgroundResource(R.drawable.air_btn_n);
	      }
	      
	      if(air_obj.getWindMode()==MyContants.WM_PARALLEL_DOWN)
	      {
	    	  air_set_wind_pall_down.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  air_set_wind_pall_down.setBackgroundResource(R.drawable.air_btn_n);
	      }
	      
	      if(air_obj.getWindMode()==MyContants.WM_UP_DOWN)
	      {
	    	  air_set_wind_up_down.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  air_set_wind_up_down.setBackgroundResource(R.drawable.air_btn_n);
	      }
	        //左右座椅加热 UI刷新 
			mAir_set_left_heat.setImageResource(getheatleftSrcId(air_obj.getLeftChairHeat()));
			mAir_set_right_heat.setImageResource(getheatRightSrcId(air_obj.getRightChairHeat()));
			 
			air_set_left_chair_wind.setImageResource(getheatleftWindSrcId(air_obj.getLeftChairWind()));
			air_set_right_chair_wind.setImageResource(getheatRightWindSrcId(air_obj.getRightChairWind()));
			
			if(air_obj.getRearLock()==0)
			  {
				  air_set_rear_lock.setBackgroundResource(R.drawable.air_btn_n);
			  }else
			  {
				  air_set_rear_lock .setBackgroundResource(R.drawable.air_btn_1_n);
			  } 
			
			if(air_obj.getAutoSwing()==0)
			  {
				mAir_set_auto_swing.setBackgroundResource(R.drawable.air_btn_n);
			  }else
			  {
				  mAir_set_auto_swing .setBackgroundResource(R.drawable.air_btn_1_n);
			  }

			if(mAir_set_upper_vent != null){
			  if( air_obj.getAutoUpperVent() == 0){
				  mAir_set_upper_vent.setBackgroundResource(R.drawable.air_btn_n);
			  }else {
				  mAir_set_upper_vent.setBackgroundResource(R.drawable.air_btn_1_n);
			  }
		  }

		  UpdateDirection(air_obj.getWindMode(),mAir_set_wind_mode);
	      UpdateDirection(air_obj.getWindMode(),mAir_set_wind_mode_left);
	      UpdateDirectionRight(air_obj.getWindModeRight(),mAir_set_wind_mode_right);
	      UpdateDirection(air_obj.getWindMode(),mAir_set_wind_mode_dialog);
	      UpdateDirection(air_obj.getWindMode(),mModeDialogView);
	    }
	  

	  public void UpdateAirUI_Rear(){
		  // on off 
		  if(air_obj_rear.getPowerFlag()==0)
		  {
			  mAir_set_air_off_on_rear.setBackgroundResource(R.drawable.air_btn_n);
			  mAir_set_air_off_on_rear.setImageResource (R.drawable.air_off);
		  }else
		  {
			  mAir_set_air_off_on_rear .setBackgroundResource(R.drawable.air_btn_1_n);
			  mAir_set_air_off_on_rear.setImageResource (R.drawable.air_on);
		  } 
		//rear lock
          if(air_obj_rear.getLockRear()==0)
          {
              mAir_set_lock_rear.setBackgroundResource(R.drawable.air_btn_n);
              mAir_set_lock_rear.setImageResource (R.drawable.rear_lock);
          }else
          {
              mAir_set_lock_rear.setBackgroundResource(R.drawable.air_btn_1_n);
              mAir_set_lock_rear.setImageResource (R.drawable.rear_lock);
          } 
		  

		  //dual & sync
			Log.i(TAG, "dual "+air_obj.getDual());
		  if(air_obj_rear.getDual()==0)
		  {
			  mAir_set_dual_rear.setBackgroundResource(R.drawable.air_btn_n);
		  }else
		  {
			  mAir_set_dual_rear .setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		   
	    	Log.i(TAG, "auto "+air_obj.getBigAutoFlag());
	        if (air_obj_rear.getCycleMode()!=3){
	        	mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_n);
	        }else{
	            mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_1_n);
	        }

	        if(air_obj_rear.getAutoMode()==0)
	        {
	        	mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_n);
	        }else
	        {
	        	mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_1_n);
	        }
	    	//循环按钮
			if (air_obj_rear.getCycleMode()== 2) {
				mAir_set_cycle_btn_rear.setImageResource(R.drawable.raise_cycle_out);
			}
			else if (air_obj_rear.getCycleMode() == 1) {
				mAir_set_cycle_btn_rear.setImageResource(R.drawable.raise_cycle_in);
			}
			else if (air_obj_rear.getCycleMode()== 3) {
				mAir_set_cycle_btn_rear.setImageResource(R.drawable.cycle_in_auto_gm);
			}


		  if (air_obj_rear.getACFlag()==0){
			  mAir_set_ac_rear.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_set_ac_rear.setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		  //自动切换
		  if (air_obj.getAutoSwing()==0){
			  mAir_autoswing.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_autoswing.setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		  //空气净化
		  if (air_obj.getAirQuality()==0){
			  mAir_quality.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_quality.setBackgroundResource(R.drawable.air_btn_1_n);
		  }
          //手动
		  if (air_obj_rear.getManual()==0){
			  mAir_manual_rear.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_manual_rear.setBackgroundResource(R.drawable.air_btn_1_n);
		  }
          //HI
		  if (air_obj_rear.getHIFlag()==0){
			  mAir_set_high_rear.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_set_high_rear.setBackgroundResource(R.drawable.air_btn_1_n);
		  }
          //LOW
		  if (air_obj_rear.getLOWFlag()==0){
			  mAir_set_low_rear.setBackgroundResource(R.drawable.air_btn_n);
		  } else {
			  mAir_set_low_rear.setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  //风速UI刷新
			mAir_set_fan_view_rear.setImageResource(getWindSrcId(air_obj_rear.getWind_level()));
			Log.i(TAG, "left rear "+air_obj_rear.getLeftTempNum());
	        mAir_set_left_t_show_rear.setText(air_obj_rear.getLeftTempNum());
	        mAir_set_right_t_show_rear.setText(air_obj_rear.getRightTempNum());
	     //   Log.i(TAG, "right temp"+air_obj.getRightTempNum());
	        Log.i(TAG, "wind mode "+air_obj.getWindMode());
	     
	      if(air_obj_rear.getWindMode()==MyContants.WM_DOWN
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_UP_DOWN
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_PARALLEL_DOWN
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_UP_PARALLEL_DOWN )
	    	  
	      {
	    	  mAir_set_wind_down_rear.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {  
	    	  mAir_set_wind_down_rear.setBackgroundResource(R.drawable.air_btn_n);
	      } 
	       
	      if(air_obj_rear.getWindMode()==MyContants.WM_UP
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_UP_DOWN
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_UP_PARALLEL_DOWN
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_UP_PARALLEL
	    		  )
	      {
	    	  mAir_set_wind_up_rear.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  mAir_set_wind_up_rear.setBackgroundResource(R.drawable.air_btn_n);
	      }
	      
	      if(air_obj_rear.getWindMode()==MyContants.WM_UP_PARALLEL_DOWN
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_UP_PARALLEL 
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_PARALLEL_DOWN
	    		  ||air_obj_rear.getWindMode()==MyContants.WM_PARALLEL )
	      {
	    	  mAir_set_wind_palle_rear.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  mAir_set_wind_palle_rear.setBackgroundResource(R.drawable.air_btn_n);
	      }
	      
	      if(air_obj_rear.getWindMode()==MyContants.WM_PARALLEL_DOWN)
	      {
	    	  air_set_wind_pall_down_rear.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  air_set_wind_pall_down_rear.setBackgroundResource(R.drawable.air_btn_n);
	      }
	      
	      if(air_obj_rear.getWindMode()==MyContants.WM_UP_DOWN)
	      {
	    	  air_set_wind_up_down_rear.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  air_set_wind_up_down_rear.setBackgroundResource(R.drawable.air_btn_n);
	      } 
			
	      UpdateDirection(air_obj_rear.getWindMode(),mAir_set_wind_mode);

	      
	      if(air_obj.getSmallAutoFlag() == 1)
	      {
	    	  mAir_set_wind_auto.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  mAir_set_wind_auto.setBackgroundResource(R.drawable.air_btn_n);
	      } 
	      
	      if(air_obj.getNanoe() == 1)
	      {
	    	  mAir_set_nanoe.setBackgroundResource(R.drawable.air_btn_1_n);
	      }else
	      {
	    	  mAir_set_nanoe.setBackgroundResource(R.drawable.air_btn_n);
	      } 

	    }
		private void UpdateDirection(int nShow,View view){
			int nResID = 0;
			switch (nShow) {
			case MyContants.WM_NULL:
				nResID = R.drawable.raise_wind_null;
				break;
			case MyContants.WM_DOWN:
				nResID = R.drawable.raise_wind_down;
				break;
			case MyContants.WM_PARALLEL:
				nResID = R.drawable.raise_wind_horizontal;
				break;
			case MyContants.WM_PARALLEL_DOWN:
				nResID = R.drawable.raise_wind_horizontal_down;
				break;
			case MyContants.WM_UP:
				nResID = R.drawable.raise_wind_up;
				break;
			case MyContants.WM_UP_DOWN:
				nResID = R.drawable.raise_wind_up_down;
				break;
			case MyContants.WM_UP_PARALLEL:
				nResID = R.drawable.raise_wind_up_horizontal;
				break;
			case MyContants.WM_UP_PARALLEL_DOWN:
				nResID = R.drawable.raise_wind_up_all;
				break;
		 
			default:
				break;
			}
			if (view instanceof ImageView) {
				((ImageView)view).setImageResource(nResID);
			}
			else if (view instanceof ImageButton) {
				((ImageButton)view).setImageResource(nResID);
			}
			
		}
		
		private void UpdateDirectionRight(int nShow,View view){
			int nResID = 0;
			switch (nShow) {
			case MyContants.WM_NULL:
				nResID = R.drawable.raise_wind_right_null;
				break;
			case MyContants.WM_DOWN:
				nResID = R.drawable.raise_wind_right_down;
				break;
			case MyContants.WM_PARALLEL:
				nResID = R.drawable.raise_wind_right_horizontal;
				break;
			case MyContants.WM_PARALLEL_DOWN:
				nResID = R.drawable.raise_wind_horizontal_right_down;
				break;
			case MyContants.WM_UP:
				nResID = R.drawable.raise_wind_right_up;
				break;
			case MyContants.WM_UP_DOWN:
				nResID = R.drawable.raise_wind_up_right_down;
				break;
			case MyContants.WM_UP_PARALLEL:
				nResID = R.drawable.raise_wind_up_right_horizontal;
				break;
			case MyContants.WM_UP_PARALLEL_DOWN:
				nResID = R.drawable.raise_wind_up_right_all;
				break;
		 
			default:
				break;
			}
			if (view instanceof ImageView) {
				((ImageView)view).setImageResource(nResID);
			}
			else if (view instanceof ImageButton) {
				((ImageButton)view).setImageResource(nResID);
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
			case 0x0f:
				id = R.drawable.raise_vvv_heat_left_auto;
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
				case 0x0f:
					id = R.drawable.raise_vvv_heat_right_auto;
					break;
				default:
					break;
				}
				return id;
			}
			//获取左座椅加热
			private int getheatleftWindSrcId(int index){
				int id = R.drawable.aerationleft_null;
				switch (index) {
				case 0:
					id = R.drawable.aerationleft_null;
					break;
				case 1:
					id = R.drawable.aerationleft_1;
					break;
				case 2:
					id = R.drawable.aerationleft_2;
					break;
				case 3:
					id = R.drawable.aerationleft_3;
					break;
				case 0x0f:
					id = R.drawable.aerationleft_auto;
					break;
				default:
					break;
				}
				return id;
			}
			//获取右座椅加热
				private int getheatRightWindSrcId(int index){
					int id = R.drawable.aerationright_null;
					switch (index) {
					case 0:
						id = R.drawable.aerationright_null;
						break;
					case 1:
						id = R.drawable.aerationright_1;
						break;
					case 2:
						id = R.drawable.aerationright_2;
						break;
					case 3:
						id = R.drawable.aerationright_3;
						break;
					case 0x0f:
						id = R.drawable.aerationright_auto;
						break;
					default:
						break;
					}
					return id;
				}
			private int getWindSrcId(int index)
			{
				int id = R.drawable.air_fan_0;;
				switch (index) {
				case 0:
					id = R.drawable.air_fan_0;
					break;
				case 1:
					id = R.drawable.air_fan_1;
					break;
				case 2:
					id = R.drawable.air_fan_2;
					break;
				case 3:
					id = R.drawable.air_fan_3;
					break;
				case 4:
					id = R.drawable.air_fan_4;
					break;
				case 5:
					id = R.drawable.air_fan_5;
					break;
				case 6:
					id = R.drawable.air_fan_6;
					break;
				case 7:
					id = R.drawable.air_fan_7;
					break;
				case 8:
					id = R.drawable.air_fan_8;
					break;

				default:
					break;
				}
				return id;
			}
			
			void setImageBtViewBg(View v,int id){
				((ImageButton)v).setBackgroundResource(id);
			}
			
			@Override
			public void onResume() {
				// TODO Auto-generated method stub
				super.onResume();
			}
			
			@Override
			public void onPause() {
				// TODO Auto-generated method stub
				super.onPause();
			}
			
			void initmodeDialogView(){
				mModeDialog = getActivity().getLayoutInflater().inflate(R.layout.air_mod, null);
				mModeDialogDec = (ImageButton) mModeDialog.findViewById(R.id.air_set_mod_dialog_dec);
				mModeDialogDec.setOnClickListener(this);
				mModeDialogDec.setOnTouchListener(this);
				mModeDialogAdd = (ImageButton) mModeDialog.findViewById(R.id.air_set_mod_dialog_add);
				mModeDialogAdd.setOnClickListener(this);
				mModeDialogAdd.setOnTouchListener(this);
				mModeDialogView = (ImageView) mModeDialog.findViewById(R.id.air_set_mod_dialog_view);
				UpdateDirection(air_obj.getWindMode(),mModeDialogView);
			}
			private AlertDialog.Builder mbuilder = null;
			public void createModeDialog(){

				mbuilder = new AlertDialog.Builder(getActivity());
			    //builder.setTitle(R.string.Preset);
			  
				mbuilder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener(){

					@Override
					public void onClick(DialogInterface dialog, int which) {
						// TODO Auto-generated method stub
					
					}
			    	
			    });
				initmodeDialogView();
				mbuilder.setView(mModeDialog);
				mbuilder.show();
			}
}
