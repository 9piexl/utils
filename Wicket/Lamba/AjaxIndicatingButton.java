package local.p9x.Ui.Wicket.Lamba;




import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.IModel;
import org.wicketstuff.kendo.ui.form.button.AjaxButton;
import org.wicketstuff.kendo.ui.form.button.AjaxIndicatingButtonBehavior;
import org.wicketstuff.kendo.ui.form.button.ButtonBehavior;
import org.wicketstuff.kendo.ui.form.button.IIndicatingButton;

public class AjaxIndicatingButton extends AjaxButton implements IIndicatingButton {
    private static final long serialVersionUID = 1L;


    /**
     * Constructor
     *
     * @param id the markup id
     */
    public AjaxIndicatingButton(String id) {
        super(id);
    }

    /**
     * Constructor
     *
     * @param id    the markup id
     * @param model the {@link IModel}
     */
    public AjaxIndicatingButton(String id, IModel<String> model) {
        super(id, model);
    }

    public AjaxIndicatingButton(String id, Form<?> form) {
        super(id, form);
    }

    // Properties //

    @Override
    public boolean isDisabledOnClick() {
        return false;
    }

    // Event //

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);


    }

    // IJQueryWidget //

    @Override
    public ButtonBehavior newWidgetBehavior(String selector) {
        return new AjaxIndicatingButtonBehavior(selector);
    }
}