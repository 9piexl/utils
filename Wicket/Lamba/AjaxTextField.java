package local.p9x.Ui.Wicket.Lamba;

import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.model.IModel;

public class AjaxTextField<T> extends TextField<T> {


    AjaxCallback callback =t->{};
    public AjaxTextField(String id) {
        super(id);
    }

    public AjaxTextField(String id,  IModel<T> model) {
        super(id, model);
    }

    public AjaxTextField(String id, IModel<T> model, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;
    }

    public AjaxTextField(String id, IModel<T> model, Class<T> type) {
        super(id, model, type);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new AjaxEventBehavior("change") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {

                AjaxTextField.this.setModelValue(AjaxTextField.this.getInputAsArray());
                onTextChanged(target);
                callback.accept(target);
            }

        });
    }

    public void onTextChanged(AjaxRequestTarget target) {

    }


}
