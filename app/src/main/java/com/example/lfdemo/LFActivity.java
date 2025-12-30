package com.example.lfdemo;


import android.content.Intent;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.lfdemo.utils.ByteUtils;
import com.example.lfdemo.utils.PowerUtil;

import java.math.BigInteger;

public class LFActivity extends LFBaseActivity implements View.OnClickListener {

    private Button btnOpen, btnClose;
    private Button btPowerOn, btPowerOff;
    private EditText mReception;
    private int soundid;
    private SoundPool soundpool=null;
    private String TAG="LFActivity";


    int len=0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
        setContentView (R.layout.ulf_activity_main);

        initView ();


    }

    public void initView() {
        mReception=(EditText) findViewById (R.id.EditTextReception);
        btnOpen=(Button) this.findViewById (R.id.btnOpen);
        btnClose=(Button) this.findViewById (R.id.btnClose);
        btPowerOn=(Button) this.findViewById (R.id.btnPowerOn);
        btPowerOff=(Button) this.findViewById (R.id.btnPowerOff);

        btnOpen.setOnClickListener (this);
        btnClose.setOnClickListener (this);
        btPowerOn.setOnClickListener (this);
        btPowerOff.setOnClickListener (this);

        soundpool=new SoundPool (1, AudioManager.STREAM_NOTIFICATION, 100);
        soundid=soundpool.load (this, R.raw.rfid_beep, 1);
    }

    @Override
    public void onClick(View v) {

        if (v.getId() == R.id.btnOpen) {
            if (this.open()) {
                btnOpen.setEnabled(false);
                btnClose.setEnabled(true);
            }
        } else if (v.getId() == R.id.btnClose) {
            this.close();
            btnOpen.setEnabled(true);
            btnClose.setEnabled(false);
        } else if (v.getId() == R.id.btnPowerOn) {
            PowerUtil.power_uhf("1");
            btPowerOn.setEnabled(false);
            btPowerOff.setEnabled(true);
        } else if (v.getId() == R.id.btnPowerOff) {
            PowerUtil.power_uhf("0");
            btPowerOn.setEnabled(true);
            btPowerOff.setEnabled(false);
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        //getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    protected void onDataReceived(final byte[] buffer, final int size) {
        runOnUiThread (new Runnable () {
            public void run() {
                if (mReception != null && size > 0) {
                    byte[] id = new byte[size];
                    System.arraycopy (buffer, 0, id, 0, size);
                    String hex = ByteUtils.bytesToHexString (id);

                    if (hex.length() == 60) {
                        // 转换hex到ASCII字符串
                        String ASCIItoHex = ByteUtils.convertHexToString (hex);
                        // 反转第1到15位字符（卡号数据）
                        String temp = ByteUtils.rev (ASCIItoHex.substring (1, 15));

                        // 提取卡号部分(前4个字符)和国家代码部分(后10个字符)
                        String cardNumberHex = temp.substring (0, 4);     // 卡号部分(十六进制)
                        String countryCodeHex = temp.substring (4);       // 国家代码部分(十六进制)

                        // 直接组合十六进制数据，不需要转换为十进制
                        String fullHexData = cardNumberHex + countryCodeHex;

                        // 对长度不足12位的十六进制数据前补零
                        if (fullHexData.length() < 12) {
                            fullHexData = ByteUtils.padHexWithZeros(fullHexData, 12);
                        }

                        // 根据需要进行填充
                        String data = "";
                        if (fullHexData.length() != 15) {
                            data = ByteUtils.pad1(fullHexData, 15, false);
                        } else {
                            data = fullHexData;
                        }

                        soundpool.play (soundid, 1, 1, 0, 0, 1);
                        mReception.setText ("");
                        mReception.append (data); // 显示十六进制数据
                    } else {
                        Toast.makeText (LFActivity.this, "read error", Toast.LENGTH_SHORT).show ();
                    }
                }
            }
        });
    }



    public void showResult(byte[] buff) {
        String temStr=ByteUtils.bytesToHexString (buff);
        soundpool.play (soundid, 1, 1, 0, 0, 1);
        mReception.setText ("");
        mReception.append (temStr);
    }


    public static String binary(byte[] bytes, int radix) {
        return new BigInteger (1, bytes).toString (radix);
    }


}
