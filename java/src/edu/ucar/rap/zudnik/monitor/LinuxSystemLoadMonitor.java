// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.io.*;
import java.util.*;
import java.rmi.*;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Mon Feb 12 17:11:37 MST 2001
 * @version $Id: LinuxSystemLoadMonitor.java,v 1.4 2012/09/25 16:51:57 gaydos Exp $
 */
public class LinuxSystemLoadMonitor extends edu.ucar.rap.zudnik.monitor.SystemLoadMonitor implements java.io.Serializable
{
    /**
     * Constructor calls super
     */
    public LinuxSystemLoadMonitor( )
    {
        super();
    }


    /**
     * Constructor calls super
     */
    public LinuxSystemLoadMonitor( String target )
    {
        super();
    }


    /**
     * Check the system load
     */
    public void checkLoad( )
    {
        try
        {
            Vector output          = executeCommand("uptime");
            String uptime          = (String) output.elementAt(0);
            StringTokenizer tokens = new StringTokenizer(uptime.substring( uptime.indexOf("load average:"), uptime.length() ));
            float  load0           = 0;
            float  load5           = 0;
            float  load15          = 0;

            uptime = uptime.substring( uptime.indexOf("load average:"), uptime.length() );

            tokens.nextToken();
            tokens.nextToken();
            load0  = new Float(tokens.nextToken(", ")).floatValue();
            load5  = new Float(tokens.nextToken(", ")).floatValue();
            load15 = new Float(tokens.nextToken(", ")).floatValue();

            setValue( new Float(load5) );
        }
        catch(Throwable t)
        {
            Log.error("LinuxSystemLoadMonitor.checkLoad()", t);
        }
    }


    /**
     * Test the functionality of this class.
     *
     * @param args
     */
    public static void main( String[] args ) throws Exception
    {
        if(args.length != 3)
        {
            System.out.println("Usage:\n  java edu.ucar.rap.zudnik.LinuxSystemLoadMonitor [firewall] [gateway] [host]");
            System.exit(0);
        }

        Monitor m = new LinuxSystemLoadMonitor();

        m.setFirewall(args[0]);
        m.setGateway(args[1]);
        m.setHost(args[2]);
        m.sendOut();

        System.out.println(m.valueToString());
    }
}


