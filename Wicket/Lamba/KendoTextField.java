package local.p9x.Ui.Wicket.Lamba;



import local.p9x.Ui.Wicket.Kendo.KendoComponent;
import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.StringResourceModel;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.KendoUIBehavior;

public class KendoTextField<T> extends AjaxTextField<T> implements KendoComponent {

    String label = "";

    AjaxCallback callback =t->{};
    public KendoTextField(String id) {
        super(id);
    }

    public KendoTextField(String id,IModel<T> model) {
        super(id, model);
    }

    public KendoTextField(String id, IModel<T> model, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;
    }
    public KendoTextField(String id, IModel<T> model,String label, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;
    }

    public KendoTextField(String id, IModel<T> model, Class<T> type) {
        super(id, model, type);
    }



    @Override
    protected void onInitialize() {
        super.onInitialize();


        add(new AjaxEventBehavior("change") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {
                KendoTextField.this.setModelValue(KendoTextField.this.getInputAsArray());
                onTextChanged(target);
                callback.accept(target);
            }
        });
    }

    public void setLabel(String label) {
        this.label= label;
    }

    @Override
    protected void onConfigure() {
        super.onConfigure();
        onConfigure(new Options());

       /* opts.set("size",Options.asString("large")) ;
        opts.set("rounded",Options.asString("large"));*/


    }
    public  void onConfigure(Options opts) {
       // super.onConfigure();
        opts.set("label",
                new Options("content", Options.asString(label))
                        .set("floating", false));
        //opts.set("clearButton",true) ;
        add(new KendoUIBehavior("#"+KendoTextField.this.getMarkupId(), "kendoTextBox",opts));
    }

    public void onTextChanged(AjaxRequestTarget target) {

    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);

        if(KendoTextField.this.isRequired()){
            tag.put("required","required");
            tag.put("validationMessage",new StringResourceModel("cannotEmpty").getObject());
        }
        if(StringUtils.isNotBlank(label)){
            tag.put("name",label);
        }
    }


}
