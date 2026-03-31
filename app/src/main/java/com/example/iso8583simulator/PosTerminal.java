package com.example.iso8583simulator;

import static com.example.iso8583simulator.ISOUtils.addTPDUAndLength;
import static com.example.iso8583simulator.ISOUtils.bytesToHex;

import android.content.Context;
import android.util.Log;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.packager.ISO87BPackager;

import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class PosTerminal {

    Context context;

    public PosTerminal(Context context) {
        this.context = context;
    }

    public void sendSaleRequest() {
        try {
            ISO87BPackager packager = new ISO87BPackager();
            ISOMsg isoMsg = new ISOMsg();
            isoMsg.setPackager(packager);

            isoMsg.setMTI("0200");                  // sale req

            isoMsg.set(2, "536561234573100229");    // pan - card number
            isoMsg.set(3, "000000");                // processing code - transaction type
            isoMsg.set(4, "000000001000");          // amount

            String datetime = new SimpleDateFormat("MMddHHmmss", Locale.getDefault()).format(new Date());

            isoMsg.set(11, String.format("%06d", new Random().nextInt(999999))); // transaction id
            isoMsg.set(12, datetime.substring(4));  // Local Time
            isoMsg.set(13, datetime.substring(0, 4)); // Local Date
            isoMsg.set(14, "2812");                 // Expiration Date (YYMM) - Added per spec
            isoMsg.set(18, "5999");                 // Merchant Category Code
            isoMsg.set(22, "051");                  // pos entry mode
            isoMsg.set(24, "001");                  // NII - Added as it is Mandatory
            isoMsg.set(25, "00");                   // POS Condition Code
            isoMsg.set(35, "5413330089020011D491260107936");
            isoMsg.set(37, "123456789012");         // retrieval reference number
            isoMsg.set(41, "TERMID01");             // terminal id
            isoMsg.set(42, "MERCHANT000001 ");      // merchant id - Padded to exactly 15 chars
            isoMsg.set(49, "144");                  // currency code - lkr
            isoMsg.set(62, "INV001");               // Invoice/ECR Ref # - Added as Key Field

            byte[] data = isoMsg.pack();            // converting to binary
            byte[] finalMsg = addTPDUAndLength(data);

            Log.d("ISO_REQ", bytesToHex(finalMsg));

            Socket socket = new Socket("127.0.0.1", 5000);
            socket.getOutputStream().write(finalMsg);   // send req
            socket.getOutputStream().flush();

            byte[] respBuffer = new byte[2048];
            int len = socket.getInputStream().read(respBuffer);

            Log.d("ISO_RESP", bytesToHex(respBuffer));

            byte[] isoResp = Arrays.copyOfRange(respBuffer, 7, len);        // remove length, tpdu

            ISOMsg response = new ISOMsg();
            response.setPackager(packager);
            response.unpack(isoResp);               // binary to fields

            Log.d("ISO8583", "RC=" + response.getString(39));    // response code
//            Log.d("ISO8583", "Amount=" + response.getString(04));

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
