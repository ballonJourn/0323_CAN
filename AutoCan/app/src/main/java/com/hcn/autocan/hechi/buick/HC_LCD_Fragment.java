package com.hcn.autocan.hechi.buick;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hechi.buick.views.LcdView;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2020/5/8
 * Description:
 */
public class HC_LCD_Fragment extends BaseFragment {

    HCBuickCanData mCanbusData;
    LcdView lcdLarge;
    LcdView lcdSmall;
    TextView tvFM, tvAM, tvCD, tvMP3, tvAS, tvRDS, tvTP, tvMusic, tvRDM, tvBT, tvFAV;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.layout_hc_lcd;
    }

    @Override
    protected void initView() {
        mCanbusData = (HCBuickCanData) CanApp.GetInstance().getCanService()
                    .getBaseDecorder().getCanbusData();

        lcdLarge = findViewById(R.id.lcd_large);
        lcdSmall = findViewById(R.id.lcd_small);
        tvFM = findViewById(R.id.iconFM);
        tvAM = findViewById(R.id.iconAM);
        tvCD = findViewById(R.id.iconCD);
        tvMP3 = findViewById(R.id.iconMP3);
        tvAS = findViewById(R.id.iconAS);
        tvRDS = findViewById(R.id.iconRDS);
        tvTP = findViewById(R.id.iconTP);
//        tvMusic = findViewById(R.id.iconMusic);
        tvRDM = findViewById(R.id.iconRDM);
        tvBT = findViewById(R.id.iconBT);
        tvFAV = findViewById(R.id.iconFAV);
        //初次打开Fragment如果LCD已经有数据缓存直接显示
        initUI();
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanSetUIType2){
            upDateUI(canID);
        }
    }

    private void upDateUI(int signal){
        if(mCanbusData == null){
            initView();
        }

        if(signal == 1 && mCanbusData.screenMode==1){
            updateLargeScreen();
        }else if(signal == 2 && mCanbusData.screenMode==0) {
            updateSmallScreen();
        }else if(signal == 3){
            updateIcon();
            initUI();
        }
    }

    private void initUI(){
        if(mCanbusData.screenMode==1){
            updateLargeScreen();
        }else if(mCanbusData.screenMode==0){
            updateSmallScreen();
        }
    }

    private void updateLargeScreen(){
        lcdLarge.setPointArray(mCanbusData.largeLCD);
        lcdLarge.setPointPx(3);
        lcdLarge.updateLCD();
    }

    private void updateSmallScreen(){
        lcdLarge.setPointArray(mCanbusData.smallLCD);
        lcdLarge.setPointPx(5);
        lcdLarge.updateLCD();
    }

    private void updateIcon(){
        if(mCanbusData.iconFM == 1){
            tvFM.setVisibility(View.VISIBLE);
        }else{
            tvFM.setVisibility(View.GONE);
        }
        if(mCanbusData.iconAM == 1){
            tvAM.setVisibility(View.VISIBLE);
        }else{
            tvAM.setVisibility(View.GONE);
        }
        if(mCanbusData.iconCD == 1){
            tvCD.setVisibility(View.VISIBLE);
        }else{
            tvCD.setVisibility(View.GONE);
        }
        if(mCanbusData.iconMP3 == 1){
            tvMP3.setVisibility(View.VISIBLE);
        }else{
            tvMP3.setVisibility(View.GONE);
        }
        if(mCanbusData.iconAS == 0){
            tvAS.setVisibility(View.GONE);
        }else if(mCanbusData.iconAS == 1){
            tvAS.setText("AS1");
            tvAS.setVisibility(View.VISIBLE);
        }else if(mCanbusData.iconAS == 2){
            tvAS.setText("AS2");
            tvAS.setVisibility(View.VISIBLE);
        }
        if(mCanbusData.iconRDS == 1){
            tvRDS.setVisibility(View.VISIBLE);
        }else{
            tvRDS.setVisibility(View.GONE);
        }
        if(mCanbusData.iconTP == 1){
            tvTP.setVisibility(View.VISIBLE);
        }else{
            tvTP.setVisibility(View.GONE);
        }
//        if(mCanbusData.iconVolume == 0){
//            tvMusic.setText("Mute");
//            if(mCanbusData.screenMode == 0) {
//                tvMusic.setVisibility(View.VISIBLE);
//            }else{
//                tvMusic.setVisibility(View.GONE);
//            }
//        }else{
//            tvMusic.setText("Vol:"+mCanbusData.iconVolume);
//            tvMusic.setVisibility(View.VISIBLE);
//        }
        if(mCanbusData.iconRDM == 1){
            tvRDM.setVisibility(View.VISIBLE);
        }else{
            tvRDM.setVisibility(View.GONE);
        }
        if(mCanbusData.iconBT == 1){
            tvBT.setVisibility(View.VISIBLE);
        }else{
            tvBT.setVisibility(View.GONE);
        }
        if(mCanbusData.iconFAV == 0){
            tvFAV.setVisibility(View.GONE);
        }else{
            tvFAV.setText("FAV"+mCanbusData.iconFAV);
            tvFAV.setVisibility(View.VISIBLE);
        }
    }
}
