/**
 *
 */
package com.hcn.autocan.ui.display;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

/**
 * @author lhr
 *         2018-11-24
 */
public class CanDisplayFragment extends BaseFragment implements View.OnClickListener, View.OnTouchListener {

    private String TAG = MyContants.TAG + "CanDisplayFragment_";
    private CanDataBaseDecorder myDecoder;
    private CanBaseData mCanData;

    private TextView tv_display_radio_fm;
    private TextView tv_display_radio_scan;
    private TextView tv_display_radio_auto_select;
    private TextView tv_display_radio_clock;
    private TextView tv_display_music_info;
    private TextView tv_display_music_author;
    private TextView tv_display_music_words;
    private TextView tv_display_music_song;
    private TextView tv_display_status;
    private ImageView iv_display_bg;
    private TextView tv_display_auto_select;
    private TextView tv_display_st_statu;
    private TextView tv_display_scan;
    private TextView tv_display_cd_statu;
    private TextView tv_display_play_statu;
    private TextView tv_display_usb_statu;
    private TextView tv_display_usb_play_statu;
    private TextView tv_display_bt_connect;
    private TextView tv_display_bt_signal;
    private TextView tv_display_bt_power;

    private ScrollView layout_currentScrollView;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        myDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
        mCanData = myDecoder.getCanbusData();
        return R.layout.hw_honda_display;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        tv_display_radio_fm = (TextView) findViewById(R.id.tv_display_radio_fm);
        tv_display_radio_scan = (TextView) findViewById(R.id.tv_display_radio_scan);
        tv_display_radio_auto_select = (TextView) findViewById(R.id.tv_display_radio_auto_select);
        tv_display_radio_clock = (TextView) findViewById(R.id.tv_display_radio_clock);
        tv_display_music_info = (TextView) findViewById(R.id.tv_display_music_info);
        tv_display_music_author = (TextView) findViewById(R.id.tv_display_music_author);
        tv_display_music_words = (TextView) findViewById(R.id.tv_display_music_words);
        tv_display_music_song = (TextView) findViewById(R.id.tv_display_music_song);
        tv_display_status = (TextView) findViewById(R.id.tv_display_status);
        iv_display_bg = (ImageView) findViewById(R.id.iv_display_bg);
        tv_display_auto_select = (TextView) findViewById(R.id.tv_display_auto_select);
        tv_display_st_statu = (TextView) findViewById(R.id.tv_display_st_statu);
        tv_display_scan = (TextView) findViewById(R.id.tv_display_scan);
        tv_display_cd_statu = (TextView) findViewById(R.id.tv_display_cd_statu);
        tv_display_play_statu = (TextView) findViewById(R.id.tv_display_play_statu);
        tv_display_usb_statu = (TextView) findViewById(R.id.tv_display_usb_statu);
        tv_display_usb_play_statu = (TextView) findViewById(R.id.tv_display_usb_play_statu);
        tv_display_bt_connect = (TextView) findViewById(R.id.tv_display_bt_connect);
        tv_display_bt_signal = (TextView) findViewById(R.id.tv_display_bt_signal);
        tv_display_bt_power = (TextView) findViewById(R.id.tv_display_bt_power);

        layout_currentScrollView = (ScrollView) findViewById(R.id.currentScrollView);
        updateUI();
    }
    private void setListener(Button btn){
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
        if (type == CanBaseData.CanDisplay) {
            updateUI();
        }
    }

    Display_Data display_data;

    private void updateUI() {
        {
            display_data = myDecoder.getDisplayData();
            if (display_data == null) {
                return;
            }
            //update TextView
            updateItemTextView(tv_display_radio_fm, display_data.getItem_tv_display_radio_fm());
            updateItemTextView(tv_display_radio_scan, display_data.getItem_tv_display_radio_scan());
            updateItemTextView(tv_display_radio_auto_select, display_data.getItem_tv_display_radio_auto_select());
            updateItemTextView(tv_display_radio_clock, display_data.getItem_tv_display_radio_clock());
            updateItemTextView(tv_display_music_info, display_data.getItem_tv_display_music_info());
            updateItemTextView(tv_display_music_author, display_data.getItem_tv_display_music_author());
            updateItemTextView(tv_display_music_words, display_data.getItem_tv_display_music_words());
            updateItemTextView(tv_display_music_song, display_data.getItem_tv_display_music_song());
            updateItemTextView(tv_display_status, display_data.getItem_tv_status());
            updateItemTextView(tv_display_auto_select, display_data.getItem_tv_auto_select());
            updateItemTextView(tv_display_st_statu, display_data.getItem_tv_st_statu());
            updateItemTextView(tv_display_scan, display_data.getItem_tv_scan());
            updateItemTextView(tv_display_cd_statu, display_data.getItem_tv_cd_statu());
            updateItemTextView(tv_display_play_statu, display_data.getItem_tv_play_statu());
            updateItemTextView(tv_display_usb_statu, display_data.getItem_tv_usb_statu());
            updateItemTextView(tv_display_usb_play_statu, display_data.getItem_tv_usb_play_statu());
            updateItemTextView(tv_display_bt_connect, display_data.getItem_tv_bt_connect());
            updateItemTextView(tv_display_bt_signal, display_data.getItem_tv_bt_signal());
            updateItemTextView(tv_display_bt_power, display_data.getItem_bt_power());


            //update view
            updateView(iv_display_bg, display_data.getItem_iv_display_bg());
        }
    }

    private void updateItemDrawablePadding(Button btn, I_Display_Item item) {
        if (item != null && btn != null) {
            if (item.getBackground() != 0) {
                Drawable drawable = getResources().getDrawable(item.getBackground());
                drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
                btn.setCompoundDrawables(null, null, drawable, null);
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

    public void updateItemTextView(TextView textView, I_Display_Item item) {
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

    public void updateItemButton(Button btn, I_Display_Item item) {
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

    public void updateProgressBarItem(ProgressBar progressBar, Display_Item_Bar item) {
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

    public void updateView(View v, I_Display_Item item) {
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
        Log.i(TAG,"click "+v.getId());
        if(myDecoder!=null){
            myDecoder.callBackOndisplayClick(v);
        }
    }
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (myDecoder != null) {
            myDecoder.callBackOndisplayTouch(view, motionEvent);
        }
        return false;
    }
}
