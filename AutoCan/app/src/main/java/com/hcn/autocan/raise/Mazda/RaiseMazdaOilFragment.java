package com.hcn.autocan.raise.Mazda;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.View.VerticalProgress;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2019/8/12
 * Description:
 */
public class RaiseMazdaOilFragment extends BaseFragment {

    Mazda_CanbusData mCanbusData = null;

    VerticalProgress oil51, oil41, oil31, oil21, oil11, oil10, oil9, oil8, oil7, oil6, oil5, oil4, oil3,
        oil2, oil1, history1, history2, history3, history4, history5, history6;

    TextView thisTimeAverage;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.mazda_oil_layout;
    }

    @Override
    protected void initView() {
        if(mActivity.getCanService() != null){
            mCanbusData = (Mazda_CanbusData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        oil51 = findViewById(R.id.oil_51);
        oil41 = findViewById(R.id.oil_41);
        oil31 = findViewById(R.id.oil_31);
        oil21 = findViewById(R.id.oil_21);
        oil11 = findViewById(R.id.oil_11);
        oil10 = findViewById(R.id.oil_10);
        oil9 = findViewById(R.id.oil_9);
        oil8 = findViewById(R.id.oil_8);
        oil7 = findViewById(R.id.oil_7);
        oil6 = findViewById(R.id.oil_6);
        oil5 = findViewById(R.id.oil_5);
        oil4 = findViewById(R.id.oil_4);
        oil3 = findViewById(R.id.oil_3);
        oil2 = findViewById(R.id.oil_2);
        oil1 = findViewById(R.id.oil_1);
        history1 = findViewById(R.id.history1);
        history2 = findViewById(R.id.history2);
        history3 = findViewById(R.id.history3);
        history4 = findViewById(R.id.history4);
        history5 = findViewById(R.id.history5);
        history6 = findViewById(R.id.history6);
        thisTimeAverage = findViewById(R.id.this_time_average);
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanOilType){
            updateUI();
        }
    }

    private void updateUI(){
        if(mCanbusData._6HistoryOil <= 15){
            history6.setProgress((int) (mCanbusData._6HistoryOil*10));
        }
        if(mCanbusData._5HistoryOil <= 15){
            history5.setProgress((int) (mCanbusData._5HistoryOil*10));
        }
        if(mCanbusData._4HistoryOil <= 15){
            history4.setProgress((int) (mCanbusData._4HistoryOil*10));
        }
        if(mCanbusData._3HistoryOil <= 15){
            history3.setProgress((int) (mCanbusData._3HistoryOil*10));
        }
        if(mCanbusData._2HistoryOil <= 15){
            history2.setProgress((int) (mCanbusData._2HistoryOil*10));
        }
        if(mCanbusData.currentHistoryOil <= 15){
            history1.setProgress((int) (mCanbusData.currentHistoryOil*10));
        }
        thisTimeAverage.setText(""+mCanbusData.thisTimeAvgOil);

        if(mCanbusData.min51_Oil <=150){
            oil51.setProgress(mCanbusData.min51_Oil);
            oil41.setProgress(mCanbusData.min51_Oil);
            oil31.setProgress(mCanbusData.min51_Oil);
            oil21.setProgress(mCanbusData.min51_Oil);
            oil11.setProgress(mCanbusData.min51_Oil);
            oil10.setProgress(mCanbusData.min51_Oil);
            oil9.setProgress(mCanbusData.min51_Oil);
            oil8.setProgress(mCanbusData.min51_Oil);
            oil7.setProgress(mCanbusData.min51_Oil);
            oil6.setProgress(mCanbusData.min51_Oil);
            oil5.setProgress(mCanbusData.min51_Oil);
            oil4.setProgress(mCanbusData.min51_Oil);
            oil3.setProgress(mCanbusData.min51_Oil);
            oil2.setProgress(mCanbusData.min51_Oil);
            oil1.setProgress(mCanbusData.min51_Oil);
        }

    }

}
