package com.example.lfdemo.utils;

import android.util.Log;

import java.io.File;
import java.io.FileWriter;

public class PowerUtil {

    private static String TAG="PowerUtil";
    private final static String UHF="/proc/gpiocontrol/set_uhf";



    public static void power_uhf(String id) {
        try {
            FileWriter localFileWriterOn=new FileWriter (new File (UHF));
            localFileWriterOn.write (id);
            localFileWriterOn.close ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

}
