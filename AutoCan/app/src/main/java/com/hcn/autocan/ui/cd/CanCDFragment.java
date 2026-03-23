/**
 *
 */
package com.hcn.autocan.ui.cd;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * @author lhr
 *         2018-11-24
 */
public class CanCDFragment extends BaseFragment implements View.OnClickListener, View.OnTouchListener {

    private String TAG = MyContants.TAG + "CanCDFragment_";
    private CanDataBaseDecorder myDecoder;
    private CanBaseData mCanData;

    private TextView tv_cd_status;
    private Button btn_cd_icon;

    private LinearLayout layout_song_name;
    private Button btn_cd_song_name;
    private TextView tv_song_name;

    private LinearLayout layout_album;
    private Button btn_cd_album;
    private TextView tv_album;

    private LinearLayout layout_artist;
    private Button btn_cd_artist;
    private TextView tv_artist;

    private TextView tv_id3_index_msg;

    private TextView tv_current_time;
    private TextView tv_total_time;

    private TextView tv_other_msg;

    private ProgressBar progressbar_time;

    private LinearLayout layout_button;
    private Button btn_play;
    private Button btn_pause;
    private Button btn_pre;
    private Button btn_next;
    private Button btn_seek_up;
    private Button btn_seek_down;
    private Button btn_repeat;
    private Button btn_random;
    private Button btn_temp_one;
    private Button btn_temp_two;
    private Button btn_temp_three;
    private Button btn_temp_four;
    private Button btn_temp_five;
    private Button btn_temp_six;
    private Button btn_temp_seven;
    private Button btn_temp_eight;
    private Button btn_temp_nine;
    private Button btn_temp_ten;

    private HorizontalScrollView layout_scrollv;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        myDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
        mCanData = myDecoder.getCanbusData();
        return R.layout.can_cd_layout;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        tv_cd_status = (TextView) findViewById(R.id.tv_cd_status);

        btn_cd_icon = (Button) findViewById(R.id.btn_cd_icon);
        setListener(btn_cd_icon);

        layout_song_name = (LinearLayout) findViewById(R.id.layout_song_name);
        btn_cd_song_name = (Button) findViewById(R.id.btn_cd_song_name);
        tv_song_name = (TextView) findViewById(R.id.tv_song_name);

        layout_album = (LinearLayout) findViewById(R.id.layout_album);
        btn_cd_album = (Button) findViewById(R.id.btn_cd_album);
        tv_album = (TextView) findViewById(R.id.tv_album);

        layout_artist = (LinearLayout) findViewById(R.id.layout_artist);
        btn_cd_artist = (Button) findViewById(R.id.btn_cd_artist);
        tv_artist = (TextView) findViewById(R.id.tv_artist);

        tv_id3_index_msg = (TextView) findViewById(R.id.tv_id3_index_msg);

        tv_current_time = (TextView) findViewById(R.id.tv_current_time);
        tv_total_time = (TextView) findViewById(R.id.tv_total_time);
        tv_other_msg = (TextView) findViewById(R.id.tv_other_msg);

        progressbar_time = (ProgressBar) findViewById(R.id.progressbar_time);

        btn_play = (Button) findViewById(R.id.btn_play);
        setListener(btn_play);

        btn_pause = (Button) findViewById(R.id.btn_pause);
        setListener(btn_pause);

        btn_pre = (Button) findViewById(R.id.btn_pre);
        setListener(btn_pre);

        btn_next = (Button) findViewById(R.id.btn_next);
        setListener(btn_next);

        btn_seek_up = (Button) findViewById(R.id.btn_seek_up);
        setListener(btn_seek_up);

        btn_seek_down = (Button) findViewById(R.id.btn_seek_down);
        setListener(btn_seek_down);

        btn_repeat = (Button) findViewById(R.id.btn_repeat);
        setListener(btn_repeat);

        btn_random = (Button) findViewById(R.id.btn_random);
        setListener(btn_random);

        btn_temp_one = (Button) findViewById(R.id.btn_temp_one);
        setListener(btn_temp_one);

        btn_temp_two = (Button) findViewById(R.id.btn_temp_two);
        setListener(btn_temp_two);

        btn_temp_three = (Button) findViewById(R.id.btn_temp_three);
        setListener(btn_temp_three);

        btn_temp_four = (Button) findViewById(R.id.btn_temp_four);
        setListener(btn_temp_four);

        btn_temp_five = (Button) findViewById(R.id.btn_temp_five);
        setListener(btn_temp_five);

        btn_temp_six = (Button) findViewById(R.id.btn_temp_six);
        setListener(btn_temp_six);

        btn_temp_seven = (Button) findViewById(R.id.btn_temp_seven);
        setListener(btn_temp_seven);

        btn_temp_eight = (Button) findViewById(R.id.btn_temp_eight);
        setListener(btn_temp_eight);

        btn_temp_nine = (Button) findViewById(R.id.btn_temp_nine);
        setListener(btn_temp_nine);

        btn_temp_ten = (Button) findViewById(R.id.btn_temp_ten);
        setListener(btn_temp_ten);


        layout_button = (LinearLayout) findViewById(R.id.layout_button);

        layout_scrollv = (HorizontalScrollView) findViewById(R.id.layout_scrollv);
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
        if (type == CanBaseData.CanCDType) {
            updateUI();
        }
    }

    CD_Data cd_data;

    private void updateUI() {
        {
            cd_data = myDecoder.getCdData();
            if (cd_data == null) {
                return;
            }
            //update TextView
            updateItemTextView(tv_cd_status, cd_data.getItem_status());
            updateItemTextView(tv_song_name, cd_data.getItem_tv_song_name());
            updateItemTextView(tv_album, cd_data.getItem_tv_song_album());
            updateItemTextView(tv_artist, cd_data.getItem_tv_song_artist());
            updateItemTextView(tv_id3_index_msg, cd_data.getItem_tv_id3_index_msg());
            updateItemTextView(tv_current_time, cd_data.getItem_tv_current_time());
            updateItemTextView(tv_total_time, cd_data.getItem_tv_total_time());
            updateItemTextView(tv_other_msg, cd_data.getItem_other_msg());

            //update button
            updateItemButton(btn_cd_song_name, cd_data.getItem_btn_song_name());
            updateItemButton(btn_cd_icon, cd_data.getItem_icon());
            updateItemButton(btn_cd_album, cd_data.getItem_btn_song_album());
            updateItemButton(btn_cd_artist, cd_data.getItem_btn_song_artist());
            updateItemButton(btn_play, cd_data.getItem_btn_play());
            updateItemButton(btn_pause, cd_data.getItem_btn_pause());
            updateItemButton(btn_pre, cd_data.getItem_btn_pre());
            updateItemButton(btn_next, cd_data.getItem_btn_next());
            updateItemButton(btn_seek_up, cd_data.getItem_btn_seek_up());
            updateItemButton(btn_seek_down, cd_data.getItem_btn_seek_down());
            updateItemButton(btn_repeat, cd_data.getItem_btn_repeat());
            updateItemButton(btn_random, cd_data.getItem_btn_random());
            updateItemButton(btn_play, cd_data.getItem_btn_play());
            updateItemButton(btn_temp_one, cd_data.getItem_btn_temp_one());
            updateItemButton(btn_temp_two, cd_data.getItem_btn_temp_two());
            updateItemButton(btn_temp_three, cd_data.getItem_btn_temp_three());
            updateItemButton(btn_temp_four, cd_data.getItem_btn_temp_four());
            updateItemButton(btn_temp_five, cd_data.getItem_btn_temp_five());
            updateItemButton(btn_temp_six, cd_data.getItem_btn_temp_six());
            updateItemButton(btn_temp_seven, cd_data.getItem_btn_temp_seven());
            updateItemButton(btn_temp_eight, cd_data.getItem_btn_temp_eight());
            updateItemButton(btn_temp_nine, cd_data.getItem_btn_temp_nine());
            updateItemButton(btn_temp_ten, cd_data.getItem_btn_temp_ten());

            //update progress bar
            updateProgressBarItem(progressbar_time, cd_data.getItem_progressbar_time());

            //update view
            updateView(layout_song_name, cd_data.getItem_layout_song_name());
            updateView(layout_album, cd_data.getItem_layout_song_album());
            updateView(layout_artist, cd_data.getItem_layout_song_artist());
        }
    }

    public void updateItemTextView(TextView textView, I_CD_Item item) {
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

    public void updateItemButton(Button btn, I_CD_Item item) {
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

    public void updateProgressBarItem(ProgressBar progressBar, CD_Item_Bar item) {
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

    public void updateView(View v, I_CD_Item item) {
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
            myDecoder.callBackOnCDClick(v);
        }
    }
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (myDecoder != null) {
            myDecoder.callBackOnCDTouch(view, motionEvent);
        }
        return false;
    }
}
