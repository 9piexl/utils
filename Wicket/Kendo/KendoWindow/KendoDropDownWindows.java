package local.p9x.Ui.Wicket.Kendo.KendoWindow;



import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import local.p9x.Ui.Wicket.FaFaIcon.FaFaIcon;
import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;
import org.wicketstuff.jquery.core.JQueryAbstractBehavior;
import org.wicketstuff.kendo.ui.form.TextField;
import org.wicketstuff.kendo.ui.form.dropdown.DropDownList;
import org.wicketstuff.kendo.ui.widget.window.FormWindow;
import org.wicketstuff.kendo.ui.widget.window.Window;

import java.io.Serializable;

/**
 * Provides a Kendo UI Window having a {@link TextField}, a {@value Window#OK}
 * and a {@value Window#CANCEL} button
 *
 * @param <T> the type of the model object
 * @author Sebastien Briquet - sebfz1
 * @since 6.17.0
 */
public class KendoDropDownWindows<T extends Serializable> extends FormWindow<T> // NOSONAR
{
    private static final long serialVersionUID = 1L;

    private IModel<String> labelModel;
    // private FormComponent<T> dropDown;
    private ListModel<T> listModel;
    private DropDownList<T> dropDown;
    private FaFaConfig icon = FaFaIcon.CALENDAR().regular();
    AjaxCallback onSubmitAction = t -> {};
    AjaxCallback onCancelAction = t -> {};




    public KendoDropDownWindows(String id, String title, String label, ListModel<T> listModel, AjaxCallback onSubmitAction) {
        this(id, Model.of(title), Model.of(label), new Model<>(),listModel, onSubmitAction);
    }
    public KendoDropDownWindows(String id, String title, String label,Model<T> model, ListModel<T> listModel) {
        this(id, Model.of(title), Model.of(label), model,listModel, t->{});
    }


    public KendoDropDownWindows(String id, String title, String label, ListModel<T> listModel) {
        this(id, title, label,listModel, t->{});
    }
    public KendoDropDownWindows(String id, String title, String label, ListModel<T> listModel,Model<T> model) {
        this(id, new Model<>(title), new Model<>(label),model,listModel, t->{});
    }
    public KendoDropDownWindows(String id, String title,ListModel<T> listModel, AjaxCallback onSubmitAction) {
        this(id, Model.of(title),null, new Model<>(),listModel, onSubmitAction);
    }

    /**
     * Constructor
     *
     * @param id    the markup id, an html div suffice to host a window.
     * @param title the title of the window
     * @param model the model to be used in the window
     * @param label the label of the textfield
     */
    public KendoDropDownWindows(String id, IModel<String> title,  IModel<String> label, IModel<T> model,ListModel<T> listModel, AjaxCallback onSubmitAction) {
        super(id, title, model);
        this.onSubmitAction = onSubmitAction;
        this.labelModel = label;
        this.listModel = listModel;
    }



    // Events //

    @Override
    protected void onInitialize() {
        super.onInitialize();

        getButtons().forEach(x -> x.setDefaultFormProcessing(true));
        final Form<?> form = this.getForm();
        // label //
        form.add(this.newLabel("label", this.labelModel));

        // field //
        dropDown = newDropDown("input", listModel);// this.newTextField("input", this.getModel());
        dropDown.setOutputMarkupId(true);
        dropDown.setRequired(this.isRequired());
        form.add(dropDown);

        //form.setDefaultModel();
    }

    // Methods //

    @Override
    public void detachModels() {
        super.detachModels();
        if (this.labelModel != null) {
            this.labelModel.detach();
        }
    }

    // Properties //

    /**
     * Gets the label model object
     *
     * @return label the label
     */
    public String getLabel() {
        return this.labelModel.getObject();
    }

    /**
     * Sets the label model object
     *
     * @param label the label
     */
    public void setLabel(String label) {
        this.labelModel.setObject(label);
    }

    /**
     * Indicates whether the {@link TextField}'s value is required
     *
     * @return true by default
     */
    protected boolean isRequired() {
        return true;
    }

    public String getTextFieldMarkupId() {
        return this.dropDown.getMarkupId();
    }

    // Factories //

    /**
     * Gets a new {@link Component} that will be used as a label in the window.<br>
     * Override this method when you need to show formatted label.
     *
     * @param id    the markup id
     * @param model the label {@link IModel}
     * @return the new label component.
     */
    protected Component newLabel(String id, IModel<String> model) {
        return new Label(id, model);
    }

    /**
     * Gets a new {@link FormComponent} that will be used as an input.<br>
     * Override this method when you need to use a {@code IValidator} or different
     * input type, e.g. {@code NumberTextField} or {@code PasswordField}.
     *
     * @param id        the markup id
     * @param listModel the {@link IModel}
     * @return the new {@link FormComponent}
     */
    /*
     * protected FormComponent<T> newTextField(String id, IModel<T> model) { return
     * new TextField<T>(id, model); }
     */
    protected DropDownList<T> newDropDown(String id, ListModel<T> listModel) {
        return new DropDownList<T>(id, KendoDropDownWindows.this.getModel(), listModel);
    }

    public IModel<T> getDropdownModel() {
        return dropDown.getModel();
    }

    // Classes //

    /**
     * Provides an auto-focus Behavior on {@link KendoDropDownWindows}'s
     * {@code TextField}
     */
    public static class AutoFocusBehavior extends JQueryAbstractBehavior {
        private static final long serialVersionUID = 1L;

        private KendoDropDownWindows<?> window = null;

        public AutoFocusBehavior() {
            // noop
        }

        @Override
        public void bind(Component component) {
            super.bind(component);

            if (component instanceof KendoDropDownWindows<?>) {
                this.window = (KendoDropDownWindows<?>) component;
            }
        }

        @Override
        protected String $() {
            if (this.window != null) {
                return String.format("%s.bind('activate', function() { jQuery('#%s').focus(); });",
                        this.window.widget(), this.window.getTextFieldMarkupId());
            }

            return null;
        }
    }


    @Override
    protected void onOpen(IPartialPageRequestHandler handler) {
        String resultJs = "";
        if (icon != null) {
            resultJs += String.format("$('.k-window-title>i').remove();");  //clean the icon before adding the new one
            resultJs += String.format("$(\".k-window-title\").prepend(\"%s\");",
                    icon.toHtml());
        }
        handler.appendJavaScript(resultJs);
        super.onOpen(handler);

    }

    /**
     * @param target the {@link AjaxRequestTarget}
     */
    @Override
    protected void onSubmit(AjaxRequestTarget target) {
        onSubmitAction.accept(target);
    }

    public KendoDropDownWindows<T> setOnSubmitAction(AjaxCallback submitAction) {
        this.onSubmitAction = submitAction;
        return KendoDropDownWindows.this;
    }

    public KendoDropDownWindows<T> setOnCancelAction(AjaxCallback cancelAction) {
        this.onCancelAction = cancelAction;
        return KendoDropDownWindows.this;
    }

    @Override
    protected void onCancel(AjaxRequestTarget target) {
        onCancelAction.accept(target);
    }

}
