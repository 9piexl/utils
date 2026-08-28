package local.p9x.Ui.Wicket;



import local.p9x.Ui.Wicket.ButtonFragment.HtmlFragment;
import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.form.AjaxCheckBox;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;


public class AjaxSwitch extends HtmlFragment {

    AjaxCheckBox ajaxCheckBox;
    AjaxCallback ajaxAction = t->{};
    Label displayLabel;
    private static final long serialVersionUID = 3331260496116323694L;

    /**
     * Constructs an AjaxSwitch with a specified ID, markup provider, model, and string model.
     *
     * @param id The component ID.
     * @param markupProvider The markup container that provides the markup for this component.
     * @param model The model that holds the state of the switch.
     * @param strModel The model that holds the string to be displayed in the label.
     */
    public AjaxSwitch(String id, MarkupContainer markupProvider, IModel<Boolean> model , IModel<String> strModel) {
        super(id, "ajaxSwitch", markupProvider, model);
        ajaxCheckBox = new AjaxCheckBox("ajaxCheckBox",  model) {
            private static final long serialVersionUID = -5784875123487048265L;
            @Override
            protected void onUpdate(AjaxRequestTarget ajaxRequestTarget) {
                ajaxAction.accept(ajaxRequestTarget);
            }

        };
        addOrReplace(ajaxCheckBox);
        displayLabel = new Label("displayLabel", strModel);
        addOrReplace(displayLabel);
        this.setOutputMarkupPlaceholderTag(true).setOutputMarkupId(true);
    }
    public AjaxSwitch(String id, MarkupContainer markupProvider, IModel<Boolean> model) {
       this(id,markupProvider,model, Model.of(""));
    }

    @Override
    protected String getHtml() {
        return  "<span class='switch tiny' style='display:inline-grid'>" +
                "<input class='switch-input' wicket:id='ajaxCheckBox' type='checkbox'/>" +
                "<label class='switch-paddle' wicket:for='ajaxCheckBox'/>" +
                "<span style='color:black' wicket:id='displayLabel'></span>" +
                "</span>";
    }

    public Boolean getModelObject() {
        return (Boolean)super.getDefaultModelObject();
    }

    public void setOnUpdate(AjaxCallback ajaxAction) {
        this.ajaxAction = ajaxAction;
    }
    @Override
    public String getCacheKey(MarkupContainer container, Class<?> containerClass) {
        return null;
    }
}
