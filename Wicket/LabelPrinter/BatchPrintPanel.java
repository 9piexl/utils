package local.p9x.Ui.Wicket.LabelPrinter;

import local.p9x.Ui.Wicket.JavaScriptModule.JavaScriptModuleHeaderItem;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.OnDomReadyHeaderItem;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.resource.PackageResourceReference;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.kendo.ui.KendoUIBehavior;
import org.wicketstuff.kendo.ui.form.TextField;
import org.wicketstuff.kendo.ui.markup.html.link.AjaxSubmitLink;
import org.wicketstuff.kendo.ui.widget.notification.Notification;


public class BatchPrintPanel extends Panel{
	private static final long serialVersionUID = 1L;
	private TextField<String> startNoField;
	private TextField<String> endNoField;
	private TextField<Integer> printQty;
	private Form<Void> form ;
	private AjaxSubmitLink printLink ;
	private String tmpl = "QRcode.lbx";
	private Notification feedback;
	public BatchPrintPanel(String id) {
		super(id);
		form	= new Form<Void>("form");
		startNoField = new TextField<String>("startNoField",Model.of(""));
		startNoField.add(new KendoUIBehavior("#"+startNoField.getMarkupId(), "kendoNumericTextBox").setOption("format", "'n0'").setOption("min", "1"));
		endNoField = new TextField<String>("endNoField",Model.of(""));
		endNoField.add(new KendoUIBehavior("#"+endNoField.getMarkupId(), "kendoNumericTextBox").setOption("format", "'n0'").setOption("min", "1"));
		printQty = new TextField<Integer>("printQty",Model.of(1));
		printQty.add(new KendoUIBehavior("#"+printQty.getMarkupId(), "kendoNumericTextBox").setOption("format", "'n0'").setOption("min", "1"));
		printLink = new AjaxSubmitLink("printLink",form) {
			private static final long serialVersionUID = 1L;
			@Override
			protected void onSubmit(AjaxRequestTarget target) {
				//super.onSubmit(target, form);
				target.appendJavaScript(String.format("BatchPrint('','%s',%s,%s,%s,'%s');", "GCS", startNoField.getModelObject(),endNoField.getModelObject(),printQty.getModelObject() ,tmpl));		
				feedback.success(target, getString("printed"));
			}
		};
		
		form.add(startNoField);
		form.add(endNoField);
		form.add(printQty);
		form.add(printLink);
		add(form);
		add(feedback = new Notification("feedback") {
			private static final long serialVersionUID = 1L;
			@Override
			public void onConfigure(JQueryBehavior behavior) {
				super.onConfigure(behavior);
				behavior.setOption("autoHideAfter", 2000);
			}
		});
	}

	
	@Override
	public void renderHead(IHeaderResponse response) {
		super.renderHead(response);
		
		response.render(JavaScriptModuleHeaderItem
				.forReference(new PackageResourceReference(LabelPrinter.class, "js/initPrinter.js")));
		
		response.render(OnDomReadyHeaderItem.forScript("$(document).foundation();checkExtension();"));


	}

}
