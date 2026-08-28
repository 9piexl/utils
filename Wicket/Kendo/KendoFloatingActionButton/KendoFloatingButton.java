package local.p9x.Ui.Wicket.Kendo.KendoFloatingActionButton;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRawValue;

import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import org.apache.wicket.ajax.AbstractDefaultAjaxBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.danekja.java.util.function.serializable.SerializableSupplier;

import java.io.Serializable;

public class KendoFloatingButton implements Serializable {
    @JsonProperty("label")
    String label = "";
    @JsonProperty("icon")
    String icon = "";
    @JsonIgnore
    AbstractDefaultAjaxBehavior ajaxEventBehavior;
    @JsonIgnore
    SerializableSupplier<Boolean> visible = () -> true;

    public KendoFloatingButton(String label, String icon, AjaxCallback onClick) {
        this(label, icon, () -> true, onClick);
    }

    public KendoFloatingButton(String label, String icon, SerializableSupplier<Boolean> visible, AjaxCallback onClick) {
        this.label = label;
        this.icon = icon;
        ajaxEventBehavior = new AbstractDefaultAjaxBehavior() {

            /**
             * @param target The AJAX target
             */
            @Override
            protected void respond(AjaxRequestTarget target) {
                onClick.accept(target);
            }



        };
    }

    public KendoFloatingButton(String label, String icon) {
        this.label = label;
        this.icon = icon;
    /*    ajaxEventBehavior = new AjaxEventBehavior("click") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {
                onClick.accept(target);
            }
        };*/
    }

    public Boolean getVisible() {
        return visible.get();
    }

    @JsonProperty("click")
    @JsonRawValue
    public String onClick() {
        return  "(ev)=>{"+ajaxEventBehavior.getCallbackScript()+"}";
       // return "function (ev){kendo.alert('Share clicked');}";
    }

    public AbstractDefaultAjaxBehavior getAjaxEventBehavior() {
        return ajaxEventBehavior;
    }
}
