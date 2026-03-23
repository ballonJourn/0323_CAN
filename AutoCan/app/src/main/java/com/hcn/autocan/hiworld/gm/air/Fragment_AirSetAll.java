package com.hcn.autocan.hiworld.gm.air; 
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.ImageButton;
import android.widget.ImageView; 
import android.widget.TextView;

/**
 * @author lhr
 *2018-07-31
 */
public class Fragment_AirSetAll extends BaseFragment  implements OnTouchListener,OnClickListener{

	private String TAG=MyContants.TAG+"air set all->"; 
	 private CanDataBaseDecorder myDecoder;
	   private CanAirWindowDisp airWin;
	 private IAir air_obj=null; //用于刷新UI
	 ImageButton mAir_set_left_t_add = null;
		TextView mAir_set_left_t_show = null;
		ImageButton mAir_set_left_t_dec = null;
		ImageButton mAir_set_fan_dec = null;
		ImageView mAir_set_fan_view = null;
		ImageButton mAir_set_fan_add = null; 
		ImageButton mAir_set_left_heat = null;
		ImageButton mAir_set_cycle_btn = null;
		ImageButton mAir_set_wind_mode=null;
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
		ImageButton mAir_set_auto = null;
		ImageButton mAir_set_ptc = null;
		ImageButton mAir_set_heat = null;
		ImageButton mAir_set_ac = null;
		ImageButton mAir_set_ac_max = null;
		ImageButton mAir_set_fornt_heat = null;
		ImageButton mAir_set_back_heat = null;
		ImageButton mAir_set_up_btn = null;
		ImageButton mAir_set_horizontal_btn = null;
		ImageButton mAir_set_down_btn = null;
		ImageButton mAir_set_dec_rear_t = null;
		TextView mAir_set_rear_t_show = null;
		ImageButton mAir_set_add_rear_t = null;
		ImageButton mAir_set_Rear = null;
		ImageButton mAir_set_ac_cycle = null;
		ImageButton mAir_set_fen_level = null;
		ImageButton btn_temp;
		ImageButton mAir_set_rear = null;
		View mFan_8 = null;
		
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		 myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder();
		 air_obj=myDecoder.getAirBean();
		 airWin=myDecoder.getAirWindow();
		if(Util.getAirReverseFlag()!=0){
			return R.layout.air_set_all_reverse;
		}
		return R.layout.air_set_all;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		//根据ID 隐藏 特定功能
	  if(air_obj.getInvisibleID()!=null)
	 {
			 for(int i=0;i<air_obj.getInvisibleID().length;i++)
			 {
				 btn_temp= (ImageButton) findViewById(air_obj.getInvisibleID()[i]);
				 btn_temp.setVisibility(View.GONE);
			 }
	 }
	  //根据id显示原本隐藏的功能
	  if(air_obj.getVisibleID()!=null)
		 {
				 for(int i=0;i<air_obj.getVisibleID().length;i++)
				 {
					 btn_temp= (ImageButton) findViewById(air_obj.getVisibleID()[i]);
					 btn_temp.setVisibility(View.VISIBLE);
				 }
		 }
	 
		mAir_set_left_t_add = (ImageButton) findViewById(R.id.air_set_left_t_add);
		if (mAir_set_left_t_add != null) {
			mAir_set_left_t_add.setOnClickListener(this);
			mAir_set_left_t_add.setOnTouchListener(this);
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
		mAir_set_fan_view = (ImageView) findViewById(R.id.air_set_fan_view);
		
		mAir_set_fan_add = (ImageButton) findViewById(R.id.air_set_fan_add);
		if (mAir_set_fan_add != null) {
			mAir_set_fan_add.setOnClickListener(this);
			mAir_set_fan_add.setOnTouchListener(this);
		} 
		 
		mFan_8 = findViewById(R.id.air_set_fun_layout_8);
		
		mAir_set_left_heat = (ImageButton) findViewById(R.id.air_set_left_heat);
		if (mAir_set_left_heat != null) {
			mAir_set_left_heat.setOnClickListener(this);
			mAir_set_left_heat.setOnTouchListener(this);
		}
		mAir_set_cycle_btn = (ImageButton) findViewById(R.id.air_set_cycle_btn);
		
		if (mAir_set_cycle_btn != null) {
			mAir_set_cycle_btn.setOnClickListener(this);
			mAir_set_cycle_btn.setOnTouchListener(this);
		}
		mAir_set_wind_mode = (ImageButton) findViewById(R.id.air_set_wind_mode);
		 
		if (mAir_set_wind_mode != null) {
			mAir_set_wind_mode.setOnClickListener(this); 
			mAir_set_wind_mode.setOnTouchListener(this);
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
		mAir_set_dual = (ImageButton) findViewById(R.id.air_set_dual);
		if (mAir_set_dual != null) {
			mAir_set_dual.setOnClickListener(this);
			mAir_set_dual.setOnTouchListener(this);
		}
		mAir_set_auto = (ImageButton) findViewById(R.id.air_set_auto);
		if (mAir_set_auto != null) {
			mAir_set_auto.setOnClickListener(this);
			mAir_set_auto.setOnTouchListener(this);
		}
		mAir_set_ptc = (ImageButton) findViewById(R.id.air_set_ptc);
		if (mAir_set_ptc != null) {
			mAir_set_ptc.setOnClickListener(this);
			mAir_set_ptc.setOnTouchListener(this);
		}

		mAir_set_heat = (ImageButton) findViewById(R.id.air_set_heat);
		if (mAir_set_heat != null) {
			mAir_set_heat.setOnClickListener(this);
			mAir_set_heat.setOnTouchListener(this);
		}
		
		mAir_set_ac = (ImageButton) findViewById(R.id.air_set_ac);
		if (mAir_set_ac != null) {
			mAir_set_ac.setOnClickListener(this);
			mAir_set_ac.setOnTouchListener(this);
		}
		mAir_set_ac_max = (ImageButton) findViewById(R.id.air_set_ac_max);
		if (mAir_set_ac_max != null) {
			mAir_set_ac_max.setOnClickListener(this);
			mAir_set_ac_max.setOnTouchListener(this);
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
		
		mAir_set_rear = (ImageButton) findViewById(R.id.air_set_rear);
		if (mAir_set_rear != null) {
		    mAir_set_rear.setOnClickListener(this);
		    mAir_set_rear.setOnTouchListener(this);
        }
		
		UpdateAirUI();
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		  if (airWin != null) {
	            airWin.mCanShowAirWindow = false;
	            airWin.HideMsg();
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
	}
	 
	   @Override
	    public void onHiddenChanged(boolean hidden) {
	        super.onHiddenChanged(hidden);
	        Log.d("LBW"," onHiddenChanged "+hidden);
	        if (hidden){
	            airWin.mCanShowAirWindow = true;
	            myDecoder.setAirSetShow(false);
	        }else{
	            airWin.mCanShowAirWindow = false;
	            if (airWin.getShow()) {
	                airWin.HideMsg();
	            }
	            myDecoder.setAirSetShow(true);
	        }
	    }
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type==CanBaseData.OutdoorTempType)
		{
			UpdateAirUI();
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
		  }else
		  {
			  mAir_set_fornt_heat .setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  //后除霜
		   
		  if(air_obj.getRearDisFog()==0)
		  {
			  mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_n);
		  }else
		  {
			  mAir_set_back_heat .setBackgroundResource(R.drawable.air_btn_1_n);
		  }
		  //Rear
		  if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_18k580){
		      if(air_obj.getRearDisFog()==0)
              {
                  mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_n);
              }else
              {
                  mAir_set_back_heat .setBackgroundResource(R.drawable.air_btn_1_n);
              }
		  }else{
		      if(air_obj.getRearDisFog()==0)
	          {
	              mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_n);
	          }else
	          {
	              mAir_set_back_heat .setBackgroundResource(R.drawable.air_btn_1_n);
	          }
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

		  if (air_obj.getACFlag()==0){
			  mAir_set_ac.setBackgroundResource(R.drawable.air_btn_n);
		  }else{
			  mAir_set_ac.setBackgroundResource(R.drawable.air_btn_1_n);
		  }

		  if(air_obj.getACMax()==2) {
		  	mAir_set_ac_max.setBackgroundResource(R.drawable.air_btn_1_n);
		  }else {
		  	mAir_set_ac_max.setBackgroundResource(R.drawable.air_btn_n);
		  }
	    	Log.i(TAG, "auto "+air_obj.getBigAutoFlag());
	        if (air_obj.getCycleMode()!=3){
	        	mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
	        }else{
	            mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
	        }

	        if(air_obj.getAutoMode()==0)
	        {
	        	mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
	        }else
	        {
	        	   mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
	        }
	        if(air_obj.getPTC()==0)
	        {
	        	mAir_set_ptc.setBackgroundResource(R.drawable.air_btn_n);
	        }else
	        {
	        	   mAir_set_ptc.setBackgroundResource(R.drawable.air_btn_1_n);
	        }

		  if(air_obj.getHeat()==0)
		  {
			  mAir_set_heat.setBackgroundResource(R.drawable.air_btn_n);
		  }else
		  {
			  mAir_set_heat.setBackgroundResource(R.drawable.air_btn_1_n);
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
			//风速UI刷新
			mAir_set_fan_view.setImageResource(getWindSrcId(air_obj.getWind_level()));
			
	        mAir_set_left_t_show.setText(air_obj.getLeftTempNum());
	     //   Log.i(TAG, "right temp"+air_obj.getRightTempNum());
	        mAir_set_right_t_show.setText(air_obj.getRightTempNum());
	      //  Log.i(TAG, "wind mode "+air_obj.getWindMode());
	        UpdateDirection(air_obj.getWindMode());
	      
	        //左右座椅加热 UI刷新 
			mAir_set_left_heat.setImageResource(getheatleftSrcId(air_obj.getLeftChairHeat()));
			mAir_set_right_heat.setImageResource(getheatRightSrcId(air_obj.getRightChairHeat()));
	    }
	  
		private void UpdateDirection(int nShow){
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
			 mAir_set_wind_mode.setImageResource(nResID);
			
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
}
