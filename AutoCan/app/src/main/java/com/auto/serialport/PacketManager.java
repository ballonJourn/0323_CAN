package com.auto.serialport;

import android.util.Log;

import com.hcn.util.Util;

public class PacketManager {
    /**
     * 0x2E DataType Length Data0 Data1... Datan CHK
     * CHK=(SUM(DataType, Length, Data0,…Datan )^0xFF)
     * ACK=0xFF
     */
    public static final short HEAD_2E_STANDARD = 0x00;

    /**
     * 0xfd len DataType Data0...Datan CHK
     * CHK = FrameSize + DataType + Data 0 + ...+Data n
     * No ACK
     * 不裁剪协议头
     */
    public static final short HEAD_FD_STANDARD = 0x01;

    /**
     * 0xfd len DataType Data0...Datan CHKH CHKL
     * CHK = FrameSize + DataType + Data 0 + ...+Data n
     * No ACK
     */
    public static final short HEAD_FD_TWO_CHK = 0x02;

    /**
     * HIWORLD  Mazda 14M3  13S7
     * 0xFD Data0 Data1 Data2 Data3 CHK(Data0+Data1+Data2+Data3)
     * 0xFC Len Data0 Data1 CHK(LEN+Data0+Data1)
     * No ACK
     */
    public static final short HEAD_FD_AND_FC = 0x03;

    /**
     * HIWORLD  12 CRV
     * 0xAA 0x55 Len DataType Data0 Data1...Datan CHK
     * CHK=(Len+Data0+Data1...+Datan)&0xFF-1
     * ACK=0xAA 0x55 0x01 0xFF DataType CHK
     */
    public static final short HEAD_AA55 = 0x04;

    /**
     * HIWORLD
     * 0x5A 0xA5 Len DataType Data0 Data1...Datan CHK
     * CHK=(Len+Data0+Data1...+Datan)&0xFF-1
     * ACK=0xAA 0x55 0x01 0xFF DataType CHK
     */
    public static final short HEAD_5AA5 = 0x05;

    /**
     * Dual
     * 0x03 DataType Data1 Data2...Data7 CHK 0x30
     * CHK=0x03+DataType+Data1+Data2...+Data7
     * 0x03 DataType Data1 Data2 Data3 CHK 0x30
     * CHK=0x03+DataType+Data1+Data2+Data3
     */
    public static final short HEAD_0x03 = 0x06;

    /**
     * read front 10 bytes
     */
    public static final short HEAD_NONE = 0x07;

    /**
     * LZ AUDI A3/A4/TT
     * 0xAA 0x55 Len DataType Data0 Data1...Datan CHK
     * CHK=Len & ID＋Data1+…+Daten -1
     * ACK=0xAA 0x55 0x01 0xFF DataType CHK
     * 注; CAN to DVD AA55 ,DVD to CAN 55AA
     */
    public static final short HEAD_AA55_55AA = 0x08;


    /**
     * HIWORLD
     * 0x5A 0xA5 Len DataType Data0 Data1...Datan CHK
     * < Len = n+2 >
     * CHK=(Len+ComId+Data0+Data1...+Datan)&0xFF-1
     * ACK=0xAA 0x55 0x01 0xFF DataType CHK
     */
    public static final short HEAD_5AA5_LENGTH = 0x09;

    /**
     * yuanxing
     * 0x2E DataType Length Data0 Data1... Datan CHK
     * CHK=(SUM(DataType, Length, Data0,…Datan )^0xFF)
     * ACK=0xFF
     * SEND HEAD 0x1A
     */
    public static final short HEAD_2E_1A = 0x10;


    /**
     * hujiasheng
     * 0xFD DataType
     * ACK=0xFF
     * SEND NONE HEAD
     */

    public static final short HEAD_FD_NONE = 0x11;

    public static final short ACK = 0x00;
    public static boolean NEED_ACK = true;
    public static final short NACK_CHKSUM = 0x01;

    private int packetType = HEAD_2E_STANDARD;
    private int mBaudrate = 38400;

    private int chksum = 0, framelen = 0;
    private byte[] frameInfo = new byte[255];
    private int frameCount = 0;
    private int decodeIndex = 0;

    private UnpackCallBack mUnpackCallBack = null;

    public int getPacketType() {
        return packetType;
    }
    public void setPacketType(int packetType) {
        this.packetType = packetType;
    }

    public int getBaudrate() {
        return mBaudrate;
    }

    public void setBaudrate(int mBaudrate) {
        this.mBaudrate = mBaudrate;
    }

    public interface UnpackCallBack {
        void onUnpackData(int result, byte ack, byte[] data, int len);
    }

    public void registerUnpackCallBack(UnpackCallBack callBack) {
        if (callBack != null) {
            mUnpackCallBack = callBack;
        }
    }

    public void unregisterUnpackCallBack(UnpackCallBack callBack) {
        mUnpackCallBack = null;
    }

    public void unpack(int data) {
        switch (packetType) {
            case HEAD_2E_STANDARD:
            case HEAD_2E_1A:
                unpackHead_2E_Standard(data);
                break;
            case HEAD_FD_STANDARD:
                unpackHead_FD_Standard(data);
                break;
            case HEAD_FD_TWO_CHK:
                unpackHead_FD_TWO_CHK(data);
                break;
            case HEAD_FD_AND_FC:
                unpackHead_FD_AND_FC(data);
                break;
            case HEAD_AA55:
                unpackHead_AA55(data);
                break;
            case HEAD_5AA5:
                unpackHead_5AA5(data);
                break;
            case HEAD_0x03:
                unpackHead_0x03(data);
                break;
            case HEAD_NONE:
                unpackNone(data);
                break;
            case HEAD_AA55_55AA:
                unpackHead_AA55_55AA(data);
                break;
            case HEAD_5AA5_LENGTH:
                unpackHead_5AA5_Length(data);
                break;
            case HEAD_FD_NONE:
                unpackHead_FD_Standard(data);
                break;
        }
    }

    public byte[] pack(byte[] data, int len) {
        if (data == null || len == 0x00) {
            return null;
        }
        byte[] packet = null;
        switch (packetType) {
            case HEAD_2E_STANDARD:
                packet = packHead_2E_Standard(data, len);
                break;
            case HEAD_FD_STANDARD:
                packet = packHead_FD_Standard(data, len);
                break;
            case HEAD_FD_TWO_CHK:
                packet = packHead_FD_TWO_CHK(data, len);
                break;
            case HEAD_FD_AND_FC:
                packet = packHead_FD_AND_FC(data, len);
                break;
            case HEAD_AA55:
                packet = packHead_AA55(data, len);
                break;
            case HEAD_5AA5:
            case HEAD_5AA5_LENGTH:
                packet = packHead_5AA5(data, len);
                break;
            case HEAD_NONE:
                packet = data;
                break;
            case HEAD_AA55_55AA:
                packet = packHead_AA55_55AA(data, len);
                break;
            case HEAD_2E_1A:
                packet = packHead_2E_1A(data, len);
                break;
            case HEAD_FD_NONE:
                packet = data;
                break;
        }
        return packet;
    }

    //beg-----------------------------------------------------
    private void unpackHead_2E_Standard(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0x2E) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1://DataType
                decodeIndex = 2;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                break;
            case 2:// len
                framelen = data; //长度不能为0 不然会越界。
                if ((framelen > frameInfo.length - 4)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    decodeIndex = 3;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                }
                break;
            case 3:// 数据
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 0) {
                    decodeIndex = 4;
                }
                break;
            case 4:
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                if (((chksum ^ 0xFF) & 0xFF) == data) {
                    if (mUnpackCallBack != null) {
                        byte[] frameData = new byte[(frameInfo[2]&0xFF) + 2];
                        System.arraycopy(frameInfo, 0x01, frameData, 0x00, frameData.length);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0xFF, frameData, frameData.length);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0xF0, null, 0x00);
                    }
                    Log.d("LBW", "checksum error!!!"+((chksum ^ 0xFF) & 0xFF));
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private byte[] packHead_2E_Standard(byte[] data, int len) {
        int realLen=data[1] + 0x04;//兼容len发错的情况
        byte[] realData = new byte[realLen];
        short checksum = 0x00;
        realData[0] = 0x2E;
        if (len>realLen-2){
            Log.e("CanService","packHead_2E_Standard len Error!!!");
            System.arraycopy(data, 0, realData, 1, data[1]+2);
        }else{
            System.arraycopy(data, 0, realData, 1, len);
        }
        for (int i = 1; i <= realData.length-2; i++) {
            checksum += realData[i];
        }
        realData[realLen -1] = (byte) (checksum ^ 0xFF);
        return realData;
    }


    private byte[] packHead_2E_1A(byte[] data, int len) {
        int realLen=data[1] + 0x04;//兼容len发错的情况
        byte[] realData = new byte[realLen];
        short checksum = 0x00;
        realData[0] = 0x1A;
        if (len>realLen-2){
            Log.e("CanService","packHead_2E_Standard len Error!!!");
            System.arraycopy(data, 0, realData, 1, data[1]+2);
        }else{
            System.arraycopy(data, 0, realData, 1, len);
        }
        for (int i = 1; i <= realData.length-2; i++) {
            checksum += realData[i];
        }
        realData[realLen -1] = (byte) (checksum ^ 0xFF);
        return realData;
    }
    //end-----------------------------------------------------

    //beg-----------------------------------------------------
    private void unpackHead_FD_Standard(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0xFD) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:// 数据长度
                framelen = data;
                if ((framelen > frameInfo.length - 1)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    framelen--;
                    decodeIndex = 2;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                }
                break;
            case 2://DataType
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                break;
            case 3:// 数据
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 1) {
                    decodeIndex = 4;
                }
                break;
            case 4:
                frameInfo[frameCount] = (byte) data;
                if ((chksum & 0xFF) == data) {
                    if (mUnpackCallBack != null) {
                        byte[] frameData = new byte[frameInfo[1] + 1];
                        System.arraycopy(frameInfo, 0x00, frameData, 0x00, frameData.length);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0x00, frameData, frameInfo[1] - 1);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0x00, null, 0x00);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private byte[] packHead_FD_Standard(byte[] data, int len) {
        byte[] realData = new byte[len + 0x02];
        short checksum = 0x00;
        realData[0] = (byte) 0xFD;
        System.arraycopy(data, 0, realData, 1, len);
        for (int i = 1; i <= len; i++) {
            checksum += realData[i];
        }
        realData[len + 1] = (byte) (checksum);
        return realData;
    }
    //end-----------------------------------------------------

    //beg-----------------------------------------------------
    private void unpackHead_FD_TWO_CHK(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0xFD) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:// 数据长度
                framelen = data;
                if ((framelen > frameInfo.length - 1)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    framelen--;
                    decodeIndex = 2;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                }
                break;
            case 2://CMD
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                break;
            case 3:// 数据
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 2) {
                    decodeIndex = 4;
                }
                break;
            case 4:
                decodeIndex = 5;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                break;
            case 5:
                frameInfo[frameCount] = (byte) data;
                if ((chksum & 0xFFFF) == ((frameInfo[frameCount - 1] << 8) + data)) {

                    if (mUnpackCallBack != null) {
                        byte[] frameData = new byte[frameInfo[1] - 2];
                        System.arraycopy(frameInfo, 0x01, frameData, 0x00, frameData.length);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0x00, frameData, frameInfo[1] - 2);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0x00, null, 0x00);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private byte[] packHead_FD_TWO_CHK(byte[] data, int len) {
        byte[] realData = new byte[len + 0x03];
        short checksum = 0x00;
        realData[0] = (byte) 0xFD;
        System.arraycopy(data, 0, realData, 1, len);
        for (int i = 1; i <= len; i++) {
//            checksum += (realData[i]);
            checksum += Util.get1byteToShort(realData[i]);
        }
        realData[len + 1] = (byte) (checksum >> 8);
        realData[len + 2] = (byte) checksum;
        return realData;
    }
    //end-----------------------------------------------------

    //beg-----------------------------------------------------
    private void unpackHead_FD_AND_FC(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0xFD || data == 0xFC) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:// 数据长度
                if (frameInfo[0x00] == (byte) 0xFD) {
                    framelen = 0x05;
                } else {
                    framelen = data;
                }
                if ((framelen > frameInfo.length - 1)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    framelen--;
                    decodeIndex = 2;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                }
                break;
            case 2://CMD
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                break;
            case 3:// 数据
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 1) {
                    decodeIndex = 4;
                }
                break;
            case 4:
                frameInfo[frameCount] = (byte) data;
                if ((chksum & 0xFF) == data) {
                    if (mUnpackCallBack != null) {
                        byte[] frameData;
                        if (frameInfo[0x00] == (byte) 0xFD) {
                            frameData = new byte[0x06];
                            System.arraycopy(frameInfo, 0x00, frameData, 0x00, 0x06);
                            mUnpackCallBack.onUnpackData(ACK, (byte) 0x00, frameData, 0x06);
                        } else {
                            frameData = new byte[frameInfo[1] + 1];
                            System.arraycopy(frameInfo, 0x00, frameData, 0x00, frameData.length);
                            mUnpackCallBack.onUnpackData(ACK, (byte) 0x00, frameData, frameInfo[1] + 1);
                        }
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0x00, null, 0);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private byte[] packHead_FD_AND_FC(byte[] data, int len) {
        byte[] realData = new byte[len + 0x02];
        short checksum = 0x00;
        realData[0] = (byte) 0xFD;
        System.arraycopy(data, 0, realData, 1, len);
        for (int i = 1; i <= len; i++) {
            checksum += realData[i];
        }
        realData[len + 1] = (byte) (checksum);
        return realData;
    }
    //end-----------------------------------------------------

    //beg-----------------------------------------------------
    private void unpackHead_AA55(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0xAA) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:
                if (data == 0x55) {
                    decodeIndex = 2;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 2:// len
                framelen = data;
                if ((framelen > frameInfo.length - 5)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    decodeIndex = 3;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                }
                break;
            case 3://DataType
                decodeIndex = 4;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                break;
            case 4:// 数据
                framelen--;
                decodeIndex = 4;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 0x00) {
                    decodeIndex = 5;
                }
                break;
            case 5:
                frameInfo[frameCount] = (byte) data;
                if ((chksum & 0xFF) - 1 == data) {
                    if (mUnpackCallBack != null) {
                        byte[] frameData;
                        frameData = new byte[(frameInfo[2]&0xff) + 2];
                        System.arraycopy(frameInfo, 0x02, frameData, 0x00, frameData.length);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0xFF, frameData, (frameInfo[2]&0xff) + 2);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0xFE, null, 0);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private byte[] packHead_AA55(byte[] data, int len) {
        byte[] realData = new byte[len + 0x03];
        short checksum = 0x00;
        realData[0] = (byte) 0xAA;
        realData[1] = (byte) 0x55;
        System.arraycopy(data, 0, realData, 2, len);
        for (int i = 2; i <= len+1; i++) {
            checksum += realData[i];
        }
        realData[len + 2] = (byte) ((checksum&0xFF)-1);
        return realData;
    }
    //end-----------------------------------------------------

    //beg-----------------------------------------------------
    private void unpackHead_AA55_55AA(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0xAA) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:
                if (data == 0x55) {
                    decodeIndex = 2;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 2:// len
                framelen = data&0x1f;
                if ((framelen > frameInfo.length - 4)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    decodeIndex = 3;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                }
                break;
            case 3:// 数据
                framelen--;
                decodeIndex = 3;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 0x00) {
                    decodeIndex = 4;
                }
                break;
            case 4:
                frameInfo[frameCount] = (byte) data;
                if ((((byte)(chksum & 0xFF) - 1)&0xff) == data){
                    if (mUnpackCallBack != null) {
                        byte[] frameData;
                        frameData = new byte[(frameInfo[2]&0xff) + 2];
                        System.arraycopy(frameInfo, 0x02, frameData, 0x00, frameData.length);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0xFF, frameData, (frameInfo[2]&0xff) + 2);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0xFE, null, 0);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private byte[] packHead_AA55_55AA(byte[] data, int len) {
        byte[] realData = new byte[len + 0x02];
        short checksum = 0x00;
        realData[0] = (byte) 0x55;
        realData[1] = (byte) 0xAA;
        System.arraycopy(data, 0, realData, 2, len);
        for (int i = 2; i <= len; i++) {
            checksum += realData[i];
        }
        realData[len + 1] = (byte) (checksum -1);
        return realData;
    }
    //end-----------------------------------------------------

    //beg-----5AA5------------------------------------------------
    private void unpackHead_5AA5(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0x5A) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:
                if (data == 0xA5) {
                    decodeIndex = 2;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 2:// len
                framelen = data;
                if ((framelen > frameInfo.length - 5)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    decodeIndex = 3;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                }
                break;
            case 3://DataType
                decodeIndex = 4;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                break;
            case 4:// 数据
                framelen--;
                decodeIndex = 4;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 0x00) {
                    decodeIndex = 5;
                }
                break;
            case 5:
                frameInfo[frameCount] = (byte) data;
                if ((((byte)(chksum & 0xFF) - 1)&0xff) == data) {
                    if (mUnpackCallBack != null) {
                        byte[] frameData;
                        frameData = new byte[(frameInfo[2]&0xff) + 2];
                        System.arraycopy(frameInfo, 0x02, frameData, 0x00, frameData.length);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0xFF, frameData, (frameInfo[2]&0xff) + 2);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0xFE, null, 0);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private byte[] packHead_5AA5(byte[] data, int len) {
        byte[] realData = new byte[len + 0x03];
        short checksum = 0x00;
        realData[0] = (byte) 0x5A;
        realData[1] = (byte) 0xA5;
        System.arraycopy(data, 0, realData, 2, len);
        for (int i = 2; i <= len+1; i++) {
            checksum += realData[i];
        }
        realData[len + 2] = (byte) ((checksum&0xFF)-1);
        return realData;
    }
    //end-----5AA5------------------------------------------------

    //beg-----0x03------------------------------------------------
    private void unpackHead_0x03(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0x03) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    chksum += data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:
                if (data == 0x01) {
                    decodeIndex = 2;
                    framelen = 0x07;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                } else if(data == 0x02){
                    decodeIndex = 2;
                    framelen = 0x03;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                    chksum += data;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 2://
                framelen--;
                decodeIndex = 2;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 0x00) {
                    decodeIndex = 3;
                }
                break;
            case 3:
                decodeIndex = 4;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                break;
            case 0x04:
                frameInfo[frameCount] = (byte) data;
                if ((chksum & 0xFF)== frameInfo[frameCount-1]) {
                    if (mUnpackCallBack != null) {
                        byte[] frameData;
                        frameData = new byte[frameCount];
                        System.arraycopy(frameInfo, 0x00, frameData, 0x00, frameCount);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0xFF, frameData, frameCount);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0xFE, null, 0);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }

    private void unpackNone(int data) {

        if(decodeIndex==0 && data != 0xAA){
            frameCount = 0;
            decodeIndex = 0;
            chksum = 0;
            return;
        }

        if(decodeIndex==1 && data != 0x55){
            frameCount = 0;
            decodeIndex = 0;
            chksum = 0;
            return;
        }

        if(decodeIndex < 10){
            frameInfo[frameCount] = (byte) data;
            if(decodeIndex == 9){
                byte[] frameData = new byte[10];
                System.arraycopy(frameInfo, 0x00, frameData, 0x00, frameData.length);
                mUnpackCallBack.onUnpackData(ACK, (byte)0xFF, frameData, frameData.length);
                //
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                return;
            }
            frameCount++;
            decodeIndex++;
        }
    }
    //end-----0x03------------------------------------------------

    //beg-----5AA5------Length为数据长度+1------------------------------------------
    private void unpackHead_5AA5_Length(int data) {
        switch (decodeIndex) {
            case 0:
                if (data == 0x5A) {
                    decodeIndex = 1;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 1:
                if (data == 0xA5) {
                    decodeIndex = 2;
                    frameInfo[frameCount] = (byte) data;
                    frameCount++;
                } else {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                }
                break;
            case 2:// len
                framelen = data-1;
                if ((framelen > frameInfo.length - 5)||framelen==0) {
                    decodeIndex = 0;
                    frameCount = 0;
                    chksum = 0;
                } else {
                    decodeIndex = 3;
                    frameInfo[frameCount] = (byte) (data-1);
                    frameCount++;
                    chksum += data;
                }
                break;
            case 3://DataType
                decodeIndex = 4;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                break;
            case 4:// 数据
                framelen--;
                decodeIndex = 4;
                frameInfo[frameCount] = (byte) data;
                frameCount++;
                chksum += data;
                if (framelen == 0x00) {
                    decodeIndex = 5;
                }
                break;
            case 5:
                frameInfo[frameCount] = (byte) data;
                if ((chksum & 0xFF) - 1 == data) {
                    if (mUnpackCallBack != null) {
                        byte[] frameData;
                        frameData = new byte[(frameInfo[2]&0xff) + 2];
                        System.arraycopy(frameInfo, 0x02, frameData, 0x00, frameData.length);
                        mUnpackCallBack.onUnpackData(ACK, (byte) 0xFF, frameData, (frameInfo[2]&0xff) + 2);
                    }
                } else {
                    if (mUnpackCallBack != null) {
                        mUnpackCallBack.onUnpackData(NACK_CHKSUM, (byte) 0xFE, null, 0);
                    }
                    Log.d("LBW", "checksum error!!!");
                }
                frameCount = 0;
                decodeIndex = 0;
                chksum = 0;
                break;
        }
    }
    //end-----5AA5------------------------------------------------

}
