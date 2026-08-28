package local.p9x.Ui.Wicket.Lamba;



import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.wicketstuff.kendo.ui.widget.tooltip.TooltipBehavior;

/**
 * A label that display a boolean value as a fafa icon
 *
 * @author Jake
 */

public class BooleanIconLabel extends Label {

    FaFaConfig trueIcon;
    FaFaConfig falseIcon;
    String falseText = "";
    String trueText = "";
    IModel<Boolean> model;


    /**
     * Create a boolean icon label
     *
     * @param id        the component id
     * @param model     the model of the boolean value
     * @param trueIcon  the icon to display when the value is true
     * @param falseIcon the icon to display when the value is false
     */

    public BooleanIconLabel(String id, IModel<Boolean> model, FaFaConfig trueIcon, FaFaConfig falseIcon) {
        super(id);
        this.model = model;
        this.trueIcon = trueIcon;
        this.falseIcon = falseIcon;
    }

    public BooleanIconLabel(String id, IModel<Boolean> model, FaFaConfig trueIcon,String trueText, FaFaConfig falseIcon ,String falseText) {
        super(id);
        this.model = model;
        this.trueIcon = trueIcon;
        this.falseIcon = falseIcon;
        this.trueText = trueText;
        this.falseText = falseText;
    }



    @Override
    protected void onConfigure() {
        super.onConfigure();
        if(BooleanUtils.isTrue(model.getObject())  && !trueText.isEmpty()) {
            add(new TooltipBehavior(Model.of(trueText)));
        } else if (BooleanUtils.isFalse(model.getObject()) && !falseText.isEmpty()) {
            add(new TooltipBehavior(Model.of(falseText)));
        }

    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);
        tag.put("class", BooleanUtils.isTrue(model.getObject()) ? trueIcon.toString() : falseIcon.toString());
    }
}
