package local.p9x.Ui.Wicket.FloatingButton;

import java.io.Serializable;

import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;

public class FloatingButton extends WebMarkupContainer {
	private static final long serialVersionUID = 1L;

	String icon = " fas fa-plus ";
	String toolTips = "";
	onClick clickEvent;
	public FloatingButton(String id) {
		super("floatingButton");
	}

	public FloatingButton(String icon, String toolTips, onClick click) {
		super("floatingButton");
		this.icon= icon;
		this.toolTips= toolTips;
		this.clickEvent=click;
	}
	@Override
	protected void onInitialize() {
		super.onInitialize();
	
	}
	@Override
	protected void onConfigure() {
		super.onConfigure();
		addOrReplace(new Label("icon") {
			private static final long serialVersionUID = 1L;
			@Override
			protected void onComponentTag(ComponentTag tag) {
				super.onComponentTag(tag);
				tag.put("class", icon);
			}
		}.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true));
		addOrReplace(new Label("tooltips",toolTips).setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true));
		this.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
		add(new AjaxEventBehavior("click") {
			private static final long serialVersionUID = 1L;
			@Override
			protected void onEvent(AjaxRequestTarget target) {
				clickEvent.click(target);;
			}
		});
	}
	

	@FunctionalInterface
	public interface onClick extends Serializable {
		public void click(IPartialPageRequestHandler target);
	}
}
