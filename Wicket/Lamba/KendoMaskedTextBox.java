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

public class KendoMaskedTextBox<T> extends AjaxTextField<T> implements KendoComponent {

    String label = "";
    String mask ="";
    AjaxCallback callback =t->{};
    public KendoMaskedTextBox(String id) {
        super(id);
    }

    public KendoMaskedTextBox(String id, IModel<T> model) {
        super(id, model);
    }

    public KendoMaskedTextBox(String id, IModel<T> model,String mask, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;
        if(mask!=null)
            this.mask = mask;
    }
    public KendoMaskedTextBox(String id, IModel<T> model, String label, String mask, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;
        if(mask!=null)
            this.mask = mask;
    }

    public KendoMaskedTextBox(String id, IModel<T> model, Class<T> type) {
        super(id, model, type);
    }



    @Override
    protected void onInitialize() {
        super.onInitialize();


        add(new AjaxEventBehavior("change") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {
                KendoMaskedTextBox.this.setModelValue(KendoMaskedTextBox.this.getInputAsArray());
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
 /*       Options opts = new Options("label",
                new Options("content",Options.asString(label))
                        .set("floating",false));*/
    /*    Options rules = new Options();
        rules.set("~", "/[D|K]/");
        rules.set("@", "/[A-Z]/");
        rules.set("#", "/([A-Z]|\\.)");
        opts.set("mask", Options.asString("~00000@@#@@@0000"));
        opts.set("rules", rules);*/
        onConfigure(new Options());
      //  add(new KendoUIBehavior("#"+ KendoMaskedTextBox.this.getMarkupId(), "kendoMaskedTextBox",opts));
    }
    public  void onConfigure(Options opts) {
        super.onConfigure();
      opts.set("label",
                new Options("content",Options.asString(label))
                        .set("floating",false));
        /*Options opts = new Options("label",
                new Options("content",Options.asString(label))
                        .set("floating",false));*/
    /*    Options rules = new Options();
        rules.set("~", "/[D|K]/");
        rules.set("@", "/[A-Z]/");
        rules.set("#", "/([A-Z]|\\.)");
        opts.set("mask", Options.asString("~00000@@#@@@0000"));
        opts.set("rules", rules);*/
        configure(opts);

    }

    public void configure(Options opts) {
        add(new KendoUIBehavior("#"+ KendoMaskedTextBox.this.getMarkupId(), "kendoMaskedTextBox",opts));
    }

    public void onTextChanged(AjaxRequestTarget target) {

    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);

        if(KendoMaskedTextBox.this.isRequired()){
            tag.put("required","required");
            tag.put("validationMessage",new StringResourceModel("cannotEmpty").getObject());
        }
        if(StringUtils.isNotBlank(label)){
            tag.put("name",label);
        }
    }


}
