package local.p9x.Ui.Wicket.BarcodeReader;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import local.p9x.Ui.Wicket.JavaScriptModule.JavaScriptModuleHeaderItem;
import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.Application;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AbstractDefaultAjaxBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.JavaScriptHeaderItem;
import org.apache.wicket.markup.head.OnDomReadyHeaderItem;
import org.apache.wicket.markup.html.IPackageResourceGuard;
import org.apache.wicket.markup.html.SecurePackageResourceGuard;
import org.apache.wicket.markup.html.form.FormComponentPanel;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.media.audio.Audio;
import org.apache.wicket.model.Model;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.request.resource.PackageResourceReference;
import org.apache.wicket.util.template.PackageTextTemplate;


public class BarcodeReader_Old extends FormComponentPanel<String> {
	private static final long serialVersionUID = 1L;
	private static Application application;
	private String result = null;
	private AbstractDefaultAjaxBehavior ajaxBehavior;
	private Audio sound;
	private TextField<String> resultTextField;
	private AjaxLink<String> sendResult;
	
	

	public static void install(WebApplication app) {
//		app.mountResource("qr-scanner-worker.min.js",
//				new PackageResourceReference(BarcodeReader.class, "QRcode/qr-scanner-worker.min.js"));
		IPackageResourceGuard packageResourceGuard = app.getResourceSettings().getPackageResourceGuard();
		if (packageResourceGuard instanceof SecurePackageResourceGuard) {
			SecurePackageResourceGuard guard = (SecurePackageResourceGuard) packageResourceGuard;
//Allow to access only to pdf files placed in the “public” directory.
			guard.addPattern("+**/*.mp3");
		}
	}

	@Override
	protected void onConfigure() {
		super.onConfigure();
		setModelObject("");
	}
	public BarcodeReader_Old(String id, Model<String> str) {
		super(id, str);

		
		
		
		add(ajaxBehavior = new AbstractDefaultAjaxBehavior() {
			private static final long serialVersionUID = 1L;
			@Override
			public void renderHead(Component component, IHeaderResponse response) {
				super.renderHead(component, response);
				Map<String, Object> map = new HashMap<>();
				map.put("callbackUrl", getCallbackUrl());
				map.put("component", component.getId());
				map.put("sleeptime", 1000);
				map.put("successSound", sound.getMarkupId());
				PackageTextTemplate ptt = new PackageTextTemplate(BarcodeReader_Old.class, "callback.js");
				response.render(JavaScriptHeaderItem.forScript(ptt.asString(map), "callback"));
			}

			@Override
			protected void respond(AjaxRequestTarget target) {
				result = RequestCycle.get().getRequest().getQueryParameters().getParameterValue("code").toString();
				String decodedString = new String(Base64.getDecoder().decode(result));
				if (StringUtils.isNoneBlank(decodedString)) {
					setModelObject(decodedString);
					target.add(resultTextField);
				}
				// model.setObject(decodedString);
				onScanSuccess(target);
				if(true) {
					target.appendJavaScript("$('#camModal').foundation('close');");
				}
				// resultTextField.setModel(model);;
			}

		});

		add(resultTextField = new TextField<String>("resultTextField", this.getModel()));
		resultTextField.add(new AjaxFormComponentUpdatingBehavior("change") {
			private static final long serialVersionUID = 1L;

			@Override
			protected void onUpdate(AjaxRequestTarget target) {
				onTextChange(target);
			}

		});
		resultTextField.setOutputMarkupId(true);

//		add(sendResult = new AjaxLink<String>("sendInput") {
//			private static final long serialVersionUID = 1L;
//
//			@Override
//			public void onClick(AjaxRequestTarget target) {
//				onSendButtonClick(target);
//
//			}
//
//		});
		
		
		
		
		add(sound = new Audio("successSound", new PackageResourceReference(BarcodeReader_Old.class, "./Beep.mp3")));
		sound.setAutoplay(false);
		sound.setControls(false);
		sound.setLooping(false);
		sound.setOutputMarkupId(true);
	}

	public BarcodeReader_Old(String id) {
		this(id, Model.of(""));
	}


	@Override
	public void renderHead(IHeaderResponse response) {
		super.renderHead(response);
//		if (CodeType.Barcode.equals(codeType)) {
//			response.render(JavaScriptHeaderItem
//					.forReference(new PackageResourceReference(BarcodeReader.class, "Barcode/quagga.min.js")));
//			response.render(JavaScriptModuleHeaderItem
//					.forReference(new PackageResourceReference(BarcodeReader.class, "Barcode/initBarcodeReader.js")));
//		} else if (CodeType.Both.equals(codeType)) {
			response.render(JavaScriptModuleHeaderItem
					.forReference(new PackageResourceReference(BarcodeReader_Old.class, "zxing.min.js")));
			response.render(JavaScriptModuleHeaderItem
					.forReference(new PackageResourceReference(BarcodeReader_Old.class, "initCodeReader.js")));
//		}else {
//			response.render(JavaScriptModuleHeaderItem
//					.forReference(new PackageResourceReference(BarcodeReader.class, "QRcode/initQRReader.js")));
//		}
		response.render(OnDomReadyHeaderItem.forScript("$(document).foundation();"));

	}
	
    

	public void onScanSuccess(AjaxRequestTarget target) {
	}

	public void onTextChange(AjaxRequestTarget target) {
	}

//	public void onSendButtonClick(AjaxRequestTarget target) {
//	}

}
