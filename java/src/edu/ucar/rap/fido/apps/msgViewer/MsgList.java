// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgList
//
//  $Id: MsgList.java,v 1.8 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.xml.XMLizable;
import edu.ucar.rap.msg.*;
import java.util.*;
import org.jdom2.*;
import org.jdom2.output.Format;

/**
 *  This class holds a list of messages.
 */
public class MsgList implements XMLizable
{
  public static String XML_ELEMENT_FIDO_MESSAGE_LIST = "fido-msg-list";

  /** The list of messages. */
  private ArrayList msgs = new ArrayList();

  /** This class lets messages be associated with message names. */
  public class NamedMsg
  {
    private String name;
    private Msg msg;

    public NamedMsg( String n, Msg m )
    {
      name = n;
      msg = m;
    }

    public Msg getMsg()
    {
      return msg;
    }

    public String getName()
    {
      return name;
    }

    public boolean equals( Object obj )
    {
      if( obj instanceof NamedMsg )
      {
        return ((NamedMsg)obj).getName().equals( name );
      }
      return false;
    }
  }

  /**
   *  Create a new MsgList instance.
   */
  public MsgList()
  {
  }

  /**
   *  Add a message to the list.
   */
  public void addMsg( String name, Msg msg )
  {
    NamedMsg nm = new NamedMsg( name, msg );
    msgs.add( nm );
  }

  /**
   *  Remove a message from the list.
   */
  public void removeMsg( String name )
  {
    NamedMsg nm = new NamedMsg( name, null );
    msgs.remove( nm );
  }

  /**
   *  Get a message.
   */
  public Msg getMsg( int i )
  {
    NamedMsg nm = (NamedMsg)msgs.get( i );
    Msg m = null;
    if( nm != null )
    {
      m = nm.getMsg();
    }
    return m;
  }

  /**
   *  Get a message.
   */
  public Msg getMsg( String name )
  {
    NamedMsg nm = new NamedMsg( name, null );
    int i = msgs.indexOf( nm );
    Msg m = null;
    if( i != -1 )
    {
      nm = (NamedMsg)msgs.get( i );
      if( nm != null )
      {
        m = nm.getMsg();
      }
    }
    return m;
  }

  /**
   *  Get the index for a message.
   */
  public int indexOf( String name )
  {
    int index = -1;
    for( int i = 0; i < msgs.size(); i++ )
    {
      NamedMsg nm = (NamedMsg)msgs.get( i );
      if( name.equals( nm.getName() ) )
      {
        index = i;
        break;
      }
    }
    return index;
  }

  /**
   *  Get a list of the names of the messages.
   */
  public String [] getMsgNames()
  {
    String [] msgNames = new String[ size() ];
    for( int i = 0; i < msgNames.length; i++ )
    {
      NamedMsg nm = (NamedMsg)msgs.get( i );
      String name = nm.getName();
      msgNames[ i ] = name;
    }
    return msgNames;
  }

  /**
   *  Get the number of messages in the list.
   */
  public int size()
  {
    return msgs.size();
  }

  /**
   *  Remove all messages from the list.
   */
  public void clear()
  {
    msgs.clear();
  }

  /**
   *  Get a XML element representing this message list.
   */
  public Element toXML()
  {
    Element msgListElement = new Element( XML_ELEMENT_FIDO_MESSAGE_LIST );

    Iterator iter = msgs.iterator();
    while( iter.hasNext() )
    {
      NamedMsg nm = (NamedMsg)iter.next();
      Msg msg = nm.getMsg();
      FIDOMsgXML xmlMsg = new FIDOMsgXML( msg );
      Element messageElement = xmlMsg.toXML();
      msgListElement.addContent( messageElement );
    }

    return msgListElement;
  }

  /**
   *  Initialize the list from an XML element.
   */
  public void initFromXML( Element element ) throws Exception
  {
    clear();
    List children = element.getChildren( FIDOMsgXML.XML_ELEMENT_FIDO_MESSAGE );
    Iterator iter = children.iterator();
    int i = 1;
    while( iter.hasNext() )
    {
      Element child = (Element)iter.next();
      FIDOMsgXML msgXML = new FIDOMsgXML();
      msgXML.initFromXML( child );
      String name = "Message " + i;
      addMsg( name, msgXML.getMsg() );
      i++;
    }
  }

  /**
   *  Get a string representation of this message list.
   */
  public String toString()
  {
    StringBuffer sb = new StringBuffer();
    sb.append( "MsgList: \n" );
    int numMsgs = size();
    String [] msgNames = getMsgNames();
    for( int i = 0; i < msgNames.length; i++ )
    {
      String name = msgNames[ i ];
      Msg msg = getMsg( name );
      sb.append( "  " + name + ": " + msg + "\n" );
    }
    return sb.toString();
  }

  public static void main( String [] args )
  {
    MsgList list = new MsgList();
    String xmlMsgList =
      "<fido-msg-list>\n" +
        "<fido-message id=\"First\" command=\"edu.ucar.rap.fido.server.command.GetDataCommand\" />\n" +
        "<fido-message id=\"Second\" command=\"edu.ucar.rap.fido.server.command.GetMetaDataCommand\" />\n" +
        "<fido-message id=\"Third\" command=\"edu.ucar.rap.fido.server.command.RegisterDataObserverCommand\" />\n" +
        "<fido-message id=\"Fourth\" command=\"edu.ucar.rap.fido.server.command.PingCommand\" />\n" +
      "</fido-msg-list>\n";

    boolean fromXML = false;

    if( fromXML )
    {
      try
      {
        org.jdom2.input.SAXBuilder builder = new org.jdom2.input.SAXBuilder();
        java.io.StringReader reader = new java.io.StringReader( xmlMsgList );
        Document doc = builder.build( reader );
        Element root = doc.getRootElement();
        MsgList ml = new MsgList();
        ml.initFromXML( root );
        System.out.println( ml );
      }
      catch( Throwable t )
      {
        System.err.println( "Error converting XML to message: " + t );
      }

    }
    else
    {
      Msg msg = new Msg( "First", FIDOMsgConst.COMMAND_GET_DATA );
      list.addMsg( "First Message", msg );
      msg = new Msg( "Second", FIDOMsgConst.COMMAND_GET_META_DATA );
      list.addMsg( "Second Message", msg );
      msg = new Msg( "Third", FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER );
      list.addMsg( "Third Message", msg );
      msg = new Msg( "Fourth", FIDOMsgConst.COMMAND_PING );
      list.addMsg( "Fourth Message", msg );

      Element listElement = list.toXML();
      org.jdom2.output.XMLOutputter outputter = new org.jdom2.output.XMLOutputter( Format.getPrettyFormat() );
      try
      {
        outputter.output( listElement, System.out );
      }
      catch( Throwable t )
      {
        System.err.println( "Error outputting XML: " + t );
      }
    }
  }

}


