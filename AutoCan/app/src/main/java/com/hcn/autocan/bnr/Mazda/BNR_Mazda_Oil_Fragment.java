package com.hcn.autocan.bnr.Mazda;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class BNR_Mazda_Oil_Fragment extends BaseFragment implements View.OnClickListener {


    private BNR_Mazda_Data bnr_mazda_data;
    private BNR_Mazda_Decoder bnr_mazda_decoder;


    private static final int PROGRESS_MAX = 1000;

    //当前油耗信息相关
    private LinearLayout current_oil_layout;
    private ProgressBar  average_oil_progress;
    private ProgressBar i_eloop_oil_pregress;
    private TextView average_oil_value_txt;
    private TextView i_eloop_oil_value_txt;
    private TextView recharge_mileage_txt;

    //历史油耗信息相关
    private LinearLayout history_oil_layout;
    private ProgressBar first_history_progress;
    private ProgressBar second_history_progress;
    private ProgressBar third_history_progress;
    private ProgressBar fourth_history_progress;
    private ProgressBar fifth_history_progress;
    private ProgressBar sixth_history_progress;
    private TextView first_history_value_txt;
    private TextView second_history_value_txt;
    private TextView third_history_value_txt;
    private TextView fourth_history_value_txt;
    private TextView fifth_history_value_txt;
    private TextView sixth_history_value_txt;

    //每分钟油耗相关
    private LinearLayout every_minute_oil_layout;
    private ProgressBar minute_1_progress;
    private ProgressBar minute_2_progress;
    private ProgressBar minute_3_progress;
    private ProgressBar minute_4_progress;
    private ProgressBar minute_5_progress;
    private ProgressBar minute_6_progress;
    private ProgressBar minute_7_progress;
    private ProgressBar minute_8_progress;
    private ProgressBar minute_9_progress;
    private ProgressBar minute_10_progress;
    private ProgressBar minute_11_progress;
    private ProgressBar minute_21_progress;
    private ProgressBar minute_31_progress;
    private ProgressBar minute_41_progress;
    private ProgressBar minute_51_progress;
    private TextView minute_1_value_txt;
    private TextView minute_2_value_txt;
    private TextView minute_3_value_txt;
    private TextView minute_4_value_txt;
    private TextView minute_5_value_txt;
    private TextView minute_6_value_txt;
    private TextView minute_7_value_txt;
    private TextView minute_8_value_txt;
    private TextView minute_9_value_txt;
    private TextView minute_10_value_txt;
    private TextView minute_11_value_txt;
    private TextView minute_21_value_txt;
    private TextView minute_31_value_txt;
    private TextView minute_41_value_txt;
    private TextView minute_51_value_txt;

    @Override
    protected int setLayoutResouceId() {
        bnr_mazda_decoder= (BNR_Mazda_Decoder)mActivity.getCanService().getBaseDecorder();
        bnr_mazda_data=( BNR_Mazda_Data )bnr_mazda_decoder.getCanbusData();
        return R.layout.bnr_mazda_oil_fragment;
    }

    @Override
    protected void initView() {

        findViewById(R.id.bnr_mazda_oil_current_btn).setOnClickListener(this);
        findViewById(R.id.bnr_mazda_oil_history_btn).setOnClickListener(this);
        findViewById(R.id.bnr_mazda_oil_every_minute).setOnClickListener(this);
        findViewById(R.id.bnr_mazda_oil_main_update).setOnClickListener(this);

        
        current_oil_layout = findViewById(R.id.bnr_mazda_current_oil_layout);
        average_oil_progress = findViewById(R.id.bnr_mazda_average_oil_progress);
        average_oil_value_txt = findViewById(R.id.bnr_mazda_average_oil_value_txt);
        i_eloop_oil_pregress = findViewById(R.id.bnr_mazda_i_eloop_oil_progress);
        i_eloop_oil_value_txt = findViewById(R.id.bnr_mazda_i_eloop_oil_value_txt);
        recharge_mileage_txt = findViewById(R.id.bnr_mazda_rechagre_mileage_txt);

        average_oil_progress.setMax(PROGRESS_MAX);
        i_eloop_oil_pregress.setMax(PROGRESS_MAX);

        history_oil_layout = findViewById(R.id.bnr_mazda_history_oil_layout);
        first_history_progress = findViewById(R.id.bnr_mazda_first_history_progress);
        second_history_progress = findViewById(R.id.bnr_mazda_second_history_progress);
        third_history_progress = findViewById(R.id.bnr_mazda_third_history_progress);
        fourth_history_progress = findViewById(R.id.bnr_mazda_fourth_history_progress);
        fifth_history_progress = findViewById(R.id.bnr_mazda_fifth_history_progress);
        sixth_history_progress = findViewById(R.id.bnr_mazda_sixth_history_progress);
        first_history_value_txt = findViewById(R.id.bnr_mazda_first_history_value_txt);
        second_history_value_txt = findViewById(R.id.bnr_mazda_second_history_value_txt);
        third_history_value_txt = findViewById(R.id.bnr_mazda_third_history_value_txt);
        fourth_history_value_txt = findViewById(R.id.bnr_mazda_fourth_history_vlaue_txt);
        fifth_history_value_txt = findViewById(R.id.bnr_mazda_fifth_history_value_txt);
        sixth_history_value_txt = findViewById(R.id.bnr_mazda_sixth_history_value_txt);

        first_history_progress.setMax(PROGRESS_MAX);
        second_history_progress.setMax(PROGRESS_MAX);
        third_history_progress.setMax(PROGRESS_MAX);
        fourth_history_progress.setMax(PROGRESS_MAX);
        fifth_history_progress.setMax(PROGRESS_MAX);
        sixth_history_progress.setMax(PROGRESS_MAX);

        every_minute_oil_layout = findViewById(R.id.bnr_mazda_every_minute_oil_layout);
        minute_1_progress = findViewById(R.id.bnr_mazda_1_minute_progress);
        minute_2_progress = findViewById(R.id.bnr_mazda_2_minute_progress);
        minute_3_progress = findViewById(R.id.bnr_mazda_3_minute_progress);
        minute_4_progress = findViewById(R.id.bnr_mazda_4_minute_progress);
        minute_5_progress = findViewById(R.id.bnr_mazda_5_minute_progress);
        minute_6_progress = findViewById(R.id.bnr_mazda_6_minute_progress);
        minute_7_progress = findViewById(R.id.bnr_mazda_7_minute_progress);
        minute_8_progress = findViewById(R.id.bnr_mazda_8_minute_progress);
        minute_9_progress = findViewById(R.id.bnr_mazda_9_minute_progress);
        minute_10_progress = findViewById(R.id.bnr_mazda_10_minute_progress);
        minute_11_progress = findViewById(R.id.bnr_mazda_11_minute_progress);
        minute_21_progress = findViewById(R.id.bnr_mazda_21_minute_progress);
        minute_31_progress = findViewById(R.id.bnr_mazda_31_minute_progress);
        minute_41_progress = findViewById(R.id.bnr_mazda_41_minute_progress);
        minute_51_progress = findViewById(R.id.bnr_mazda_51_minute_progress);
        minute_1_value_txt = findViewById(R.id.bnr_mazda_1_minute_value_txt);
        minute_2_value_txt = findViewById(R.id.bnr_mazda_2_minute_value_txt);
        minute_3_value_txt = findViewById(R.id.bnr_mazda_3_minute_value_txt);
        minute_4_value_txt = findViewById(R.id.bnr_mazda_4_minute_value_txt);
        minute_5_value_txt = findViewById(R.id.bnr_mazda_5_minute_value_txt);
        minute_6_value_txt = findViewById(R.id.bnr_mazda_6_minute_value_txt);
        minute_7_value_txt = findViewById(R.id.bnr_mazda_7_minute_value_txt);
        minute_8_value_txt = findViewById(R.id.bnr_mazda_8_minute_value_txt);
        minute_9_value_txt = findViewById(R.id.bnr_mazda_9_minute_value_txt);
        minute_10_value_txt = findViewById(R.id.bnr_mazda_10_minute_value_txt);
        minute_11_value_txt = findViewById(R.id.bnr_mazda_11_minute_value_txt);
        minute_21_value_txt = findViewById(R.id.bnr_mazda_21_minute_value_txt);
        minute_31_value_txt = findViewById(R.id.bnr_mazda_31_minute_value_txt);
        minute_41_value_txt = findViewById(R.id.bnr_mazda_41_minute_value_txt);
        minute_51_value_txt = findViewById(R.id.bnr_mazda_51_minute_value_txt);

        minute_1_progress.setMax(PROGRESS_MAX);
        minute_2_progress.setMax(PROGRESS_MAX);
        minute_3_progress.setMax(PROGRESS_MAX);
        minute_4_progress.setMax(PROGRESS_MAX);
        minute_5_progress.setMax(PROGRESS_MAX);
        minute_6_progress.setMax(PROGRESS_MAX);
        minute_7_progress.setMax(PROGRESS_MAX);
        minute_8_progress.setMax(PROGRESS_MAX);
        minute_9_progress.setMax(PROGRESS_MAX);
        minute_10_progress.setMax(PROGRESS_MAX);
        minute_11_progress.setMax(PROGRESS_MAX);
        minute_21_progress.setMax(PROGRESS_MAX);
        minute_31_progress.setMax(PROGRESS_MAX);
        minute_41_progress.setMax(PROGRESS_MAX);
        minute_51_progress.setMax(PROGRESS_MAX);
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if(!hidden) {
            updateUI();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (type == CanBaseData.CanOilType) {
            updateUI();
        }
    }

    private void updateUI(){

        average_oil_progress.setProgress(bnr_mazda_data.getCurrent_oil());
        average_oil_value_txt.setText(String.valueOf(bnr_mazda_data.getCurrent_oil()));
        i_eloop_oil_pregress.setProgress(bnr_mazda_data.getI_eloop_oil());
        i_eloop_oil_value_txt.setText(String.valueOf(bnr_mazda_data.getI_eloop_oil()));
        recharge_mileage_txt.setText(String.valueOf(bnr_mazda_data.getRecharge_mileage()));

        first_history_progress.setProgress(bnr_mazda_data.getFirst_oil_history());
        second_history_progress.setProgress(bnr_mazda_data.getSecond_oil_history());
        third_history_progress.setProgress(bnr_mazda_data.getThird_oil_history());
        fourth_history_progress.setProgress(bnr_mazda_data.getFourth_oil_history());
        fifth_history_progress.setProgress(bnr_mazda_data.getFifth_oil_history());
        sixth_history_progress.setProgress(bnr_mazda_data.getSixth_oil_history());
        first_history_value_txt.setText(String.valueOf(bnr_mazda_data.getFirst_oil_history()));
        second_history_value_txt.setText(String.valueOf(bnr_mazda_data.getSecond_oil_history()));
        third_history_value_txt.setText(String.valueOf(bnr_mazda_data.getThird_oil_history()));
        fourth_history_value_txt.setText(String.valueOf(bnr_mazda_data.getFourth_oil_history()));
        fifth_history_value_txt.setText(String.valueOf(bnr_mazda_data.getFifth_oil_history()));
        sixth_history_value_txt.setText(String.valueOf(bnr_mazda_data.getSixth_oil_history()));



        minute_1_progress.setProgress(bnr_mazda_data.getMinute_1_oil());
        minute_2_progress.setProgress(bnr_mazda_data.getMinute_2_oil());
        minute_3_progress.setProgress(bnr_mazda_data.getMinute_3_oil());
        minute_4_progress.setProgress(bnr_mazda_data.getMinute_4_oil());
        minute_5_progress.setProgress(bnr_mazda_data.getMinute_5_oil());
        minute_6_progress.setProgress(bnr_mazda_data.getMinute_6_oil());
        minute_7_progress.setProgress(bnr_mazda_data.getMinute_7_oil());
        minute_8_progress.setProgress(bnr_mazda_data.getMinute_8_oil());
        minute_9_progress.setProgress(bnr_mazda_data.getMinute_9_oil());
        minute_10_progress.setProgress(bnr_mazda_data.getMinute_10_oil());
        minute_11_progress.setProgress(bnr_mazda_data.getMinute_11_20_oil());
        minute_21_progress.setProgress(bnr_mazda_data.getMinute_21_30_oil());
        minute_31_progress.setProgress(bnr_mazda_data.getMinute_31_40_oil());
        minute_41_progress.setProgress(bnr_mazda_data.getMinute_41_50_oil());
        minute_51_progress.setProgress(bnr_mazda_data.getMinute_51_60_oil());

        minute_1_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_1_oil()));
        minute_2_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_2_oil()));
        minute_3_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_3_oil()));
        minute_4_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_4_oil()));
        minute_5_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_5_oil()));
        minute_6_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_6_oil()));
        minute_7_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_7_oil()));
        minute_8_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_8_oil()));
        minute_9_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_9_oil()));
        minute_10_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_10_oil()));
        minute_11_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_11_20_oil()));
        minute_21_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_21_30_oil()));
        minute_31_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_31_40_oil()));
        minute_41_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_41_50_oil()));
        minute_51_value_txt.setText(String.valueOf(bnr_mazda_data.getMinute_51_60_oil()));;

    }

    @Override
    public void onClick(View v) {

        switch (v.getId()){

            case R.id.bnr_mazda_oil_current_btn:

                current_oil_layout.setVisibility(View.VISIBLE);
                history_oil_layout.setVisibility(View.GONE);
                every_minute_oil_layout.setVisibility(View.GONE);

                break;

            case R.id.bnr_mazda_oil_history_btn:

                current_oil_layout.setVisibility(View.GONE);
                history_oil_layout.setVisibility(View.VISIBLE);
                every_minute_oil_layout.setVisibility(View.GONE);

                break;


            case R.id.bnr_mazda_oil_every_minute:

                current_oil_layout.setVisibility(View.GONE);
                history_oil_layout.setVisibility(View.GONE);
                every_minute_oil_layout.setVisibility(View.VISIBLE);

                break;

            case R.id.bnr_mazda_oil_main_update:
                bnr_mazda_decoder.callBackOnClick(v);
                break;


        }

    }
}
