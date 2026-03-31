package com.example.iso8583simulator;

import static com.example.iso8583simulator.ISOUtils.addTPDUAndLength;
import static com.example.iso8583simulator.ISOUtils.bytesToHex;

import android.content.Context;
import android.util.Log;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.packager.ISO87BPackager;

import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

public class SwitchServer extends Thread {

    Context context;

    public SwitchServer(Context context) {
        this.context = context;
    }

    public void run() {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);

            while (true) {
                Socket socket = serverSocket.accept();

                byte[] buffer = new byte[2048];
                int len = socket.getInputStream().read(buffer);

                byte[] rawReq = new byte[len];
                System.arraycopy(buffer, 0, rawReq, 0, len);

                Log.d("SWITCH_REQ", bytesToHex(rawReq));

                byte[] iso = Arrays.copyOfRange(buffer, 7, len);    // remove length, tpdu

                ISO87BPackager packager = new ISO87BPackager();
                ISOMsg req = new ISOMsg();
                req.setPackager(packager);
                req.unpack(iso);

                Log.d("SWITCH", "MTI: " + req.getMTI());

                ISOMsg resp = buildResponse(req);

                byte[] respBytes = addTPDUAndLength(resp.pack());

                Log.d("SWITCH_RESP", bytesToHex(respBytes));

                socket.getOutputStream().write(respBytes);
                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ISOMsg buildResponse(ISOMsg req) throws Exception {

        ISOMsg resp = (ISOMsg) req.clone();         // copies req (including key fields 12, 13, 62)

        resp.setMTI("0210");

        String datetime = new SimpleDateFormat("MMddHHmmss", Locale.getDefault()).format(new Date());
        resp.set(7, datetime);

        resp.set(39, "00");                         // approved res code
        resp.set(37, "123456789012");               // retrieval reference number
        resp.set(38, "ABC123");                     // auth code

        return resp;
    }

}
