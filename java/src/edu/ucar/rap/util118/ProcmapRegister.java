// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 2005 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// * Created by gaydos on 2/28/13
// Author: S. Sullivan, 2007

package edu.ucar.rap.util118;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.SimpleTimeZone;

// @See:  cvs/java/src/edu/ucar/rap/sysview/apps/sysview1/ProcmapReg.java
public class ProcmapRegister {

  static int startTimeSec = (int) (System.currentTimeMillis() / 1000);
  static int bugs = 0;

  public static void register(
    String procmapHost,
    int procmapPort,
    int seqNum,
    String processName,
    String instanceName,
    String userName,
    String statusMsg)
    throws IOException
  {
    String localHostName = "unknown";
    try { localHostName = InetAddress.getLocalHost().getHostName(); }
    catch (UnknownHostException exc) {
      exc.printStackTrace();
    }

    int messageType = 400;         // registerId
    int headerLen = 20;
    int msgLen = 512;
    int bufLen = headerLen + msgLen;
    byte[] bbuf = new byte[ bufLen];
    int curpos = 0;

    // Header
    curpos = putInt( bbuf, curpos, 0xf0f0f0f0);
    curpos = putInt( bbuf, curpos, 0xf0f0f0f0);
    curpos = putInt( bbuf, curpos, messageType);
    curpos = putInt( bbuf, curpos, msgLen);
    curpos = putInt( bbuf, curpos, seqNum);
    if (curpos != headerLen) throwerr("register: headerLen mismatch");

    // Message
    int nowTimeSec = (int) (System.currentTimeMillis() / 1000);
    int deltaSec = 60;
    int maxDeltaSec = 2 * deltaSec;
    int pid = getPid();
    if (pid < 0) pid = 999999;
    curpos = putInt( bbuf, curpos, pid);
    curpos = putInt( bbuf, curpos, nowTimeSec);
    curpos = putInt( bbuf, curpos, startTimeSec);
    curpos = putInt( bbuf, curpos, maxDeltaSec);
    curpos = putInt( bbuf, curpos, 0);

    curpos = headerLen + 32;
    curpos = putString( bbuf, curpos, 64, processName);
    curpos = putString( bbuf, curpos, 64, instanceName);
    curpos = putString( bbuf, curpos, 64, localHostName);
    curpos = putString( bbuf, curpos, 32, userName);
    curpos = putString( bbuf, curpos, 256, statusMsg);
    if (curpos != bufLen) throwerr("register: bufLen mismatch");

    // Send the message and read the response.
    int replyMaxLen = 1000;
    byte[] replyBuf = new byte[ replyMaxLen];
    int replyLen = 0;
    try {

      // Send the message
      InetSocketAddress inetAddr = new InetSocketAddress(
        procmapHost, procmapPort);
      Socket sock = new Socket();
      sock.connect( inetAddr, 10*1000);        // timeout in milliseconds
      OutputStream ostm = sock.getOutputStream();
      ostm.write( bbuf);
      ostm.flush();

      // Read the reply header
      InputStream istm = sock.getInputStream();
      while (replyLen < headerLen) {
        int readlen = istm.read( replyBuf, replyLen, replyMaxLen - replyLen);
        if (readlen < 0) break;
        replyLen += readlen;
      }

      // Handle the reply header.
      // See: cvs/apps/procmap/src/procmap/Procmap.cc
      int replyMsgLen = 0;
      int replyOffset = 0;
      if (replyLen >= 20) {
        // cvs/libs/toolsa/src/sockutil/sockutil.c: SKU_write_header
        // typedef struct {
        //   ui32 long1; /* set to SOCKUTIL_HEADER_CODE */
        //   ui32 long2; /* set to SOCKUTIL_HEADER_CODE */
        // } SKU_code_t;

        int code1 = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        int code2 = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        // cvs/libs/toolsa/src/sockutil/sockutil.c: SKU_write_header
        // cvs/libs/toolsa/src/include/toolsa/sockutil.h
        //    typedef struct {
        //      si32 id;
        //      si32 len; /* message size in bytes, not including header */
        //      si32 seq_no;
        //    } SKU_header_t;

        int headerId = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        replyMsgLen = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        int replySeqno = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        if (bugs >= 1) {
          prtln("reply header: code1:       " + code1);
          prtln("reply header: code2:       " + code2);
          prtln("reply header: id:          " + headerId);
          prtln("reply header: msgLen:      " + replyMsgLen);
          prtln("reply header: seq_no:      " + replySeqno);
        }
      }

      // Read the reply message.
      while (replyLen < headerLen + replyMsgLen) {
        int readlen = istm.read( replyBuf, replyLen, replyMaxLen - replyLen);
        if (readlen < 0) break;
        replyLen += readlen;
      }

      // Handle the reply message.
      // See: cvs/apps/procmap/src/procmap/Procmap.cc
      //
      // cvs/libs/toolsa/src/include/toolsa/procmap.h
      // #define PROCMAP_SUCCESS 1
      // #define PROCMAP_FAILURE 0
      // typedef struct {
      //   si32 uptime;         /* number of secs the mapper has been running */
      //   si32 return_code;
      //   si32 n_procs; /* the number of procs which match the request;
      //                  * this number of info_t structs follow */
      //   si32 reply_time; /* the time the reply message was created */
      // } PROCMAP_reply_t;
      if (replyLen >= 36) {
        int uptimeSec = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        int retcode = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        int numProcs = getInt( replyBuf, replyOffset);
        replyOffset += 4;

        int replyTimeSec = getInt( replyBuf, replyOffset);
        replyOffset += 4;
        Date replyDate = new Date( 1000 * (long) replyTimeSec);
        SimpleDateFormat sdf = new SimpleDateFormat(
          "yyyy-MM-dd' 'HH:mm:ss 'UTC'");
        sdf.setTimeZone( new SimpleTimeZone( 0, "UTC"));

        if (bugs >= 1) {
          prtln("reply msg: uptime sec:     " + uptimeSec
                + "  hours: " + (uptimeSec / (double) 3600));
          prtln("reply msg: retcode:        " + retcode
                + "  " + (retcode == 1 ? "(SUCCESS)" : "(FAILURE)"));
          prtln("reply msg: num procs:      " + numProcs);
          prtln("reply msg: reply time sec  " + replyTimeSec
                + "  date: " + sdf.format( replyDate));
        }
      }

      istm.close();
      sock.close();
    }
    catch( IOException exc) {
      exc.printStackTrace();
      throwerr("register: cannot connect to host: \"" + procmapHost + "\""
               + "  port: " + procmapPort);
    }

  } // end register

  static int putInt(
    byte[] bbuf,
    int curpos,
    int ival)
    throws IOException
  {
    if (curpos + 4 > bbuf.length) throwerr("putInt: overrun");
    for (int ii = 0; ii < 4; ii++) {
      bbuf[curpos + 4 - 1 - ii] = (byte) (ival & 0xff);
      ival >>= 8;
    }
    curpos += 4;
    return curpos;
  }

  static int getInt(
    byte[] bbuf,
    int curpos)
    throws IOException
  {
    if (curpos + 4 > bbuf.length) throwerr("getInt: overrun");
    int ival = 0;
    for (int ii = 0; ii < 4; ii++) {
      ival <<= 8;
      ival |= bbuf[curpos + ii] & 0xff;
    }
    return ival;
  }

  static int putString(
    byte[] bbuf,
    int curpos,
    int maxLen,
    String stg)
    throws IOException
  {
    if (curpos + maxLen > bbuf.length) throwerr("putInt: overrun");
    byte[] bytes = stg.getBytes();
    int copyLen = Math.min( bytes.length, maxLen);
    for (int ii = 0; ii < copyLen; ii++) {
      bbuf[ curpos + ii] = bytes[ii];
    }
    curpos += maxLen;
    return curpos;
  }

// Returns -1 if error

  static int getPid()
    throws IOException
  {
    String pidstg = null;
    try {
      Process proc = Runtime.getRuntime().exec(
        new String[] {"bash", "-c", "echo $PPID"});
      InputStream istm = proc.getInputStream();
      int buflen = 1000;
      byte[] bbuf = new byte[ buflen];
      int curlen = 0;
      while (true) {
        int readlen = istm.read( bbuf, curlen, buflen - curlen);
        if (readlen < 0) break;
        curlen += readlen;
      }
      istm.close();

      int rc = 0;
      try { rc = proc.waitFor(); }
      catch( InterruptedException exc) {}
      if (rc != 0) throwerr("getPid: bad rc: " + rc);

      pidstg = new String( bbuf, 0, curlen).trim();
    }
    catch (IOException exc) {
      pidstg = null;
    }

    int pid = -1;
    if (pidstg != null) {
      try { pid = Integer.parseInt( pidstg); }
      catch( NumberFormatException exc) {}
    }
    return pid;
  } // end getPid

  static void throwerr( String msg)
    throws IOException
  {
    throw new IOException( msg);
  }


  static void prtln( String msg) {
    System.out.println( msg);
  }


} // end class
