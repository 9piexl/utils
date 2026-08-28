package local.p9x.Ui.Wicket.Lamba;

import org.apache.wicket.markup.html.basic.MultiLineLabel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

public class LambaClickableMultiLineLabel extends MultiLineLabel {

    private IModel<Boolean> enable= Model.of(true);
    private final AjaxCallback onClick;

    public LambaClickableMultiLineLabel(String id, IModel<?> model , AjaxCallback callback) {
        super(id, model);
        onClick= callback;
    }
    public LambaClickableMultiLineLabel(String id, IModel<?> model ,IModel<Boolean> enable, AjaxCallback callback) {
        super(id, model);
        onClick= callback;
        this.enable = enable;
    }
    @Override
    protected void onInitialize() {
        super.onInitialize();
        if(enable.getObject())add(new LambdaAjaxClickBehavior(onClick));
        setEscapeModelStrings(false);
        setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
    }

    @Override
    protected void onConfigure() {
        super.onConfigure();
    }
}
