package local.p9x.Ui.Wicket.Lamba;

import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.form.TextArea;
import org.apache.wicket.model.IModel;

public class AjaxTextArea<T> extends TextArea<T> {


    AjaxCallback callback =t->{};
    public AjaxTextArea(String id) {
        super(id);
    }

    public AjaxTextArea(String id, IModel<T> model) {
        super(id, model);
    }

    public AjaxTextArea(String id, IModel<T> model,AjaxCallback onTextChanged) {
        super(id,model);

        if(onTextChanged!=null)
            callback=onTextChanged;
    }

    public AjaxTextArea(String id, IModel<T> model, Class<T> type) {
        super(id, model);
        setType(type);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
       add(new AjaxEventBehavior("change") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {
                AjaxTextArea.this.setModelValue(AjaxTextArea.this.getInputAsArray());
                onTextChanged(target);
                callback.accept(target);
            }

       });

      /*  add(new AjaxFormComponentUpdatingBehavior("change") {

            @Override
            protected void onUpdate(AjaxRequestTarget target) {
                AjaxTextArea.this.setModelValue(AjaxTextArea.this.getInputAsArray());
                onTextChanged(target);
                callback.accept(target);
            }
        });*/
    }

    public void onTextChanged(AjaxRequestTarget target) {

    }


}
