package local.p9x.Ui.Wicket.Lamba;




import local.p9x.Ui.Wicket.Kendo.KendoComponent;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.model.IModel;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.form.NumberTextField;

public class AjaxNumberTextField<T extends Number & Comparable<T>> extends NumberTextField<T> implements KendoComponent {

    boolean isInteger = false;
    AjaxCallback callback = t -> {
    };

    public AjaxNumberTextField(String id) {
        super(id);
    }

    public AjaxNumberTextField(String id, IModel<T> model) {
        super(id, model);

    }

    public AjaxNumberTextField(String id, IModel<T> model, AjaxCallback onTextChanged) {
        super(id, model);
        if (onTextChanged != null)
            callback = onTextChanged;
    }


    @Override
    public void onConfigure(JQueryBehavior behavior) {
        super.onConfigure(behavior);
        if (isInteger) {
            behavior.setOption("format", Options.asString("#"));
        }

    }

    public AjaxNumberTextField(String id, IModel<T> model, Class<T> type) {
        super(id, model, type);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new AjaxEventBehavior("change") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {

                    convertInput();

                    if(isRequired()){
                        if(getConvertedInput()!=null&&NumberUtils.isCreatable(getConvertedInput().toString())){
                            AjaxNumberTextField.this.setModelObject(getConvertedInput());
                        }else{

                            //newValidationError(new ConversionException("Required"));
                          //  target.add(AjaxNumberTextField.this);
                        }
                    }else{
                       if(getConvertedInput()!=null){
                           AjaxNumberTextField.this.setModelObject(getConvertedInput());
                       }else{
                           AjaxNumberTextField.this.setModelObject(null);
                       }
                    }

                // System.out.println(  AjaxNumberTextField.this.getModelObject());
                onTextChanged(target);
                callback.accept(target);
            }
        });
    }

    private void setModelObject(int i) {
    }

    public void onTextChanged(AjaxRequestTarget target) {

    }

    public void setIsInt(boolean isInt) {
        this.isInteger = isInt;
    }

    public AjaxNumberTextField<T> setRquired(boolean required) {
        this.setRequired(required);
        return this;
    }


 /*   @Override
    public JQueryBehavior newWidgetBehavior(String selector) {
        return new KendoUIBehavior(selector, NumberTextField.METHOD, this.options) {
            @Override
            public String widget() {
                String script = String.format("$('%s').%s()",selector, NumberTextField.METHOD);
                if (AjaxNumberTextField.this.isRequired()) {
                    script += "; $w.kendoValidator()";
                }
                return script;
            }
        };
    }*/
}
