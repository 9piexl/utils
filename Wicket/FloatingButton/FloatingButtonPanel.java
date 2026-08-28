package local.p9x.Ui.Wicket.FloatingButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;





public class FloatingButtonPanel extends Panel {
	ListModel<FloatingButton> floatingButtons = new ListModel<>(new ArrayList<>());
	//floatingButtons.add(new FloatingButton("fa fa-plus","The tooltip",x->{}));
			//Arrays.asList("fa fa-plus" , "fa fa-check " ,"fa fa-camera-retro");

	
	private static final long serialVersionUID = 1L;
	private ListView<FloatingButton> listButton;

	public FloatingButtonPanel(String id, List<FloatingButton> floatingButtons ) {
		super(id);
		this.floatingButtons .setObject(floatingButtons);
	}


	@Override
	protected void onConfigure() {
		super.onConfigure();
//		floatingButtons.add(new FloatingButton("fa fa-plus","The tooltip",x->{System.out.println("1");}));
//		floatingButtons.add(new FloatingButton("fa fa-check","The tooltip2",x->{System.out.println("2");}));
		if(listButton!=null) {
		Collections.sort(floatingButtons.getObject(), new Comparator<FloatingButton>() {
	        @Override
	        public int compare(FloatingButton a, FloatingButton b) {
	            return Boolean.compare(a.getParent().isVisible(),b.getParent().isVisible());
	        }
	    });
		}
		listButton = new ListView<FloatingButton>("listButton",floatingButtons) {
			private static final long serialVersionUID = 1L;
			@Override
			protected void populateItem(ListItem<FloatingButton> item) {
				item.addOrReplace(item.getModelObject());
				item.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
				item.setVisible(((FloatingButton)item.getDefaultModelObject()).isVisible());
			}
		};
		addOrReplace(listButton);
		
	}	
		
	
	
	
}
