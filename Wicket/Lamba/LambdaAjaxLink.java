package local.p9x.Ui.Wicket.Lamba;

import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

public class LambdaAjaxLink extends AjaxLink<Void>  {
	private static final long serialVersionUID = 1L;
	private AjaxCallback action;
	private IModel<Boolean> visible= Model.of(true);

	public LambdaAjaxLink(String id, AjaxCallback action) {
		super(id);
		this.action = action;
		setOutputMarkupId(true);
		setOutputMarkupPlaceholderTag(true);
	}
	public LambdaAjaxLink(String id, IModel<Boolean> visible,AjaxCallback action ) {
		super(id);
		this.action = action;
		this.visible = visible;
		setOutputMarkupId(true);
		setOutputMarkupPlaceholderTag(true);
	}

	@Override
	protected void onConfigure() {
		super.onConfigure();
		setVisible(visible.getObject());
	}

	@Override
	public void onClick(AjaxRequestTarget target) {
		action.accept(target);
	}

}


