package com.hcn.autocan.avm;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.raise.baic.BAIC_Data_R;
import com.hcn.autocan.raise.baic.BAIC_Decoder_R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.turnsignal.TurnSignalDataManager;
import com.hcn.base.CanBaseData;
import com.hcn.util.HCNConstants;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import android.Configures.HConfig;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.util.Log;

/**
 * @author lhr
 * @time 2020/11/4
 * @description 睿志诚_车辆信息_串口通讯协议V3.6.pdf
 * 针对睿志诚协议 配合带HCN 360 机器实现转角和转向灯属性设置。
 */

public class RaiseDataDecoder extends AvmDataDecoder{
    private String TAG="RaiseDataDecoder_";
    private  int turn_degree;
    private CanBaseData mCanbusData;
    private  int turn_direction;
    TurnSignalDataManager mTurnSignalDataManager;
    public RaiseDataDecoder(){
        mTurnSignalDataManager =new TurnSignalDataManager();
    }

    public boolean ParseData(byte[] pData, int size){
        // 无特殊说明转向处理用 睿志诚_车辆信息_串口通讯协议V3.6
        // 格式为：2E FD 02 01 10 xx xx
        switch(pData[0]){
            case 0x7D:
                ReadCarMsg(pData,size);
                break;
        }

        return false;
    }

    private void ReadCarMsg(byte[] pData, int size) {
        switch(pData[2]){
            case 0x01://灯光
                int light_width= Util.getData(pData[3],7,7);
                Log.i(TAG,"light width "+light_width);

                int light_near=Util.getData(pData[3],6,6);
                Log.i(TAG,"light_near "+light_near);

                int light_far=Util.getData(pData[3],5,5);
                Log.i(TAG,"light far "+light_far);

               int  light_front_fog=Util.getData(pData[3],2,2);
                Log.i(TAG,"light_front_fog "+light_front_fog);

               int  light_rear_fog=Util.getData(pData[3],1,1);
                Log.i(TAG,"light_rear_fog "+light_rear_fog);

                //加延时 节拍
                int light_left=Util.getData(pData[3],4,4);
                int light_right=Util.getData(pData[3],3,3);
                mTurnSignalDataManager.setLight_right(light_right);
                mTurnSignalDataManager.setLight_left(light_left);
                mTurnSignalDataManager.updateData();
                break;
            case 0x03://车速
                int speed_current=Util.get2byteToInt(pData[4],pData[3])/100;
                Log.i(TAG,"speed_current "+speed_current);
                int speed_average=Util.get2byteToInt(pData[6],pData[5])/100;
                CanApp.GetInstance().getCanService().getBaseDecorder().updateSpeed(speed_average);
                break;
            case 0x04://里程
                break;
            case 0x05://车门
               int  door_front_right=Util.getData(pData[3],7,7);
                Log.i(TAG,"door_front_right "+door_front_right);

                int door_front_left=Util.getData(pData[3],6,6);
                Log.i(TAG,"door_front_left "+door_front_left);

               int  door_rear_right=Util.getData(pData[3],5,5);
                Log.i(TAG,"door_rear_right "+door_rear_right);

                int door_rear_left=Util.getData(pData[3],4,4);
                Log.i(TAG,"door_rear_left "+door_rear_left);

               int  door_rear=Util.getData(pData[3],3,3);
                Log.i(TAG,"door_rear "+door_rear);

               int  door_front=Util.getData(pData[3],2,2);
                Log.i(TAG,"door_front "+door_front);
                break;
            case 0x06://基本信息
               int handbrake=Util.getData(pData[3],0,0);
                Log.i(TAG,"handbrake "+handbrake);
                break;
            case 0x08://转角轨迹
                //如果isHandle360Angle为false 不处理转角
                if (!CanBaseData.isHandle360Angle){
                    return;
                }
                 readAngleInfo(pData,size);
                break;
            case 0x0A:
                break;
        }
    }

    private String old_str_eps = "";
    private void readAngleInfo(byte[] pData, int size) {
        AvmContants.CAR_RAISE_ANGEL_DATA_FROM_0X7D=true;
        int eps= pData[3]&0xff|pData[4]<<8;
        Log.i(TAG,"eps "+eps);
        if(eps>0){
            turn_direction=-1;//右转
            eps=eps/10;
        }else{
            turn_direction=1;
            eps=-(eps/10);
        }
        if(eps >= 54){
            eps=54;
        }

        if (getDirectionFromSetting() == 1) {
            if (turn_direction == -1) {
                turn_direction = 1;
            } else if (turn_direction == 1) {
                turn_direction = -1;
            }
        }

        turn_degree=eps;

        Log.i(TAG,"turn_degree "+turn_degree);
        Log.i(TAG,"turn_direction "+turn_direction);
        String str_eps;
        if(turn_direction==1){
            str_eps=""+((int)eps)*10; //360 左为+
        }else{
            str_eps="-"+((int)eps)*10;//360 右为-
        }
        if (Settings.System.getInt(CanApp.GetInstance().getContentResolver(), HConfig.rev_dynamic_line, 0) == 1) {
            Utility.setSystemProperty(HCNConstants.DYNAMIC_LINE_ANGLE,str_eps);
            if(!old_str_eps.equals(str_eps)) {
                old_str_eps = str_eps;
                Util.setProperties();
            }
        }
    }

    public int getDirectionFromSetting() {
        int derectionFlag = 0;
        try {
            derectionFlag = android.provider.Settings.System.getInt(CanApp.GetInstance().getContentResolver(), "set_direction", 0);

        } catch (Exception e) {
        }
        return derectionFlag;
    }
}
