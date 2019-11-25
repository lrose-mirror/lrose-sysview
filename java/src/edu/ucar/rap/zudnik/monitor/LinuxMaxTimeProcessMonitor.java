// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.rmi.*;
import java.io.*;
import java.util.*;

/**
 *
 * @author David Hahn
 * @date Tue Mar 13 12:02:24 MST 2001
 * @version $Id: LinuxMaxTimeProcessMonitor.java,v 1.4 2012/09/25 16:51:57 gaydos Exp $
 */
public class LinuxMaxTimeProcessMonitor extends edu.ucar.rap.zudnik.monitor.MaxTimeProcessMonitor implements java.io.Serializable
{
    /**
     * Default constructor
     */
    public LinuxMaxTimeProcessMonitor()
    { }


    /**
     * Check the process
     *
     * @param process The name of the process to check
     * @return The number of seconds the process has been running
     */
    protected Long checkProcess( String process )
    {
        Vector output = null;

        /* execute the ps command */
        output = executeCommand("ps auxwww");

        /* initialize the time to zero */
        long time = 0;

        /* search each line to match the process name */
        for( int i = 0; i < output.size(); i++ )
        {
            String line = (String) output.elementAt(i);

            /* if the line matches extract the time from it */
            if( line.indexOf(process) >= 0 )
            {
                StringTokenizer token  = new StringTokenizer(line);
                String		minStr = null;
                String		secStr = null;
                int 		min    = 0;
                int 		sec    = 0;

                /* the time is the 10th token */
                for( int j = 0; j < 9; j++ )
                    token.nextToken();

                /* grab the minutes and remove leading spaces */
                minStr = token.nextToken(":");
                while( minStr.startsWith(" ") ) minStr = minStr.substring(1, minStr.length());

                /* grab the seconds and remove the leading ':' */
                secStr = token.nextToken(" ");
                secStr = secStr.substring(1, secStr.length());

                /* convert the strings to integers */
                min = new Integer(minStr).intValue();
                sec = new Integer(secStr).intValue();

                /* calculate the time */
                time += 60 * min + sec;
            }
        }

        return new Long( time );
    }


    /**
     * Test the functionality of this class.
     *
     * @param args
     */
    public static void main( String[] args ) throws Exception
    {
        if( args.length != 4 )
        {
            System.out.println("Usage: java edu.ucar.rap.zudnik.LinuxMaxTimeProcessMonitor [firewall] [gateway] [host] [process_name]");
            System.exit(0);
        }

        Monitor lpm = new LinuxMaxTimeProcessMonitor();

        lpm.setFirewall(args[0]);
        lpm.setGateway(args[1]);
        lpm.setHost(args[2]);
        lpm.setTarget(args[3]);

        lpm.sendOut();
        System.out.println(lpm.valueToString() + ": " + lpm.getValue());
    }
}


