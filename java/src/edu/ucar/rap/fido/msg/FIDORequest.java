// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:24 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDORequest
//
//  $Id: FIDORequest.java,v 1.22 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.msg;

import edu.ucar.rap.fido.client.FIDOProxy;
import edu.ucar.rap.fido.client.IFIDOMsgHandler;
import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.DataType;
import edu.ucar.rap.fido.data.Fields;
import edu.ucar.rap.fido.data.constraint.ConstraintType;
import edu.ucar.rap.fido.data.constraint.DataConstraint;
import edu.ucar.rap.fido.data.constraint.MinMaxConstraint;
import edu.ucar.rap.fido.data.constraint.OrderByConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.decorator.DataSetDecorators;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.unit.StaticUnitConverter;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.msg.Msg;

/**
 *  This class is a convenience wrapper for edu.ucar.rap.msg.Msg, providing an
 *  easy to use interface for creating and sending FIDO messages.
 */
public class FIDORequest extends FIDOMsg
{
  /**  The constraints. */
  private Constraints constraints = new Constraints();

  /**  The decorators. */
  private DataSetDecorators decorators = new DataSetDecorators();

  /**  The data fields. */
  private Fields fields = new Fields();

  /**  Flag indicating whether finalizeMsg() has been called. */
  private boolean finalized = false;

  /**
   *  Create a new FIDO request.
   *
   *  @param command The command type of this request.
   */
  public FIDORequest( FIDOCommand command )
  {
    Msg msg = command.createMsg();
    setMsg( msg );
    put( MsgKey.CONSTRAINTS, constraints );
    put( MsgKey.DECORATORS, decorators );
    put( MsgKey.FIELDS, fields );
  }

  /**
   *  Set the data type.
   */
  public void setDataType( DataType newDataType )
  {
    put( MsgKey.DATA_TYPE, newDataType );
  }

  /**
   *  Get a string representation of this command.
   */
  public String toString()
  {
    return "FIDORequest: " + super.toString();
  }

  /**
   *  Add a constraint to the constraints.
   */
  public void addConstraint( DataConstraint constraint )
  {
    constraints.addConstraint( constraint );
  }

  /**
   *  Set the site code.
   */
  public void setSiteCode( String siteCode )
  {
    addConstraint( new ValueConstraint( ConstraintType.SITE_CODE, siteCode ) );
  }

  /**
   *  Set the date range.
   */
  public void setDateRange( CalendarWrapper minTime, CalendarWrapper maxTime )
  {
    addConstraint( new MinMaxConstraint( ConstraintType.DATETIME, minTime, maxTime ) );
  }

  /**
   *  Set the data file directory.
   */
  public void setDirectory( String directory )
  {
    addConstraint( new ValueConstraint( ConstraintType.DIRECTORY, directory ) );
  }

  /**
   *  Set the profiler or satellite type.
   */
  public void setType( String type )
  {
    addConstraint( new ValueConstraint( ConstraintType.TYPE, type ) );
  }

  /**
   *  Set the bounding box.
   */
  public void setBoundingBox( edu.ucar.rap.fido.data.LatLonBoundingBox boundingBox )
  {
    addConstraint( new MinMaxConstraint( ConstraintType.LATITUDE,
                                         new Double( boundingBox.getMinLatitude() ),
                                         new Double( boundingBox.getMaxLatitude() ) ) );
    addConstraint( new MinMaxConstraint( ConstraintType.LONGITUDE,
                                         new Double( boundingBox.getMinLongitude() ),
                                         new Double( boundingBox.getMaxLongitude() ) ) );
  }

  /**
   * Set the fields.
   */
  public void setFields( Fields fields )
  {
    this.fields = fields;
    put( MsgKey.FIELDS, fields );
    decorators.setFields( fields );
  }

  /**
   *  Set the order by constraint.
   */
  public void setOrderBy( ConstraintType orderBy )
  {
    addConstraint( new OrderByConstraint( orderBy.toString() ) );
  }

  /**
   *  Add a unit converter.
   */
  public void addUnitConverter( StaticUnitConverter unitConverter )
  {
    decorators.addUnitConverter( unitConverter );
  }

  /**
   *  Add height interpolator.
   */
  public void addHeightInterpolate( int interval )
  {
    decorators.addHeightInterpolate( interval );
  }

  /**
   *  Add pressure interpolator.
   */
  public void addPressureInterpolate( int interval )
  {
    decorators.addPressureInterpolate( interval );
  }

  /**
   *  Add qc algorithm.
   */
  public void addQcAlgorithm( String algorithm )
  {
    decorators.addQcAlgorithm(algorithm);
  }

  /**
   * Add a pseudo sounding decorator
   *
   * @param latitude The arbitrary latitude value for the pseudo sounding
   * @param longitude The arbitrary longitude value for the pseudo sounding
   */
  public void addPseudoSounding( double latitude, double longitude )
  {
    decorators.addPseudoSounding( latitude, longitude );
  }


  /**
   * Add Sounding vertical interpolater
   */
   public void addSoundingInterpolate( String heightCoordinates, int increment )
   {
     decorators.addSoundingInterpolate( heightCoordinates, increment );
   }


  /**
   *  Add a field.
   */
  public void addField( String field )
  {
    fields.addField( field );
    decorators.addField( field );
  }

  /**
   *  Add user data to the message.  The user data must be serializable.
   */
  public void addUserData( Object userData )
  {
    put( MsgKey.USER_DATA, userData );
  }

  /**
   *  Finalize the message for sending.  This removes all unnecessary
   *  items from the message.
   */
  public void finalizeMsg()
  {
    if( ! finalized )
    {
      //  If there are no constraints, then remove the container
      if( constraints.isEmpty() )
      {
        Object o = remove( MsgKey.CONSTRAINTS );
        if( o == null )
        {
          Log.error( "FIDORequest.finalizeMsg() - Couldn't remove constraints." , null );
        }
      }
      //  If there are no decorators, then remove the container
      if( decorators.isEmpty() )
      {
        Object o = remove( MsgKey.DECORATORS );
        if( o == null )
        {
          Log.error( "FIDORequest.finalizeMsg() - Couldn't remove decorators." , null );
        }
      }
      else
      {
        decorators.finalizeDecorator();
      }

      //  If there are no fields, then remove the container
      if( fields.isEmpty() )
      {
        Object o = remove( MsgKey.FIELDS );
        if( o == null )
        {
          Log.error( "FIDORequest.finalizeMsg() - Couldn't remove fields." , null );
        }
      }
    }
    finalized = true;
  }

  /**
   *  Send the message to the server, and return the response.
   */
  public FIDOResponse getResponse()
  {
    finalizeMsg();
    Msg r = FIDOProxy.getFIDO().sendMsgSynch( getMsg() );
    return new FIDOResponse( r );
  }

  /**
   *  Send a message to the server.  The response will be handled
   *  by the given message handler.
   */
  public void sendRequest( IFIDOMsgHandler handler )
  {
    finalizeMsg();
    FIDOProxy.getFIDO().sendMsg( getMsg(), handler );
  }

}


