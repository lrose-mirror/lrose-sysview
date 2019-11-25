// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import javax.swing.JPanel;
import javax.swing.JList;
import javax.swing.JButton;
import javax.swing.DefaultListModel;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import javax.swing.BoxLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;

/**
 * A JPanel with a JList in it, that has an Add and Remove button to add and
 * remove items, and all the event listening already hooked up.  This class is
 * abstract, it is expected that addItem() will be implemented by subclasses.
 *
 * The model is a DefaultListModel.  To listen to added and removed events, add
 * a ListDataListener onto the JList's model.
 *
 * @author Aaron Braeckel
 */

public abstract class ModifiableListPanel extends JPanel {
  private JList _list = new JList();
  private JPanel _buttonPanel = new JPanel();
  private JButton _addButton = new JButton( "Add" );
  private JButton _removeButton = new JButton( "Remove" );

  public ModifiableListPanel(){
    //make the add and remove buttons the same size
    _addButton.setPreferredSize( _removeButton.getPreferredSize() );
    _addButton.setSize( _removeButton.getSize() );
    _list.setModel( new DefaultListModel() );
    setBorder( BorderFactory.createEtchedBorder() );
    setLayout( new BorderLayout() );
    _buttonPanel.setLayout( new BoxLayout( _buttonPanel, BoxLayout.Y_AXIS ) );
    _buttonPanel.add( _addButton );
    _buttonPanel.add( _removeButton );
    add( _buttonPanel, BorderLayout.WEST );
    ActionListener l = new ActionListener(){
      public void actionPerformed( ActionEvent e ){
        if( e.getSource() == _addButton ){
          addItem();
        }
        else if( e.getSource() == _removeButton ){
          Object[] curObjects = _list.getSelectedValues();
          if( curObjects != null ){
            DefaultListModel listModel = (DefaultListModel) _list.getModel();
            for( int i = 0; i < curObjects.length; i++ ){
              int index = listModel.indexOf( curObjects[ i ] );
              removeItem( curObjects[ i ], index );
              break;
            }
          }
        }
      }
    };
    _addButton.addActionListener( l );
    _removeButton.addActionListener( l );
    add( new JScrollPane( _list ), BorderLayout.CENTER );
  }

  protected abstract void addItem();

  protected void removeItem( Object obj, int listIndex ){
    DefaultListModel listModel = (DefaultListModel) _list.getModel();
    listModel.remove( listIndex );
  }

  public JButton getAddButton(){
    return _addButton;
  }

  public JButton getRemoveButton(){
    return _removeButton;
  }

  public JList getList(){
    return _list;
  }
}
