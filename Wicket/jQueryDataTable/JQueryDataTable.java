package local.p9x.Ui.Wicket.jQueryDataTable;

import org.apache.wicket.markup.head.CssReferenceHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.JavaScriptReferenceHeaderItem;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.resource.JavaScriptResourceReference;
import org.apache.wicket.request.resource.PackageResourceReference;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.Options;


public class JQueryDataTable extends WebMarkupContainer {

	private static final long serialVersionUID = 1L;

	public JQueryDataTable(String id) {
		this(id, new Options());
	}

	public JQueryDataTable(String id, Options option) {
		super(id);
		option.set("language", new Options("emptyTable", "\"" + new StringResourceModel("noData").getObject() + "\""));
		add(new JQueryBehavior("#" + this.getMarkupId(), "DataTable", option));
	}

	@Override
	public void renderHead(IHeaderResponse response) {
		response.render(JavaScriptReferenceHeaderItem
				.forReference(new JavaScriptResourceReference(this.getClass(), "jquery.dataTables.min.js")));
		response.render(CssReferenceHeaderItem
				.forReference(new PackageResourceReference(this.getClass(), "jquery.dataTables.min.css")));
		response.render(JavaScriptReferenceHeaderItem
				.forReference(new PackageResourceReference(this.getClass(), "dataTables.responsive.min.js")));
		response.render(CssReferenceHeaderItem
				.forReference(new PackageResourceReference(this.getClass(), "responsive.dataTables.min.css")));
	}
}
