// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.dataWrapper;

import java.util.*;
import java.io.*;

/**
 * Title:
 * Description:
 * Company:
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: GenericCLI.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */

public class GenericCLI
{
    /**
     * The hashtable to lookup vectors by names
     */
    public Hashtable listInfo;


    /**
     * Default constructor
     */
    public GenericCLI()
    {
        listInfo = new Hashtable();
    }


    /**
     * Parse the command line entered
     *
     * @param command The command line entered by a user
     */
    public void parseCommand( String command )
    {
        if( command.startsWith("show") )
            runShowCommand(command);
        else if( command.startsWith("add") )
            runAddCommand(command);
        else if( command.startsWith("remove") )
            runRemoveCommand(command);
        else if( command.startsWith("copy") )
            runCopyCommand(command);
        else if( command.startsWith("list") )
            runListCommand(command);
        else if( command.startsWith("quit") || command.startsWith("exit") )
            System.exit(0);
        else if( command.startsWith("clear") )
            listInfo = new Hashtable();
    }


    /**
     * The show command will get a list from the listInfo hashtable and print its contents
     */
    protected void runShowCommand( String command )
    {
        StringTokenizer tokens = new StringTokenizer(command);

        if( !tokens.nextToken().equals("show") ) return;

        while( tokens.hasMoreTokens() )
        {
            String next = tokens.nextToken();
            Vector info = (Vector) listInfo.get(next);

            if( info == null ) { System.out.println( "No information found: " + next ); continue; }

            System.out.println(next + " :");
            for( int i = 0; i < info.size(); i++ )
                System.out.println( info.elementAt(i) );
        }
    }


    /**
     * The add command will add to a list in the listInfo hashtable
     */
    protected void runAddCommand( String command )
    {
        StringTokenizer tokens = new StringTokenizer(command);

        if( !tokens.nextToken().equals("add") ) return;
        if( !tokens.hasMoreTokens() ) return;

        String list = tokens.nextToken();
        Vector info = (Vector) listInfo.get(list);

        if( info == null ) { info = new Vector(); listInfo.put(list, info); }

        while( tokens.hasMoreTokens() )
        {
            String next = tokens.nextToken();

            info.addElement(next);
        }
    }


    /**
     * The remove command will remove from a list in the listInfo hashtable
     */
    protected void runRemoveCommand( String command )
    {
        StringTokenizer tokens = new StringTokenizer(command);

        if( !tokens.nextToken().equals("remove") ) return;
        if( !tokens.hasMoreTokens() ) return;

        String list = tokens.nextToken();
        Vector info = (Vector) listInfo.get(list);

        if( info == null ) return;

        if( !tokens.hasMoreTokens() ) { listInfo.remove(list); return; }

        while( tokens.hasMoreTokens() )
        {
            String next = tokens.nextToken();

            info.removeElement(next);
        }
    }


    /**
     * Copy the contents of one list into another list
     */
    protected void runCopyCommand( String command )
    {
        StringTokenizer tokens = new StringTokenizer(command);

        if( !tokens.nextToken().equals("copy") ) return;
        if( !tokens.hasMoreTokens() ) return;

        String source  = tokens.nextToken();
        String dest    = tokens.nextToken();
        Vector sourceV = (Vector) listInfo.get(source);
        Vector destV   = (Vector) listInfo.get(dest);

        if( sourceV == null ) return;
        if( destV == null ) { destV = new Vector(); listInfo.put(dest, destV); }

        for( int i = 0; i < sourceV.size(); i++ )
        {
            destV.addElement(sourceV.elementAt(i));
        }
    }


    /**
     * Shows a list of all the lists in memory
     */
    protected void runListCommand( String command )
    {
        StringTokenizer tokens = new StringTokenizer(command);

        if( !tokens.nextToken().equals("list") ) return;

        Enumeration keys = listInfo.keys();

        while( keys.hasMoreElements() )
        {
            String next = (String) keys.nextElement();
            Vector v    = (Vector) listInfo.get(next);

            System.out.println( next + "(" + v.size() + ")" );
        }
    }


    /**
     * Run the command line interface for creating a climatology job
     */
    public static void main(String[] args) throws Exception
    {
        GenericCLI     cli = new GenericCLI();
        BufferedReader in  = new BufferedReader(new InputStreamReader(System.in));
        String         bf  = null;

        System.out.print("CLI> ");
        while((bf = in.readLine()) != null)
        {
            cli.parseCommand(bf);
            System.out.print("CLI> ");
        }
    }
}


