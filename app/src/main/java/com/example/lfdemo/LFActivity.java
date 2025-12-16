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
        switch (v.getId ()) {
            case R.id.btnOpen:
                if (this.open ()) {
                    btnOpen.setEnabled (false);
                    btnClose.setEnabled (true);
                }
                break;
            case R.id.btnClose:
                this.close ();
                btnOpen.setEnabled (true);
                btnClose.setEnabled (false);
                break;
            case R.id.btnPowerOn:
                PowerUtil.power_uhf ("1");
                btPowerOn.setEnabled (false);
                btPowerOff.setEnabled (true);
                break;
            case R.id.btnPowerOff:
                PowerUtil.power_uhf ("0");
                btPowerOn.setEnabled (true);
                btPowerOff.setEnabled (false);
                break;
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
        // TODO Auto-generated method stub
        runOnUiThread (new Runnable () {

            public void run() {
                byte[] id=new byte[size];
                if (mReception != null) {
                    if (size > 0) {
                        System.arraycopy (buffer, 0, id, 0, size);
                        String hex=ByteUtils.bytesToHexString (id);
                        if (hex.length () == 60) {
                            StringBuffer stringBuffer=new StringBuffer ();
                            String ASCIItoHex=ByteUtils.convertHexToString (hex);
                            String temp=ByteUtils.rev (ASCIItoHex.substring (1, 15)); // card number

                            String sub=temp.substring (0, 4); // card number
                            stringBuffer.append (ByteUtils.hexToDecimal (sub));
                            sub=temp.substring (4, temp.length ()); // country code
                            String s=new BigInteger (sub, 16).toString ();
                            stringBuffer.append (s);
                            String data="";
                            if (stringBuffer.toString ().length () != 15) {
                                data=ByteUtils.pad1 (stringBuffer.toString (), 15, false);
                            } else {
                                data=stringBuffer.toString ();
                            }
                            soundpool.play (soundid, 1, 1, 0, 0, 1);
                            mReception.setText ("");
                            mReception.append ("" + data); // show number
                        } else {
                            Toast.makeText (LFActivity.this, "read error", Toast.LENGTH_SHORT).show ();
                        }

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
