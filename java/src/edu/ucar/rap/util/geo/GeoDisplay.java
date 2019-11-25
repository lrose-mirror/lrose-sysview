// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.geo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * A simple JFrame used for displaying geographic data.  Renders Geo* classes
 * on a panel that is 360 pixels wide (X) and 180 pixels high (Y) to match
 * the geographic world, one degree per pixel.  Note that this class deals in
 * longitude as values between -180 and 180, and latitude between -90 and 90
 *
 * @author Aaron Braeckel
 */

public class GeoDisplay extends JFrame
{
  private JPanel _displayPanel = new DisplayPanel();
  private float _scale = 1.0f;
  private List _geoObjects = new ArrayList();

  public GeoDisplay( float scale )
  {
    _scale = scale;
    try
    {
      jbInit();
    }
    catch(Exception e)
    {
      e.printStackTrace();
    }
  }

  private void jbInit() throws Exception
  {
    this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    _displayPanel.setPreferredSize(new Dimension((int)(360*_scale),(int)( 180*_scale)));
    this.getContentPane().add(_displayPanel, BorderLayout.CENTER);
    _displayPanel.setBackground( Color.WHITE );
    this.pack();
  }

  public void addPoint( GeoLocation point )
  {
    synchronized( _geoObjects )
    {
      _geoObjects.add( point );
    }
    repaint();
  }

  public void addPoints( List<GeoLocation> points )
  {
    synchronized( _geoObjects )
    {
      for( Iterator iter = points.iterator();iter.hasNext();)
      {
        _geoObjects.add( iter.next() );
      }
    }
    repaint();
  }

  public void addRect( LonLatRect rect )
  {
    synchronized( _geoObjects )
    {
      _geoObjects.add( rect );
    }
    repaint();
  }

  public void addPath( LonLatPath path )
  {
    synchronized( _geoObjects )
    {
      _geoObjects.add( path );
    }
    repaint();
  }

  public void addArea( LonLatArea area )
  {
    synchronized( _geoObjects )
    {
      _geoObjects.add( area );
    }
    repaint();
  }

  private class DisplayPanel extends JPanel
  {
    protected void paintComponent( Graphics g )
    {
      super.paintComponent( g );

      //draw longitude lines
      g.setColor( Color.BLACK );
      //halfway
      int longitude = (int)(180 * _scale);
      int latitude = (int)(180 * _scale);
      g.drawLine( longitude, 0, longitude, latitude );

      synchronized( _geoObjects )
      {
        for( Iterator iter = _geoObjects.iterator(); iter.hasNext();)
        {
          Object obj = iter.next();

          if( obj instanceof LonLatPath )
          {
            LonLatPath path = (LonLatPath)obj;
            LonLatPoint[] points = path.getPathPoints();
            drawPolyline( points, g );

            LonLatArea[] areas = path.getAreas();
            for( int i = 0; i < areas.length; i++ )
            {
              drawArea( areas[i], g );
            }
          }
          else if( obj instanceof LonLatRect )
          {
            LonLatRect rect = (LonLatRect) obj;
            drawRect( rect, g );
          }
          else if( obj instanceof LonLatArea )
          {
            drawArea( (LonLatArea) obj, g );
          }
          else if( obj instanceof GeoLocation )
          {
            GeoLocation point = (GeoLocation) obj;
            drawPoint( point, g );
          }
          else
          {
            System.out.println( "Skipping unknown geo object type: "+obj.getClass() );
          }
        }
      }
    }
  }

  protected LonLatPoint projectIntoScreenSpace( GeoLocation point )
  {
    LonLatPoint translatedPoint = new LonLatPoint();
    //translate the space from -180,180 and -90,90 to 0,360 and 0,180
    translatedPoint.set( point.getLongitude() + 180, point.getLatitude() + 90 );

    //scale the data to match the current size of the panel
    translatedPoint.set( translatedPoint.getLongitude() * _scale, translatedPoint.getLatitude() * _scale );

    //compensate for the fact that y drawing is done top to bottom, but
    //the world coordinate system goes bottom to top
    translatedPoint.setLatitude( (180*_scale) - translatedPoint.getLatitude() );

    return translatedPoint;
  }

  protected void drawRect( LonLatRect rect, Graphics g )
  {
    LonLatPoint[] points = rect.getPoints();
    LonLatPoint mins = projectIntoScreenSpace( points[0] );
    LonLatPoint minXMaxY = projectIntoScreenSpace( points[1] );
    LonLatPoint maxs = projectIntoScreenSpace( points[2] );
    LonLatPoint maxXMinY = projectIntoScreenSpace( points[3] );
    g.setColor( Color.BLUE );
    g.drawLine( Math.round( mins.getLongitude() ), Math.round( mins.getLatitude()), Math.round( minXMaxY.getLongitude()), Math.round( minXMaxY.getLatitude() ) );
    g.drawLine( Math.round( minXMaxY.getLongitude()), Math.round( minXMaxY.getLatitude()), Math.round( maxs.getLongitude()), Math.round( maxs.getLatitude()) );
    g.drawLine( Math.round( maxs.getLongitude()), Math.round( maxs.getLatitude()), Math.round( maxXMinY.getLongitude()), Math.round( maxXMinY.getLatitude()) );
    g.drawLine( Math.round( maxXMinY.getLongitude()), Math.round( maxXMinY.getLatitude()), Math.round( mins.getLongitude()), Math.round( mins.getLatitude()) );
//    System.out.println( "Drawing rect "+ rect );
  }

  protected void drawPoint( GeoLocation point, Graphics g )
  {
    LonLatPoint screenPoint = projectIntoScreenSpace( point );
    g.setColor( Color.BLACK );
    g.drawLine( Math.round( screenPoint.getLongitude() ), Math.round( screenPoint.getLatitude() ),
                Math.round( screenPoint.getLongitude() ), Math.round( screenPoint.getLatitude() ));
//    System.out.println( "Drawing point "+ point );
  }

  protected void drawArea( LonLatArea area, Graphics g )
  {
    Polygon polygon = new Polygon();

    for (GeoLocation point : area.getPoints())
    {

      LonLatPoint prePoint = new LonLatPoint( point.getLongitude(), point.getLatitude() );
      LonLatPoint curPoint = projectIntoScreenSpace( prePoint );
      polygon.addPoint( Math.round( curPoint.getLongitude()), Math.round( curPoint.getLatitude()) );
    }

    g.setColor( Color.GREEN );
    g.drawPolygon( polygon );
  }

  protected void drawPolyline( LonLatPoint[] points, Graphics g )
  {
    LonLatPoint lastPoint = null;
    LonLatPoint lastDrawnPoint = new LonLatPoint();
    LonLatPoint curDrawnPoint = new LonLatPoint();
    for( int i = 0; i < points.length; i++ )
    {
      LonLatPoint curPoint = points[i];
      if( i == 0 )
      {
        lastPoint = curPoint;
        continue;
      }
      g.setColor( Color.RED );
//      System.out.println( "Going from " + lastPoint + " to " + curPoint );

      lastDrawnPoint = projectIntoScreenSpace( lastPoint );
      curDrawnPoint = projectIntoScreenSpace( curPoint );
//      System.out.println( "Drawing from " + lastDrawnPoint + " to " + curDrawnPoint );
      //draw the segment between the last point and this point
      g.drawLine( Math.round( lastDrawnPoint.getLongitude() ),
                  Math.round( lastDrawnPoint.getLatitude() ),
                  Math.round( curDrawnPoint.getLongitude() ),
                  Math.round( curDrawnPoint.getLatitude() ) );
      lastPoint = curPoint;
    }
  }

  public static void main( String[] args )
  {
    GeoDisplay display = new GeoDisplay( 15.0f );
    //KDEN
   LonLatPoint kden = new LonLatPoint( -104.65, 39.83 );
   //KORL
   LonLatPoint korl = new LonLatPoint( -81.33, 28.55 );
   //KSEA
   LonLatPoint ksea = new LonLatPoint( -122.32, 47.45 );
   //KNYC
   LonLatPoint knyc = new LonLatPoint( -73.97, 40.78 );
   //KSFO
   LonLatPoint ksfo = new LonLatPoint( -122.37, 37.62 );
   //KLAX
   LonLatPoint klax = new LonLatPoint( -118.38, 33.93 );

   LonLatPath path = new LonLatPath( new LonLatPoint[]{kden,korl}, 50, 62.5f );
//      _geoObjects.add( path );

   LonLatPath path2 = new LonLatPath( new LonLatPoint[]{ksea, klax, ksfo, kden, korl, knyc}, 50, 62.5f );
   display.addPath( path2 );

   LonLatRect usRect = new LonLatRect( -125, 25, -70, 50 );
   display.addRect( usRect );

   display.setVisible( true );
  }
}
