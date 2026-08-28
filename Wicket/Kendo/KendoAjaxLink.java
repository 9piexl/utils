package local.p9x.Ui.Wicket.Kendo;



import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import local.p9x.Ui.Wicket.FaFaIcon.FaFaIcon;
import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.ComponentTag;
import org.danekja.java.util.function.serializable.SerializableSupplier;
import org.wicketstuff.jquery.core.IJQueryWidget;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.form.button.AjaxIndicatingButtonBehavior;
import org.wicketstuff.kendo.ui.form.button.IIndicatingButton;

public class KendoAjaxLink extends AjaxLink<Void> implements IIndicatingButton, IJQueryWidget {
	private static final long serialVersionUID = 1L;
	private AjaxCallback action;
	private SerializableSupplier<FaFaConfig> icon;
	private String css="";
	private SerializableSupplier<Boolean>  enableState=()->true;
	public KendoAjaxLink(String id, SerializableSupplier<Boolean>enableState,SerializableSupplier<FaFaConfig> getter , String css, AjaxCallback action) {
		super(id);
		this.action = action;
		setOutputMarkupId(true);
		setOutputMarkupPlaceholderTag(true);
		this.add(JQueryWidget.newWidgetBehavior(this));
		this.icon= getter;
		this.css=css;
		this.enableState=enableState;
		KendoAjaxLink.this.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
	}
	public KendoAjaxLink(String id, AjaxCallback action) {
		this(id,()->true, FaFaIcon::NONE,"k-primary", action);
	}
	public KendoAjaxLink(String id, SerializableSupplier<FaFaConfig> getter , AjaxCallback action){
		this(id,()->true,getter,"k-primary", action);
	}
	@Override
	public boolean isDisabledOnClick() {
		return true;
	}

	@Override
	public void onClick(AjaxRequestTarget target) {
		action.accept(target);
	}

	/**
	 * @param jQueryBehavior
	 */
	@Override
	public void onBeforeRender(JQueryBehavior jQueryBehavior) {

	}

	/**
	 * @param jQueryBehavior
	 */
	@Override
	public void onConfigure(JQueryBehavior jQueryBehavior) {
		if(!FaFaIcon.NONE().equals(icon.get())) {
			jQueryBehavior.setOption("icon", Options.asString(icon.get()));
		}
	/*	Options badge = new Options("text", Options.asString("success"));
		badge.set("shape", Options.asString("rectangle"));
		badge.set("themeColor", Options.asString("info"));
		jQueryBehavior.setOption("badge", badge);*/

	}


	@Override
	protected void onComponentTag(ComponentTag tag) {
		super.onComponentTag(tag);
		tag.put("class", css);
	}

	/**
	 * @param
	 * @return
	 */
	@Override
	public JQueryBehavior newWidgetBehavior(String selector) {
			return new AjaxIndicatingButtonBehavior(selector);

	}
}
