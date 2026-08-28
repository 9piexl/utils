package local.p9x.Ui.Wicket.PNotify;


import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.head.CssReferenceHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.JavaScriptHeaderItem;
import org.apache.wicket.markup.head.OnDomReadyHeaderItem;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.resource.CssResourceReference;
import org.apache.wicket.request.resource.JavaScriptResourceReference;
import org.wicketstuff.jquery.core.Options;

import java.util.Map.Entry;

//public class PNotifyBehavior extends AbstractDefaultAjaxBehavior {
public class PNotifyBehavior extends Behavior {
	private static final long serialVersionUID = 1L;
	private static CssResourceReference css;
	private static JavaScriptResourceReference js;
	// private Component c;;
	private PNotifyType type;
	private PNotifyPosition position;
	private static final String MY_PARAM = "myparam";
	private int delayTime=20000;
	public static enum PNotifyType {
		notice, success, info, error;

		public String toString() {
			switch (this) {
			case notice:
				return new StringResourceModel("notification").getObject();
			case success:
				return new StringResourceModel("notificationSuccess").getObject();
			case info:
				return new StringResourceModel("notification").getObject();
			case error:
				return new StringResourceModel("notificationError").getObject();
			default:
				return "";
			}
		};
	}

	public static enum PNotifyPosition {
		topLeft, topRight, bottomRight, bottomLeft;

		public String toString() {
			switch (this) {
			case topLeft:
				return "stack-topleft";
			case topRight:
				return "stack-topright";
			case bottomRight:
				return "stack-bottomright";
			case bottomLeft:
				return "stack-bottomleft";
			default:
				return "";
			}
		};
	}

	// @Override
	// public void bind(Component component) {
	// super.bind(component);
	// this.c = component;
	// }

	// protected final Component getComponent() {
	// return c;
	// }

	public PNotifyBehavior() {
		this(20000);
	}
	public PNotifyBehavior(int ms) {

		this.position = PNotifyPosition.bottomRight;
		this.delayTime =ms;
	}

	@Override
	public void onConfigure(Component component) {
		super.onConfigure(component);
		initResource();
	}

	@Override
	public void renderHead(Component component, IHeaderResponse response) {
		super.renderHead(component, response);
		response.render(CssReferenceHeaderItem.forReference(css));
		response.render(JavaScriptHeaderItem.forReference(js));
		response.render(OnDomReadyHeaderItem.forScript("PNotify.prototype.options.desktop.desktop=false;"
				+ "PNotify.prototype.options.stack={\"dir1\": \"up\", \"dir2\": \"left\", \"firstpos1\": 25, \"firstpos2\": 25};"
				+ "PNotify.prototype.options.addclass=\"" + getCssName() + "\";"
				+ "$(window).on('blur focus', function(e) {\n" + " var prevType = $(this).data('prevType');\n"
				+ "  if (prevType != e.type) {   //  reduce double fire issue \n" + "    switch (e.type){  \n"
				+ "         case'blur':\n" + "				console.log('blur');"
				+ "          PNotify.prototype.options.desktop.desktop=true;" + "           break;\n"
				+ "         case'focus':" + "console.log('foucs');\n"
				+ "           PNotify.prototype.options.desktop.desktop=false;" + "			  break;" + "			}"
				+ "		}" + "		$(this).data('prevType', e.type);" + "})"));

//		response.render(OnDomReadyHeaderItem
//				.forScript("var dmsFucntion = " + getCallbackFunction(CallbackParameter.explicit(MY_PARAM))));
	}

	public void send(IPartialPageRequestHandler target, PNotifyType type, String title, String message, Options opt) {
		send(target, type, title, message, opt, null);
	}

	public void send(IPartialPageRequestHandler target, PNotifyType type, String message) {
		send(target, type, type.toString(), message, getConfig(type), null);
	}

	public void send(IPartialPageRequestHandler target, PNotifyType type, String title, String message, Options opt,
			String clickFunction) {
		this.type = type;
		target.appendJavaScript(getScript(type.name(), title, message, opt, clickFunction));
	}

	public void send(IPartialPageRequestHandler target, PNotifyType type, String title, String message,
			String clickFunction) {
		send(target, type, title, message, getConfig(type), clickFunction);
	}

//	//other
//	public void send(IPartialPageRequestHandler target, PNotifyType type, String message,onYeshandler yeshandler ) {
//		this.oYeshandler = yeshandler;
//		send(target, type, type.toString(), message, getConfig(type), null);
//	}
	
	
	private String getScript(String type, String title, String message, Options opt, String clickFunction) {
		opt.set("title", title);
		opt.set("text", message);
		opt.set("type", type);
		if(opt.get("hide")==null){
			opt.set("hide", getStick(this.type));
		}

		String tmpl = StringUtils.EMPTY;
		// tmpl = "var stack_bottomright = {\"dir1\": \"up\", \"dir2\":
		// \"left\", \"firstpos1\": 25, \"firstpos2\": 25};";
		if (getDesktopModuleConfig() != null)
			tmpl += "PNotify.desktop.permission();\n";
		tmpl += "(new PNotify(%s)).get().click(\n"
				+ "function(e){if($('.ui-pnotify-closer, .ui-pnotify-sticker, .ui-pnotify-closer *, .ui-pnotify-sticker *').is(e.target)) return;\n";
		String click = StringUtils.EMPTY;
		if (StringUtils.isNotBlank(clickFunction)) {
			click = clickFunction;
			tmpl += " window.open('%s'); ";
		} else {
			tmpl += " $(this).remove(); ";	
		}
		tmpl += "}) ";
		
		//tmpl +=".on('pnotify.confirm', function() {alert('Ok, cool.');})";
		
		tmpl += ";";
		return String.format(tmpl, toString(opt), click);
	}

	// version PNotify 3.2.0
	// support Modules Desktop, Buttons, Mobile, Bright Theme
	protected void initResource() {
		css = new CssResourceReference(PNotifyBehavior.class, "pnotify.custom.min.css");
		js = new JavaScriptResourceReference(PNotifyBehavior.class, "pnotify.custom.min.js");
	}

	protected Options getConfig(PNotifyType type) {
		Options opt = new Options();

		opt.set("title_escape", false);
		opt.set("text_escape", false);
		opt.set("styling", "brighttheme");
		// opt.set("addclass", getCssName());
		opt.set("width", "300px");
		opt.set("min_height", "16px");
		opt.set("icon", true);
		opt.set("delay", delayTime);
		opt.set("icon", getAwesomeIcon(type));

		// opt2.set("push", "bottom");
		// opt.set("stack", new StringBuilder("stack_bottomright"));

		return opt;
	}

	protected Options getDesktopModuleConfig() {
		Options opt = new Options();
		// determine by window.onfocus
		// opt.set("desktop", true);
		opt.set("tag", "null");
		return opt;
	}

	protected String getCssName() {

		return position.toString();
	}

	private String toString(Options opt) {
		StringBuilder builder = new StringBuilder("{ ");
		int i = 0;
		for (Entry<String, Object> entry : opt.entries()) {
			if (i++ > 0) {
				builder.append(", ");
			}

			String value = null;

			if (entry.getValue() instanceof String
					&& ((String) entry.getValue()).trim().toLowerCase().startsWith("function(") == false)
				value = "'" + entry.getValue() + "'";
			else if (entry.getValue() instanceof Options)
				value = toString((Options) entry.getValue());
			else
				value = entry.getValue().toString();

			builder.append("'" + entry.getKey() + "'").append(":").append(value);
		}
		return builder.append(" }").toString();
	}

	private Boolean getStick(PNotifyType type) {
		return (type == PNotifyType.error) ? false : true;
	}

	public PNotifyPosition getPosition() {
		return position;
	}

	public void setPosition(PNotifyPosition position) {
		this.position = position;
	}
	public void setDalyTime(int ms) {
		this.delayTime=ms;
	}
	public String getAwesomeIcon(PNotifyType type) {
		switch (type) {
		case success:
			return "far fa-check-circle";
		case error:
			return "far fa-times-circle";
		case info:
			return "fas fa-info";
		case notice:
			return "fas fa-exclamation";
		default:
			return "far fa-check-circle";
		}
		//
	}

//	@Override
//	protected void respond(AjaxRequestTarget target) {
//		 StringValue paramValue = getComponent().getRequest().getRequestParameters().getParameterValue(MY_PARAM);
//	
//	}
//
//	interface onYeshandler {
//		void onCall();
//	}
//
//	interface onNohandler {
//		void onCall();
//	}
}
