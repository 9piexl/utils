package local.p9x.Ui.Wicket.Lamba;


import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.wicketstuff.kendo.ui.widget.window.MessageWindow;
import org.wicketstuff.kendo.ui.widget.window.WindowButton;

import java.io.Serializable;
import java.util.List;

public class LambdaMessageWindow extends MessageWindow {

	private static final long serialVersionUID = 1L;
	private ButtonClickAction onYes, onNo, onInfoClose,onDelete;
	private String iconClass = "";
	public LambdaMessageWindow(String id, IModel<String> title, IModel<String> message, List<WindowButton> buttons) {
		super(id, title, message, buttons,"");
	}
	public LambdaMessageWindow(String id, String title, String message, List<WindowButton> buttons) {
		super(id, Model.of(title), Model.of(message), buttons,"");
	}
	public LambdaMessageWindow(String id, IModel<String> title, IModel<String> message, List<WindowButton> buttons, String kendoIcon) {
		super(id, title, message, buttons,kendoIcon);
	}
	public LambdaMessageWindow(String id, String title, String message, List<WindowButton> buttons, String kendoIcon) {
		super(id, Model.of(title), Model.of(message), buttons,kendoIcon);
	}

	public void resetConfirmBoxAction() {
		onYes = x -> {
		};
		onNo = x -> {
		};
		onDelete=x->{};
		iconClass="";
	}

	public void resetInfoCloseAction() {
		onInfoClose = x -> {
		};
	}
	/**
	 * This is the Old Method , Better to use AjaxCallBack
	 *
	 * @deprecated use {@AjaxCallBack} } instead.
	 */
	@Deprecated
	@FunctionalInterface
	public interface ButtonClickAction extends Serializable {
		//public void takeAction(IPartialPageRequestHandler target);
		public void takeAction(AjaxRequestTarget target);
	}

	@Override
	protected void onSubmit(AjaxRequestTarget target, WindowButton button) {
		super.onSubmit(target, button);

		if (button.match("OK")) {
//			target.appendJavaScript("$('#"+this.getMarkupId()+"').append('<i id=\\\"ok_loading\\\" class=\\\" fa fa-spinner fa-spin \\\">')");
			onYes.takeAction(target);
		} else if (button.match("CANCEL")) {
			onNo.takeAction(target);
		} else if (button.match("NO")){
			onDelete.takeAction(target);
		}

	}
	public void open(AjaxRequestTarget target, ButtonClickAction onYes, ButtonClickAction onNo, ButtonClickAction onDelete,String title,
					 String message) {
		resetConfirmBoxAction();
		String resultJs ="";
		if (onYes != null)
			this.onYes = onYes;
		if (onNo != null)
			this.onNo = onNo;
		if (onDelete!=null) {
			this.onDelete = onDelete;
		}
		if (StringUtils.isNoneEmpty(message))
			setModelObject(message);
		if (StringUtils.isNoneEmpty(title))
			setTitleModel(target, Model.of(title));
		if (StringUtils.isNotBlank(iconClass)) {
			resultJs += String.format("$('.k-window-title').prepend('<i class=\"%s\"></i>&nbsp;');",
					iconClass);
		}
		target.appendJavaScript(resultJs);
		super.open(target);
	}
	public void open(AjaxRequestTarget target, ButtonClickAction onYes, ButtonClickAction onNo, String title,
			String message) {
//		resetConfirmBoxAction();
//		if (onYes != null)
//			this.onYes = onYes;
//		if (onNo != null)
//			this.onNo = onNo;
//		if (StringUtils.isNoneEmpty(message))
//			setModelObject(message);
//		if (StringUtils.isNoneEmpty(title))
//			setTitleModel(target, Model.of(title));
//		super.open(target);
		this.open(target,onYes,onNo,null,title,message);
	}

	public void open(AjaxRequestTarget target, ButtonClickAction onYes, ButtonClickAction onNo, String message) {
		this.open(target, onYes, onNo, null, message);
	}
	public void open(AjaxRequestTarget target, ButtonClickAction onYes, ButtonClickAction onNo) {
		this.open(target, onYes, onNo, null, null);
	}
	public void open(AjaxRequestTarget target, ButtonClickAction onYes) {
		this.open(target, onYes, null, null, null);
	}
	public void open(AjaxRequestTarget target, ButtonClickAction onYes,String message) {
		this.open(target, onYes, null, null, message);
	}
	public void open(IPartialPageRequestHandler target, ButtonClickAction onYes, String message) {
		this.open((AjaxRequestTarget)target, onYes, null, null, message);
	}
	public void open(AjaxRequestTarget target, ButtonClickAction onYes,String title,String message) {
		this.open(target, onYes, null, title, message);
	}
	public void  reloadCurrentPage(AjaxRequestTarget target){
		target.appendJavaScript("location.reload();");
	}


	public LambdaMessageWindow setWindowTitle(String title)
	{
		super.setTitle(title);
		return LambdaMessageWindow.this;
	}
	@Override
	public void onClose(IPartialPageRequestHandler handler) {
		super.onClose(handler);
		LambdaMessageWindow.this.setTitle("");
	}
}
