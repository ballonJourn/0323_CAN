package com.hcn.autocan.raise.GS;



import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

public class AirSetFragmentGS4_18 extends BaseFragment implements OnTouchListener,OnClickListener {
    private String TAG="GS4_18_AirSetFragment";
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
    ImageButton mAir_set_ion = null;
    ImageButton mAir_set_auto = null;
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

    
    View mFan_7 = null;
    View mFan_8 = null;
    
    CanDataBaseDecorder mProtocol;


    @Override
    public void onStart() {
        // TODO Auto-generated method stub
        super.onStart();
    
        
    }
    
    public void onResume(){
        super.onResume();
        
            initView(); 
        
        CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
       
        if (proData != null) {
//            Log.e("XYG", "proData.mCanShowAirWindow = false");
            proData.mCanShowAirWindow = false;
            proData.HideMsg();
            updateUI();
        }
    }
    
    public void onPause(){
        
        super.onPause(); 
        CanAirWindow proData = (CanApp.GetInstance().getAirWindow()); 
        if (proData != null) {
            proData.mCanShowAirWindow = true;
        }
    }
    /*
     @Override
        public void setUserVisibleHint(boolean isVisibleToUser) {
            super.setUserVisibleHint(isVisibleToUser);
            CanAirWindow proData = (CanbusProcessProxy.getInstance().getAirWindow());
            if (isVisibleToUser) {
                if (proData != null) {
                    proData.mCanShowAirWindow = false;
                }
            }
            else {
                if (proData != null) {
                    proData.mCanShowAirWindow = true;
                }
            }
           
            
        }
    */
    void updateUI(){
        Log.i(TAG, "lhr update UI");
        CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
        if(proData == null)
            return;
        //温度
        Log.i(TAG, "lhr left temp "+proData.mLeftTemperature); 

                if (proData.mLeftTemperature == 1) {
                    mAir_set_left_t_show.setText("Low");
                }
                else if (proData.mLeftTemperature == 57){
                    mAir_set_left_t_show.setText("HI");
                }else{ 
                float ltemp= 0;
                if (proData.mLeftTemperature>1 && proData.mLeftTemperature<57) {
                    ltemp= 18+(proData.mLeftTemperature/2)*0.5f;
                }
                if(ltemp == 0)
                    mAir_set_left_t_show.setText(String.format("--",ltemp));
                else
                    mAir_set_left_t_show.setText(String.format("%.1f",ltemp)+"℃");
            }

        if (proData.mRightTemperature == 1) {
            mAir_set_right_t_show.setText("Low");
        }
        else if (proData.mRightTemperature == 57){
            mAir_set_right_t_show.setText("HI");
        }else{
            float rtemp= 0;
            if (proData.mRightTemperature>1 && proData.mRightTemperature<57) {
                rtemp= 18+(proData.mRightTemperature/2)*0.5f;
            }
            if(rtemp == 0)
                mAir_set_right_t_show.setText(String.format("--",rtemp));
            else
                mAir_set_right_t_show.setText(String.format("%.1f",rtemp)+"℃");
        }

            /*
            if(proData.mUnit == 1){
                if (proData.mRightTemperature == 0) {
                    mAir_set_right_t_show.setText("Low");
                    } else if (proData.mRightTemperature == 0xff){
                        mAir_set_right_t_show.setText("HI");
                    }else{  
                        mAir_set_right_t_show.setText(String.format("%d",proData.mRightTemperature));
                    } 
            }
            else
            { 
                if (proData.mRightTemperature == 0) {
                    mAir_set_right_t_show.setText("Low");
                }
                else if (proData.mRightTemperature == 0x1f){
                    mAir_set_right_t_show.setText("HI");
                }else{ 
                float ltemp=0 ;
                if (proData.mRightTemperature>=0x01 && proData.mRightTemperature<=0x1D) {
                    ltemp= 18+(proData.mRightTemperature-1)*0.5f; 
                }else if(proData.mRightTemperature>=0x20 && proData.mRightTemperature<=0x23){
                     ltemp = 16+(proData.mRightTemperature-0x20)*0.5f; 

                }  
                mAir_set_right_t_show.setText(String.format("%.1f",ltemp));
            } 
        } 
        */
        //风速

         mAir_set_fan_view.setImageResource(getWindSrcId(proData.mWindSpeed));

        
        
//       if(proData.mUpWind==1)
//       {
//           mAir_set_wind_mode.setImageResource(R.drawable.raise_wind_up);
//      }else if (proData.mParallelWind==1)
//       {
//           mAir_set_wind_mode.setImageResource(R.drawable.raise_wind_horizontal);
//      }else  if(proData.mDownWind==1)
//       {
//           mAir_set_wind_mode.setImageResource(R.drawable.raise_wind_down);
//      } 
         UpdateDirection(proData.mUpWind << 2 | proData.mParallelWind << 1 | proData.mDownWind );
        //吹风模式
//      if (proData.mWindMode == 0x04) {
//            setImageBtViewBg(mAir_set_up_1_btn,R.drawable.air_btn_1_n);
//      }
//      else {
//            setImageBtViewBg(mAir_set_up_1_btn,R.drawable.air_btn_n);
//      }
//      if (proData.mWindMode == 0x02) {
//            setImageBtViewBg(mAir_set_up_2_btn,R.drawable.air_btn_1_n);
//      }
//      else {
//            setImageBtViewBg(mAir_set_up_2_btn,R.drawable.air_btn_n);
//      }
//      if (proData.mWindMode == 0x01) {
//            setImageBtViewBg(mAir_set_down_1_btn,R.drawable.air_btn_1_n);
//      }
//      else {
//            setImageBtViewBg(mAir_set_down_1_btn,R.drawable.air_btn_n);
//      }
//      if (proData.mWindMode == 0x03) {
//            setImageBtViewBg(mAir_set_down_2_btn,R.drawable.air_btn_1_n);
//      }
//      else {
//            setImageBtViewBg(mAir_set_down_2_btn,R.drawable.air_btn_n);
//      }
        //左座椅加热
        mAir_set_left_heat.setImageResource(getheatleftSrcId(proData.mLeftSeat));
        mAir_set_right_heat.setImageResource(getheatRightSrcId(proData.mRightSeat));
        //循环按钮
        if (proData.mCycle == 0) {
            mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_out);
        }
        else if (proData.mCycle == 1) {
            mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_in);
        }
        else if (proData.mCycle == 2) {
            mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_in_auto);
        }
//   if(proData.mUpWind==1)
//   {
//       mAir_set_wind_mode.setImageResource(R.drawable.raise_wind_up);
//  }else if (proData.mParallelWind==1)
//   {
//       mAir_set_wind_mode.setImageResource(R.drawable.raise_wind_horizontal);
//  }else  if(proData.mDownWind==1)
//   {
//       mAir_set_wind_mode.setImageResource(R.drawable.raise_wind_down);
//  } 
        //OFF按键 关闭风扇
//        Log.e("XYG", "proData.mWindSpeed is " + proData.mWindSpeed);
        if (proData.mWindSpeed == 0) {
            setImageBtViewBg(mAir_set_air_off_on,R.drawable.air_btn_n);
            setImageBtViewSrc(mAir_set_air_off_on, R.drawable.air_off);
        }
        else {
            setImageBtViewBg(mAir_set_air_off_on,R.drawable.air_btn_1_n);
            setImageBtViewSrc(mAir_set_air_off_on, R.drawable.air_on);
        }

        if (proData.mDual != 1) {
            setImageBtViewBg(mAir_set_dual,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_dual,R.drawable.air_btn_1_n);
        }

        if (proData.mION != 1) {
            setImageBtViewBg(mAir_set_ion,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_ion,R.drawable.air_btn_1_n);
        }
        
        if (proData.mAutoSmall != 1) {
            setImageBtViewBg(mAir_set_auto,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_auto,R.drawable.air_btn_1_n);
        }
        
        if (proData.mAC != 1) {
            setImageBtViewBg(mAir_set_ac,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_ac,R.drawable.air_btn_1_n);
        }
        
        if (proData.mACMax != 1) {
            setImageBtViewBg(mAir_set_ac_max,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_ac_max,R.drawable.air_btn_1_n);
        }
        
        if (proData.mMaxFront != 1) {
            setImageBtViewBg(mAir_set_fornt_heat,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_fornt_heat,R.drawable.air_btn_1_n);
        }

        if (proData.mRear != 1) {
            setImageBtViewBg(mAir_set_back_heat,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_back_heat,R.drawable.air_btn_1_n);
        }

    }
    
    private void UpdateDirection(int nShow){
        int nResID = 0;
        switch (nShow) {
        case 0:
            nResID = R.drawable.raise_wind_null;
            break;
        case 1:
            nResID = R.drawable.raise_wind_down;
            break;
        case 2:
            nResID = R.drawable.raise_wind_horizontal;
            break;
        case 3:
            nResID = R.drawable.raise_wind_horizontal_down;
            break;
        case 4:
            nResID = R.drawable.raise_wind_up;
            break;
        case 5:
            nResID = R.drawable.raise_wind_up_down;
            break;
        case 6:
            nResID = R.drawable.raise_wind_up_horizontal;
            break;
        case 7:
            nResID = R.drawable.raise_wind_up_all;
            break;
        case 0xf:
            nResID = R.drawable.raise_auto;
            break;
        default:
            break;
        }
         mAir_set_wind_mode.setImageResource(nResID);
        
    }
    
    //迈腾
    /*
    void updateUI_MT(){
        CanAirWindow proData = (CanbusProcessProxy.getInstance().getAirWindow());
        if(proData == null)
            return;
        if (proData.mOpen != 1) {
            setImageBtViewBg(mAir_set_air_off_on,R.drawable.air_btn_n);
            setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_n);
            setImageBtViewSrc(mAir_set_air_off_on, R.drawable.air_off);
        }
        else {
            setImageBtViewBg(mAir_set_air_off_on,R.drawable.air_btn_1_n);
            setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
            setImageBtViewSrc(mAir_set_air_off_on, R.drawable.air_on);
        }
        
        if (proData.mDual != 1) {
            setImageBtViewBg(mAir_set_dual,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_dual,R.drawable.air_btn_1_n);
        }
        
        if (proData.mRearLock != 1) {
            setImageBtViewBg(mAir_set_Rear,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_Rear,R.drawable.air_btn_1_n);
        }
        
        if (proData.mAC != 1) {
            setImageBtViewBg(mAir_set_ac,R.drawable.air_btn_n);
        }
        else {
            setImageBtViewBg(mAir_set_ac,R.drawable.air_btn_1_n);
        }
        
        if (proData.mCycle != 1) {
            setImageBtViewBg(mAir_set_ac_cycle,R.drawable.air_btn_n);
            setImageBtViewSrc(mAir_set_ac_cycle, R.drawable.raise_cycle_out);
        }
        else {
            setImageBtViewBg(mAir_set_ac_cycle,R.drawable.air_btn_1_n);
            setImageBtViewSrc(mAir_set_ac_cycle, R.drawable.raise_cycle_in);
        }

        if (proData.mAirOnProfile == 0) {
            //setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
            setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_low_1);
        }
        else if (proData.mAirOnProfile == 1){
            //setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
            setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_m_1);
        }
        else if (proData.mAirOnProfile == 2){
            //setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
            setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_s_1);
        }
        //温度
        if (proData.mLeftTemperature == 0) {
            mAir_set_left_t_show.setText("Low");
        }
        else if (proData.mLeftTemperature ==  0x1f){
            mAir_set_left_t_show.setText("HI");
        } else if (proData.mLeftTemperature > 0 && 0x1c >= proData.mLeftTemperature) {
            
            if(proData.mUnit == 1){
                int ltempInt = proData.mLeftTemperature + 59;
                mAir_set_left_t_show.setText(String.format("%d",ltempInt));
            }
            else {
                float ltemp = (proData.mLeftTemperature)*0.5f+15.5f;
                mAir_set_left_t_show.setText(String.format("%.1f",ltemp));
            }
            
        }
        
        if (proData.mRightTemperature == 0) {
            mAir_set_right_t_show.setText("Low");
        }
        else if (proData.mRightTemperature == 0x1f){
            mAir_set_right_t_show.setText("HI");
        } else if (proData.mRightTemperature > 0 && 0x1C >= proData.mRightTemperature) {
            if(proData.mUnit == 1){
                int rtempInt = proData.mRightTemperature + 59;
                mAir_set_right_t_show.setText(String.format("%d",rtempInt));
            }
            else {
                float rtemp = (proData.mRightTemperature)*0.5f+15.5f;
                mAir_set_right_t_show.setText(String.format("%.1f",rtemp));
            }
        }
        
        if (proData.mRearTemperature == 0) {
            mAir_set_rear_t_show.setText("Low");
        }
        else if (proData.mRearTemperature == 0x1f){
            mAir_set_rear_t_show.setText("HI");
        } else if (proData.mRearTemperature > 0 && 0x1C >= proData.mRearTemperature) {
            if(proData.mUnit == 1){
                int rtempInt = proData.mRearTemperature + 59;
                mAir_set_rear_t_show.setText(String.format("%d",rtempInt));
            }
            else {
                float rtemp = (proData.mRearTemperature)*0.5f+15.5f;
                mAir_set_rear_t_show.setText(String.format("%.1f",rtemp));
            }
        }
        else {
            mAir_set_rear_t_show.setText("--");
        }
        
        
        
        //风速
        if (mAir_set_fan_view_7 != null) {
            mAir_set_fan_view_7.setMax(7);
            mAir_set_fan_view_7.setProgress(proData.mWindSpeed);
        }
            

    
        //吹风模式
        if (proData.mUpWind == 0x01) {
              setImageBtViewBg(mAir_set_up_btn,R.drawable.air_btn_1_n);
        }
        else {
              setImageBtViewBg(mAir_set_up_btn,R.drawable.air_btn_n);
        }
        if (proData.mParallelWind == 0x01) {
              setImageBtViewBg(mAir_set_horizontal_btn,R.drawable.air_btn_1_n);
        }
        else {
              setImageBtViewBg(mAir_set_horizontal_btn,R.drawable.air_btn_n);
        }
        if (proData.mDownWind == 0x01) {
              setImageBtViewBg(mAir_set_down_btn,R.drawable.air_btn_1_n);
        }
        else {
              setImageBtViewBg(mAir_set_down_btn,R.drawable.air_btn_n);
        }
        
    }*/
    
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
    Handler handler = new Handler() {  
        public void handleMessage(Message msg) {  
        switch (msg.what) {
        case 1:{
            //initView();

                updateUI();
            
        }
        break;
        default:
            break;
        }
         super.handleMessage(msg);  
       }
    };
   

    void setImageBtViewSrc(View v,int id){
        
        ((ImageButton)v).setImageResource(id);
    }
    
    void setImageBtViewBg(View v,int id){
        
        ((ImageButton)v).setBackgroundResource(id);
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
     
        if(proData == null)
            return false;
        int key = v.getId();
        switch (key) {
        case R.id.air_set_left_t_add://左驾驶室温度加
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2]= (byte) 0x0D;
                  dataAir[3]=(byte) 0x01;
                  setImageBtViewSrc(v,R.drawable.air_t_add_p);
                  sendAirData();
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2]= (byte) 0x0D;
                  dataAir[3]=(byte) 0x00;
                  setImageBtViewSrc(v,R.drawable.air_t_add_n);
                  sendAirData();
              }
            break;
        case R.id.air_set_left_t_dec://左驾驶室温度减
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2]= (byte) 0x0E;
                  dataAir[3]=(byte) 0x01;
                  setImageBtViewSrc(v,R.drawable.air_t_dec_p);
                  sendAirData();
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2]= (byte) 0x0E;
                  dataAir[3]=(byte) 0x00;
                  setImageBtViewSrc(v,R.drawable.air_t_dec_n);
                  sendAirData();
              }
            break;
        case R.id.air_set_fan_dec:
        case R.id.air_set_fan_dec_7://风速+
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x0C;
                  dataAir[3]=(byte) 0x01;
                  sendAirData();
                  setImageBtViewSrc(v,R.drawable.air_fan_dec_p);
                  
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2] = (byte) 0x0C;
                  dataAir[3]=(byte) 0x00;
                  sendAirData();
                  setImageBtViewSrc(v,R.drawable.air_fan_dec_n);
                
              }
            break;
        case R.id.air_set_fan_add://风速-
        case R.id.air_set_fan_add_7:
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x0B;
                  dataAir[3]=(byte) 0x01;
                  setImageBtViewSrc(v,R.drawable.air_fan_add_p);
                  sendAirData();
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2] = (byte) 0x0B;
                  dataAir[3]=(byte) 0x00;
                  setImageBtViewSrc(v,R.drawable.air_fan_add_n);
                  sendAirData();
              }
            break;
        case R.id.air_set_left_heat://主驾驶座椅加热
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  sendSeatData(0x16,0x02);
                  setImageBtViewBg(v,R.drawable.ait_btn_small_p); 
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  sendSeatData(0x16,0x01);
                  setImageBtViewBg(v,R.drawable.ait_btn_small_n); 
              }
            break;
        case R.id.air_set_cycle_btn://内外循环
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x15;
                  dataAir[3]=(byte) 0x01;
                  setImageBtViewBg(v,R.drawable.ait_btn_small_p);
                  sendAirData(); 
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2] = (byte) 0x15;
                  dataAir[3]=(byte) 0x00;
                  setImageBtViewBg(v,R.drawable.ait_btn_small_n);
                  sendAirData(); 
              }
            
            break;
        case R.id.air_set_wind_mode://吹风模式
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x11;
                  dataAir[3]=(byte) 0x01;
                  setImageBtViewBg(v,R.drawable.ait_btn_small_p);
                  sendAirData(); 
              }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                dataAir[2] = (byte) 0x11;
                dataAir[3]=(byte) 0x00;
              setImageBtViewBg(v,R.drawable.ait_btn_small_n);
              sendAirData(); 
            }
          
            break;
        case R.id.air_set_right_heat://副驾驶座椅加热
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  sendSeatData(0x17,0x02);
                  setImageBtViewBg(v,R.drawable.ait_btn_small_p); 
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  sendSeatData(0x17,0x01);
                  setImageBtViewBg(v,R.drawable.ait_btn_small_n); 
              }
            break;
        case R.id.air_set_right_t_add://右座椅温度+
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                dataAir[2]= (byte) 0x0F;
                dataAir[3]=(byte) 0x01;
                setImageBtViewSrc(v,R.drawable.air_t_add_p);
                sendAirData();
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                dataAir[2]= (byte) 0x0F;
                dataAir[3]=(byte) 0x00;
                setImageBtViewSrc(v,R.drawable.air_t_add_n);
                sendAirData();
            }
            break;
        case R.id.air_set_right_t_dec://右座椅温度-
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                dataAir[2]= (byte) 0x10;
                dataAir[3]=(byte) 0x01;
                setImageBtViewSrc(v,R.drawable.air_t_dec_p);
                sendAirData();
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                dataAir[2]= (byte) 0x10;
                dataAir[3]=(byte) 0x00;
                setImageBtViewSrc(v,R.drawable.air_t_dec_n);
                sendAirData();
            }
            break;
        case R.id.air_set_air_off_on://空调控制OFF按键
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x00;
                  dataAir[3]=(byte) 0x01;
                  sendAirData();
                  if (proData.mWindSpeed == 0) {
                      setImageBtViewBg(v,R.drawable.air_btn_p);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_p);
                  }
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2] = (byte) 0x00;
                  dataAir[3]=(byte) 0x00;
                  sendAirData();
                  if (proData.mWindSpeed == 0) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
              }
            break;
        case R.id.air_set_dual:
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                      dataAir[2] = (byte) 0x03;
                      dataAir[3]=(byte) 0x01;
                      sendAirData();
                  if (proData.mDual != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_p);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_p);
                  }
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                      dataAir[2] = (byte) 0x03;
                      dataAir[3]=(byte) 0x00;
                      sendAirData();
                  if (proData.mDual != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
              }
            break;
            case R.id.air_set_ion:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    dataAir[2] = (byte) 0x1E;
                    dataAir[3]=(byte) 0x01;
                    sendAirData();
                    if (proData.mION != 0x01) {
                        setImageBtViewBg(v,R.drawable.air_btn_p);
                    }
                    else {
                        setImageBtViewBg(v,R.drawable.air_btn_1_p);
                    }
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    dataAir[2] = (byte) 0x1E;
                    dataAir[3]=(byte) 0x00;
                    sendAirData();
                    if (proData.mION != 0x01) {
                        setImageBtViewBg(v,R.drawable.air_btn_n);
                    }
                    else {
                        setImageBtViewBg(v,R.drawable.air_btn_1_n);
                    }
                }
                break;
        case R.id.air_set_auto:
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x02;
                  dataAir[3]=(byte) 0x01;
                  sendAirData();
                  if (proData.mAutoBig != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_p);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_p);
                  }
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2] = (byte) 0x02;
                  dataAir[3]=(byte) 0x00; 
                  sendAirData();
                  if (proData.mAutoBig != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
              }
            break;
        case R.id.air_set_ac:
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x01;
                  dataAir[3]=(byte) 0x01;  
                  sendAirData();
                  if (proData.mAC != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_p);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_p);
                  }
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                      dataAir[2] = (byte) 0x01;
                      dataAir[3]=(byte) 0x00;   
                      sendAirData();
                  if (proData.mAC != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
              }
            break;
        case R.id.air_set_ac_max://弃用
            /*
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  mProtocol.SendData(CanDataBaseDecorder.canBusAir_Set, 0x14, 1);
                  if (proData.mACMax != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_p);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_p);
                  }
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  mProtocol.SendData(CanDataBaseDecorder.canBusAir_Set, 0x14, 0);
                  if (proData.mACMax != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
              }
              */
            break; 
        case R.id.air_set_fornt_heat://前除霜
              if (event.getAction() == MotionEvent.ACTION_DOWN) { 
                      dataAir[2] = (byte) 0x06;
                      dataAir[3]=(byte) 0x01;  
                      sendAirData();
                  if (proData.mMaxFront != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_p);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_p);
                  }
              }
              if (event.getAction() == MotionEvent.ACTION_UP) { 
                      dataAir[2] = (byte) 0x06;
                      dataAir[3]=(byte) 0x00;  
                      sendAirData();
                  if (proData.mMaxFront != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
              }
            break;
        case R.id.air_set_back_heat:
              if (event.getAction() == MotionEvent.ACTION_DOWN) {
                  dataAir[2] = (byte) 0x17;
                  dataAir[3]=(byte) 0x01;
                  sendAirData();
                  if (proData.mRear != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_p);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_p);
                  }
              }
              if (event.getAction() == MotionEvent.ACTION_UP) {
                  dataAir[2] = (byte) 0x17;
                  dataAir[3]=(byte) 0x00;
                  sendAirData();
                  if (proData.mRear != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
              }
            break;
        case R.id.air_set_up_btn://弃用
            /*
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    setImageBtViewBg(v,R.drawable.air_btn_p);
             }else if (event.getAction() == MotionEvent.ACTION_UP) {
                  if (proData.mUpWind != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
            }
            */
            break;
        case R.id.air_set_horizontal_btn://弃用
            /*
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                setImageBtViewBg(v,R.drawable.air_btn_p);
            }else if (event.getAction() == MotionEvent.ACTION_UP) {
                if (proData.mParallelWind != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                }
                else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                }
            }
            */
            break;
        case R.id.air_set_down_btn://弃用
            /*
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                setImageBtViewBg(v,R.drawable.air_btn_p);
            
            }else if (event.getAction() == MotionEvent.ACTION_UP) {
            
                if (proData.mDownWind != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                }
                else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                }
            }
            */
            break;
        case R.id.air_set_air_off_on2:/*弃用
             if (event.getAction() == MotionEvent.ACTION_DOWN) {
                 setImageBtViewBg(v,R.drawable.air_btn_p);  
             }else if (event.getAction() == MotionEvent.ACTION_UP) {
                  if (proData.mOpen != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                      
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
            }
            */
            break;
        case R.id.air_set_dual2://弃用
            /*
             if (event.getAction() == MotionEvent.ACTION_DOWN) {
                 setImageBtViewBg(v,R.drawable.air_btn_p);  
             }else if (event.getAction() == MotionEvent.ACTION_UP) {
                  if (proData.mDual != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
            }
            */
            break;
        case R.id.air_set_Rear2:/*
             if (event.getAction() == MotionEvent.ACTION_DOWN) {
                 setImageBtViewBg(v,R.drawable.air_btn_p);  
             }else if (event.getAction() == MotionEvent.ACTION_UP) {
                  if (proData.mRearLock != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
            }*/
            break;
        case R.id.air_set_ac2:
            /*
             if (event.getAction() == MotionEvent.ACTION_DOWN) {
                 setImageBtViewBg(v,R.drawable.air_btn_p);  
             }else if (event.getAction() == MotionEvent.ACTION_UP) {
                  if (proData.mAC != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
            }
            */
            break;
        case R.id.air_set_ac_cycle2:
            /*
             if (event.getAction() == MotionEvent.ACTION_DOWN) {
                 setImageBtViewBg(v,R.drawable.air_btn_p);  
             }else if (event.getAction() == MotionEvent.ACTION_UP) {
                  if (proData.mCycle != 0x01) {
                      setImageBtViewBg(v,R.drawable.air_btn_n);
                  }
                  else {
                      setImageBtViewBg(v,R.drawable.air_btn_1_n);
                  }
            }
            */
            break;
        case R.id.air_set_fen_level2:
            /*
             if (event.getAction() == MotionEvent.ACTION_DOWN) {
                 setImageBtViewBg(v,R.drawable.air_btn_p);  
             }else if (event.getAction() == MotionEvent.ACTION_UP) {
                 if (proData.mOpen != 1) {
                     setImageBtViewBg(v,R.drawable.air_btn_n);
                }
                 else {
                     setImageBtViewBg(v,R.drawable.air_btn_1_n);
                }
                
            }
            */
            break;
        default:
            break;
        }
        
        
        return false;
    }
    
    private byte dataAir[]=new byte[4]; 
    
    private void sendAirData()
    {
        dataAir[0]=(byte) 0xA8;
        dataAir[1]=0x02;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(dataAir, dataAir.length);
    }
    
    private void sendSeatData(int subType,int status)
    {
        dataAir[0]=(byte) 0x83;
        dataAir[1]=0x02;
        dataAir[2]=(byte) subType;
        dataAir[3]=(byte) status;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(dataAir, dataAir.length);
    }
    
    @Override
    public void onClick(View arg0) {
        // TODO Auto-generated method stub
       
    }
    
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.gs4_18_air_set;
	}
	
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		mProtocol=CanApp.GetInstance().getCanService().getBaseDecorder();
	}
	
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanAirType == type) {
			handler.sendEmptyMessage(1);
		}
	}
	
	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (mProtocol != null) {
			mProtocol.fragmentHidden(AirSetFragmentGS4_18.class.getName(),hidden);
		}
		CanAirWindow proData = CanApp.GetInstance().getAirWindow();
		if (!hidden) {
			if (proData != null) {
				proData.mCanShowAirWindow = false;
				proData.HideMsg();
				updateUI();
			}
		} else {
			if (proData != null) {
				proData.mCanShowAirWindow = true;
				
			}
		}
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub

        mAir_set_left_t_add = (ImageButton) findViewById(R.id.air_set_left_t_add);
        if (mAir_set_left_t_add != null) {
            mAir_set_left_t_add.setOnTouchListener(this);
        }
        mAir_set_left_t_show =  (TextView) findViewById(R.id.air_set_left_t_show);
        if (mAir_set_left_t_show != null) {
            mAir_set_left_t_show.setText("20");
        }
        mAir_set_left_t_dec = (ImageButton) findViewById(R.id.air_set_left_t_dec);
        if (mAir_set_left_t_dec != null) {
            mAir_set_left_t_dec.setOnTouchListener(this);
        }
         mAir_set_fan_dec = (ImageButton) findViewById(R.id.air_set_fan_dec);
        if (mAir_set_fan_dec != null) {
            mAir_set_fan_dec.setOnTouchListener(this);
        }
        mAir_set_fan_view = (ImageView) findViewById(R.id.air_set_fan_view);
        
        
        
        mAir_set_fan_add = (ImageButton) findViewById(R.id.air_set_fan_add);
        if (mAir_set_fan_add != null) {
            mAir_set_fan_add.setOnTouchListener(this);
        }
        
        mAir_set_fan_add_7 = (ImageButton) findViewById(R.id.air_set_fan_add_7);
        if (mAir_set_fan_add_7 != null) {
            mAir_set_fan_add_7.setOnTouchListener(this);
        }
        mAir_set_fan_dec_7 = (ImageButton) findViewById(R.id.air_set_fan_dec_7);
        if (mAir_set_fan_dec_7 != null) {
            mAir_set_fan_dec_7.setOnTouchListener(this);
        }
        mAir_set_fan_view_7 =  (ProgressBar) findViewById(R.id.air_set_progressBar_7);
        
        mFan_7 = findViewById(R.id.air_set_fun_layout_7);
        mFan_8 = findViewById(R.id.air_set_fun_layout_8);
 
        
        mAir_set_left_heat = (ImageButton) findViewById(R.id.air_set_left_heat);
        if (mAir_set_left_heat != null) {
            mAir_set_left_heat.setOnTouchListener(this);
            
            //mAir_set_left_heat.getBackground().setAlpha(0);
        }
        mAir_set_cycle_btn = (ImageButton) findViewById(R.id.air_set_cycle_btn);
        
        if (mAir_set_cycle_btn != null) {
            mAir_set_cycle_btn.setOnTouchListener(this);
            //mAir_set_cycle_btn.getBackground().setAlpha(0);
        }
        mAir_set_wind_mode = (ImageButton) findViewById(R.id.air_set_wind_mode);
         
        if (mAir_set_wind_mode != null) {
            mAir_set_wind_mode.setOnTouchListener(this); 
        }
        mAir_set_right_heat = (ImageButton) findViewById(R.id.air_set_right_heat);
        if (mAir_set_right_heat != null) {
            mAir_set_right_heat.setOnTouchListener(this);
            //mAir_set_right_heat.getBackground().setAlpha(0);
        }
        mAir_set_up_1_btn = (ImageButton) findViewById(R.id.air_set_up_1_btn);
        if (mAir_set_up_1_btn != null) {
            mAir_set_up_1_btn.setOnTouchListener(this);
        }
        mAir_set_up_2_btn = (ImageButton) findViewById(R.id.air_set_up_2_btn);
        if (mAir_set_up_2_btn != null) {
            mAir_set_up_2_btn.setOnTouchListener(this);
        }
        mAir_set_down_1_btn = (ImageButton) findViewById(R.id.air_set_down_1_btn);
        if (mAir_set_down_1_btn != null) {
            mAir_set_down_1_btn.setOnTouchListener(this);
        }
        mAir_set_down_2_btn = (ImageButton) findViewById(R.id.air_set_down_2_btn);
        if (mAir_set_down_2_btn != null) {
            mAir_set_down_2_btn.setOnTouchListener(this);
        }
        mAir_set_right_t_add = (ImageButton) findViewById(R.id.air_set_right_t_add);
        if (mAir_set_right_t_add != null) {
            mAir_set_right_t_add.setOnTouchListener(this);
        }
        
        mAir_set_right_t_show = (TextView) findViewById(R.id.air_set_right_t_show);
        
        
        mAir_set_right_t_dec = (ImageButton) findViewById(R.id.air_set_right_t_dec);
        if (mAir_set_right_t_dec != null) {
            mAir_set_right_t_dec.setOnTouchListener(this);
        }
        mAir_set_air_off_on = (ImageButton) findViewById(R.id.air_set_air_off_on);
        if (mAir_set_air_off_on != null) {
            mAir_set_air_off_on.setOnTouchListener(this);
        }
        mAir_set_dual = (ImageButton) findViewById(R.id.air_set_dual);
        if (mAir_set_dual != null) {
            mAir_set_dual.setOnTouchListener(this);
        }
        mAir_set_ion = (ImageButton) findViewById(R.id.air_set_ion);
        if (mAir_set_ion != null) {
            mAir_set_ion.setOnTouchListener(this);
        }
        mAir_set_auto = (ImageButton) findViewById(R.id.air_set_auto);
        if (mAir_set_auto != null) {
            mAir_set_auto.setOnTouchListener(this);
        }
        mAir_set_ac = (ImageButton) findViewById(R.id.air_set_ac);
        if (mAir_set_ac != null) {
            mAir_set_ac.setOnTouchListener(this);
        }
        mAir_set_ac_max = (ImageButton) findViewById(R.id.air_set_ac_max);
        if (mAir_set_ac_max != null) {
            mAir_set_ac_max.setOnTouchListener(this);
        }
        mAir_set_fornt_heat = (ImageButton) findViewById(R.id.air_set_fornt_heat);
        if (mAir_set_fornt_heat != null) {
            mAir_set_fornt_heat.setOnTouchListener(this);
        }
        mAir_set_back_heat = (ImageButton) findViewById(R.id.air_set_back_heat);
        if (mAir_set_back_heat != null) {
            mAir_set_back_heat.setOnTouchListener(this);
        }
    
	}
}

