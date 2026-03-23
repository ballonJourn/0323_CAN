package com.hcn.autocan.raise.honda;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class RAISE_12CRV_USBFragment extends BaseFragment implements
        View.OnClickListener {

    public static final String TAG = RAISE_12CRV_USBFragment.class
            .getSimpleName();

    private CanData_Raise_Honda candata_raise_honda;
    private Decoder_RAISE_12CRV decoder_raise_12crv;

    @Override
    protected int setLayoutResouceId() {
        decoder_raise_12crv = (Decoder_RAISE_12CRV) mActivity.getCanService()
                .getBaseDecorder();
        candata_raise_honda = (CanData_Raise_Honda) decoder_raise_12crv.getCanbusData();
        return R.layout.raise_12crv_usb_layout;
    }

    @Override
    protected void initView() {

        usb_state_txt = findViewById(R.id.raise_12crv_usb_state_txt);
        media_info_txt = findViewById(R.id.raise_12crv_media_info_txt);
        folder_txt = findViewById(R.id.raise_12crv_folder_txt);
        playtime_txt = findViewById(R.id.raise_12crv_playtime_txt);
        media_progress_txt = findViewById(R.id.raise_12crv_media_progress_txt);
        current_total_song_txt = findViewById(R.id.raise_12crv_current_total_song_txt);

        UsbPlayBtn = findViewById(R.id.raise_12crv_UsbPlayBtn);
        UsbPauseBtn = findViewById(R.id.raise_12crv_UsbPauseBtn);
        UsbFRBtn = findViewById(R.id.raise_12crv_UsbFRBtn);
        UsbFFBtn = findViewById(R.id.raise_12crv_UsbFFBtn);
        UsbFileUpBtn = findViewById(R.id.raise_12crv_UsbFileUpBtn);
        UsbFileDownBtn = findViewById(R.id.raise_12crv_UsbFileDownBtn);
        UsbPlayBtn.setOnClickListener(this);
        UsbPauseBtn.setOnClickListener(this);
        UsbFRBtn.setOnClickListener(this);
        UsbFFBtn.setOnClickListener(this);
        UsbFileUpBtn.setOnClickListener(this);
        UsbFileDownBtn.setOnClickListener(this);
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            updateUI();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (type == CanBaseData.CanUsbType) {
            updateUI();
        }
    }

    @Override
    public void onClick(View v) {
        decoder_raise_12crv.callBackOnClick(v);
    }

    private TextView usb_state_txt, media_info_txt, folder_txt;
    private TextView playtime_txt, media_progress_txt;
    private TextView current_total_song_txt;
    private Button UsbPlayBtn, UsbPauseBtn, UsbFRBtn, UsbFFBtn, UsbFileUpBtn, UsbFileDownBtn;

    private void updateUI() {

        Log.d(TAG, "updateUI: ");

        if (candata_raise_honda.getUsb_state() == 0) {
            usb_state_txt.setText(getString(R.string.raise_stop_state));
        } else if (candata_raise_honda.getUsb_state() == 1) {
            usb_state_txt.setText(getString(R.string.Jeep_loading));
        } else if (candata_raise_honda.getUsb_state() == 2) {
            usb_state_txt.setText(getString(R.string.raise_device_disconnected));
        } else if (candata_raise_honda.getUsb_state() == 3) {
            usb_state_txt.setText(getString(R.string.raise_device_connected));
        } else if (candata_raise_honda.getUsb_state() == 4) {
            usb_state_txt.setText(getString(R.string.raise_device_playing));
        } else if (candata_raise_honda.getUsb_state() == 5) {
            usb_state_txt.setText(getString(R.string.raise_device_pasue));
        } else if (candata_raise_honda.getUsb_state() == 6) {
            usb_state_txt.setText(getString(R.string.raise_device_other));
        }

        if (candata_raise_honda.getMedia_info() == 1) {
            media_info_txt.setText(getString(R.string.raise_ipod));
        } else if (candata_raise_honda.getMedia_info() == 2) {
            media_info_txt.setText(getString(R.string.bnr_hd_usb));
        } else {
            media_info_txt.setText(getString(R.string.raise_no_media_info));
        }

        if (candata_raise_honda.getFolder() >= 0) {
            folder_txt.setText(candata_raise_honda.getFolder() + "");
        }

        playtime_txt.setText(secToTime(candata_raise_honda.getUsb_minute(), candata_raise_honda.getUsb_second()));

        if (candata_raise_honda.getMedia_progress() >= 0 && candata_raise_honda.getMedia_progress() <= 100) {
            media_progress_txt.setText(candata_raise_honda.getMedia_progress() + getString(R.string.xbs_bnbn_unit_bfb));
        }

        current_total_song_txt.setText(secToSong(candata_raise_honda.getCurrent_song(), candata_raise_honda.getTotal_song()));
    }

    private String secToTime(int minute, int second) {
        String timeStr = null;
        if (minute < 0 || second < 0)
            return "00:00";
        else {
            timeStr = unitFormat(minute) + ":" + unitFormat(second);
        }
        return timeStr;
    }

    private String secToSong(int current, int all) {
        String songStr = null;
        if (current < 0 || all < 0) {
            return "00/00";
        }
        if (current > all) {
            return "00/00";
        } else {
            songStr = unitFormat(current) + "/" + unitFormat(all);
        }
        return songStr;
    }

    private String unitFormat(int i) {
        String retStr = null;
        if (i >= 0 && i < 10)
            retStr = "0" + Integer.toString(i);
        else
            retStr = "" + i;
        return retStr;
    }
}
