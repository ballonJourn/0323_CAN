package com.hcn.autocan.raise.VW_MQB;

import android.os.Bundle;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.View.VerticalProgress;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by xieyuguang
 * Date: 2019/8/19
 * Description:
 */
public class RaiseVW_MQB_PowerFragment extends BaseFragment implements View.OnClickListener{

    Data_Raise_VW_MQB mCanbusData=null;

    View view1, view2, view3;
    TextView tv1,tv2,tv3,tv4,tv5;
    Button btnLeft, btnRight;
    private List<View> viewList;//view数组
    ViewPager viewPager;
    //
    TextView engineMask;
    ImageView lineLeft, lineRight, tyre_up, tyre_down;
    VerticalProgress battery;
    ArrayList<VerticalProgress> energyList = new ArrayList<>();
    TextView tvCurEnergy;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.mqb_power_frag_layout;
    }

    @Override
    protected void initView() {

        if (mActivity.getCanService()!=null) {
            mCanbusData=(Data_Raise_VW_MQB) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }

        viewPager = findViewById(R.id.viewPager);
        LayoutInflater inflater = getActivity().getLayoutInflater();
        view1 = inflater.inflate(R.layout.layout_mqb_power1, null);
        view2 = inflater.inflate(R.layout.layout_mqb_power2, null);
        view3 = inflater.inflate(R.layout.layout_mab_power3, null);
        tv1 = (TextView)view1.findViewById(R.id.power1_avai_trip);//续航潜能
        tv2 = (TextView)view1.findViewById(R.id.power1_battery_trip);//电池续航
        tv3 = (TextView)view1.findViewById(R.id.power1_drive_trip);//行驶里程
        tv4 = (TextView)view1.findViewById(R.id.power1_zero_output);//零排放
        tv5 = (TextView)view1.findViewById(R.id.power1_percent);//百分比
        //
        engineMask = (TextView)view2.findViewById(R.id.engine_mask);
        lineLeft = (ImageView) view2.findViewById(R.id.mqb_line_left);
        lineRight = (ImageView) view2.findViewById(R.id.mqb_line_right);
        tyre_up = (ImageView) view2.findViewById(R.id.mqb_tyre_up);
        tyre_down = (ImageView) view2.findViewById(R.id.mqb_tyre_down);
        battery = (VerticalProgress)view2.findViewById(R.id.batteryProgress);
        //
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy1));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy2));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy3));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy4));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy5));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy6));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy7));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy8));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy9));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy10));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy11));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy12));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy13));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy14));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy15));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy16));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy17));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy18));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy19));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy20));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy21));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy22));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy23));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy24));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy25));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy26));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy27));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy28));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy29));
        energyList.add((VerticalProgress) view3.findViewById(R.id.energy30));
        tvCurEnergy = (TextView) view3.findViewById(R.id.this_time_energy);

        btnLeft = findViewById(R.id.btn_left);
        btnLeft.setOnClickListener(this);
        btnRight = findViewById(R.id.btn_right);
        btnRight.setOnClickListener(this);

        viewList = new ArrayList<View>();
        viewList.add(view1);
        viewList.add(view2);
        viewList.add(view3);
        PagerAdapter pagerAdapter = new PagerAdapter() {
            @Override
            public int getCount() {
                return viewList.size();
            }

            @Override
            public boolean isViewFromObject(View view, Object object) {
                return view==object;
            }

            @Override
            public void destroyItem(ViewGroup container, int position, Object object) {
                container.removeView(viewList.get(position));
            }

            @Override
            public Object instantiateItem(ViewGroup container, int position) {
                container.addView(viewList.get(position));
                return viewList.get(position);
            }
        };
        viewPager.setAdapter(pagerAdapter);

        updateUI();
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanBattery){
            updateUI();
        }
    }

    @Override
    public void onClick(View v) {
        switch(v.getId()){
            case R.id.btn_left:
                if(viewPager.getCurrentItem() != 0) {
                    viewPager.setCurrentItem(viewPager.getCurrentItem()-1);
                }
                break;
            case R.id.btn_right:
                if(viewPager.getCurrentItem() != 2) {
                    viewPager.setCurrentItem(viewPager.getCurrentItem()+1);
                }
                break;
        }
    }

    private void updateUI(){
        float temp = mCanbusData.availableTrip/ 10.0f;
        if(temp < 1) {
            tv1.setText(getString(R.string.continuity_potential) +": <1"+ mCanbusData.eletricUnit);
        }else{
            tv1.setText(getString(R.string.continuity_potential)+": "+temp + mCanbusData.eletricUnit);
        }
        temp = mCanbusData.batteryTrip/10.0f;
        if(temp < 1) {
            tv2.setText(getString(R.string.battery_trip)+": <1"+mCanbusData.eletricUnit);
        }else{
            tv2.setText(getString(R.string.battery_trip)+": "+temp + mCanbusData.eletricUnit);
        }
        temp = mCanbusData.drivingDistance/10.0f;
        tv3.setText(getString(R.string.mileage)+": "+temp + mCanbusData.eletricUnit);
        temp = mCanbusData.zeroOuput/10.0f;
        tv4.setText(getString(R.string.zero_output)+": "+temp + mCanbusData.eletricUnit);
        //
        tv5.setText(getString(R.string.percent)+": " + mCanbusData.zoPercent + "%");
        //
        if(mCanbusData.powerStreamDirection == 1){
            lineLeft.setVisibility(View.INVISIBLE);
            lineRight.setVisibility(View.VISIBLE);
        }else if(mCanbusData.powerStreamDirection == 2){
            lineLeft.setVisibility(View.VISIBLE);
            lineRight.setVisibility(View.INVISIBLE);
        }else{
            lineLeft.setVisibility(View.INVISIBLE);
            lineRight.setVisibility(View.INVISIBLE);
        }

        if(mCanbusData.engineBright == 0){
            engineMask.setVisibility(View.VISIBLE);
        }else{
            engineMask.setVisibility(View.GONE);
        }

        if(mCanbusData.tyreDrive == 1){
            tyre_down.setImageResource(R.drawable.mqb_tyre_blue);
            tyre_up.setImageResource(R.drawable.mqb_tyre_blue);
        }
        if(mCanbusData.tyreDrive == 2){
            tyre_down.setImageResource(R.drawable.mqb_tyre_yellow);
            tyre_up.setImageResource(R.drawable.mqb_tyre_yellow);
        }
        if(mCanbusData.tyreDrive == 3){
            tyre_down.setImageResource(R.drawable.mqb_tyre_green);
            tyre_up.setImageResource(R.drawable.mqb_tyre_green);
        }
        if(mCanbusData.tyreDrive == 4){
            tyre_down.setImageResource(R.drawable.mqb_tyre_yel_blue);
            tyre_up.setImageResource(R.drawable.mqb_tyre_yel_blue);
        }
        if(mCanbusData.tyreDrive == 0){
            tyre_down.setVisibility(View.GONE);
            tyre_up.setVisibility(View.GONE);
        }else{
            tyre_down.setVisibility(View.VISIBLE);
            tyre_up.setVisibility(View.VISIBLE);
        }

        if(mCanbusData.batteryEletricity < 10){
            battery.setProgress(1);
        }else if(mCanbusData.batteryEletricity < 20){
            battery.setProgress(2);
        }else if(mCanbusData.batteryEletricity < 30){
            battery.setProgress(3);
        }else if(mCanbusData.batteryEletricity < 40){
            battery.setProgress(4);
        }else if(mCanbusData.batteryEletricity < 50){
            battery.setProgress(5);
        }else if(mCanbusData.batteryEletricity < 60){
            battery.setProgress(6);
        }else if(mCanbusData.batteryEletricity < 70){
            battery.setProgress(7);
        }else if(mCanbusData.batteryEletricity < 80){
            battery.setProgress(8);
        }else if(mCanbusData.batteryEletricity < 90){
            battery.setProgress(9);
        }else{
            battery.setProgress(10);
        }

        String s = getString(R.string.recycle_energy_this_time)+":"+mCanbusData.energy_recycle_value+"kWh";
        tvCurEnergy.setText(s);
        if(mCanbusData.energyList != null && mCanbusData.energyList.size() ==30) {
            for (int i = 0; i < 30; i++) {
                energyList.get(i).setProgress(mCanbusData.energyList.get(i));
            }
        }

    }


}
