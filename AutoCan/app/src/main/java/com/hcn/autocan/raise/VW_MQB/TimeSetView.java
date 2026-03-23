package com.hcn.autocan.raise.VW_MQB;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hcn.autocan.R;

public class TimeSetView extends RelativeLayout implements View.OnClickListener {
    private static final String TAG = "TimeSetView";
    private int minuteStep = 5;

    public void setMinuteStep(int step) {
        this.minuteStep = step;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
        update();
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
        update();
    }

    int minute = 00;
    int hour = 23;

    public TimeSetView(Context context) {
        this(context, null);
    }

    public TimeSetView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TimeSetView(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public TimeSetView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        LayoutInflater.from(context).inflate(R.layout.time_set_view_layout, this, true);
        initView();
    }

    ImageButton ib_hour_up;
    ImageButton ib_hour_down;
    ImageButton ib_minute_up;
    ImageButton ib_minute_down;
    TextView tv_hour;
    TextView tv_minute;

    private void initView() {
        ib_hour_up = findViewById(R.id.ib_hour_up);
        ib_hour_down = findViewById(R.id.ib_hour_down);
        ib_minute_up = findViewById(R.id.ib_minute_up);
        ib_minute_down = findViewById(R.id.ib_minute_down);
        ib_hour_up.setOnClickListener(this);
        ib_hour_down.setOnClickListener(this);
        ib_minute_up.setOnClickListener(this);
        ib_minute_down.setOnClickListener(this);
        tv_hour = findViewById(R.id.tv_hour);
        tv_minute = findViewById(R.id.tv_minute);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.ib_hour_up:
                hour++;
                if (hour >= 24) hour = 0;
                break;
            case R.id.ib_hour_down:
                hour--;
                if (hour <= -1) hour = 23;
                break;
            case R.id.ib_minute_up:
                minute += minuteStep;
                if (minute >= 60) minute = 0;
                break;
            case R.id.ib_minute_down:
                minute -= minuteStep;
                if (minute <= -minuteStep) minute = (60-minuteStep);
                break;
        }
        update();
    }

    public void update() {
        tv_hour.setText("" + hour);
        tv_minute.setText("" + minute);
    }

}
