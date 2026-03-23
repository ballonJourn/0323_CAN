package com.hcn.autocan.hiworld.Honda;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ToggleButton;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class OdysseyInfoFragment extends BaseFragment{

    CanbusData_Odyssey mCanbusData_Odyssey = null;
    
    LayoutInflater mLayoutInflater = null;
    
    FrameLayout  odyssey1  = null;
    TextView        odyssey2   = null;
    TextView        odyssey3   = null;
    TextView        odyssey4   = null;
    TextView        odyssey5   = null;
    TextView        odyssey6   = null;
    FrameLayout  odyssey7  = null;
    TextView        odyssey8   = null;
    TextView        odyssey9   = null;
    TextView        odyssey10   = null;
    
    TextView        odyssey11   = null;
    TextView        odyssey12   = null;
    TextView        odyssey13   = null;
    TextView        odyssey14   = null;
    TextView        odyssey15   = null;
    TextView        odyssey16   = null;
    
    FrameLayout  odyssey17_u  = null;
    FrameLayout  odyssey17_m  = null;
    FrameLayout  odyssey17_d  = null;
    
    FrameLayout  odyssey18  = null;
    
    FrameLayout  odyssey19  = null;
    FrameLayout  odyssey20  = null;
    FrameLayout  odyssey21  = null;
    FrameLayout  odyssey22  = null;
    FrameLayout  odyssey23  = null;
    
    FrameLayout  odyssey24  = null;
    FrameLayout  odyssey25  = null;
    FrameLayout  odyssey26  = null;
    FrameLayout  odyssey27  = null;
    FrameLayout  odyssey28  = null;
    FrameLayout  odyssey29  = null;
    
    
    ImageView[] image19 = null;
    ImageView[] image20 = null;
    ImageView[] image21 = null;
    ImageView[] image22 = null;
    ImageView[] image23 = null;
    ImageView[] image24 = null;//st ch
    ImageView[] image25 = null;
    ImageView[] image26 = null;
    ImageView[] image27 = null;
    ImageView[] image28 = null;
    ImageView[] image29 = null;
    
    ToggleButton mAudioSwitch = null;
    int toggle = 1;
    
    int[] imageId = {
            R.drawable.odyssey_25_a,//0
            R.drawable.odyssey_25_b,//1
            R.drawable.odyssey_25_c,//2
            R.drawable.odyssey_25_d,//3
            R.drawable.odyssey_25_e,//4
            R.drawable.odyssey_25_f,//5
            R.drawable.odyssey_25_g,//6
            R.drawable.odyssey_25_h,//7
            R.drawable.odyssey_25_i,//8
            R.drawable.odyssey_25_j,//9
            R.drawable.odyssey_25_k,//10
            R.drawable.odyssey_25_l,//11
            R.drawable.odyssey_25_m,//12
            R.drawable.odyssey_25_n,//13
            R.drawable.odyssey_25_o,//14
            R.drawable.odyssey_25_p,//15
            R.drawable.odyssey_25_q,//16
            R.drawable.odyssey_25_r,//17
            R.drawable.odyssey_25_s,//18
    };
    
    int[] imageId_24 = {
            R.drawable.odyssey_24_st,//0
            R.drawable.odyssey_24_up,//1
            R.drawable.odyssey_24_down,//2
            R.drawable.odyssey_24_ch,//3
    };
    
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.odyssey_layout;
    }

    @Override
    protected void initView() {
        odyssey1 = findViewById(R.id.odyssey_1);
        odyssey2 = findViewById(R.id.odyssey_2);
        odyssey3 = findViewById(R.id.odyssey_3);
        odyssey4 = findViewById(R.id.odyssey_4);
        odyssey5 = findViewById(R.id.odyssey_5);
        odyssey6 = findViewById(R.id.odyssey_6);
        odyssey7 = findViewById(R.id.odyssey_7);
        odyssey8 = findViewById(R.id.odyssey_8);
        odyssey9 = findViewById(R.id.odyssey_9);
        odyssey10 = findViewById(R.id.odyssey_10);
        odyssey11 = findViewById(R.id.odyssey_11);
        odyssey12 = findViewById(R.id.odyssey_12);
        odyssey13 = findViewById(R.id.odyssey_13);
        odyssey14 = findViewById(R.id.odyssey_14);
        odyssey15 = findViewById(R.id.odyssey_15);
        odyssey16 = findViewById(R.id.odyssey_16);
        //17 special
        odyssey17_u = findViewById(R.id.odyssey_17_u);
        odyssey17_m = findViewById(R.id.odyssey_17_m);
        odyssey17_d = findViewById(R.id.odyssey_17_d);
        
        odyssey18 = findViewById(R.id.odyssey_18);
        
        
        mLayoutInflater = LayoutInflater.from(getActivity());
        //19
        odyssey19 = findViewById(R.id.odyssey_19);
        image19 = new ImageView[19];
        odyssey19.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init19Items(layoutItem,i);
                odyssey19.addView(layoutItem);
            }
        //20
        odyssey20 = findViewById(R.id.odyssey_20);
        image20 = new ImageView[19];
        odyssey20.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init20Items(layoutItem,i);
                odyssey20.addView(layoutItem);
            }
        //21
        odyssey21 = findViewById(R.id.odyssey_21);
        image21 = new ImageView[19];
        odyssey21.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init21Items(layoutItem,i);
                odyssey21.addView(layoutItem);
            }
      //22
        odyssey22 = findViewById(R.id.odyssey_22);
        image22 = new ImageView[19];
        odyssey22.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init22Items(layoutItem,i);
                odyssey22.addView(layoutItem);
            }
      //23
        odyssey23 = findViewById(R.id.odyssey_23);
        image23 = new ImageView[19];
        odyssey23.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init23Items(layoutItem,i);
                odyssey23.addView(layoutItem);
            }
      //24
        odyssey24 = findViewById(R.id.odyssey_24);
        image24 = new ImageView[4];
        odyssey24.removeAllViews();
        for(int i=0;i<4;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init24Items(layoutItem,i);
                odyssey24.addView(layoutItem);
            }
      //25
        odyssey25 = findViewById(R.id.odyssey_25);
        image25 = new ImageView[19];
        odyssey25.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init25Items(layoutItem,i);
                odyssey25.addView(layoutItem);
            }
      //26
        odyssey26 = findViewById(R.id.odyssey_26);
        image26 = new ImageView[19];
        odyssey26.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init26Items(layoutItem,i);
                odyssey26.addView(layoutItem);
            }
      //27
        odyssey27 = findViewById(R.id.odyssey_27);
        image27 = new ImageView[19];
        odyssey27.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init27Items(layoutItem,i);
                odyssey27.addView(layoutItem);
            }
      //28
        odyssey28 = findViewById(R.id.odyssey_28);
        image28 = new ImageView[19];
        odyssey28.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init28Items(layoutItem,i);
                odyssey28.addView(layoutItem);
            }
      //29
        odyssey29 = findViewById(R.id.odyssey_29);
        image29 = new ImageView[19];
        odyssey29.removeAllViews();
        for(int i=0;i<19;i++){
                FrameLayout layoutItem =   (FrameLayout)mLayoutInflater.inflate(R.layout.odyssey_item,null);
                init29Items(layoutItem,i);
                odyssey29.addView(layoutItem);
            }
        
        mAudioSwitch = findViewById(R.id.odyssey_switch);
        mAudioSwitch.setOnClickListener(new ToggleButton.OnClickListener() {
            
            @Override
            public void onClick(View arg0) {
                if(toggle == 1){//原本是关闭，现在打开
                    byte[] data = new byte[4];
                    data[0] = 0x02;
                    data[1] = (byte) 0xBE;
                    data[2] = (byte) 0x01;
                    data[3] = (byte) 0x01;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                    data = null;
                    toggle ++;
                }else{
                    byte[] data = new byte[4];
                    data[0] = 0x02;
                    data[1] = (byte) 0xBE;
                    data[2] = (byte) 0x01;
                    data[3] = (byte) 0x00;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                    data = null;
                    toggle = 1;
                }
                
            }
        });
        
    }//
    
    private void init19Items(FrameLayout rootView,int i){
        image19[i] = (ImageView) rootView.findViewById(R.id.image);
        image19[i].setBackgroundResource(imageId[i]);
        image19[i].setVisibility(View.INVISIBLE);
    }
    private void init20Items(FrameLayout rootView,int i){
        image20[i] = (ImageView) rootView.findViewById(R.id.image);
        image20[i].setBackgroundResource(imageId[i]);
        image20[i].setVisibility(View.INVISIBLE);
    }
    private void init21Items(FrameLayout rootView,int i){
        image21[i] = (ImageView) rootView.findViewById(R.id.image);
        image21[i].setBackgroundResource(imageId[i]);
        image21[i].setVisibility(View.INVISIBLE);
    }
    private void init22Items(FrameLayout rootView,int i){
        image22[i] = (ImageView) rootView.findViewById(R.id.image);
        image22[i].setBackgroundResource(imageId[i]);
        image22[i].setVisibility(View.INVISIBLE);
    }
    private void init23Items(FrameLayout rootView,int i){
        image23[i] = (ImageView) rootView.findViewById(R.id.image);
        image23[i].setBackgroundResource(imageId[i]);
        image23[i].setVisibility(View.INVISIBLE);
    }
    private void init24Items(FrameLayout rootView,int i){
        image24[i] = (ImageView) rootView.findViewById(R.id.image);
        image24[i].setBackgroundResource(imageId_24[i]);
        image24[i].setVisibility(View.INVISIBLE);
    }
    private void init25Items(FrameLayout rootView,int i){
        image25[i] = (ImageView) rootView.findViewById(R.id.image);
        image25[i].setBackgroundResource(imageId[i]);
        image25[i].setVisibility(View.INVISIBLE);
    }
    private void init26Items(FrameLayout rootView,int i){
        image26[i] = (ImageView) rootView.findViewById(R.id.image);
        image26[i].setBackgroundResource(imageId[i]);
        image26[i].setVisibility(View.INVISIBLE);
    }
    private void init27Items(FrameLayout rootView,int i){
        image27[i] = (ImageView) rootView.findViewById(R.id.image);
        image27[i].setBackgroundResource(imageId[i]);
        image27[i].setVisibility(View.INVISIBLE);
    }
    private void init28Items(FrameLayout rootView,int i){
        image28[i] = (ImageView) rootView.findViewById(R.id.image);
        image28[i].setBackgroundResource(imageId[i]);
        image28[i].setVisibility(View.INVISIBLE);
    }
    private void init29Items(FrameLayout rootView,int i){
        image29[i] = (ImageView) rootView.findViewById(R.id.image);
        image29[i].setBackgroundResource(imageId[i]);
        image29[i].setVisibility(View.INVISIBLE);
    }
    

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        mCanbusData_Odyssey = (CanbusData_Odyssey) mActivity.getCanService().getBaseDecorder().getCanbusData();
        updateData();
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type==CanBaseData.CanCarInfo){
            updateData();
        }
    }
    
    private void updateData(){
        if(mCanbusData_Odyssey.dataInfo[0][3] == 1) odyssey1.setVisibility(View.VISIBLE);
        else odyssey1.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[1][3] == 1) odyssey2.setVisibility(View.VISIBLE);
        else odyssey2.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[5][3] == 1) odyssey3.setVisibility(View.VISIBLE);
        else odyssey3.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[5][2] == 1) odyssey4.setVisibility(View.VISIBLE);
        else odyssey4.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[6][4] == 1) odyssey5.setVisibility(View.VISIBLE);
        else odyssey5.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[6][6] == 1) odyssey6.setVisibility(View.VISIBLE);
        else odyssey6.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[6][7] == 1) odyssey7.setVisibility(View.VISIBLE);
        else odyssey7.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[7][7] == 1) odyssey8.setVisibility(View.VISIBLE);
        else odyssey8.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][3] == 1) odyssey9.setVisibility(View.VISIBLE);
        else odyssey9.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][3] == 1) odyssey10.setVisibility(View.VISIBLE);
        else odyssey10.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[1][7] == 1) odyssey11.setVisibility(View.VISIBLE);
        else odyssey11.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[2][7] == 1) odyssey12.setVisibility(View.VISIBLE);
        else odyssey12.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[3][3] == 1) odyssey13.setVisibility(View.VISIBLE);
        else odyssey13.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[5][7] == 1) odyssey14.setVisibility(View.VISIBLE);
        else odyssey14.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[5][1] == 1) odyssey15.setVisibility(View.VISIBLE);
        else odyssey15.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[6][5] == 1) odyssey16.setVisibility(View.VISIBLE);
        else odyssey16.setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][3] == 1) odyssey18.setVisibility(View.VISIBLE);
        else odyssey18.setVisibility(View.INVISIBLE);
        
        //17
        if(mCanbusData_Odyssey.dataInfo[12][3] == 1){
            odyssey17_u.setVisibility(View.VISIBLE);
            odyssey17_d.setVisibility(View.VISIBLE);
        }
        else{
            odyssey17_u.setVisibility(View.INVISIBLE);
            odyssey17_d.setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[15][7] == 1) odyssey17_m.setVisibility(View.VISIBLE);
        else odyssey17_m.setVisibility(View.INVISIBLE);
        
        //19 ->
        if(mCanbusData_Odyssey.dataInfo[1][6] == 1) image19[12].setVisibility(View.VISIBLE);
        else image19[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[1][5] == 1) {
            image19[0].setVisibility(View.VISIBLE);
            image19[1].setVisibility(View.VISIBLE);
            image19[2].setVisibility(View.VISIBLE);
            image19[3].setVisibility(View.VISIBLE);
        }
        else {
            image19[0].setVisibility(View.INVISIBLE);
            image19[1].setVisibility(View.INVISIBLE);
            image19[2].setVisibility(View.INVISIBLE);
            image19[3].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[1][4] == 1) image19[15].setVisibility(View.VISIBLE);
        else image19[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[1][2] == 1) {
            image19[8].setVisibility(View.VISIBLE);
            image19[9].setVisibility(View.VISIBLE);
            image19[10].setVisibility(View.VISIBLE);
            image19[11].setVisibility(View.VISIBLE);
        }
        else {
            image19[8].setVisibility(View.INVISIBLE);
            image19[9].setVisibility(View.INVISIBLE);
            image19[10].setVisibility(View.INVISIBLE);
            image19[11].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[1][1] == 1) {
            image19[14].setVisibility(View.VISIBLE);
            image19[16].setVisibility(View.VISIBLE);
        }
        else {
            image19[14].setVisibility(View.INVISIBLE);
            image19[16].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[1][0] == 1) {
            image19[17].setVisibility(View.VISIBLE);
            image19[18].setVisibility(View.VISIBLE);
        }
        else {
            image19[17].setVisibility(View.INVISIBLE);
            image19[18].setVisibility(View.INVISIBLE);
        }
        //20
        if(mCanbusData_Odyssey.dataInfo[2][6] == 1) {
            image20[0].setVisibility(View.VISIBLE);
            image20[1].setVisibility(View.VISIBLE);
            image20[2].setVisibility(View.VISIBLE);
            image20[3].setVisibility(View.VISIBLE);
        }
        else {
            image20[0].setVisibility(View.INVISIBLE);
            image20[1].setVisibility(View.INVISIBLE);
            image20[2].setVisibility(View.INVISIBLE);
            image20[3].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[2][5] == 1) image20[15].setVisibility(View.VISIBLE);
        else image20[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[2][4] == 1) image20[5].setVisibility(View.VISIBLE);
        else image20[5].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[2][3] == 1) image20[12].setVisibility(View.VISIBLE);
        else image20[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[2][2] == 1) image20[4].setVisibility(View.VISIBLE);
        else image20[4].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[2][1] == 1) {
            image20[14].setVisibility(View.VISIBLE);
            image20[16].setVisibility(View.VISIBLE);

        }
        else {
            image20[14].setVisibility(View.INVISIBLE);
            image20[16].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[2][0] == 1) image20[13].setVisibility(View.VISIBLE);
        else image20[13].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[3][7] == 1) image20[8].setVisibility(View.VISIBLE);
        else image20[8].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[3][6] == 1) image20[7].setVisibility(View.VISIBLE);
        else image20[7].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[3][5] == 1) {
            image20[9].setVisibility(View.VISIBLE);
            image20[10].setVisibility(View.VISIBLE);
            image20[11].setVisibility(View.VISIBLE);

        }
        else {
            image20[9].setVisibility(View.INVISIBLE);
            image20[10].setVisibility(View.INVISIBLE);
            image20[11].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[3][4] == 1) image20[6].setVisibility(View.VISIBLE);
        else image20[6].setVisibility(View.INVISIBLE);
        //21
        if(mCanbusData_Odyssey.dataInfo[3][2] == 1) {
            image21[0].setVisibility(View.VISIBLE);
            image21[1].setVisibility(View.VISIBLE);

        }
        else {
            image21[0].setVisibility(View.INVISIBLE);
            image21[1].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[3][1] == 1) {
            image21[2].setVisibility(View.VISIBLE);
            image21[3].setVisibility(View.VISIBLE);

        }
        else {
            image21[2].setVisibility(View.INVISIBLE);
            image21[3].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[3][0] == 1)  image21[13].setVisibility(View.VISIBLE);
        else  image21[13].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[4][3] == 1)  image21[12].setVisibility(View.VISIBLE);
        else  image21[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[4][2] == 1) {
            image21[17].setVisibility(View.VISIBLE);
            image21[18].setVisibility(View.VISIBLE);

        }
        else {
            image21[17].setVisibility(View.INVISIBLE);
            image21[18].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[4][1] == 1) {
            image21[14].setVisibility(View.VISIBLE);
            image21[16].setVisibility(View.VISIBLE);

        }
        else {
            image21[14].setVisibility(View.INVISIBLE);
            image21[16].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[4][0] == 1)  image21[15].setVisibility(View.VISIBLE);
        else  image21[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[5][6] == 1) {
            image21[8].setVisibility(View.VISIBLE);
            image21[9].setVisibility(View.VISIBLE);

        }
        else {
            image21[8].setVisibility(View.INVISIBLE);
            image21[9].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[5][5] == 1) {
            image21[10].setVisibility(View.VISIBLE);
            image21[11].setVisibility(View.VISIBLE);

        }
        else {
            image21[10].setVisibility(View.INVISIBLE);
            image21[11].setVisibility(View.INVISIBLE);
        }
        //22
        if(mCanbusData_Odyssey.dataInfo[5][4] == 1) {
            image22[0].setVisibility(View.VISIBLE);
            image22[1].setVisibility(View.VISIBLE);
            image22[2].setVisibility(View.VISIBLE);
            image22[3].setVisibility(View.VISIBLE);
            image22[12].setVisibility(View.VISIBLE);
            image22[13].setVisibility(View.VISIBLE);
        }
        else {
            image22[0].setVisibility(View.INVISIBLE);
            image22[1].setVisibility(View.INVISIBLE);
            image22[2].setVisibility(View.INVISIBLE);
            image22[3].setVisibility(View.INVISIBLE);
            image22[12].setVisibility(View.INVISIBLE);
            image22[13].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[5][0] == 1) {
            image22[14].setVisibility(View.VISIBLE);
            image22[15].setVisibility(View.VISIBLE);
            image22[16].setVisibility(View.VISIBLE);
        }
        else {
            image22[14].setVisibility(View.INVISIBLE);
            image22[15].setVisibility(View.INVISIBLE);
            image22[16].setVisibility(View.INVISIBLE);
        }
        //23
        if(mCanbusData_Odyssey.dataInfo[6][3] == 1) {
            image23[12].setVisibility(View.VISIBLE);
        }
        else {
            image23[12].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[6][2] == 1) {
            image23[0].setVisibility(View.VISIBLE);
            image23[1].setVisibility(View.VISIBLE);
        }
        else {
            image23[0].setVisibility(View.INVISIBLE);
            image23[1].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[6][1] == 1) {
            image23[2].setVisibility(View.VISIBLE);
            image23[3].setVisibility(View.VISIBLE);
        }
        else {
            image23[2].setVisibility(View.INVISIBLE);
            image23[3].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[6][0] == 1) {
            image23[13].setVisibility(View.VISIBLE);
        }
        else {
            image23[13].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[7][6] == 1) {
            image23[8].setVisibility(View.VISIBLE);
            image23[9].setVisibility(View.VISIBLE);
        }
        else {
            image23[8].setVisibility(View.INVISIBLE);
            image23[9].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[7][5] == 1) {//23 o p q
            image23[14].setVisibility(View.VISIBLE);
            image23[15].setVisibility(View.VISIBLE);
            image23[16].setVisibility(View.VISIBLE);
        }
        else {
            image23[14].setVisibility(View.INVISIBLE);
            image23[15].setVisibility(View.INVISIBLE);
            image23[16].setVisibility(View.INVISIBLE);
        }
        if(mCanbusData_Odyssey.dataInfo[7][4] == 1) {//23 k l
            image23[10].setVisibility(View.VISIBLE);
            image23[11].setVisibility(View.VISIBLE);
        }
        else {
            image23[10].setVisibility(View.INVISIBLE);
            image23[11].setVisibility(View.INVISIBLE);
        }
        //24
        if(mCanbusData_Odyssey.dataInfo[7][3] == 1)//24 st
            image24[0].setVisibility(View.VISIBLE);
        else
            image24[0].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[7][2] == 1)//24 down
            image24[2].setVisibility(View.VISIBLE);
        else
            image24[2].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[7][1] == 1)//24 up
            image24[1].setVisibility(View.VISIBLE);
        else
            image24[1].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[7][0] == 1)//24 ch
            image24[3].setVisibility(View.VISIBLE);
        else
            image24[3].setVisibility(View.INVISIBLE);
        //25
        if(mCanbusData_Odyssey.dataInfo[8][7] == 1) image25[0].setVisibility(View.VISIBLE);
        else image25[0].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[8][6] == 1) image25[1].setVisibility(View.VISIBLE);
        else image25[1].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[8][5] == 1) image25[2].setVisibility(View.VISIBLE);
        else image25[2].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[8][4] == 1) image25[3].setVisibility(View.VISIBLE);
        else image25[3].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[8][3] == 1) image25[12].setVisibility(View.VISIBLE);
        else image25[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[8][2] == 1) image25[4].setVisibility(View.VISIBLE);
        else image25[4].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[8][1] == 1) image25[14].setVisibility(View.VISIBLE);
        else image25[14].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[8][0] == 1) image25[5].setVisibility(View.VISIBLE);
        else image25[5].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][7] == 1) image25[17].setVisibility(View.VISIBLE);
        else image25[17].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][6] == 1) image25[15].setVisibility(View.VISIBLE);
        else image25[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][5] == 1) image25[18].setVisibility(View.VISIBLE);
        else image25[18].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][4] == 1) image25[13].setVisibility(View.VISIBLE);
        else image25[13].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][2] == 1) image25[7].setVisibility(View.VISIBLE);
        else image25[7].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][1] == 1) image25[16].setVisibility(View.VISIBLE);
        else image25[16].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[9][0] == 1) image25[6].setVisibility(View.VISIBLE);
        else image25[6].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[10][7] == 1) image25[8].setVisibility(View.VISIBLE);
        else image25[8].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[10][6] == 1) image25[9].setVisibility(View.VISIBLE);
        else image25[9].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[10][5] == 1) image25[10].setVisibility(View.VISIBLE);
        else image25[10].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[10][4] == 1) image25[11].setVisibility(View.VISIBLE);
        else image25[11].setVisibility(View.INVISIBLE);
        //26
        if(mCanbusData_Odyssey.dataInfo[10][3] == 1) image26[0].setVisibility(View.VISIBLE);
        else image26[0].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[10][2] == 1) image26[1].setVisibility(View.VISIBLE);
        else image26[1].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[10][1] == 1) image26[2].setVisibility(View.VISIBLE);
        else image26[2].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[10][0] == 1) image26[3].setVisibility(View.VISIBLE);
        else image26[3].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[11][3] == 1) image26[12].setVisibility(View.VISIBLE);
        else image26[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[11][2] == 1) image26[4].setVisibility(View.VISIBLE);
        else image26[4].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[11][1] == 1) image26[14].setVisibility(View.VISIBLE);
        else image26[14].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[11][0] == 1) image26[5].setVisibility(View.VISIBLE);
        else image26[5].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[12][7] == 1) image26[17].setVisibility(View.VISIBLE);
        else image26[17].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[12][6] == 1) image26[15].setVisibility(View.VISIBLE);
        else image26[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[12][5] == 1) image26[18].setVisibility(View.VISIBLE);
        else image26[18].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[12][4] == 1) image26[13].setVisibility(View.VISIBLE);
        else image26[13].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[12][2] == 1) image26[7].setVisibility(View.VISIBLE);
        else image26[7].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[12][1] == 1) image26[16].setVisibility(View.VISIBLE);
        else image26[16].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[12][0] == 1) image26[6].setVisibility(View.VISIBLE);
        else image26[6].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[13][7] == 1) image26[8].setVisibility(View.VISIBLE);
        else image26[8].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[13][6] == 1) image26[9].setVisibility(View.VISIBLE);
        else image26[9].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[13][5] == 1) image26[10].setVisibility(View.VISIBLE);
        else image26[10].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[13][4] == 1) image26[11].setVisibility(View.VISIBLE);
        else image26[11].setVisibility(View.INVISIBLE);
        //27
        if(mCanbusData_Odyssey.dataInfo[13][3] == 1) image27[0].setVisibility(View.VISIBLE);
        else image27[0].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[13][2] == 1) image27[1].setVisibility(View.VISIBLE);
        else image27[1].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[13][1] == 1) image27[2].setVisibility(View.VISIBLE);
        else image27[2].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[13][0] == 1) image27[3].setVisibility(View.VISIBLE);
        else image27[3].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][7] == 1) image27[12].setVisibility(View.VISIBLE);
        else image27[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][6] == 1) image27[4].setVisibility(View.VISIBLE);
        else image27[4].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][5] == 1) image27[14].setVisibility(View.VISIBLE);
        else image27[14].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][4] == 1) image27[5].setVisibility(View.VISIBLE);
        else image27[5].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][3] == 1) image27[17].setVisibility(View.VISIBLE);
        else image27[17].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][2] == 1) image27[15].setVisibility(View.VISIBLE);
        else image27[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][1] == 1) image27[18].setVisibility(View.VISIBLE);
        else image27[18].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[14][0] == 1) image27[13].setVisibility(View.VISIBLE);
        else image27[13].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[15][6] == 1) image27[7].setVisibility(View.VISIBLE);
        else image27[7].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[15][5] == 1) image27[16].setVisibility(View.VISIBLE);
        else image27[16].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[15][4] == 1) image27[6].setVisibility(View.VISIBLE);
        else image27[6].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[15][3] == 1) image27[8].setVisibility(View.VISIBLE);
        else image27[8].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[15][2] == 1) image27[9].setVisibility(View.VISIBLE);
        else image27[9].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[15][1] == 1) image27[10].setVisibility(View.VISIBLE);
        else image27[10].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[15][0] == 1) image27[11].setVisibility(View.VISIBLE);
        else image27[11].setVisibility(View.INVISIBLE);
        //28
        if(mCanbusData_Odyssey.dataInfo[16][7] == 1) image28[0].setVisibility(View.VISIBLE);
        else image28[0].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[16][6] == 1) image28[1].setVisibility(View.VISIBLE);
        else image28[1].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[16][5] == 1) image28[2].setVisibility(View.VISIBLE);
        else image28[2].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[16][4] == 1) image28[3].setVisibility(View.VISIBLE);
        else image28[3].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[16][3] == 1) image28[12].setVisibility(View.VISIBLE);
        else image28[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[16][2] == 1) image28[4].setVisibility(View.VISIBLE);
        else image28[4].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[16][1] == 1) image28[14].setVisibility(View.VISIBLE);
        else image28[14].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[16][0] == 1) image28[5].setVisibility(View.VISIBLE);
        else image28[5].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][7] == 1) image28[17].setVisibility(View.VISIBLE);
        else image28[17].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][6] == 1) image28[15].setVisibility(View.VISIBLE);
        else image28[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][5] == 1) image28[18].setVisibility(View.VISIBLE);
        else image28[18].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][4] == 1) image28[13].setVisibility(View.VISIBLE);
        else image28[13].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][2] == 1) image28[7].setVisibility(View.VISIBLE);
        else image28[7].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][1] == 1) image28[16].setVisibility(View.VISIBLE);
        else image28[16].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[17][0] == 1) image28[6].setVisibility(View.VISIBLE);
        else image28[6].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[18][3] == 1) image28[8].setVisibility(View.VISIBLE);
        else image28[8].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[18][2] == 1) image28[9].setVisibility(View.VISIBLE);
        else image28[9].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[18][1] == 1) image28[10].setVisibility(View.VISIBLE);
        else image28[10].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[18][0] == 1) image28[11].setVisibility(View.VISIBLE);
        else image28[11].setVisibility(View.INVISIBLE);
        //29
        if(mCanbusData_Odyssey.dataInfo[19][7] == 1) image29[0].setVisibility(View.VISIBLE);
        else image29[0].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[19][6] == 1) image29[1].setVisibility(View.VISIBLE);
        else image29[1].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[19][5] == 1) image29[2].setVisibility(View.VISIBLE);
        else image29[2].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[19][4] == 1) image29[3].setVisibility(View.VISIBLE);
        else image29[3].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[19][3] == 1) image29[12].setVisibility(View.VISIBLE);
        else image29[12].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[19][2] == 1) image29[4].setVisibility(View.VISIBLE);
        else image29[4].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[19][1] == 1) image29[14].setVisibility(View.VISIBLE);
        else image29[14].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[19][0] == 1) image29[5].setVisibility(View.VISIBLE);
        else image29[5].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][7] == 1) image29[17].setVisibility(View.VISIBLE);
        else image29[17].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][6] == 1) image29[15].setVisibility(View.VISIBLE);
        else image29[15].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][5] == 1) image29[18].setVisibility(View.VISIBLE);
        else image29[18].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][4] == 1) image29[13].setVisibility(View.VISIBLE);
        else image29[13].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][2] == 1) image29[7].setVisibility(View.VISIBLE);
        else image29[7].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][1] == 1) image29[16].setVisibility(View.VISIBLE);
        else image29[16].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[20][0] == 1) image29[6].setVisibility(View.VISIBLE);
        else image29[6].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[21][7] == 1) image29[8].setVisibility(View.VISIBLE);
        else image29[8].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[21][6] == 1) image29[9].setVisibility(View.VISIBLE);
        else image29[9].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[21][5] == 1) image29[10].setVisibility(View.VISIBLE);
        else image29[10].setVisibility(View.INVISIBLE);
        if(mCanbusData_Odyssey.dataInfo[21][4] == 1) image29[11].setVisibility(View.VISIBLE);
        else image29[11].setVisibility(View.INVISIBLE);
        
        
        
        
        
        
        
        
        
        
        
        
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        if (hidden) {

        } else {
            updateData();
        }
    }
    
    
}
