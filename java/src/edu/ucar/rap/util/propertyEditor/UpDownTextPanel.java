// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.Method;
import javax.swing.*;

/**
 * Reusable widget for editing an int, with up-down "spinner" buttons.
 * See CalendarEditPanel for example usage.
 */
public class UpDownTextPanel extends JPanel
{
  private JButton down;
  private int max = Integer.MAX_VALUE;
  private int min = Integer.MIN_VALUE;
  private int interval = 1;
  private Object ownerObject;
  private Method setIntMethod; // to be generic, use reflection
  private JTextField text;
  private JButton up;

  public UpDownTextPanel( Method setIntMethod, Object owner, Font font, int width, int arrowSize )
  {
    this( setIntMethod, owner, font, Integer.MIN_VALUE, Integer.MAX_VALUE, width, arrowSize );
  }

  public UpDownTextPanel( Method setIntMethod, Object owner, Font font, int min, int max, int width, int arrowSize )
  {
    this( setIntMethod, owner, font, min, max, width, arrowSize, true );
  }

  public UpDownTextPanel( Method setIntMethod, Object owner, Font font,
                          int min, int max, int width, int arrowSize, boolean allowsEdits )
  {
    this.setIntMethod = setIntMethod;
    this.ownerObject = owner;
    this.min = min;
    this.max = max;
    setLayout( new BorderLayout( 0, 0 ) );
    text = new JTextField( width );
    text.setFont( font );
    add( text, BorderLayout.CENTER );
    text.setEditable( true );
    if( allowsEdits )
    {
      text.addActionListener( new EnterListener() );
      text.addFocusListener( new TextFocusListener() );
    }

    JPanel upDown = new JPanel();
    upDown.setLayout( new BorderLayout( 0, 0 ) );
    add( upDown, BorderLayout.EAST );

    Icon upIcon = new ArrowIcon( arrowSize, arrowSize, ArrowIcon.UP );
    up = new JButton( upIcon );
    if( allowsEdits )
    {
      up.addActionListener( new UpListener() );
    }
    upDown.add( up, BorderLayout.NORTH );

    Icon downIcon = new ArrowIcon( arrowSize, arrowSize, ArrowIcon.DOWN );
    down = new JButton( downIcon );
    if( allowsEdits )
    {
      down.addActionListener( new DownListener() );
    }
    upDown.add( down, BorderLayout.SOUTH );
  }

  public int getTextAsInt()
  {
    try
    {
      return Integer.valueOf( text.getText() );
    }
    catch( Throwable t )
    {
    }
    return Integer.MIN_VALUE;
  }

  public void setEnabled( boolean enable )
  {
    text.setEnabled( enable );
    up.setEnabled( enable );
    down.setEnabled( enable );
  }

  public void setFont( Font f )
  {
    if( text != null )
    {
      text.setFont( f );
    }
  }

  public void setTextAsInt( int y )
  {
    text.setText( "" + y );
  }

  /**
   * Sets the integer interval of allowed values. The up and down arrows and user input (if allowed)
   * will be limited to values which are multiples of the interval plus the minimum. This method
   * also forces the maximum value to be an integer interval more than the min. If it is not, the
   * maximum value is adjusted down to the nearest interval.
   *
   * @param interval  an integer interval to impose on the scrolling and input
   */
  public void setInterval( int interval ) {
    this.interval = interval;
    max = min + ( (max - min)/interval ) * interval;
  }

  /////////////////////////////////////////
  class UpListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      try
      {
        int intPlus = getTextAsInt() + interval;
        if( intPlus > max )
        {
          intPlus = min;
        }
        if( intPlus < min )
        {
          intPlus = min;
        }
        setTextAsInt( intPlus );
        // Invoke the method, which must take a single int parameter
        setIntMethod.invoke( ownerObject, intPlus );
        ((JButton)e.getSource()).setFocusPainted( false );
      }
      catch( Throwable nop )
      {
      }
    }
  }

  /////////////////////////////////////////
  class DownListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      try
      {
        int intMinus = getTextAsInt() - interval;
        if( intMinus < min )
        {
          intMinus = max;
        }
        if( intMinus > max )
        {
          intMinus = max;
        }
        setTextAsInt( intMinus );
        // Invoke the method, which must take a single int parameter
        setIntMethod.invoke( ownerObject, intMinus );
        ((JButton)e.getSource()).setFocusPainted( false );
      }
      catch( Throwable nop )
      {
      }
    }
  }

  /////////////////////////////////////////
  class EnterListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      // the user typed 'Enter' while editing the TextField.
      try
      {
        // Invoke the method, which must take a single int parameter
        int intTemp = getTextAsInt();
        intTemp = min + ( (intTemp - min)/interval ) * interval;
        if( intTemp > max )
        {
          intTemp = max;
        }
        if( intTemp < min )
        {
          intTemp = min;
        }
        setTextAsInt( intTemp );

        setIntMethod.invoke( ownerObject, intTemp );
      }
      catch( Throwable nop )
      {
      }
    }
  }

  /////////////////////////////////////////
  // Inner class to listen for the Focus lost text field events
  class TextFocusListener implements FocusListener
  {
    public void focusLost( FocusEvent e )
    {
      // the user clicked elsewhere while editing the TextField.
      try
      {
        // Invoke the method, which must take a single int parameter
        int intTemp = getTextAsInt();
        intTemp = min + ( (intTemp - min)/interval ) * interval;
        if( intTemp > max )
        {
          intTemp = max;
        }
        if( intTemp < min )
        {
          intTemp = min;
        }

        setIntMethod.invoke( ownerObject, intTemp );
      }
      catch( Throwable nop )
      {
      }
    }

    public void focusGained( FocusEvent e )
    {
    }
  }

  ////////////////////////////////////////////////////////////////////////////////
  // Used for the up/down buttons in UpDownTextPanel
  class ArrowIcon implements Icon
  {
    public final static int UP   = 1;
    public final static int DOWN = 2;
    private int width;
    private int height;
    private Polygon triangle = null;
    private Color color = Color.black;

    public ArrowIcon( int w, int h, int style )
    {
      width = w;
      height = h;
      createTriangle( style );
    }

    public ArrowIcon( int w, int h, int style, Color color )
    {
      width = w;
      height = h;
      this.color = color;
      createTriangle( style );
    }

    private void createTriangle( int style )
    {
      int[] x = new int[ 3 ];
      int[] y = new int[ 3 ];

      switch( style )
      {
        case UP:
          x[0] = width / 2;
          y[0] = 0;
          x[1] = 0;
          y[1] = height;
          x[2] = width +1;
          y[2] = height +1;
          break;
        case DOWN:
          x[0] = width / 2;
          y[0] = height;
          x[1] = 0;
          y[1] = 0;
          x[2] = width;
          y[2] = 0;
          break;
      }
      triangle = new Polygon( x, y, 3 );
    }

    public void paintIcon( Component c, Graphics g, int xo, int yo )
    {
      int[] xx = new int[ 3 ];
      int[] yy = new int[ 3 ];
      for( int i = 0; i < 3; i++ )
      {
        xx[ i ] = triangle.xpoints[ i ] + xo;
        yy[ i ] = triangle.ypoints[ i ] + yo;
      }
      g.setColor( color );
      g.fillPolygon( xx, yy, 3 );
    }

    public int getIconWidth()
    {
      return width;
    }

    public int getIconHeight()
    {
      return height;
    }
  }
}


