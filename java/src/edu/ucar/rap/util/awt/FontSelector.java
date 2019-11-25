// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.prefs.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import edu.ucar.rap.util.log.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 *
 * @author David Hahn (hahnd@starinst.org)
 * @version $Id: FontSelector.java,v 1.3 2012/09/25 16:51:55 gaydos Exp $
 */
public class FontSelector extends JDialog
{
  public static final String OK_BUTTON = "OK";
  public static final String CANCEL_BUTTON = "Cancel";

  private static final String SAMPLE_TEXT = "The quick brown fox jumped over the lazy dog.";

  private Font  _selectedFont    = null;
  private Class _preferenceClass = null;

  private JPanel _mainPanel       = new JPanel();
  private JPanel _fontFamilyPanel = new JPanel( new GridLayout( 1, 1 ) );
  private JPanel _fontStylePanel  = new JPanel( new GridLayout( 1, 1 ) );
  private JPanel _sizePanel       = new JPanel( new GridLayout( 1, 1 ) );
  private JPanel _previewPanel    = new JPanel( new GridLayout( 1, 1 ) );
  private JPanel _buttonPanel     = new JPanel( new GridLayout( 1, 2 ) );

  private JList            _fontFamilyList       = new JList();
  private JScrollPane      _fontFamilyScrollPane = new JScrollPane( _fontFamilyList );
  private DefaultListModel _fontFamilyListModel  = new DefaultListModel();

  private JComboBox            _fontStyleComboBox = new JComboBox();
  private DefaultComboBoxModel _fontStyleModel    = new DefaultComboBoxModel();

  private JSpinner           _sizeSpinner      = new JSpinner();
  private SpinnerNumberModel _sizeSpinnerModel = new SpinnerNumberModel( 14, 1, 50, 1 );

  private JTextArea _previewTA = new JTextArea( SAMPLE_TEXT, 1, SAMPLE_TEXT.length() );

  private JButton _okButton     = new JButton( OK_BUTTON );
  private JButton _cancelButton = new JButton( CANCEL_BUTTON );

  private String _buttonPressed;

  private static String PLAIN  = "Plain";
  private static String BOLD   = "Bold";
  private static String ITALIC = "Italic";

  private static Map<String,Integer> _styleStringToIntegerMap;

  static
  {
    _styleStringToIntegerMap = new HashMap<String,Integer>();
    _styleStringToIntegerMap.put( PLAIN, Font.PLAIN );
    _styleStringToIntegerMap.put( BOLD, Font.BOLD );
    _styleStringToIntegerMap.put( ITALIC, Font.ITALIC );
  }


  public FontSelector( Frame parent )
  {
    this( parent, null );
  }


  public FontSelector( Frame parent, Class preferenceClass )
  {
    super( parent, "Font Selection", true );

    _preferenceClass = preferenceClass;

    try
    {
      Preferences p = Preferences.userNodeForPackage( _preferenceClass );
      String fontName  = p.get( "fontName", "Arial" );
      String fontStyle = p.get( "fontStyle", "0" );
      String fontSize  = p.get( "fontSize", "14" );
      _selectedFont = new Font( fontName, Integer.parseInt( fontStyle ), Integer.parseInt( fontSize ) );
    }
    catch( Throwable t )
    {
      Log.warning( "Unable to build font from system preferences.", t );
    }

    initView();
  }


  public void initView()
  {
    GridBagLayout gbl = new GridBagLayout();
    gbl.setConstraints( _fontFamilyPanel, new GridBagConstraints( 0, 0, 4, 4, 3.0, 1.0, GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0 ) );
    gbl.setConstraints( _fontStylePanel,  new GridBagConstraints( 4, 0, 1, 2, 0.5, 1.0, GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0 ) );
    gbl.setConstraints( _sizePanel,       new GridBagConstraints( 4, 2, 1, 2, 0.5, 1.0, GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0 ) );
    gbl.setConstraints( _buttonPanel,     new GridBagConstraints( 0, 4, 6, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(0, 0, 0, 0), 0, 0 ) );
    gbl.setConstraints( _previewPanel,    new GridBagConstraints( 0, 5, 6, 1, 1.0, 1.0, GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0 ) );

    /* add the sub-panels to the main panel */
    _mainPanel.setLayout( gbl );
    _mainPanel.add( _fontFamilyPanel );
    _mainPanel.add( _fontStylePanel );
    _mainPanel.add( _sizePanel );
    _mainPanel.add( _previewPanel );
    _mainPanel.add( _buttonPanel );

    /* set the sub-panel borders */
    _fontFamilyPanel.setBorder( new TitledBorder( "Font" ) );
    _fontStylePanel.setBorder( new TitledBorder( "Style" ) );
    _sizePanel.setBorder( new TitledBorder( "Size" ) );
    _previewPanel.setBorder( new TitledBorder( "Preview" ) );

    /* configure the font family panel and list */
    _fontFamilyPanel.add( _fontFamilyScrollPane );
    String[] names = getAvailableFontFamilyNames();
    for( int i = 0; i < names.length; i++ )
    {
      _fontFamilyListModel.add( i, names[i] );
    }
    _fontFamilyList.setModel( _fontFamilyListModel );
    _fontFamilyList.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );

    /* configure the style panel */
    _fontStylePanel.add( _fontStyleComboBox );
    _fontStyleModel.addElement( PLAIN );
    _fontStyleModel.addElement( BOLD );
    _fontStyleModel.addElement( ITALIC );
    _fontStyleComboBox.setModel( _fontStyleModel );

    /* configure the size panel */
    _sizePanel.add( _sizeSpinner );
    _sizeSpinner.setModel( _sizeSpinnerModel );

    /* configure the button panel */
    _buttonPanel.add( _okButton );
    _buttonPanel.add( _cancelButton );

    /* configure the preview panel */
    _previewPanel.add( _previewTA );

    /* set the size of the window */
    setContentPane( _mainPanel );
    setSize( getPreferredSize().width + 70, getPreferredSize().height + 20 );

    /* initialize the selected items */
    _fontFamilyList.setSelectedValue( _selectedFont.getName(), true );
    _fontStyleComboBox.setSelectedIndex( _selectedFont.getStyle() );
    _sizeSpinner.setValue( new Integer( _selectedFont.getSize() ) );
    drawPreview();

    /* add the listeners */
    _fontFamilyList.addListSelectionListener( new SelectionChangedListener() );
    _fontStyleComboBox.addActionListener( new SelectionChangedListener() );
    _sizeSpinner.addChangeListener( new SelectionChangedListener() );
    _okButton.addActionListener( new ButtonListener() );
    _cancelButton.addActionListener( new ButtonListener() );
  }


  /**
   * Get the name of all available fonts on the system.
   *
   * @return String[] An array of all available fonts on the system.
   */
  private String[] getAvailableFontFamilyNames()
  {
    return GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
  }


  /**
   * The user has modified the font selection.  Create a new selected font and
   * update the preview area.
   */
  private void selectionChanged()
  {
    String fontName  = _fontFamilyList.getSelectedValue().toString();
    int    fontStyle = _styleStringToIntegerMap.get( this._fontStyleComboBox.getSelectedItem() ).intValue();
    int    fontSize  = ( (Integer) _sizeSpinnerModel.getValue() ).intValue();

    _selectedFont = new Font( fontName, fontStyle, fontSize );
    drawPreview();
  }


  /**
   * Draw the preview area with the selected font.
   */
  private void drawPreview()
  {
    _previewTA.setFont( _selectedFont );
  }


  /**
   * Get the label of the button that was pressed (i.e., OK or Cancel)
   *
   * @return String
   */
  public String getButtonPressed()
  {
    return _buttonPressed;
  }


  /**
   * Get the font that the user selected.
   *
   * @return Font User selected font.
   */
  public Font getSelectedFont()
  {
    return _selectedFont;
  }


  /**
   * Set the user preference to be the selected font
   */
  private void updateFontPreference()
  {
    if( _preferenceClass == null ) return;

    try
    {
      Preferences p = Preferences.userNodeForPackage( _preferenceClass );
            p.put( "fontName", _selectedFont.getName() );
      p.put( "fontStyle", ""+_selectedFont.getStyle() );
      p.put( "fontSize", ""+_selectedFont.getSize() );
      p.sync();
    }
    catch( Throwable t )
    {
      Log.warning( "Unable to save font to system preferences.", t );
    }
  }


  /**
   * If any changes to the GUI selection are made, call the selectionChanged method
   */
  class SelectionChangedListener implements ListSelectionListener, ActionListener, ChangeListener
  {
    public void valueChanged( ListSelectionEvent e ) { FontSelector.this.selectionChanged(); }
    public void actionPerformed( ActionEvent e ) { FontSelector.this.selectionChanged(); }
    public void stateChanged( ChangeEvent e ) { FontSelector.this.selectionChanged(); }
  }


  /**
   * Close the window and record which button was pressed
   */
  class ButtonListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      Object source = e.getSource();

      if( ! ( source instanceof JButton ) )
      {
        return;
      }

      JButton button = (JButton) source;
      FontSelector.this._buttonPressed = button.getText();

      if( FontSelector.this._buttonPressed.equals( OK_BUTTON ) )
      {
        updateFontPreference();
      }

      FontSelector.this.setVisible( false );
    }
  }


  /**
   * Test the app
   *
   * @param args String[] not used
   */
  public static void main( String[] args )
  {
    FontSelector fs = new FontSelector( null );

    fs.setVisible( true );

    System.out.println( "Button pressed: " + fs.getButtonPressed() );
  }
}


