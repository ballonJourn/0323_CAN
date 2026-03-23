package com.hcn.audioinputsource;

import com.hcn.autocan.CanApp;
import android.Configures.HConfig;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.media.AudioManager;
import android.os.IBinder;
import android.os.RemoteException;
import android.provider.Settings;
import android.sourceservice.ExtAudioMuxer;
import android.util.Log;
import android.sourceservice.ExtAudioMuxer;
import com.hcn.audioinputsource.IAudioInputService;

/**
 * Created by lhr on 2020/9/4.
 */

public class AuxAudioManager {
    private String TAG = "AuxAudioManager_";
    private IAudioInputService mAudioService;

    private AuxAudioManager() {

    }

    /**
     * 内部类方式 没调 getInstance 用则不初始化
     */
    public static class AudioManagerHolder {
        private static AuxAudioManager instance = new AuxAudioManager();
    }

    public static AuxAudioManager getInstance() {
        return AudioManagerHolder.instance;
    }

    public boolean isInternalAudio() {
        int mAudioStatus = Settings.System.getInt(CanApp.GetInstance().getContentResolver(), HConfig.aux_audio_status, 0);
        Log.i(TAG, "check isInternalAudio " + mAudioStatus);
        Log.i(TAG, "check ExtAudioAvailable " + ExtAudioMuxer.ExtAudioAvailable);
        //有外挂ASP,DSP不创建线程,Aux音频开关为关也不启动录音服务.
        if (ExtAudioMuxer.ExtAudioAvailable || mAudioStatus <= 0) {
            return false;
        }
        Log.d(TAG, "isInternalAudio=" + mAudioStatus);
        return true;
    }

    public void bindAndAuxRecord() {
        if (isInternalAudio()) {
            Intent mAudioIntent = new Intent();
            ComponentName mAudioComponent = new ComponentName("com.hcn.audioinputsource",
                    "com.hcn.audioinputsource.AudioInputSourceService");
            mAudioIntent.setComponent(mAudioComponent);
            CanApp.GetInstance().getApplicationContext().bindService(mAudioIntent, mAudioServiceConnection, Context.BIND_AUTO_CREATE);
        }

    }

    public void unbindAndStopAuxRecord() {
        stopAuxRecord();
        if (mAudioServiceConnection != null && mAudioService != null) {
            CanApp.GetInstance().getApplicationContext().unbindService(mAudioServiceConnection);
        }
    }
    private int stream_type= AudioManager.STREAM_MUSIC;
    public void startAuxRecord(int stream_type) {
        this.stream_type=stream_type;
        if(mAudioService==null){
            bindAndAuxRecord();
            return;
        }
        if (null != mAudioService) {
            try {
                Log.i(TAG, "start aux record");
                mAudioService.startAuxRecord(stream_type);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    public void stopAuxRecord() {
        if (null != mAudioService) {
            try {
                Log.i(TAG, "stop aux record");
                mAudioService.stopAuxRecord();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private ServiceConnection mAudioServiceConnection = new ServiceConnection() {
        // 此方法在系统建立服务连接时调用
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.i(TAG, "record onServiceConnected ");
            mAudioService = IAudioInputService.Stub.asInterface(service);
            //进入时服务启动需时间，界面已显示，需服务bind成功后开启音频.
           startAuxRecord(stream_type);
        }

        // 此方法在销毁服务连接时调用
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mAudioService=null;
            Log.i(TAG, "AuxAudioManager onServiceDisconnected");
        }
    };

    public void onDestroy() {
        unbindAndStopAuxRecord();
        mAudioService = null;
    }
}
