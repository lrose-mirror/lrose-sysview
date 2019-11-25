// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOMsg
//
//  $Id: FIDOMsgXML.java,v 1.16 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.msg;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.xml.XMLizable;
import java.util.*;
import org.jdom2.*;
import org.jdom2.output.Format;

/**
 *   This class is a wrapper for the edu.ucar.rap.msg.Msg
 *   class, providing XMLizable features.
 */
public class FIDOMsgXML implements XMLizable, FIDOMsgConst
{
  public static final String XML_ELEMENT_FIDO_MESSAGE        = "fido-message";
  public static final String XML_ELEMENT_FIDO_DATA_TYPE      = "fido-data-type";
  public static final String XML_ELEMENT_FIDO_DATA           = "fido-data";
  public static final String XML_ELEMENT_FIDO_MESSAGE_ENTRY  = "fido-message-entry";
  public static final String XML_ELEMENT_FIDO_CONSTRAINTS    = "fido-constraints";
  public static final String XML_ELEMENT_AGE_CONSTRAINT      = "age-constraint";
  public static final String XML_ELEMENT_VALUE_CONSTRAINT    = "value-constraint";
  public static final String XML_ELEMENT_MIN_CONSTRAINT      = "min-constraint";
  public static final String XML_ELEMENT_MAX_CONSTRAINT      = "max-constraint";
  public static final String XML_ELEMENT_MINMAX_CONSTRAINT   = "minmax-constraint";
  public static final String XML_ELEMENT_ORDERBY_CONSTRAINT  = "orderby-constraint";

  public static final String XML_ATTRIBUTE_ID      = "id";
  public static final String XML_ATTRIBUTE_COMMAND = "command";
  public static final String XML_ATTRIBUTE_KEY     = "key";
  public static final String XML_ATTRIBUTE_DATA_CLASS = "data-class";
  public static final String XML_ATTRIBUTE_NAME    = "name";
  public static final String XML_ATTRIBUTE_MIN     = "min";      //  min, for MinConstraint and MinMaxConstraint
  public static final String XML_ATTRIBUTE_MAX     = "max";      //  max, for MaxConstraint and MinMaxConstraint
  public static final String XML_ATTRIBUTE_VALUE   = "value";    //  The value for a ValueConstraint
  public static final String XML_ATTRIBUTE_AGE     = "age";      //  value for AgeConstraint, in seconds
  public static final String XML_ATTRIBUTE_UNITS   = "units";    //  Units for value in an AgeConstraint

  /** The message. */
  Msg msg;

  /**
   *  Create a new FIDOMsgXML instance.
   */
  public FIDOMsgXML()
  {
  }

  /**
   *  Create a new FIDOMsgXML instance.
   *
   *  @param msg The message.
   */
  public FIDOMsgXML( Msg msg )
  {
    this.msg = msg;
  }

  /**
   *  Create a new FIDOMsgXML instance.
   */
  public FIDOMsgXML( FIDOMsg fidoMsg )
  {
    this.msg = fidoMsg.getMsg();
  }

  /**
   *  Create a new FIDOMsgXML instance.
   *
   *  @param id The message id
   *  @param command The message command
   */
  public FIDOMsgXML( String id, String command )
  {
    msg = new Msg( id, command );
  }

  /**
   *  Set the message.
   */
  public void setMsg( Msg msg )
  {
    this.msg = msg;
  }

  /**
   *  Get the message.
   */
  public Msg getMsg()
  {
    return msg;
  }

  /**
   *  Put a key value pair into the message.
   */
  public void put( Object key, Object value )
  {
    msg.put( key, value );
  }

  /**
   *  Get a value from the message.
   */
  public Object get( Object key )
  {
    return msg.get( key );
  }

  /**
   *  Get a string representation of the message.
   */
  public String toString()
  {
    return msg.toString();
  }

  /**
   *  Turn a DataConstraint into a jdom element.
   */
  protected Element constraintToXML( DataConstraint constraint )
  {
    Element element = null;
    String name = constraint.getName();
    org.jdom2.Attribute nameAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_NAME, name );
    if( constraint instanceof ValueConstraint )
    {
      Object value = ((ValueConstraint)constraint).getValue();
      element = new Element( XML_ELEMENT_VALUE_CONSTRAINT );
      org.jdom2.Attribute valueAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_VALUE, value.toString() );
      element.setAttribute( nameAttribute );
      element.setAttribute( valueAttribute );
    }
    else if( constraint instanceof MinMaxConstraint )
    {
      Object min = ((MinMaxConstraint)constraint).getMin();
      Object max = ((MinMaxConstraint)constraint).getMax();
      element = new Element( XML_ELEMENT_MINMAX_CONSTRAINT );
      org.jdom2.Attribute minAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_MIN, min.toString() );
      org.jdom2.Attribute maxAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_MAX, max.toString() );
      element.setAttribute( nameAttribute );
      element.setAttribute( minAttribute );
      element.setAttribute( maxAttribute );
    }
    else if( constraint instanceof MaxConstraint )
    {
      Object max = ((MinMaxConstraint)constraint).getMax();
      element = new Element( XML_ELEMENT_MAX_CONSTRAINT );
      org.jdom2.Attribute maxAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_MAX, max.toString() );
      element.setAttribute( nameAttribute );
      element.setAttribute( maxAttribute );
    }
    else if( constraint instanceof MinConstraint )
    {
      Object min = ((MinMaxConstraint)constraint).getMin();
      element = new Element( XML_ELEMENT_MIN_CONSTRAINT );
      org.jdom2.Attribute minAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_MIN, min.toString() );
      element.setAttribute( nameAttribute );
      element.setAttribute( minAttribute );
    }
    else if( constraint instanceof AgeConstraint )
    {
      int amount = ((AgeConstraint)constraint).getAmount();
      String field = ((AgeConstraint)constraint).getFieldString();
      element = new Element( XML_ELEMENT_AGE_CONSTRAINT );
      org.jdom2.Attribute amountAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_AGE, ""+amount );
      org.jdom2.Attribute fieldAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_UNITS, field );
      element.setAttribute( nameAttribute );
      element.setAttribute( amountAttribute );
      element.setAttribute( fieldAttribute );
    }
    else if( constraint instanceof OrderByConstraint )
    {
      element = new Element( XML_ELEMENT_ORDERBY_CONSTRAINT );
      element.setAttribute( nameAttribute );
    }
    return element;
  }

  /**
   *  Get a DataConstraint from a jdom Element.
   */
  protected DataConstraint constraintFromXML( Element element ) throws DataConversionException
  {
    DataConstraint constraint = null;
    String constraintType = element.getName();
    String name = element.getAttributeValue( XML_ATTRIBUTE_NAME );
    if( constraintType.equals( XML_ELEMENT_VALUE_CONSTRAINT ) )
    {
      String value = element.getAttributeValue( XML_ATTRIBUTE_VALUE );
      constraint = new ValueConstraint( name, value );
    }
    else if( constraintType.equals( XML_ELEMENT_MINMAX_CONSTRAINT ) )
    {
      String min = element.getAttributeValue( XML_ATTRIBUTE_MIN );
      String max = element.getAttributeValue( XML_ATTRIBUTE_MAX );
      constraint = new MinMaxConstraint( name, min, max );
    }
    else if( constraintType.equals( XML_ELEMENT_MAX_CONSTRAINT ) )
    {
      String max = element.getAttributeValue( XML_ATTRIBUTE_MAX );
      constraint = new MaxConstraint( name, max );
    }
    else if( constraintType.equals( XML_ELEMENT_MIN_CONSTRAINT ) )
    {
      String min = element.getAttributeValue( XML_ATTRIBUTE_MIN );
      constraint = new MinConstraint( name, min );
    }
    else if( constraintType.equals( XML_ELEMENT_AGE_CONSTRAINT ) )
    {
      org.jdom2.Attribute ageAttribute = element.getAttribute( XML_ATTRIBUTE_AGE );
      int age = ageAttribute.getIntValue();
      String units = element.getAttributeValue( XML_ATTRIBUTE_UNITS );
      constraint = new AgeConstraint( name, units, age );
    }
    else if( constraintType.equals( XML_ELEMENT_ORDERBY_CONSTRAINT ) )
    {
      constraint = new OrderByConstraint( name );
    }

    return constraint;
  }

  /**
   *  Return the message as a jdom Element.
   */
  public Element toXML()
  {
    Element msgElement = new Element( XML_ELEMENT_FIDO_MESSAGE );

    String id = (String)msg.get( Msg.KEY_ID );
    String command = (String)msg.get( Msg.KEY_COMMAND );

    org.jdom2.Attribute idAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_ID, id );
    msgElement.setAttribute( idAttribute );
    org.jdom2.Attribute commandAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_COMMAND, command );
    msgElement.setAttribute( commandAttribute );

    Enumeration keys = msg.keys();
    while( keys.hasMoreElements() )
    {
      String key = (String)keys.nextElement();
      if( key.equals( KEY_ID ) || key.equals( KEY_COMMAND ) )
      {
        //  Already got these
        continue;
      }
      else if( key.equals( KEY_DATA_TYPE ) )
      {
        String dataType = (String)msg.get( KEY_DATA_TYPE );
        Element element = new Element( XML_ELEMENT_FIDO_DATA_TYPE );
        element.setText( dataType );
        msgElement.addContent( element );
      }
      else if( key.equals( KEY_CONSTRAINTS ) )
      {
        Element constraintsElement = new Element( XML_ELEMENT_FIDO_CONSTRAINTS );
        Constraints constraints = Constraints.getMsgConstraints( msg );
        Iterator iter = constraints.getConstraints();
        while( iter.hasNext() )
        {
          DataConstraint constraint = (DataConstraint)iter.next();
          Element element = constraintToXML( constraint );
          if( element != null )
          {
            constraintsElement.addContent( element );
          }
        }
        msgElement.addContent( constraintsElement );
      }
      else if( key.equals( KEY_DATA ) )
      {
        String dataClass = (String)msg.get( KEY_DATA_CLASS );
        Element dataElement = new Element( XML_ELEMENT_FIDO_DATA );
        org.jdom2.Attribute dataClassAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_DATA_CLASS, dataClass );
        dataElement.setAttribute( dataClassAttribute );
        if( dataClass.equals( VALUE_DATA_CLASS_DATASET ) )
        {
          DataSet ds = (DataSet)msg.get( KEY_DATA );
          dataElement.addContent( ds.toString() );
        }
        else
        {
          dataElement.addContent( "Data was not XMLizable" );
        }
        msgElement.addContent( dataElement );
      }
      else
      {
        Object value = msg.get( key );
        Element keyElement = new Element( XML_ELEMENT_FIDO_MESSAGE_ENTRY );
        org.jdom2.Attribute keyAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_KEY, key );
        org.jdom2.Attribute valueAttribute = new org.jdom2.Attribute( XML_ATTRIBUTE_VALUE, value.toString() );
        keyElement.setAttribute( keyAttribute );
        keyElement.setAttribute( valueAttribute );
        msgElement.addContent( keyElement );
      }
    }

    return msgElement;
  }

  /**
   *  Initialize the message from a jdom Element.
   */
  public void initFromXML( Element msgElement ) throws Exception
  {
    String id = msgElement.getAttributeValue( XML_ATTRIBUTE_ID );
    String command = msgElement.getAttributeValue( XML_ATTRIBUTE_COMMAND );
    msg = new Msg( id, command );
    List children = msgElement.getChildren();
    Iterator iter = children.iterator();
    while( iter.hasNext() )
    {
      Element child = (Element)iter.next();
      String name = child.getName();
      if( name.equals( XML_ELEMENT_FIDO_DATA_TYPE ) )
      {
        String dataType = child.getTextNormalize();
        put( KEY_DATA_TYPE, dataType );
      }
      else if( name.equals( XML_ELEMENT_FIDO_CONSTRAINTS ) )
      {
        Constraints constraints = new Constraints();
        List constraintElements = child.getChildren();
        Iterator constraintIter = constraintElements.iterator();
        while( constraintIter.hasNext() )
        {
          Element constraintElement = (Element)constraintIter.next();
          DataConstraint c = constraintFromXML( constraintElement );
          constraints.addConstraint( c );
        }
        put( KEY_CONSTRAINTS, constraints );
      }
      else if( name.equals( XML_ELEMENT_FIDO_DATA ) )
      {
        String dataClass = child.getAttributeValue( XML_ATTRIBUTE_DATA_CLASS );
        put( KEY_DATA_CLASS, dataClass );
        put( KEY_DATA, "Cannot read data from XML yet." );
      }
      else if( name.equals( XML_ELEMENT_FIDO_MESSAGE_ENTRY ) )
      {
        String key = child.getAttributeValue( XML_ATTRIBUTE_KEY );
        String value = child.getAttributeValue( XML_ATTRIBUTE_VALUE );
        put( key, value );
      }
    }

    //  Add in a message source, so we can tell this message was initialized from XML
    put( KEY_MSG_SOURCE, "XML" );
  }


  public static void main( String [] args )
  {
    if( args.length > 0 && args[ 0 ].toUpperCase().equals( "READ" ) )
    {
      String xmlMsg =
        "<fido-message id=\"TestMsg\" command=\"edu.ucar.rap.fido.server.command.GetDataCommandHandler\">\n" +
        " <fido-constraints>\n" +
        "  <value-constraint name=\"site_code\" value=\"DEN\" />\n" +
        "  <minmax-constraint name=\"dt\" min=\"2001-11-01 00:00:00\" max=\"2001-11-01 12:00:00\" />\n" +
        " </fido-constraints>\n" +
        " <fido-data-type>Surface</fido-data-type>\n" +
        "</fido-message>";

      try
      {
        org.jdom2.input.SAXBuilder builder = new org.jdom2.input.SAXBuilder();
        java.io.StringReader reader = new java.io.StringReader( xmlMsg );
        Document doc = builder.build( reader );
        Element root = doc.getRootElement();
        FIDOMsgXML msg = new FIDOMsgXML();
        msg.initFromXML( root );
        System.out.println( "" + msg );
      }
      catch( Throwable t )
      {
        System.err.println( "Error converting XML to message: " + t );
      }
    }
    else
    {
      FIDOMsgXML msg = new FIDOMsgXML( "TestMsg", COMMAND_GET_DATA );
      Constraints c = new Constraints();
      ValueConstraint sc = new ValueConstraint( edu.ucar.rap.fido.db.IDBDataConst.DB_SITE_CODE, "DEN" );
      edu.ucar.rap.util.time.CalendarWrapper minTime = edu.ucar.rap.util.time.CalendarWrapper.valueOf( "2001-11-01 00:00:00" );
      edu.ucar.rap.util.time.CalendarWrapper maxTime = edu.ucar.rap.util.time.CalendarWrapper.valueOf( "2001-11-01 12:00:00" );
      MinMaxConstraint mm = new MinMaxConstraint( edu.ucar.rap.fido.db.IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
      OrderByConstraint order = new OrderByConstraint( edu.ucar.rap.fido.db.IDBDataConst.DB_TIMESTAMP );
      c.addConstraint( sc );
      c.addConstraint( mm );
      c.addConstraint( order );
      msg.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
      msg.put( FIDOMsgConst.KEY_CONSTRAINTS, c );

      Element element = msg.toXML();
      org.jdom2.output.XMLOutputter outputter = new org.jdom2.output.XMLOutputter( Format.getPrettyFormat() );
      try
      {
        outputter.output( element, System.out );
      }
      catch( Throwable t )
      {
        System.err.println( "Error outputting XML: " + t );
      }
    }
  }
}


