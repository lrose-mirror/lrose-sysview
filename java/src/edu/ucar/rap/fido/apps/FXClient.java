// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FXClient
//
//  A FIDO client to handle XML requests.
//
//  $Id: FXClient.java,v 1.5 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.apps;

import edu.ucar.rap.fido.msg.*;
import java.io.*;
import java.util.*;
import org.jdom2.*;
import org.jdom2.input.*;
import org.jdom2.output.*;

/**
 *
 */
public class FXClient implements Runnable
{
  private boolean debug = false;

  private String outputFilename;

  private String inputFilename;

  private boolean stop = false;

  private OutputStream oStream;

  private InputStream iStream;


  /**
   *
   */
  public FXClient()
  {
  }

  /**
   *
   */
  public boolean getDebug()
  {
    return debug;
  }

  /**
   *
   */
  public void setDebug( boolean debug )
  {
    this.debug = debug;
  }

  /**
   *
   */
  public String getOutputFilename()
  {
    return outputFilename;
  }

  /**
   *
   */
  public void setOutputFilename( String outputFilename )
  {
    this.outputFilename = outputFilename;
  }

  /**
   *
   */
  public String getInputFilename()
  {
    return inputFilename;
  }

  /**
   *
   */
  public void setInputFilename( String inputFilename )
  {
    this.inputFilename = inputFilename;
  }

  private InputStream getInputStream()
  {
    if( iStream == null )
    {
      if( inputFilename != null )
      {
        try
        {
          iStream = new FileInputStream( inputFilename );
        }
        catch( Throwable t )
        {
          error( "Couldn't open input file: " + inputFilename, t );
        }
      }
      else
      {
        iStream = System.in;
      }
    }
    return iStream;
  }

  private OutputStream getOutputStream()
  {
    if( oStream == null )
    {
      if( outputFilename != null )
      {
        try
        {
          oStream = new FileOutputStream( outputFilename );
        }
        catch( Throwable t )
        {
          error( "Couldn't open output file: " + outputFilename, t );
        }
      }
      else
      {
        oStream = System.out;
      }
    }
    return oStream;
  }

  /**
   *
   */
  public void handleXMLMsg( Element msgElement )
  {
    OutputStream os = getOutputStream();
    XMLOutputter outputter = new XMLOutputter( Format.getPrettyFormat() );
    try
    {
      outputter.output( msgElement, os );
    }
    catch( Throwable t )
    {
      error( "Couldn't write output: " + msgElement, t );
    }
  }

  /**
   *
   */
  public void processElement( Element root )
  {
    if( root.getName().equals( FIDOMsgXML.XML_ELEMENT_FIDO_MESSAGE ) )
    {
      handleXMLMsg( root );
    }
    else
    {
      List children = root.getChildren();
      Iterator iter = children.iterator();
      while( iter.hasNext() )
      {
        Element child = (Element)iter.next();
        processElement( child );
      }
    }
  }

  /**
   *
   */
  public void run()
  {

    while( ! stop )
    {
      try
      {
        InputStream is = getInputStream();
        org.jdom2.input.SAXBuilder builder = new org.jdom2.input.SAXBuilder();
        Document doc = builder.build( is );
        Element root = doc.getRootElement();
        processElement( root );


      }
      catch( Throwable t )
      {
        error( "Couldn't build document", t );
      }
    }
  }

  public void error( String errorMsg, Throwable t )
  {
    System.err.println( "ERROR: " + errorMsg + ": " + t );
    if( debug )
    {
      t.printStackTrace();
    }
  }

  /**
   *
   */
  public static void usage( int exitCode )
  {
    System.err.println( "Usage: java edu.ucar.rap.fido.apps.FXClient [-debug]\n" );
    System.err.println( "       [{-inputfile | -if} filename] [{-outputfile | -of} filename]\n" );
    System.exit( exitCode );
  }

  /**
   *
   */
  public static void parseArgs( String [] args, FXClient fxClient )
  {
    int i = args.length;
    while( i > 0 )
    {
      int ind = args.length - i;
      if( args[ ind ].equals( "-if" ) ||
          args[ ind ].equals( "-inputfile" ) )
      {
        i++;
        if( i > 0 )
        {
          ind = args.length - i;
          String filename = args[ ind ];
          fxClient.setInputFilename( filename );
          i++;
        }
        else
        {
          usage( 1 );
        }
      }
      else if( args[ ind ].equals( "-of" ) ||
               args[ ind ].equals( "-outputfile" ) )
      {
        i++;
        if( i > 0 )
        {
          ind = args.length - i;
          String filename = args[ ind ];
          fxClient.setOutputFilename( filename );
          i++;
        }
        else
        {
          usage( 1 );
        }
      }
      else if( args[ ind ].equals( "-d" ) ||
               args[ ind ].equals( "-debug" ) )
      {
        fxClient.setDebug( true );
      }
    }
  }

  /**
   *
   */
  public static void main(String[] args)
  {
    FXClient fxClient = new FXClient();

    parseArgs( args, fxClient );
    fxClient.run();
  }
}


