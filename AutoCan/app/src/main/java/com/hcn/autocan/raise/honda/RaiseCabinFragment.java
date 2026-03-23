package com.hcn.autocan.raise.honda;

import android.os.Bundle;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class RaiseCabinFragment extends BaseFragment {

    private Decoder_Raise_Honda myDecoder;
    private CanData_Raise_Honda mCanData;

    private View clock, recommend, airOffOn, innerChoose, add, autoCool,
        autoHeat, fastCool, defrost, select1, select2, select3;

    @Override
    protected int setLayoutResouceId() {
        myDecoder= (Decoder_Raise_Honda) CanApp.GetInstance().getCanService().getBaseDecorder();
        mCanData=( CanData_Raise_Honda )myDecoder.getCanbusData();
        return R.layout.layout_raise_cabin;
    }

    @Override
    protected void initView() {
        clock = findViewById(R.id.clock);
        recommend = findViewById(R.id.recommend);
        airOffOn = findViewById(R.id.airOffOn);
        innerChoose = findViewById(R.id.innerChoose);
        add = findViewById(R.id.add);
        autoCool = findViewById(R.id.autoCool);
        autoHeat = findViewById(R.id.autoHeat);
        fastCool = findViewById(R.id.fastCool);
        defrost = findViewById(R.id.defrost);
        select1 = findViewById(R.id.select1);
        select2 = findViewById(R.id.select2);
        select3 = findViewById(R.id.select3);
    }

    @Override
    protected void initData(Bundle arguments) {
        updateUI();
    }

    @Override
    public void Refresh(int type, int canID) {
        if (type == CanBaseData.CanCabin) {
            updateUI();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if(!hidden) {
            updateUI();
        }
    }

    private void updateUI() {
        clock.setVisibility(mCanData.showCabinClock == 1 ? View.VISIBLE: View.INVISIBLE);
        recommend.setVisibility(mCanData.showCabinAutoRecommend == 1 ? View.VISIBLE: View.INVISIBLE);
        airOffOn.setVisibility(mCanData.showCabinAirOffOn == 1 ? View.VISIBLE: View.INVISIBLE);
        innerChoose.setVisibility(mCanData.showCabinCarInnerChose == 1 ? View.VISIBLE: View.INVISIBLE);
        add.setVisibility(mCanData.showCabinAdd == 1 ? View.VISIBLE: View.INVISIBLE);
        autoCool.setVisibility(mCanData.showCabinAutoCool == 1 ? View.VISIBLE: View.INVISIBLE);
        autoHeat.setVisibility(mCanData.showCabinAutoHeat == 1 ? View.VISIBLE: View.INVISIBLE);
        fastCool.setVisibility(mCanData.showCabinFastCool == 1 ? View.VISIBLE: View.INVISIBLE);
        defrost.setVisibility(mCanData.showCabinFastDefrost== 1 ? View.VISIBLE: View.INVISIBLE);
        select1.setVisibility(mCanData.showCabinChose1== 1 ? View.VISIBLE: View.INVISIBLE);
        select2.setVisibility(mCanData.showCabinChose2== 1 ? View.VISIBLE: View.INVISIBLE);
        select3.setVisibility(mCanData.showCabinChose3== 1 ? View.VISIBLE: View.INVISIBLE);

        clock.setSelected(mCanData.selectCabinClock == 1);
        recommend.setSelected(mCanData.selectCabinAutoRecommend == 1);
        airOffOn.setSelected(mCanData.selectCabinAirOffOn == 1);
        innerChoose.setSelected(mCanData.selectCabinCarInnerChose == 1);
        add.setSelected(mCanData.selectCabinAdd == 1);
        autoCool.setSelected(mCanData.selectCabinAutoCool == 1);
        autoHeat.setSelected(mCanData.selectCabinAutoHeat == 1);
        fastCool.setSelected(mCanData.selectCabinFastCool == 1);
        defrost.setSelected(mCanData.selectCabinFastDefrost == 1);
        select1.setSelected(mCanData.selectCabinChose1 == 1);
        select2.setSelected(mCanData.selectCabinChose2 == 1);
        select3.setSelected(mCanData.selectCabinChose3 == 1);
    }
}
