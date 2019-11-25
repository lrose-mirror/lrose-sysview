// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//$Id: ColoredJTable.java,v 1.5 2012/09/25 16:51:55 gaydos Exp $
//

package edu.ucar.rap.util.swing;

import java.awt.Color;
import java.awt.Component;
import java.util.Vector;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;


/**
 * A JTable implementation where you can define the alternating row color.
 * The "skip" value can be defined, but is set to 2 by default. Can also
 * define the background color. It is LIGHT_GRAY by default.
 *
 */
public class ColoredJTable extends JTable
{
  private Color _alternatingRowColor = Color.LIGHT_GRAY;
  private int _alternatingIndex = 2;

  /**
   * Default constructor.
   */
  public ColoredJTable(  )
  {
    super();
  }

  /**
   * Calls super constructor.
   * @param numRows
   * @param numColumns
   */
  public ColoredJTable( int numRows, int numColumns )
  {
    super( numRows, numColumns );
  }

  /**
   * Constructs a <code>ColoredJTable</code> to display the values in the
   * <code>Vector</code> of <code>Vectors</code>, <code>rowData</code>, with
   * column names, <code>columnNames</code>.  The <code>Vectors</code>
   * contained in <code>rowData</code> should contain the values for that row.
   * In other words, the value of the cell at row 1, column 5 can be obtained
   * with the following code:
   *
   * <p>
   * <pre>((Vector)rowData.elementAt(1)).elementAt(5);</pre>
   * </p>
   *
   * <p></p>
   *
   * @param rowData the data for the new table
   * @param columnNames names of each column
   */
  public ColoredJTable( Vector rowData, Vector columnNames )
  {
    super( rowData, columnNames );
  }

  /**
   * Constructs a <code>ColoredJTable</code> to display the values in the two
   * dimensional array, <code>rowData</code>, with column names,
   * <code>columnNames</code>. <code>rowData</code> is an array of rows, so
   * the value of the cell at row 1, column 5 can be obtained with the
   * following code:
   *
   * <p>
   * <pre> rowData[1][5]; </pre>
   * </p>
   *
   * <p>
   * All rows must be of the same length as <code>columnNames</code>.
   * </p>
   *
   * <p></p>
   *
   * @param rowData the data for the new table
   * @param columnNames names of each column
   */
  public ColoredJTable( final Object[][] rowData, final Object[] columnNames )
  {
    super( rowData, columnNames );
  }


  /**
   * Calls super constructor.
   * @param dm
   * @param cm
   * @param sm
   */
  public ColoredJTable(TableModel dm, TableColumnModel cm, ListSelectionModel sm)
  {
    super(dm, cm, sm);
  }

  /**
   * Calls super constructor.
   * @param dm
   * @param cm
   */
  public ColoredJTable(TableModel dm, TableColumnModel cm)
  {
    super(dm, cm);
  }

  /**
   * Calls super constructor.
   * @param dm
   */
  public ColoredJTable(TableModel dm)
  {
    super(dm);
  }

  /* (non-Javadoc)
   * @see javax.swing.JTable#prepareRenderer(javax.swing.table.TableCellRenderer, int, int)
   */
  public Component prepareRenderer( TableCellRenderer renderer, int row, int col )
  {
    Component c = super.prepareRenderer( renderer, row, col );

    if( ( ( row % _alternatingIndex ) == _alternatingIndex - 1 ) && !isCellSelected( row, col ) )
    {
      c.setBackground( _alternatingRowColor );
    }
    else
    {
      c.setBackground( getBackground(  ) );
    }

    return c;
  }

  /**
   *
   * @param index
   */
  public void setAlternatingIndex( int index )
  {
    if( index < 1 )
    {
      throw new IllegalArgumentException( "Must be greater than 0" );
    }
    _alternatingIndex = index;
  }

  /**
   *
   * @param color
   */
  public void setAlternatingRowColor( Color color )
  {
    if( color == null )
    {
      throw new NullPointerException(  );
    }

    _alternatingRowColor = color;
  }

  public static void main( String[] args )
  {
    Object[][] data =
      new Object[][]
      {
        new Object[] { new Integer( 1 ), "whoopie" },
        new Object[] { new Integer( 2 ), "yay" },
        new Object[] { new Integer( 3 ), "yippee" },
      new Object[] { new Integer( 4 ), "woohah" },
      new Object[] { new Integer( 5 ), "woohah" },
      new Object[] { new Integer( 6 ), "woohah" },
      new Object[] { new Integer( 7 ), "woohah" },
      new Object[] { new Integer( 8 ), "woohah" },
      new Object[] { new Integer( 9 ), "woohah" },
      new Object[] { new Integer( 10 ), "woohah" },
      new Object[] { new Integer( 11 ), "woohah" },
      new Object[] { new Integer( 12 ), "woohah" }
      };
    Object[] columnNames = new Object[] { "Number", "Valuable Comment" };
    ColoredJTable table = new ColoredJTable( data, columnNames );
    table.setAlternatingIndex( 5 );
    javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane( table );

    javax.swing.JFrame frame = new javax.swing.JFrame( "Test ColoredJTable" );
    frame.setSize( 600, 600 );
    frame.getContentPane(  ).add( scrollPane );
    frame.setVisible( true );
    frame.setDefaultCloseOperation( javax.swing.JFrame.EXIT_ON_CLOSE );
  }
}


