package net.gbs.gbsassettracking.tools;

import static androidx.fragment.app.FragmentManager.TAG;

import android.util.Log;

import com.honeywell.aidc.BarcodeReadEvent;
import com.honeywell.aidc.ScannerNotClaimedException;
import com.honeywell.aidc.ScannerUnavailableException;
import com.honeywell.aidc.TriggerStateChangeEvent;
import com.honeywell.aidc.UnsupportedPropertyException;


import net.gbs.gbsassettracking.MainActivity;

import java.util.HashMap;
import java.util.Map;

public class MBarcodeReader {
    private com.honeywell.aidc.BarcodeReader barcodeReader;
    private com.honeywell.aidc.BarcodeReader.BarcodeListener barcodeListener;
    private com.honeywell.aidc.BarcodeReader.TriggerListener triggerListener;
    public static MBarcodeReader barCodeReader;
    public static MBarcodeReader getInstance(com.honeywell.aidc.BarcodeReader.BarcodeListener barcodeListener, com.honeywell.aidc.BarcodeReader.TriggerListener triggerListener){
        if (barCodeReader==null){
            barCodeReader = new MBarcodeReader(barcodeListener,triggerListener);
        }
        return barCodeReader;
    }
    public MBarcodeReader(com.honeywell.aidc.BarcodeReader.BarcodeListener barcodeListener, com.honeywell.aidc.BarcodeReader.TriggerListener triggerListener) {
        barcodeReader = MainActivity.Companion.getBarcodeReader();
        this.barcodeListener = barcodeListener;
        this.triggerListener = triggerListener;
        installBarcodeReader();
    }

    private void installBarcodeReader() {
        if (barcodeReader != null) {

            // register bar code event listener
           // barcodeReader.addBarcodeListener(barcodeListener);

            // set the trigger mode to client control
            try {
                barcodeReader.setProperty(
                        com.honeywell.aidc.BarcodeReader.PROPERTY_TRIGGER_CONTROL_MODE,
                        com.honeywell.aidc.BarcodeReader.TRIGGER_CONTROL_MODE_CLIENT_CONTROL
                );
            } catch (UnsupportedPropertyException e) {
            }
            // register trigger state change listener


            Map<String, Object> properties = new HashMap<String, Object>();
            properties.put("DATA_PROCESSOR_ENABLE_URI", false);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_DATA_PROCESSOR_LAUNCH_BROWSER, false);
            properties.put("KEYBOARD_WEDGE_ENABLED", false);
            properties.put("SCANWEDGE_ENABLE", false);
            properties.put("data_processing_enabled", false);
            properties.put("wedge.intent.enable", true);
            properties.put("wedge.keyboard.enable", false);
            properties.put("wedge.display.enable", false);
            // Set Symbologies On/Off
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_CODE_128_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_GS1_128_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_QR_CODE_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_CODE_39_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_DATAMATRIX_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_UPC_A_ENABLE, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_EAN_13_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_AZTEC_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_CODABAR_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_INTERLEAVED_25_ENABLED, true);
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_PDF_417_ENABLED, true);
            // Set Max Code 39 barcode length
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_CODE_39_MAXIMUM_LENGTH, 30);
            // Turn on center decoding
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_CENTER_DECODE, true);
            // Disable bad read response, handle in onFailureEvent
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_NOTIFICATION_BAD_READ_ENABLED, true);
            // Apply the settings
            properties.put(com.honeywell.aidc.BarcodeReader.PROPERTY_EAN_13_CHECK_DIGIT_TRANSMIT_ENABLED, true);
            barcodeReader.setProperties(properties);
        }

    }
    public void onTrigger (TriggerStateChangeEvent triggerStateChangeEvent){
        try {
            // only handle trigger presses
            // turn on/off aimer, illumination and decoding
            barcodeReader.aim(triggerStateChangeEvent.getState());
            barcodeReader.light(triggerStateChangeEvent.getState());
            barcodeReader.decode(triggerStateChangeEvent.getState());

        } catch (ScannerNotClaimedException e) {
            e.printStackTrace();
        } catch (ScannerUnavailableException e) {
            e.printStackTrace();
        }
    }

    public void onResume(){
        if (barcodeReader != null) {
            try {
                barcodeReader.claim();
                barcodeReader.addBarcodeListener(barcodeListener);
                barcodeReader.addTriggerListener(triggerListener);
//                Log.d(TAG, "barcodeOnResume: fragmentName : "+fragmentName);
            } catch (ScannerUnavailableException e) {
                e.printStackTrace();
            }
        }
    }

    public void onPause(){
        if (barcodeReader != null) {
            // release the scanner claim so we don't get any scanner
            // notifications while paused.
            barcodeReader.release();
            barcodeReader.removeBarcodeListener(barcodeListener);
            barcodeReader.removeTriggerListener(triggerListener);
//            barcodeReader.close();
        }
    }
    public String scannedData(BarcodeReadEvent barcodeReadEvent){
        Log.d(TAG, "barcodescannedData: "+String.valueOf(barcodeReadEvent.getBarcodeData()).trim());
        return String.valueOf(barcodeReadEvent.getBarcodeData()).trim();
    }
}
