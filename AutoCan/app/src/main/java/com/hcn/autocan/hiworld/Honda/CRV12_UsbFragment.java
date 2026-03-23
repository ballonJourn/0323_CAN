package com.hcn.autocan.hiworld.Honda;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class CRV12_UsbFragment extends BaseFragment implements OnClickListener{

    private TextView tv_curSource = null;
    private TextView tv_MDI = null;
    private TextView tv_curNumTotalNum = null;
    private TextView tv_curTime = null;
    private TextView tv_progress = null;
    private TextView tv_mediaState = null;
    
    private ProgressBar progressBar = null;
    
    Button btnPlay = null;
    Button btnPause = null;
    Button btnPre = null;
    Button btnNext = null;

    CanbusData_12CRV mCanbusData = null;
    Handler mHandler = null;
    
    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        //mICBMManager.request(AppMode.AUX);//LBW
    }
    @Override
    public void onPause() {
        // TODO Auto-generated method stub
        super.onPause();
        //mICBMManager.release(AppMode.AUX);//LBW
    }
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.crv12_usb_fragment;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        tv_curSource = findViewById(R.id.CurrentSource);
        tv_curNumTotalNum = findViewById(R.id.CurNumTotalNum);
        tv_mediaState = findViewById(R.id.MediaState);
        tv_curTime = findViewById(R.id.UsbCurrTime);
        tv_progress = findViewById(R.id.ProgressPeercent);
        tv_MDI = findViewById(R.id.MDI_State);
        
        btnPlay = findViewById(R.id.UsbPlayBtn);
        btnPause = findViewById(R.id.UsbPauseBtn);
        btnPre = findViewById(R.id.UsbFFBtn);
        btnNext = findViewById(R.id.UsbFRBtn);
        
        if(btnPause != null && btnPlay != null && btnPre != null && btnNext != null){
            btnPause.setOnClickListener(this);
            btnPlay.setOnClickListener(this);
            btnPre.setOnClickListener(this);
            btnNext.setOnClickListener(this);
        }
        
        progressBar = findViewById(R.id.UsbProgressBar);
        
        
    }

    @Override
    protected void initData(Bundle arguments) {
        
        mHandler = new Handler();
        
        mCanbusData = (CanbusData_12CRV) mActivity.getCanService().getBaseDecorder().getCanbusData();
        
        updateState();
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type==CanBaseData.CanSetUIType1){
            updateState();
        }
    }

    private void updateState(){
        if(tv_curSource != null){
            if(mCanbusData.media_CurSource == 0x0E){
                tv_curSource.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.media_cur_source)+"Ipod");
            }else if(mCanbusData.media_CurSource == 0x0D){
                tv_curSource.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.media_cur_source)+"USB");
            }else{
                tv_curSource.setText("");
            }
        }
        
        if(tv_curNumTotalNum != null){
            tv_curNumTotalNum.setText(mCanbusData.media_CurPalyNum + "/" + mCanbusData.media_TotalPlayNum);
        }
        
         if(tv_mediaState != null ){
             String str = "";
             switch(mCanbusData.media_State&0xff){
                 case 0x01:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_pause);
                     break;
                 case 0x02:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_play);
                     break;
                 case 0x03:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_ff);
//                     delayResetState();
                     break;
                 case 0x06:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_stop);
                     break;
                 case 0x09:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_fr);
//                     delayResetState();
                     break;
                 case 0x0C:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_eject);
                     break;
                 case 0x0D:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_loading);
                     break;
                 case 0xFF:
                     str = CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_invalid);
                     break;
                 default:
                         break;
                     
             }
             if(mCanbusData.media_State != 0x00)
                 tv_mediaState.setText(str);
         }
         
          if(tv_curTime!= null){
              tv_curTime.setText(mCanbusData.media_CurMinute+":"+mCanbusData.media_CurSecond);
          }
           
          if(tv_progress != null && progressBar != null){
              if(mCanbusData.media_Progress >=0 && mCanbusData.media_Progress <= 100){
                  tv_progress.setText(mCanbusData.media_Progress+"%");
                  progressBar.setProgress(mCanbusData.media_Progress);
              }
              
          }
          
          if(tv_MDI != null){
              if(mCanbusData.media_MDI == 1)
                  tv_MDI.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_support));
              else 
                  tv_MDI.setText(CanApp.GetInstance().getApplicationContext().getString(R.string.media_mdi_unsupport));
          }
          

    }
    
    @Override
    public void onClick(View btn) {
        // TODO Auto-generated method stub
        byte[] data = new byte[4];
        data[0] = 0x02;
        data[1] = (byte) 0xAC;
        switch(btn.getId()){
            case R.id.UsbPlayBtn:
                data[2] = 0x01;
                data[3] = 0x00;
                break;
            case R.id.UsbPauseBtn:
                data[2] = 0x02;
                data[3] = 0x00;
                break;
            case R.id.UsbFFBtn:
                data[2] = 0x07;
                data[3] = 0x00;
                break;
            case R.id.UsbFRBtn:
                data[2] = 0x07;
                data[3] = 0x01;
                break;
        }
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        
    }
    
    
    
}
