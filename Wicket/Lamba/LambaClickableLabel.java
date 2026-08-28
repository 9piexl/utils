package local.p9x.Ui.Wicket.Lamba;

import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

public class LambaClickableLabel extends Label {
    private IModel<Boolean> enable= Model.of(true);
    private final AjaxCallback onClick;

    public LambaClickableLabel(String id, IModel<?> model , AjaxCallback callback) {
        super(id, model);
        onClick= callback;
    }
    public LambaClickableLabel(String id, IModel<?> model ,IModel<Boolean> enable, AjaxCallback callback) {
        super(id, model);
        onClick= callback;
        this.enable = enable;
    }
    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new LambdaAjaxClickBehavior(onClick));
        setEscapeModelStrings(false);
        setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
    }

    @Override
    protected void onConfigure() {
        super.onConfigure();
        setEnabled(enable.getObject());
    }
}
