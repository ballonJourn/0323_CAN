
package com.hcn.autocan.atmospherelamp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuAdapter;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.setting.SettingItemAdapter;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;

import java.util.ArrayList;

/**
 * @author lhr
 * 2018-07-18
 */
public class AtmosphereLampFragmet extends BaseFragment {

    private String TAG = "AtmosphereLampFragmet";
    private ListView mTabList = null;
    private ListView mSettingList = null;
    private FrameLayout mSettingListView = null;
    private ArrayList<IMenuItem> menuList = new ArrayList<IMenuItem>();
    //抽象化。
    private CanDataBaseDecorder myDecoder;
    private MenuAdapter menuAdapter;
    private SettingItemAdapter itemAdapter;
    private Context context;
    private TextView tv_msg;
    private int currentIndex = 0;
    private String cmd;
    private byte[] cmdByte;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        Log.i(TAG, "setLayoutResouceId");
        return R.layout.atmospherelamp_fragment;
    }

    int old_size = 0;

    @Override
    protected void initView() {
        mTabList = findViewById(R.id.TabList);
        mSettingList = findViewById(R.id.SettingList);
        mSettingListView = findViewById(R.id.SettingListView);
        tv_msg = (TextView) findViewById(R.id.tv_msg);
        if (mActivity.getCanService() == null) {
            return;
        }
        myDecoder = mActivity.getCanService().atmosphereLampDataDecoder;
        Log.e("TAG", "myDecoder==null");
        if (myDecoder == null) {
            return;
        }
        menuList = myDecoder.getMenuItemList();
        if (menuList == null || menuList.size() == 0) {
            return;
        }
        //不需要二级菜单的时候 隐藏左边一级菜单。
        if (menuList.size() == 1) {
            mTabList.setVisibility(View.GONE);
        }
        context = CanApp.GetInstance().getApplicationContext();
        menuAdapter = new MenuAdapter(context, menuList);

        mTabList.setAdapter(menuAdapter);
        //初始化二级菜单
        itemAdapter = new SettingItemAdapter(context, menuList.get(0).getSettingItem());
        mSettingList.setAdapter(itemAdapter);
        currentIndex = 0;

        mTabList.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (menuList.get(position).getMenuListtype() == MenuItem.ListType_LIST) {
                    itemAdapter = new SettingItemAdapter(context, menuList.get(position).getSettingItem());
                    mSettingList.setAdapter(itemAdapter);
                    mSettingList.setVisibility(View.VISIBLE);
                    if (mSettingListView != null) {
                        mSettingListView.setVisibility(View.GONE);
                    }

                    currentIndex = position;
                    menuAdapter.setSelectItem(position);
                    menuAdapter.notifyDataSetInvalidated();
                } else {
                    if (mSettingListView != null) {
                        mSettingListView.setVisibility(View.VISIBLE);
                        mSettingList.setVisibility(View.GONE);
                        if (myDecoder.getISettingGetView() != null) {
                            View viewShow = myDecoder.getISettingGetView().getView(menuList.get(position), context);
                            if (viewShow != null) {
                                if (mSettingListView.getChildCount() > 0) {
                                    mSettingListView.removeAllViews();
                                }
                                mSettingListView.addView(viewShow);
                            }
                        }
                        currentIndex = position;
                        menuAdapter.setSelectItem(position);
                        menuAdapter.notifyDataSetInvalidated();

                    }
                }

            }
        });

        mSettingList.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // TODO Auto-generated method stub
                showDialog(menuList.get(currentIndex).getSettingItem(), position);
            }
        });
        old_size = menuList.size();
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {

        if (menuList == null || context == null) {
            return;
        }
        if (old_size != menuList.size() && menuList.size() > 0) {
            menuAdapter = new MenuAdapter(context, menuList);
            mTabList.setAdapter(menuAdapter);
            itemAdapter = new SettingItemAdapter(context, menuList.get(0).getSettingItem());
            mSettingList.setAdapter(itemAdapter);
            currentIndex = 0;

            mSettingList.setVisibility(View.VISIBLE);
            tv_msg.setVisibility(View.GONE);
        }

        if (menuList.size() == 0) {
            mSettingList.setVisibility(View.GONE);
            tv_msg.setVisibility(View.VISIBLE);
        }
        if (menuAdapter != null) {
            menuAdapter.notifyDataSetInvalidated();
            itemAdapter.notifyDataSetInvalidated();
        }
        if (mSettingListView != null) {
            if (myDecoder.getISettingGetView() != null) {
                myDecoder.getISettingGetView().updateView();
            }

        }
        Log.e(TAG, "Refresh----1");
        old_size = menuList.size();

    }

    public void showDialog(ArrayList<ISettingItem> settingItemList, int position) {
        Log.i(TAG, "dialog " + settingItemList.get(position).getItemType());
        switch (settingItemList.get(position).getItemType()) {
            case MyContants.SETTING_ITEM_TYPE_SINGLE:
                SingalDialog(settingItemList, position);
                break;
            case MyContants.SETTING_ITEM_TYPE_MULTI:
                MultiDialog(settingItemList, position);
                break;
            case MyContants.SETTING_ITEM_TYPE_EDIT:
                break;
            case MyContants.SETTING_ITEM_TYPE_OTHERS_MID:
                ortherDialog(settingItemList, position);
                break;
            case MyContants.SETTING_ITEM_TYPE_OTHERS_BIG:
            case MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1:
                if (!settingItemList.get(position).getItemDialogObject()[1][0].equals("")) {
                    ortherBigDialog(settingItemList, position);
                }

                break;
            case MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_EX:
                ortherBigDialogEX(settingItemList, position);
                break;
            case MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT:
                DialogLeftRight(settingItemList, position);
                break;
            case MyContants.SETTING_NO_DIALOG:
                myDecoder.callBackSetClick(settingItemList.get(position), 0);
                break;
            case MyContants.SETTING_MULTI_ONLY_CALLBACK:
                //有多选框，需要重写回调自行处理选择事件
                MultiDialogOnlyCallBack(settingItemList, position);
                break;
            case MyContants.SETTING_NO_DIALOG_CALLBACK:
                //无对话框，不需选择,直接切换状态并发送指令的设置项
                myDecoder.callBackSetClick(settingItemList.get(position), 0);
                break;
        }
    }

    /**
     * @param settingItemList
     * @param position
     */
    private void SingalDialog(final ArrayList<ISettingItem> settingItemList, final int position) {
        // TODO Auto-generated method stub
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        // builder.setIcon(R.drawable.ic_launcher);
        if (settingItemList.get(position).getItemTitleRid() == 0) {
            builder.setTitle(settingItemList.get(position).getItemTitle());
        } else {
            builder.setTitle(getString(settingItemList.get(position).getItemTitleRid()));
        }


        builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub
                Log.i(TAG, "which " + which);
                if (which == -1) {
                    which = 0;
                }
                if (settingItemList.get(position).getItemDialogObject() == null) {
//					cmd = settingItemList.get(position).getItemDialogStr()[1][which];
                } else {
//					cmd = (String) settingItemList.get(position).getItemDialogObject()[1][which];
                }
                if (!settingItemList.get(position).getOnlyCallBack()) {
//					cmdByte = ConvertHelper.hexString2ByteArray(cmd);
//					myDecoder.sendCmdToCan(cmdByte, cmdByte.length);
                }

                myDecoder.callBackSetClick(settingItemList.get(position), which);
                dialog.dismiss();

            }
        });
        builder.show();
    }

    public void MultiDialog(final ArrayList<ISettingItem> settingItemList, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        //long time = System.currentTimeMillis();
        // builder.setIcon(R.drawable.ic_launcher);
        if (settingItemList.get(position).getItemTitleRid() == 0) {
            builder.setTitle(settingItemList.get(position).getItemTitle());
        } else {
            builder.setTitle(getString(settingItemList.get(position).getItemTitleRid()));
        }
        if (settingItemList.get(position).getItemDialogObject() != null) {
            String[] strings = new String[settingItemList.get(position).getItemDialogObject()[0].length];
            for (int i = 0; i < settingItemList.get(position).getItemDialogObject()[0].length; i++) {
                strings[i] = getString((Integer) settingItemList.get(position).getItemDialogObject()[0][i]);
            }
            builder.setSingleChoiceItems(strings, settingItemList.get(position).getItemIndex(), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
//					cmd=(String) settingItemList.get(position).getItemDialogObject()[1][which];
//					if(cmd.equals(""))
//						return;
                    if (!settingItemList.get(position).getOnlyCallBack()) {
//						cmdByte=ConvertHelper.hexString2ByteArray(cmd);
//						myDecoder.sendCmdToCan(cmdByte, cmdByte.length);
                    }

                    myDecoder.callBackSetClick(settingItemList.get(position), which);
                    dialog.dismiss();
                }
            });
        } else {
            builder.setSingleChoiceItems(settingItemList.get(position).getItemDialogStr()[0], settingItemList.get(position).getItemIndex(), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
//					cmd=settingItemList.get(position).getItemDialogStr()[1][which];
                    if (!settingItemList.get(position).getOnlyCallBack()) {
//						cmdByte=ConvertHelper.hexString2ByteArray(cmd);
//						myDecoder.sendCmdToCan(cmdByte, cmdByte.length);
                    }

                    myDecoder.callBackSetClick(settingItemList.get(position), which);
                    dialog.dismiss();
                }
            });

        }
        // Log.i("whj", "time = " + (System.currentTimeMillis() - time));
        builder.show();

    }

    public void MultiDialogOnlyCallBack(final ArrayList<ISettingItem> settingItemList, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        // builder.setIcon(R.drawable.ic_launcher);
        if (settingItemList.get(position).getItemTitleRid() == 0) {
            builder.setTitle(settingItemList.get(position).getItemTitle());
        } else {
            builder.setTitle(getString(settingItemList.get(position).getItemTitleRid()));
        }
        if (settingItemList.get(position).getItemDialogObject() != null) {
            String[] strings = new String[settingItemList.get(position).getItemDialogObject()[0].length];
            for (int i = 0; i < settingItemList.get(position).getItemDialogObject()[0].length; i++) {
                strings[i] = getString((Integer) settingItemList.get(position).getItemDialogObject()[0][i]);
            }
            builder.setSingleChoiceItems(strings, settingItemList.get(position).getItemIndex(), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    myDecoder.callBackSetClick(settingItemList.get(position), which);
                    dialog.dismiss();
                }
            });
        } else {
            builder.setSingleChoiceItems(settingItemList.get(position).getItemDialogStr()[0], settingItemList.get(position).getItemIndex(), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    myDecoder.callBackSetClick(settingItemList.get(position), which);
                    dialog.dismiss();
                }
            });

        }
        builder.show();

    }

    private View mMyDialogView;
    private ISettingItem mCurISettingItem = null;

    private void DialogLeftRight(final ArrayList<ISettingItem> settingItemList, final int position) {
        // TODO Auto-generated method stub
        mMyDialogView = mInflater.inflate(R.layout.volkswagengolfdialog,
                null);
        mCurISettingItem = new SettingItem();
        mCurISettingItem = settingItemList.get(position);
        if (mCurISettingItem != null) {
            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndex());
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        // builder.setIcon(R.drawable.ic_launcher);

        builder.setTitle(getString(settingItemList.get(position).getItemTitleRid()));

        builder.setNegativeButton(R.string.Exit,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mCurISettingItem = null;
                    }
                });
        builder.setView(mMyDialogView);
        builder.show();
        initDialogLeftRight(mMyDialogView, mCurISettingItem);
    }

    void initDialogLeftRight(View view, ISettingItem iSettingItem) {
        initDialogLeftRightText(iSettingItem);
        ImageButton imageButtonRight = (ImageButton) view
                .findViewById(R.id.imageButtonright);
        if (imageButtonRight != null) {
            imageButtonRight.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {
                    myDecoder.callBackSetClick(mCurISettingItem, v.getId());
                    myDecoder.callBackSetClickRight(mCurISettingItem);
                    initDialogLeftRightText(mCurISettingItem);
                }

            });
        }
        ImageButton imageButtonLeft = (ImageButton) view
                .findViewById(R.id.imageButtonleft);
        if (imageButtonLeft != null) {
            imageButtonLeft.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // // TODO Auto-generated method stub
                    myDecoder.callBackSetClick(mCurISettingItem, v.getId());
                    myDecoder.callBackSetClickLeft(mCurISettingItem);
                    initDialogLeftRightText(mCurISettingItem);
                }
            });

        }
    }

    void initDialogLeftRightText(ISettingItem iSettingItem) {
        if (mMyDialogView != null) {
            TextView dialogTextview = (TextView) mMyDialogView
                    .findViewById(R.id.textValue);
            if (dialogTextview != null) {
                dialogTextview.setText(iSettingItem.getShowValue());
            }
        }
    }

    void initDialogOtherBigText(ISettingItem iSettingItem) {
        if (mMyDialogView != null) {
            TextView dialogTextview = (TextView) mMyDialogView
                    .findViewById(R.id.textValue);
            if (dialogTextview != null) {
                if (iSettingItem.getItemDialogObject() != null) {
                    if ((Integer) iSettingItem.getItemDialogObject()[0][0] != R.string.space) {
                        if (iSettingItem.getItemIndexFuture() == iSettingItem.getItemIndexMin()) {
                            dialogTextview.setText((Integer) iSettingItem.getItemDialogObject()[0][0]);
                        } else {
                            int value = iSettingItem.getItemIndexFuture() * iSettingItem.getItemShowTextSetup();
                            dialogTextview.setText(value + iSettingItem.getUnit());
                        }
                    } else {
                        int value = iSettingItem.getItemIndexFuture() * iSettingItem.getItemShowTextSetup();
                        dialogTextview.setText(value + iSettingItem.getUnit());
                    }
                }

            }
        }
    }

    /**
     * @param settingItemList
     * @param position
     */
    private void ortherDialog(final ArrayList<ISettingItem> settingItemList, final int position) {
        // TODO Auto-generated method stub
        mMyDialogView = mInflater.inflate(R.layout.volkswagengolfdialog,
                null);
        mCurISettingItem = settingItemList.get(position);
        if (mCurISettingItem != null) {
            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndex());
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        // builder.setIcon(R.drawable.ic_launcher);
        if (settingItemList.get(position).getItemTitleRid() == 0) {
            builder.setTitle(settingItemList.get(position).getItemTitle());
        } else {
            builder.setTitle(getString(settingItemList.get(position).getItemTitleRid()));
        }


        builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub
                Log.i(TAG, "ortherDialog  " + which);
                if (mCurISettingItem != null) {
                    if (settingItemList.get(position).getItemDialogObject() == null) {
//						cmd = mCurISettingItem.getItemDialogStr()[1][mCurISettingItem.getItemIndexFuture()];
                    } else {
//						cmd =(String) mCurISettingItem.getItemDialogObject()[1][mCurISettingItem.getItemIndexFuture()];
                    }
                    if (!mCurISettingItem.getOnlyCallBack()) {
//						cmdByte = ConvertHelper.hexString2ByteArray(cmd);
//						myDecoder.sendCmdToCan(cmdByte, cmdByte.length);
                    }

                    myDecoder.callBackSetClick(mCurISettingItem, mCurISettingItem.getItemIndexFuture());
                    dialog.dismiss();
                }
            }
        });
        builder.setNegativeButton(R.string.Cancel,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (mCurISettingItem != null) {
                            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndex());
                        }
                        mCurISettingItem = null;
                    }
                });
        builder.setView(mMyDialogView);
        builder.show();
        initDialogOther(mMyDialogView, mCurISettingItem);
    }

    private void ortherBigDialog(final ArrayList<ISettingItem> settingItemList, final int position) {
        // TODO Auto-generated method stub
        mMyDialogView = mInflater.inflate(R.layout.volkswagengolfdialog,
                null);
        mCurISettingItem = settingItemList.get(position);
        if (mCurISettingItem != null) {
            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndex());
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        // builder.setIcon(R.drawable.ic_launcher);
        if (settingItemList.get(position).getItemTitleRid() == 0) {
            builder.setTitle(settingItemList.get(position).getItemTitle());
        } else {
            builder.setTitle(getString(settingItemList.get(position).getItemTitleRid()));
        }


        builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub
                Log.i(TAG, "ortherDialog  " + which);
                if (mCurISettingItem != null) {
                    if (mCurISettingItem.getItemDialogObject() == null) {
//						cmd = mCurISettingItem.getItemDialogStr()[1][0];
                    } else {
//						cmd = (String) mCurISettingItem.getItemDialogObject()[1][0];
                    }
                    String value;
                    if (mCurISettingItem.getItemType() == MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1) {
                        //显示的时候是1到N，实际发送指令为0到N-1
                        value = String.format("%02x", mCurISettingItem.getItemIndexFuture() - 1);
                    } else {
                        value = String.format("%02x", mCurISettingItem.getItemIndexFuture());
                    }
                    if (!mCurISettingItem.getOnlyCallBack()) {
//						cmdByte = ConvertHelper.hexString2ByteArray(cmd + value);
//						myDecoder.sendCmdToCan(cmdByte, cmdByte.length);
                    }
                    myDecoder.callBackSetClick(mCurISettingItem, mCurISettingItem.getItemIndexFuture());
                    dialog.dismiss();
                }
            }
        });
        builder.setNegativeButton(R.string.Cancel,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (mCurISettingItem != null) {
                            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndex());
                        }
                        mCurISettingItem = null;
                    }
                });
        builder.setView(mMyDialogView);
        builder.show();
        initDialogBigOther(mMyDialogView, mCurISettingItem);
    }

    private void ortherBigDialogEX(final ArrayList<ISettingItem> settingItemList, final int position) {
        // TODO Auto-generated method stub
        mMyDialogView = mInflater.inflate(R.layout.volkswagengolfdialog,
                null);
        mCurISettingItem = settingItemList.get(position);
        if (mCurISettingItem != null) {
            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndex());
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        // builder.setIcon(R.drawable.ic_launcher);

        builder.setTitle(getString(settingItemList.get(position).getItemTitleRid()));

        builder.setNegativeButton(R.string.Cancel,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mCurISettingItem = null;
                    }
                });
        builder.setView(mMyDialogView);
        builder.show();
        initDialogBigOtherEX(mMyDialogView, mCurISettingItem);
    }

    void initDialogBigOtherEX(View view, ISettingItem iSettingItem) {
        initDialogOtherBigText(iSettingItem);
        ImageButton imageButtonRight = (ImageButton) view
                .findViewById(R.id.imageButtonright);
        if (imageButtonRight != null) {
            imageButtonRight.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {
                    myDecoder.callBackSetClick(mCurISettingItem, v.getId());
                    initDialogOtherBigText(mCurISettingItem);
                }

            });
        }
        ImageButton imageButtonLeft = (ImageButton) view
                .findViewById(R.id.imageButtonleft);
        if (imageButtonLeft != null) {
            imageButtonLeft.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // // TODO Auto-generated method stub
                    myDecoder.callBackSetClick(mCurISettingItem, v.getId());
                    initDialogOtherBigText(mCurISettingItem);
                }
            });

        }
    }


    void initDialogBigOther(View view, ISettingItem iSettingItem) {
        initDialogOtherBigText(iSettingItem);
        ImageButton imageButtonRight = (ImageButton) view
                .findViewById(R.id.imageButtonright);
        if (imageButtonRight != null) {
            imageButtonRight.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {
                    // TODO Auto-generated method stub
                    if (mCurISettingItem.getItemIndexFuture() + mCurISettingItem.getItemIndexSetup() > mCurISettingItem.getItemIndexMax()) {
                        mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndexMax());
                    } else {
                        mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndexFuture() + mCurISettingItem.getItemIndexSetup());
                    }
                    initDialogOtherBigText(mCurISettingItem);
                }

            });
        }
        ImageButton imageButtonLeft = (ImageButton) view
                .findViewById(R.id.imageButtonleft);
        if (imageButtonLeft != null) {
            imageButtonLeft.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // // TODO Auto-generated method stub
                    if (mCurISettingItem.getItemIndexFuture() - mCurISettingItem.getItemIndexSetup() < mCurISettingItem.getItemIndexMin()) {
                        mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndexMin());
                    } else {
                        mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndexFuture() - mCurISettingItem.getItemIndexSetup());
                    }
                    initDialogOtherBigText(mCurISettingItem);
                }
            });

        }
    }

    void initDialogOther(View view, ISettingItem iSettingItem) {
        initDialogOtherText(iSettingItem);
        ImageButton imageButtonRight = (ImageButton) view
                .findViewById(R.id.imageButtonright);
        if (imageButtonRight != null) {
            imageButtonRight.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {
                    // TODO Auto-generated method stub
                    if (mCurISettingItem.getItemDialogObject() != null) {
                        if (mCurISettingItem.getItemIndexFuture() + 1 >= mCurISettingItem.getItemDialogObject()[0].length) {
                            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemDialogObject()[0].length - 1);
                        } else {
                            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndexFuture() + 1);
                        }
                    } else {
                        if (mCurISettingItem.getItemIndexFuture() + 1 >= mCurISettingItem.getItemDialogStr()[0].length) {
                            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemDialogStr()[0].length - 1);
                        } else {
                            mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndexFuture() + 1);
                        }
                    }

                    initDialogOtherText(mCurISettingItem);
                }

            });
        }
        ImageButton imageButtonLeft = (ImageButton) view
                .findViewById(R.id.imageButtonleft);
        if (imageButtonLeft != null) {
            imageButtonLeft.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // // TODO Auto-generated method stub
                    if (mCurISettingItem.getItemIndexFuture() - 1 < 0) {
                        mCurISettingItem.setItemIndexFuture(0);
                    } else {
                        mCurISettingItem.setItemIndexFuture(mCurISettingItem.getItemIndexFuture() - 1);
                    }
                    initDialogOtherText(mCurISettingItem);
                }
            });

        }
    }

    void initDialogOtherText(ISettingItem iSettingItem) {
        if (mMyDialogView != null) {
            TextView dialogTextview = (TextView) mMyDialogView
                    .findViewById(R.id.textValue);
            if (dialogTextview != null) {
                if (iSettingItem.getItemDialogObject() != null) {
                    if (iSettingItem.getItemType() == MyContants.SETTING_ITEM_TYPE_OTHERS_BIG
                            || iSettingItem.getItemType() == MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1) {
                        dialogTextview.setText(iSettingItem.getItemIndex() + iSettingItem.getUnit());
                    } else {
                        dialogTextview.setText(getString((Integer) iSettingItem.getItemDialogObject()[0][iSettingItem.getItemIndexFuture()]));
                    }

                } else {
                    dialogTextview.setText(iSettingItem.getItemDialogStr()[0][iSettingItem.getItemIndexFuture()]);
                }


            }
        }
    }

}
