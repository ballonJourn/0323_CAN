/**
 *
 */
package com.hcn.autocan.ui.oil;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

/**
 * @author hkh 2021/10/27.
 *
 */
public class CanOILFragment extends BaseFragment implements View.OnClickListener, View.OnTouchListener {

    private String TAG = MyContants.TAG + "CanOILFragment_";
    private CanDataBaseDecorder myDecoder;
    private CanBaseData mCanData;

    private RelativeLayout currentPageLayout;
    private LinearLayout instantLayout;
    private LinearLayout currentAveOillayout;
    private LinearLayout lastAveOillayout;
    private LinearLayout averageOillayout;
    private LinearLayout driveDistancelayout;
    private LinearLayout averageSpeedlayout;
    private RelativeLayout historyPageLayout;
    private LinearLayout historyLayout1;
    private LinearLayout historyLayout2;
    private LinearLayout historyLayout3;
    private LinearLayout historyLayout4;
    private LinearLayout historyLayout5;
    private LinearLayout historyLayout6;
    private LinearLayout historyLayout7;
    private LinearLayout historyLayout8;
    private LinearLayout historyLayout9;
    private LinearLayout historyLayout10;
    private LinearLayout historyLayout11;
    private LinearLayout historyLayout12;
    private LinearLayout historyLayout13;
    private LinearLayout historyLayout14;
    private LinearLayout historyLayout15;

    private TextView instantOilTitle;
    private TextView instantOilVaule;
    private TextView currentAverOilTitle;
    private TextView currentAverOilValue;
    private TextView lastAverOilTitle;
    private TextView lastAverOilValue;
    private TextView averageOilTitle;
    private TextView averageOilValue;
    private TextView driveDistanceTitle;
    private TextView driveDistanceValue;
    private TextView tripATitle;
    private TextView tripAValue;
    private TextView averageSpeedTitle;
    private TextView averageSpeedValue;
    private TextView timeTitle;
    private TextView timeTitleValue;

    private TextView flpa;
    private TextView fltemp;

    private TextView historyTitle1;
    private TextView historyOilValue1;
    private TextView historyDistance1;
    private TextView historyTitle2;
    private TextView historyOilValue2;
    private TextView historyDistance2;
    private TextView historyTitle3;
    private TextView historyOilValue3;
    private TextView historyDistance3;
    private TextView historyTitle4;
    private TextView historyOilValue4;
    private TextView historyDistance4;
    private TextView historyTitle5;
    private TextView historyOilValue5;
    private TextView historyDistance5;
    private TextView historyTitle6;
    private TextView historyOilValue6;
    private TextView historyDistance6;
    private TextView historyTitle7;
    private TextView historyOilValue7;
    private TextView historyDistance7;
    private TextView historyTitle8;
    private TextView historyOilValue8;
    private TextView historyDistance8;
    private TextView historyTitle9;
    private TextView historyOilValue9;
    private TextView historyDistance9;
    private TextView historyTitle10;
    private TextView historyOilValue10;
    private TextView historyDistance10;
    private TextView historyTitle11;
    private TextView historyOilValue11;
    private TextView historyDistance11;
    private TextView historyTitle12;
    private TextView historyOilValue12;
    private TextView historyDistance12;
    private TextView historyTitle13;
    private TextView historyOilValue13;
    private TextView historyDistance13;
    private TextView historyTitle14;
    private TextView historyOilValue14;
    private TextView historyDistance14;
    private TextView historyTitle15;
    private TextView historyOilValue15;
    private TextView historyDistance15;

    private ProgressBar instantOilProBar;
    private ProgressBar currentOilProBar;
    private ProgressBar lastAverOilProBar;
    private ProgressBar averageOilProBar;
    private ProgressBar historyProBar1;
    private ProgressBar historyProBar2;
    private ProgressBar historyProBar3;
    private ProgressBar historyProBar4;
    private ProgressBar historyProBar5;
    private ProgressBar historyProBar6;
    private ProgressBar historyProBar7;
    private ProgressBar historyProBar8;
    private ProgressBar historyProBar9;
    private ProgressBar historyProBar10;
    private ProgressBar historyProBar11;
    private ProgressBar historyProBar12;
    private ProgressBar historyProBar13;
    private ProgressBar historyProBar14;
    private ProgressBar historyProBar15;

    private TextView currentTitle_Array[] = {instantOilTitle, currentAverOilTitle, lastAverOilTitle, driveDistanceTitle};
    private int currentTitleID_Array[] = {R.id.instantOilTitle, R.id.currentAverOilTitle, R.id.lastAverOilTitle, R.id.driveDistanceTitle};

    private TextView currentVaule_Array[] = {instantOilVaule, currentAverOilValue, lastAverOilValue, averageOilValue};
    private int currentVauleID_Array[] = {R.id.instantOilVaule, R.id.currentAverOilValue, R.id.lastAverOilValue, R.id.averageOilValue};

    private ProgressBar currentProgressBar_Array[] = {instantOilProBar, currentOilProBar, lastAverOilProBar, averageOilProBar};
    private int currentProgressBarID_Array[] = {R.id.instantOilProBar, R.id.currentOilProBar, R.id.lastAverOilProBar, R.id.averageOilProBar};

    private LinearLayout currentLinearLayout_Array[] = {instantLayout, currentAveOillayout, lastAveOillayout, averageOillayout};
    private int currentLinearLayoutID_Array[] = {R.id.instantLayout, R.id.currentAveOillayout, R.id.lastAveOillayout, R.id.averageOillayout};

    private TextView historyTitle_Array[] = {historyTitle1, historyTitle2, historyTitle3, historyTitle4, historyTitle5
            , historyTitle6, historyTitle7, historyTitle8, historyTitle9, historyTitle10
            , historyTitle11, historyTitle12, historyTitle13, historyTitle14, historyTitle15};

    private int historyTitleID_Array[] = {R.id.historyTitle1, R.id.historyTitle2, R.id.historyTitle3, R.id.historyTitle4, R.id.historyTitle5
            , R.id.historyTitle6, R.id.historyTitle7, R.id.historyTitle8, R.id.historyTitle9, R.id.historyTitle10
            , R.id.historyTitle11, R.id.historyTitle12, R.id.historyTitle13, R.id.historyTitle14, R.id.historyTitle15};

    private TextView historyOilValue_Array[] = {historyOilValue1, historyOilValue2, historyOilValue3, historyOilValue4, historyOilValue5
            , historyOilValue6, historyOilValue7, historyOilValue8, historyOilValue9, historyOilValue10
            , historyOilValue11, historyOilValue12, historyOilValue13, historyOilValue14, historyOilValue15};

    private int historyOilValueID_Array[] = {R.id.historyOilValue1, R.id.historyOilValue2, R.id.historyOilValue3, R.id.historyOilValue4, R.id.historyOilValue5
            , R.id.historyOilValue6, R.id.historyOilValue7, R.id.historyOilValue8, R.id.historyOilValue9, R.id.historyOilValue10
            , R.id.historyOilValue11, R.id.historyOilValue12, R.id.historyOilValue13, R.id.historyOilValue14, R.id.historyOilValue15};

    private TextView historyDistance_Array[] = {historyDistance1, historyDistance2, historyDistance3, historyDistance4, historyDistance5
            , historyDistance6, historyDistance7, historyDistance8, historyDistance9, historyDistance10
            , historyDistance11, historyDistance12, historyDistance13, historyDistance14, historyDistance15};

    private int historyDistanceID_Array[] = {R.id.historyDistance1, R.id.historyDistance2, R.id.historyDistance3, R.id.historyDistance4, R.id.historyDistance5
            , R.id.historyDistance6, R.id.historyDistance7, R.id.historyDistance8, R.id.historyDistance9, R.id.historyDistance10
            , R.id.historyDistance11, R.id.historyDistance12, R.id.historyDistance13, R.id.historyDistance14, R.id.historyDistance15};

    private LinearLayout LinearLayout_Array[] = {historyLayout1, historyLayout2, historyLayout3, historyLayout4, historyLayout5
            , historyLayout6, historyLayout7, historyLayout8, historyLayout9, historyLayout10
            , historyLayout11, historyLayout12, historyLayout13, historyLayout14, historyLayout15};

    private int LinearLayoutID_Array[] = {R.id.historyLayout1, R.id.historyLayout2, R.id.historyLayout3, R.id.historyLayout4, R.id.historyLayout5
            , R.id.historyLayout6, R.id.historyLayout7, R.id.historyLayout8, R.id.historyLayout9, R.id.historyLayout10
            , R.id.historyLayout11, R.id.historyLayout12, R.id.historyLayout13, R.id.historyLayout14, R.id.historyLayout15};

    private ProgressBar historyProBar_Array[] = {historyProBar1, historyProBar2, historyProBar3, historyProBar4, historyProBar5
            , historyProBar6, historyProBar7, historyProBar8, historyProBar9, historyProBar10
            , historyProBar11, historyProBar12, historyProBar13, historyProBar14, historyProBar15};

    private int historyProBarID_Array[] = {R.id.historyProBar1, R.id.historyProBar2, R.id.historyProBar3, R.id.historyProBar4, R.id.historyProBar5
            , R.id.historyProBar6, R.id.historyProBar7, R.id.historyProBar8, R.id.historyProBar9, R.id.historyProBar10
            , R.id.historyProBar11, R.id.historyProBar12, R.id.historyProBar13, R.id.historyProBar14, R.id.historyProBar15};

    private Button historyBtn;
    private Button history2Btn;
    private Button curCanInfo;

    public CanOILFragment() {
    }

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        myDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
        mCanData = myDecoder.getCanbusData();
        return R.layout.can_oil_layout;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub

        currentPageLayout = (RelativeLayout) findViewById(R.id.currentPageLayout);
        historyPageLayout = (RelativeLayout) findViewById(R.id.historyPageLayout);

        driveDistancelayout = (LinearLayout) findViewById(R.id.driveDistancelayout);
        driveDistanceTitle = (TextView) findViewById(R.id.driveDistanceTitle);
        driveDistanceValue = (TextView) findViewById(R.id.driveDistanceValue);
        tripATitle = (TextView) findViewById(R.id.tripATitle);
        tripAValue = (TextView) findViewById(R.id.tripAValue);

        averageSpeedlayout = (LinearLayout) findViewById(R.id.averageSpeedlayout);
        averageSpeedTitle = (TextView) findViewById(R.id.averageSpeedTitle);
        averageSpeedValue = (TextView) findViewById(R.id.averageSpeedValue);
        timeTitle = (TextView) findViewById(R.id.timeTitle);
        timeTitleValue = (TextView) findViewById(R.id.timeTitleValue);

        flpa = (TextView) findViewById(R.id.flpa);
        fltemp = (TextView) findViewById(R.id.fltemp);

        setFindView(currentTitle_Array, currentTitleID_Array, currentTitle_Array.length);
        setFindView(currentVaule_Array, currentVauleID_Array, currentVaule_Array.length);
        setFindView(currentProgressBar_Array, currentProgressBarID_Array, currentProgressBar_Array.length);
        setFindView(currentLinearLayout_Array, currentLinearLayoutID_Array, currentLinearLayout_Array.length);

        setFindView(historyTitle_Array, historyTitleID_Array, historyTitle_Array.length);
        setFindView(historyOilValue_Array, historyOilValueID_Array, historyOilValue_Array.length);
        setFindView(historyDistance_Array, historyDistanceID_Array, historyDistance_Array.length);
        setFindView(LinearLayout_Array, LinearLayoutID_Array, LinearLayout_Array.length);
        setFindView(historyProBar_Array, historyProBarID_Array, historyDistance_Array.length);

        historyBtn = (Button) findViewById(R.id.historyBtn);
        history2Btn = (Button) findViewById(R.id.history2Btn);
        setListener(historyBtn);
        setListener(history2Btn);

        curCanInfo = (Button) findViewById(R.id.curCanInfo);
        setListener(curCanInfo);

        updateUI();
    }

    private void setFindView(LinearLayout[] View_array, int[] ViewID_array, int count) {
        for (int i = 0; i < count; i++) {
            View_array[i] = findViewById(ViewID_array[i]);
        }
    }

    private void setFindView(ProgressBar[] View_array, int[] ViewID_array, int count) {
        for (int i = 0; i < count; i++) {
            View_array[i] = findViewById(ViewID_array[i]);
        }
    }

    private void setFindView(TextView[] View_array, int[] ViewID_array, int count) {
        for (int i = 0; i < count; i++) {
            View_array[i] = findViewById(ViewID_array[i]);
        }
    }

    private void setListener(Button btn) {
        if (btn != null) {
            btn.setOnClickListener(this);
            btn.setOnTouchListener(this);
        }
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (!hidden) {
            updateUI();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (type == CanBaseData.CanOilType) {
            updateUI();
        }
    }

    OIL_Data oil_data;

    private void updateUI() {
        {

            oil_data = myDecoder.getOilData();
            if (oil_data == null) {
                return;
            }
            //update Current TextView
            updateItemTextViewCurrentTitle(currentTitle_Array, oil_data, currentTitle_Array.length);
            updateItemTextViewCurrentValue(currentVaule_Array, oil_data, currentVaule_Array.length);
            updateItemTextViewCurrentProBar(currentProgressBar_Array, oil_data, currentProgressBarID_Array.length);
            updateItemTextViewCurrentLinearLayout(currentLinearLayout_Array, oil_data, currentLinearLayout_Array.length);

            updateItemTextView(driveDistanceTitle, oil_data.getItem_drive_distance_title());
            updateItemTextView(driveDistanceValue, oil_data.getItem_drive_distance_vaule());
            updateItemTextView(tripATitle, oil_data.getItem_tripA_title());
            updateItemTextView(tripAValue, oil_data.getItem_tripA_vaule());
            updateItemTextView(averageSpeedTitle, oil_data.getItem_average_speed_title());
            updateItemTextView(averageSpeedValue, oil_data.getItem_average_speed_vaule());
            updateItemTextView(timeTitle, oil_data.getItem_time_title());
            updateItemTextView(timeTitleValue, oil_data.getItem_time_vaule());
            updateItemTextView(flpa, oil_data.getItem_flpa_title());
            updateItemTextView(fltemp, oil_data.getItem_fltemp_title());

            //update History TextView
            updateItemTextViewHistoryTitle(historyTitle_Array, oil_data, historyTitle_Array.length);
            updateItemTextViewHistoryValue(historyOilValue_Array, oil_data, historyOilValue_Array.length);
            updateItemTextViewHistoryDistance(historyDistance_Array, oil_data, historyDistance_Array.length);
            updateItemTextViewHistoryProBar(historyProBar_Array, oil_data, historyProBar_Array.length);
            updateItemTextViewHistoryLinearLayout(LinearLayout_Array, oil_data, LinearLayout_Array.length);

            //update button
            updateItemButton(historyBtn, oil_data.getItem_btn_historyBtn());
            updateItemButton(history2Btn, oil_data.getItem_btn_history2Btn());
            updateItemButton(curCanInfo, oil_data.getItem_btn_curCanInfo());

            //update layout view
            updateView(currentPageLayout, oil_data.getItem_layout_current_page());
            updateView(historyPageLayout, oil_data.getItem_layout_history_page());
            updateView(driveDistancelayout, oil_data.getItem_layout_drive_distance());
            updateView(averageSpeedlayout, oil_data.getItem_layout_average_speed());
        }
    }

    private void updateItemTextViewCurrentLinearLayout(LinearLayout[] LinearLayout_array, OIL_Data oil_data, int length) {
        LinearLayout mLinearLayout = null;
        I_OIL_Item item = null;
        OIL_Data_Current mOIL_Data_Current = null;

        for (int i = 0; i < length; i++) {
            mLinearLayout = LinearLayout_array[i];
            mOIL_Data_Current = oil_data.getList_item_Current().get(i);
            if (mOIL_Data_Current != null) {
                item = mOIL_Data_Current.getItem_layout();
                updateView(mLinearLayout, item);
            }
        }
    }

    private void updateItemTextViewCurrentProBar(ProgressBar[] ProgressBar_array, OIL_Data oil_data, int length) {
        ProgressBar progressBar = null;
        OIL_Item_Bar item = null;
        OIL_Data_Current mOIL_Data_Current = null;

        for (int i = 0; i < length; i++) {
            progressBar = ProgressBar_array[i];
            mOIL_Data_Current = oil_data.getList_item_Current().get(i);
            if (mOIL_Data_Current != null) {
                item = mOIL_Data_Current.getItem_progressbar();
                updateProgressBarItem(progressBar, item);
            }
        }
    }

    private void updateItemTextViewCurrentValue(TextView[] Vaule_array, OIL_Data oil_data, int length) {
        TextView textView = null;
        I_OIL_Item item = null;
        OIL_Data_Current mOIL_Data_Current = null;

        for (int i = 0; i < length; i++) {
            textView = Vaule_array[i];
            mOIL_Data_Current = oil_data.getList_item_Current().get(i);
            if (mOIL_Data_Current != null) {
                item = mOIL_Data_Current.getItem_oil_vaule();
                updateItemTextView(textView, item);
            }
        }
    }

    private void updateItemTextViewCurrentTitle(TextView[] Title_array, OIL_Data oil_data, int length) {
        TextView textView = null;
        I_OIL_Item item = null;
        OIL_Data_Current mOIL_Data_Current = null;

        for (int i = 0; i < length; i++) {
            textView = Title_array[i];
            mOIL_Data_Current = oil_data.getList_item_Current().get(i);
            if (mOIL_Data_Current != null) {
                item = mOIL_Data_Current.getItem_oil_title();
                updateItemTextView(textView, item);
            }
        }
    }

    private void updateItemTextViewHistoryLinearLayout(LinearLayout[] Layout_array, OIL_Data oil_data, int length) {
        LinearLayout mLinearLayout = null;
        I_OIL_Item item = null;
        OIL_Data_History mOIL_Data_History = null;

        for (int i = 0; i < length; i++) {
            mLinearLayout = Layout_array[i];
            mOIL_Data_History = oil_data.getList_item_Histroy().get(i);
            if (mOIL_Data_History != null) {
                item = mOIL_Data_History.getItem_layout();
                updateView(mLinearLayout, item);
            }
        }
    }

    private void updateItemTextViewHistoryProBar(ProgressBar[] ProBar_array, OIL_Data oil_data, int length) {
        ProgressBar progressBar = null;
        OIL_Item_Bar item = null;
        OIL_Data_History mOIL_Data_History = null;

        for (int i = 0; i < length; i++) {
            progressBar = ProBar_array[i];
            mOIL_Data_History = oil_data.getList_item_Histroy().get(i);
            if (mOIL_Data_History != null) {
                item = mOIL_Data_History.getItem_progressbar();
                updateProgressBarItem(progressBar, item);
            }
        }
    }

    private void updateItemTextViewHistoryDistance(TextView[] Distance_array, OIL_Data oil_data, int length) {
        TextView textView = null;
        I_OIL_Item item = null;
        OIL_Data_History mOIL_Data_History = null;

        for (int i = 0; i < length; i++) {
            textView = Distance_array[i];
            mOIL_Data_History = oil_data.getList_item_Histroy().get(i);
            if (mOIL_Data_History != null) {
                item = mOIL_Data_History.getItem_mileage_vaule();
                updateItemTextView(textView, item);
            }
        }
    }

    private void updateItemTextViewHistoryValue(TextView[] Value_array, OIL_Data oil_data, int length) {
        TextView textView = null;
        I_OIL_Item item = null;
        OIL_Data_History mOIL_Data_History = null;

        for (int i = 0; i < length; i++) {
            textView = Value_array[i];
            mOIL_Data_History = oil_data.getList_item_Histroy().get(i);
            if (mOIL_Data_History != null) {
                item = mOIL_Data_History.getItem_oil_vaule();
                updateItemTextView(textView, item);
            }
        }
    }

    private void updateItemTextViewHistoryTitle(TextView[] Title_array, OIL_Data oil_data, int length) {
        TextView textView = null;
        I_OIL_Item item = null;
        OIL_Data_History mOIL_Data_History = null;

        for (int i = 0; i < length; i++) {
            textView = Title_array[i];
            mOIL_Data_History = oil_data.getList_item_Histroy().get(i);
            if (mOIL_Data_History != null) {
                item = mOIL_Data_History.getItem_oil_title();
                updateItemTextView(textView, item);
            }
        }
    }

    public void updateItemTextView(TextView textView, I_OIL_Item item) {
        if (item != null && textView != null) {
            if (item.getBackground() != 0) {
                textView.setBackground(getResources().getDrawable(item.getBackground()));
            }
            if (item.getVisible()) {
                textView.setVisibility(View.VISIBLE);
            } else {
                textView.setVisibility(View.GONE);
            }
            if (item.getText() != null) {
                textView.setText(item.getText());
            }
            if (item.getTextSize() != 0) {
                textView.setTextSize(item.getTextSize());
            }
        }
    }

    public void updateItemButton(Button btn, I_OIL_Item item) {
        if (item != null && btn != null) {
            if (item.getBackground() != 0) {
                btn.setBackground(getResources().getDrawable(item.getBackground()));
            }
            if (item.getVisible()) {
                btn.setVisibility(View.VISIBLE);
            } else {
                btn.setVisibility(View.GONE);
            }
            if (item.getText() != null) {
                btn.setText(item.getText());
            }
            if (item.getTextSize() != 0) {
                btn.setTextSize(item.getTextSize());
            }
        }
    }

    public void updateProgressBarItem(ProgressBar progressBar, OIL_Item_Bar item) {
        {
            if (item != null && progressBar != null) {

                if (item.getBackground() != 0) {
                    progressBar.setBackground(getResources().getDrawable(item.getBackground()));
                }
                if (item.getVisible()) {
                    progressBar.setVisibility(View.VISIBLE);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
                progressBar.setMax(item.getProgress_max());
                progressBar.setProgress(item.getProgress());
            }
        }
    }

    public void updateView(View v, I_OIL_Item item) {
        if (v != null && item != null) {
            if (item.getBackground() != 0) {
                item.setBackground(item.getBackground());
            }
            if (item.getVisible()) {
                v.setVisibility(View.VISIBLE);
            } else {
                v.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        Log.i(TAG, "click " + v.getId());
        if (myDecoder != null) {
            myDecoder.callBackOnOILClick(v);
        }
    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (myDecoder != null) {
            myDecoder.callBackOnOILTouch(view, motionEvent);
        }
        return false;
    }
}
