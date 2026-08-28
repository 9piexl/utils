package local.p9x.Ui.Wicket.Lamba;

import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;

public class LambdaAjaxEventBehavior  extends AjaxEventBehavior {

    AjaxCallback callback=t->{};

    public LambdaAjaxEventBehavior(String event) {
        super(event);
    }
    public LambdaAjaxEventBehavior(String event, AjaxCallback callback) {
        super(event);
        this.callback=callback;
    }

    @Override
    protected void onEvent(AjaxRequestTarget ajaxRequestTarget) {
        callback.accept(ajaxRequestTarget);
    }
}
