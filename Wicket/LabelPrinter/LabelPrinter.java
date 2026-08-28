package local.p9x.Ui.Wicket.LabelPrinter;

import local.p9x.Ui.Wicket.JavaScriptModule.JavaScriptModuleHeaderItem;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.html.IPackageResourceGuard;
import org.apache.wicket.markup.html.SecurePackageResourceGuard;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.request.resource.PackageResourceReference;


//only work for bother Printer and chrome
public class LabelPrinter extends Panel {
	private static final long serialVersionUID = 1L;

	String printData;
	String tmpl = "QRcode.lbx";

	public LabelPrinter(String id, String printData) {
		super(id);
		this.printData = printData;
	}

	public LabelPrinter(String id, String printData, String tmpl) {
		super(id);
		this.printData = printData;
		this.tmpl = tmpl;
	}

	public static void install(WebApplication app) {
		app.mountResource("bpac.js", new PackageResourceReference(LabelPrinter.class, "js/bpac.js"));
		app.mountResource("QRcode.lbx", new PackageResourceReference(LabelPrinter.class, "template/QRcode.lbx"));

		IPackageResourceGuard packageResourceGuard = app.getResourceSettings().getPackageResourceGuard();
		if (packageResourceGuard instanceof SecurePackageResourceGuard) {
			SecurePackageResourceGuard guard = (SecurePackageResourceGuard) packageResourceGuard;
			guard.addPattern("+**/*.lbx");
		}
	}

	@Override
	protected void onConfigure() {
		super.onConfigure();
		addOrReplace(new AjaxLink<String>("printLabel") {
			private static final long serialVersionUID = 1L;
//document.body.classList.contains("bpac-extension-installed") ? 
			@Override
			public void onClick(AjaxRequestTarget target) {
				target.appendJavaScript(String.format("DoPrint('','%s','%s','%s','%s');", "GCS", printData,printData, tmpl));
				//((BasePage)getPage()).sendPNotify(target, PNotifyType.success, getString("printed"));
			}

		});
	}

	@Override
	public void renderHead(IHeaderResponse response) {
		super.renderHead(response);
		response.render(JavaScriptModuleHeaderItem
				.forReference(new PackageResourceReference(LabelPrinter.class, "js/initPrinter.js")));
	}
	public void onAfterPrint(AjaxRequestTarget target) {}
}
