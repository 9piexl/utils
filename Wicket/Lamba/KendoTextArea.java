package local.p9x.Ui.Wicket.Lamba;



import local.p9x.Ui.Wicket.Kendo.KendoComponent;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.StringResourceModel;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.KendoUIBehavior;

public class KendoTextArea<T> extends AjaxTextArea<T> implements KendoComponent {

    String label = null;

    AjaxCallback callback =t->{};
    public KendoTextArea(String id) {
        super(id);
    }

    public KendoTextArea(String id, IModel<T> model) {
        super(id, model);
    }

    public KendoTextArea(String id, IModel<T> model, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;
    }
    public KendoTextArea(String id, IModel<T> model, String label, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;

    }
    public KendoTextArea(String id, IModel<T> model, StringResourceModel label, AjaxCallback onTextChanged) {
        super(id, model);
        if(onTextChanged!=null)
            callback=onTextChanged;
        this.label= label.getObject();
    }
    public KendoTextArea(String id, IModel<T> model, StringResourceModel label ) {
        super(id, model);
        this.label= label.getObject();
    }

    public KendoTextArea(String id, IModel<T> model, Class<T> type) {
        super(id, model, type);
    }



/*    @Override
    protected void onInitialize() {
        super.onInitialize();


        add(new AjaxEventBehavior("change") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {
                KendoTextArea.this.setModelValue(KendoTextArea.this.getInputAsArray());
                onTextChanged(target);
                callback.accept(target);
            }
        });
    }*/

    public void setLabel(String label) {
        this.label= label;
    }

    @Override
    protected void onConfigure() {
        super.onConfigure();
        Options opts = new Options("label",
                new Options("content",Options.asString(label))
                        .set("floating",false)
                       );

        opts.set( "size",Options.asString("medium"));
        opts.set( "resize",Options.asString("both"));
        opts.set( "rows",Options.asString("3"));


        add(new KendoUIBehavior("#"+ KendoTextArea.this.getMarkupId(), "kendoTextArea",opts));
    }


    public void onTextChanged(AjaxRequestTarget target) {

    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);

        if(KendoTextArea.this.isRequired()){
            tag.put("required","required");
            tag.put("validationMessage",new StringResourceModel("cannotEmpty").getObject());
        }
      /*  if(StringUtils.isNotBlank(label)){
            tag.put("name",label);
        }*/
    }
}
