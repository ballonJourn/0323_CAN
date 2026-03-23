package com.hcn.autocan.luzheng.gm;

import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.raise.gm.Data_Raise_GM;
import com.hcn.autocan.raise.gm.Decoder_Raise_GM;
import com.hcn.base.CanDataBaseDecorder;


public class CanOnstartWindow_Luzheng extends CanWindowBase {

    private static final String TAG = "CanOnstarWindowRaise";

    private Button btnKey0 = null;
    private Button btnKey1 = null;
    private Button btnKey2 = null;
    private Button btnKey3 = null;
    private Button btnKey4 = null;
    private Button btnKey5 = null;
    private Button btnKey6 = null;
    private Button btnKey7 = null;
    private Button btnKey8 = null;
    private Button btnKey9 = null;
    private Button btnKeya = null;
    private Button btnKeyb = null;
    private Button btnDial = null;
    private Button btnDelete = null;
    private TextView textCallNum = null;
    private TextView textOnstarState = null;
    private static byte bCallNum[] = new byte[20];
    private static byte bCallNumShow[] = new byte[20];
    private static byte bSendCallNum[] = new byte[20];
    private static int nCount = 0;
    private String strCallNum;
    LuZheng_GM_Decoder myDecoder;
    Data_Raise_GM canbusData;

    //add by lhr
    public static interface IcloseOnStart {
        public void closeOnStart();
    }

    public static void setCloseStartLis(IcloseOnStart Ic) {
        Iclose = Ic;
    }

    static IcloseOnStart Iclose;

    //end
    public CanOnstartWindow_Luzheng(int resource, CanDataBaseDecorder dataDecorder) {

        super();
        SetLayout(resource, Gravity.CENTER);
        myDecoder = (LuZheng_GM_Decoder) dataDecorder;
        canbusData = (Data_Raise_GM) myDecoder.getCanbusData();
        for (int i = 0; i < 20; i++) {
            bCallNum[i] = 'F';
            bSendCallNum[i] = 0x0F;
        }

        textCallNum = (TextView) mLayout.findViewById(R.id.text_CallNum);
        textOnstarState = (TextView) mLayout.findViewById(R.id.text_OnstarState);

        ImageButton closedBtn = (ImageButton) mLayout.findViewById(R.id.closedOnstar);
        if (closedBtn != null) {
            closedBtn.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {
                    //// TODO Auto-generated method stub
                    //add by lhr
                    Iclose.closeOnStart();
                    //end
                    sendOnStarCtrl(0xC8, 0x00);
                    HideMsg();
                }
            });
        }

        btnKey0 = (Button) mLayout.findViewById(R.id.btn_key0);
        btnKey0.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0xC8, 0x80);
                } else {
                    bCallNum[nCount] = '0';
                    bSendCallNum[nCount] = 0;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }

            }
        });

        btnKey1 = (Button) mLayout.findViewById(R.id.btn_key1);
        btnKey1.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x81);
                } else {
                    bCallNum[nCount] = '1';
                    bSendCallNum[nCount] = 1;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey2 = (Button) mLayout.findViewById(R.id.btn_key2);
        btnKey2.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x82);
                } else {
                    bCallNum[nCount] = '2';
                    bSendCallNum[nCount] = 2;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey3 = (Button) mLayout.findViewById(R.id.btn_key3);
        btnKey3.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x83);
                } else {
                    bCallNum[nCount] = '3';
                    bSendCallNum[nCount] = 3;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey4 = (Button) mLayout.findViewById(R.id.btn_key4);
        btnKey4.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x84);
                } else {
                    bCallNum[nCount] = '4';
                    bSendCallNum[nCount] = 4;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey5 = (Button) mLayout.findViewById(R.id.btn_key5);
        btnKey5.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x85);
                } else {
                    bCallNum[nCount] = '5';
                    bSendCallNum[nCount] = 5;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey6 = (Button) mLayout.findViewById(R.id.btn_key6);
        btnKey6.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x86);
                } else {
                    bCallNum[nCount] = '6';
                    bSendCallNum[nCount] = 6;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey7 = (Button) mLayout.findViewById(R.id.btn_key7);
        btnKey7.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                // TODO Auto-generated method stub
                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x87);
                } else {
                    bCallNum[nCount] = '7';
                    bSendCallNum[nCount] = 7;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey8 = (Button) mLayout.findViewById(R.id.btn_key8);
        btnKey8.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x88);
                } else {
                    bCallNum[nCount] = '8';
                    bSendCallNum[nCount] = 8;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKey9 = (Button) mLayout.findViewById(R.id.btn_key9);
        btnKey9.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x89);
                } else {
                    bCallNum[nCount] = '9';
                    bSendCallNum[nCount] = 9;
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKeya = (Button) mLayout.findViewById(R.id.btn_keya);
        btnKeya.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x8A);
                } else {
                    bCallNum[nCount] = '#';
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnKeyb = (Button) mLayout.findViewById(R.id.btn_keyb);
        btnKeyb.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (canbusData.m_bOnstarCallStatus == 4) {
//                    sendOnStarCtrl(0x85, 0x8B);
                } else {
                    bCallNum[nCount] = '*';
                    nCount++;
                    if (nCount > 14) {
                        nCount = 14;
                    }
                    for (int i = 0; i < nCount; i++) {
                        bCallNumShow[i] = bCallNum[i];
                    }
                    strCallNum = new String(bCallNumShow);
                    textCallNum.setText(strCallNum);
                }
            }
        });

        btnDial = (Button) mLayout.findViewById(R.id.btn_keyDial);
        btnDial.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                //安吉星来电时作为接听键作用
                if (canbusData.m_bOnstarCallStatus == 2) {
                    sendOnStarCtrl(0xC8, 0x02);
                }
                //安吉星关闭或开启时才能作为拨打电话作用
                else if (canbusData.m_bOnstarCallStatus < 2) {
                    for (int i = 0; i < 10; i++) {
                        canbusData.m_bSendOnstarCallNum[i] = (byte) ((bSendCallNum[2 * i] << 4) | (bSendCallNum[2 * i + 1]));
                    }
                    sendOnStarCtrl(0xC8, 0x02);
//                    sendOnStarNum(0x86);
                }
            }
        });

        btnDelete = (Button) mLayout.findViewById(R.id.btn_keyDel);
        btnDelete.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                //安吉星开启 关闭时才能删除输入的数字
                if (canbusData.m_bOnstarCallStatus < 2) {
                    if (nCount > 0) {
                        nCount--;
                        bCallNum[nCount] = 'F';
                        bSendCallNum[nCount] = 0x0F;
                        bCallNumShow[nCount] = 0;

                        strCallNum = new String(bCallNumShow);
                        textCallNum.setText(strCallNum);
                    }
                }
                //安吉星 来去电 通话时 作为挂断作用
                else {
                    textCallNum.setText(" ");
                    sendOnStarCtrl(0xC8, 0x03);
                    for (int i = 0; i < 20; i++) {
                        canbusData.m_strOnstarCallNum[i] = 0;
                    }
                }
            }
        });


    }

    byte[] sendKeyData = new byte[4];

    public void sendOnStarCtrl(int cmdType, int param) {
        sendKeyData[0] = (byte) cmdType;
        sendKeyData[1] = 0x02;
        sendKeyData[2] = 0x00;
        sendKeyData[3] = (byte) param;
        myDecoder.sendCmdToCan(sendKeyData, sendKeyData.length);
    }

    byte[] sendNumData = new byte[12];

    public void sendOnStarNum(int cmdType) {
        sendNumData[0] = (byte) cmdType;
        sendNumData[1] = 0x0A;
        sendNumData[2] = canbusData.m_bSendOnstarCallNum[0];
        sendNumData[3] = canbusData.m_bSendOnstarCallNum[1];
        sendNumData[4] = canbusData.m_bSendOnstarCallNum[2];
        sendNumData[5] = canbusData.m_bSendOnstarCallNum[3];
        sendNumData[6] = canbusData.m_bSendOnstarCallNum[4];
        sendNumData[7] = canbusData.m_bSendOnstarCallNum[5];
        sendNumData[8] = canbusData.m_bSendOnstarCallNum[6];
        sendNumData[9] = canbusData.m_bSendOnstarCallNum[7];
        sendNumData[10] = canbusData.m_bSendOnstarCallNum[8];
        sendNumData[11] = canbusData.m_bSendOnstarCallNum[9];
        myDecoder.sendCmdToCan(sendNumData, sendNumData.length);
    }

    @Override
    protected void Update() {
        UpdateOnstarState();
        UpdateCallInNum();
    }

    public void UpdateCallInNum() {

        String strShowNum;
        byte bData[] = new byte[20];

        if (canbusData.m_strOnstarCallNum[0] == 0 && canbusData.m_strOnstarCallNum[1] == 0) {
            textCallNum.setText(" ");
            nCount = 0;
            for (int i = 0; i < 20; i++) {
                bCallNum[i] = 0x0F;
                bCallNumShow[i] = 0x0F;
                bSendCallNum[i] = 0x0F;
            }
        } else {
            for (int i = 0; i < 12; i++) {
                if (canbusData.m_strOnstarCallNum[i] >= 0 && canbusData.m_strOnstarCallNum[i] <= 9) {
                    bData[i] = (byte) (canbusData.m_strOnstarCallNum[i] + '0');
                } else if (canbusData.m_strOnstarCallNum[i] == 10) {
                    bData[i] = '*';
                } else if (canbusData.m_strOnstarCallNum[i] == 11) {
                    bData[i] = '#';
                }
            }
            strShowNum = new String(bData);
            textCallNum.setText(strShowNum);
        }
    }

    public void UpdateOnstarState() {

        if (canbusData.m_bOnstarCallStatus == 0) {
            textOnstarState.setText(R.string.GMOnstarOpen);
            textCallNum.setText(" ");
        } else if (canbusData.m_bOnstarCallStatus == 1) {
            textCallNum.setText(" ");
            textOnstarState.setText(R.string.GMOnstarOpen);
        } else if (canbusData.m_bOnstarCallStatus == 2) {
            textOnstarState.setText(R.string.GMOnStarCallin);
        } else if (canbusData.m_bOnstarCallStatus == 3) {
            textOnstarState.setText(R.string.GMOnStarDail);
        } else if (canbusData.m_bOnstarCallStatus == 4) {
            textOnstarState.setText(R.string.GMOnstarCall);
        }
    }
}
