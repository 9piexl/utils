package local.p9x.Ui.Wicket.Lamba;



import local.p9x.Ui.Wicket.ButtonFragment.HtmlFragment;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;
import org.apache.wicket.IGenericComponent;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AbstractDefaultAjaxBehavior;
import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.attributes.AjaxCallListener;
import org.apache.wicket.ajax.attributes.AjaxRequestAttributes;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.core.util.string.JavaScriptUtils;
import org.apache.wicket.extensions.ajax.markup.html.AjaxEditableLabel;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.MarkupStream;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.IObjectClassAwareModel;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.util.convert.IConverter;
import org.apache.wicket.validation.IValidator;

import java.io.Serializable;
import java.text.DecimalFormat;

public class AjaxEditableNumberTextField<T extends Number & Comparable<T>> extends HtmlFragment implements IGenericComponent<T, AjaxEditableLabel<T>> {

    AjaxCallback callback = t -> {
    };
    AjaxLink<Void> saveButton;
    AjaxLink<Void> cancelButton;

    Object oldValue;

    DecimalFormat formatter = new DecimalFormat("0.00");
    boolean isSubmit =false;
    public AjaxEditableNumberTextField(String id, String markupId, MarkupContainer markupProvider, IModel<?> model) {

        super(id, markupId, markupProvider, model);
    }

    public AjaxEditableNumberTextField(String id, String markupId, MarkupContainer markupProvider, IModel<?> model, AjaxCallback callback) {
        super(id, markupId, markupProvider, model);
        this.callback = callback;
    }

    public AjaxEditableNumberTextField(String id, String markupId, MarkupContainer markupProvider, IModel<?> model, DecimalFormat formatter, AjaxCallback callback) {
        super(id, markupId, markupProvider, model);
        this.callback = callback;
        this.formatter = formatter;
        oldValue = model.getObject();
    }

    private static final long serialVersionUID = 1L;

    /**
     * editor component.
     */
    private FormComponent<T> editor;

    /**
     * label component.
     */
    private Component label;

    protected class EditorAjaxBehavior extends AbstractDefaultAjaxBehavior {
        private static final long serialVersionUID = 1L;


        @Override
        protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
            super.updateAjaxAttributes(attributes);
            AjaxEditableNumberTextField.this.updateEditorAjaxAttributes(attributes);
        }

        @Override
        public void renderHead(final Component component, final IHeaderResponse response) {
            super.renderHead(component, response);

            getRequestCycle().find(IPartialPageRequestHandler.class).ifPresent(target -> target.appendJavaScript(getCallbackScript(component)));
        }

        @Override
        protected void respond(final AjaxRequestTarget target) {
            RequestCycle requestCycle = RequestCycle.get();
            boolean save = requestCycle.getRequest()
                    .getRequestParameters()
                    .getParameterValue("save")
                    .toBoolean(false);

            if (save||isSubmit) {
          //if (isSubmit) {
                editor.processInput();

                if (editor.isValid()) {
                    onSubmit(target);
                    callback.accept(target);
                } else {
                    onError(target);
                }
            } else {
                onCancel(target);
            }
            isSubmit=false;
        }
    }

    protected class LabelAjaxBehavior extends AjaxEventBehavior {
        private static final long serialVersionUID = 1L;

        /**
         * Construct.
         *
         * @param event
         */
        public LabelAjaxBehavior(final String event) {
            super(event);
        }

        @Override
        protected void onEvent(final AjaxRequestTarget target) {
            onEdit(target);
        }

        @Override
        protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
            super.updateAjaxAttributes(attributes);

            AjaxEditableNumberTextField.this.updateLabelAjaxAttributes(attributes);
        }
    }

    /**
     * Gives a chance to the specializations to modify the Ajax attributes for the request when this
     * component switches from an editor to a label.
     *
     * @param attributes The Ajax attributes to modify
     */
    protected void updateLabelAjaxAttributes(AjaxRequestAttributes attributes) {
    }

    /**
     * Gives a chance to the specializations to modify the Ajax attributes for the request when this
     * component switches from a label to an editor.
     *
     * @param attributes The Ajax attributes to modify
     */
    protected void updateEditorAjaxAttributes(AjaxRequestAttributes attributes) {
    }

    /**
     * Constructor
     *
     * @param id
     */
    public AjaxEditableNumberTextField(final String id) {
        super(id);
        setOutputMarkupId(true);
    }

    public AjaxEditableNumberTextField(final String id, final IModel<T> model) {
        super(id);
        this.setModelObject(model.getObject());
        setOutputMarkupId(true);
    }

    /**
     * Adds a validator to this form component. A model must be available for this component before
     * Validators can be added. Either add this Component to its parent (already having a Model), or
     * provide one before this call via constructor {@link #AjaxEditableNumberTextField(String, IModel)} or
     * {@link #setDefaultModel(IModel)}.
     *
     * @param validator The validator
     * @return This
     */
    public final AjaxEditableNumberTextField<T> add(final IValidator<T> validator) {
        getEditor().add(validator);
        return this;
    }

    /**
     * Implementation that returns null by default (panels don't typically need converters anyway).
     * This is used by the embedded default instances of label and form field to determine whether
     * they should use a converter like they normally would (when this method returns null), or
     * whether they should use a custom converter (when this method is overridden and returns not
     * null).
     */
    @Override
    public <C> IConverter<C> getConverter(final Class<C> type) {
        return null;
    }

    /**
     * The value will be made available to the validator property by means of ${label}. It does not
     * have any specific meaning to FormComponent itself.
     *
     * @param labelModel
     * @return this for chaining
     */
    public final AjaxEditableNumberTextField<T> setLabel(final IModel<String> labelModel) {
        getEditor().setLabel(labelModel);
        return this;
    }

    @Override
    public final AjaxEditableNumberTextField<T> setDefaultModel(final IModel<?> model) {
        super.setDefaultModel(model);
        getLabel().setDefaultModel(model);
        getEditor().setDefaultModel(model);
        return this;
    }

    /**
     * Sets the required flag
     *
     * @param required
     * @return this for chaining
     */
    public final AjaxEditableNumberTextField<T> setRequired(final boolean required) {
        getEditor().setRequired(required);
        return this;
    }

    /**
     * Sets the type that will be used when updating the model for this component. If no type is
     * specified String type is assumed.
     *
     * @param type
     * @return this for chaining
     */
    public final AjaxEditableNumberTextField<T> setType(final Class<?> type) {
        getEditor().setType(type);
        return this;
    }

    /**
     * Create a new form component instance to serve as editor.
     *
     * @param parent      The parent component
     * @param componentId Id that should be used by the component
     * @param model       The model
     * @return The editor
     */
    protected FormComponent<T> newEditor(final MarkupContainer parent, final String componentId,
                                         final IModel<T> model) {
        AjaxNumberTextField<T> editor = new AjaxNumberTextField<T>(componentId, model, callback) {
            private static final long serialVersionUID = 1L;

            @Override
            protected boolean shouldTrimInput() {
                return AjaxEditableNumberTextField.this.shouldTrimInput();
            }

            @Override
            public <C> IConverter<C> getConverter(final Class<C> type) {
                IConverter<C> c = AjaxEditableNumberTextField.this.getConverter(type);
                return c != null ? c : super.getConverter(type);
            }

            @Override
            protected void onModelChanged() {
                super.onModelChanged();
                AjaxEditableNumberTextField.this.onModelChanged();
            }

            @Override
            protected void onModelChanging() {
                super.onModelChanging();
                AjaxEditableNumberTextField.this.onModelChanging();
            }


        };
        editor.setOutputMarkupId(true);
        editor.setVisible(false);
        /*editor.add(new AjaxEventBehavior("focusout") {
            @Override
            protected void onEvent(AjaxRequestTarget target) {
                System.out.println("focusout");
                if( isSubmit){
                    //saveButton.onClick(target);
                    //isSubmit=false;
                }else{
                    // isSubmit=false;
                    onCancel(target);
                }
                //
            }
        });*/
       editor.add(new EditorAjaxBehavior() {
            @Override
            protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
                super.updateAjaxAttributes(attributes);
                attributes.setEventNames("blur", "keyup", "keydown");
                // attributes.setEventNames( "keyup", "keydown");
                // Note: preventDefault is handled selectively below
                attributes.setPreventDefault(false);

                // Note: escape can be detected on keyup, enter can be detected on keyup
                CharSequence precondition = "var kc=Wicket.Event.keyCode(attrs.event),"
                        + "evtType=attrs.event.type,"
                        + "ret=false;"
                        + "if (evtType==='blur' || (evtType==='keyup' && kc===27) || (evtType==='keydown' && kc===13)) {attrs.event.preventDefault(); ret = true;}"
                        + "return ret;";
                AjaxCallListener ajaxCallListener = new AjaxCallListener();
                ajaxCallListener.onPrecondition(precondition);

                CharSequence dynamicExtraParameters = "var result,"
                        + "evtType=attrs.event.type;console.log(attrs.event.key);"
                        + "if (attrs.event.key === 'Enter') { result = { 'save': true }; }"
                        + "else { result = { 'save': false }; }"    //force false
                        + "return result;";
                attributes.getDynamicExtraParameters().add(dynamicExtraParameters);

                attributes.getAjaxCallListeners().add(ajaxCallListener);

            }
        });
        return editor;
    }

    /**
     * Determines whether or not the textfield should trim its input prior to processing it. The
     * default value is <code>true</code>
     *
     * @return True if the input should be trimmed.
     */
    protected boolean shouldTrimInput() {
        return true;
    }

    /**
     * Create a new form component instance to serve as label.
     *
     * @param parent      The parent component
     * @param componentId Id that should be used by the component
     * @param model       The model
     * @return The editor
     */
    protected Component newLabel(final MarkupContainer parent, final String componentId,
                                 final IModel<T> model) {
        Label label = new Label(componentId, model) {
            private static final long serialVersionUID = 1L;

            @Override
            public <C> IConverter<C> getConverter(final Class<C> type) {
                IConverter<C> c = AjaxEditableNumberTextField.this.getConverter(type);
                return c != null ? c : super.getConverter(type);
            }

            @Override
            public void onComponentTagBody(final MarkupStream markupStream,
                                           final ComponentTag openTag) {
                Object modelObject = getDefaultModelObject();
                if ((modelObject == null) || (modelObject instanceof String && ((String) modelObject).isEmpty())) {
                    replaceComponentTagBody(markupStream, openTag, defaultNullLabel());
                } else {
                    // super.onComponentTagBody(markupStream, openTag);
                    replaceComponentTagBody(markupStream, openTag, formatter.format(modelObject));
                }
            }
        };
        label.setOutputMarkupId(true);
        label.add(new LabelAjaxBehavior(getLabelAjaxEvent()));
        label.add(
                new AttributeModifier("class", AjaxEditableNumberTextField.this.isEnabled()?" showOnHover ":" disable "));
        return label;
    }

    /**
     * By default this returns "click", users can overwrite this on which event the label behavior
     * should be triggered
     *
     * @return The event name
     */
    protected String getLabelAjaxEvent() {
        return "click";
    }


    /**
     * Gets the editor component.
     *
     * @return The editor component
     */
    protected final FormComponent<T> getEditor() {
        if (editor == null) {
            initLabelAndEditor(new WrapperModel());
        }
        return editor;
    }

    /**
     * Gets the label component.
     *
     * @return The label component
     */
    protected final Component getLabel() {
        if (label == null) {
            initLabelAndEditor(new WrapperModel());
        }
        return label;
    }

    @Override
    protected void onBeforeRender() {
        super.onBeforeRender();
        // lazily add label and editor
        if (editor == null) {
            initLabelAndEditor(new WrapperModel());
        }
        // obsolete with WICKET-1919
        // label.setEnabled(isEnabledInHierarchy());
    }

    /**
     * Invoked when the label is in edit mode, and received a cancel event. Typically, nothing
     * should be done here.
     *
     * @param target the ajax request target
     */
    protected void onCancel(final AjaxRequestTarget target) {
        label.setVisible(true);
        editor.setVisible(false);
        editor.clearInput();
        target.add(AjaxEditableNumberTextField.this);
        AjaxEditableNumberTextField.this.setModelObject((T) oldValue);
        isSubmit=false;
    }

    /**
     * Called when the label is clicked and the component is put in edit mode.
     *
     * @param target Ajax target
     */
    public void onEdit(final AjaxRequestTarget target) {
        label.setVisible(false);
        editor.setVisible(true);
        target.add(AjaxEditableNumberTextField.this);
        /*String selectScript = String.format(
                "(function(){var el = Wicket.$('%s'); if (el.select) el.select();})()",
                editor.getMarkupId());*/
       // target.appendJavaScript(selectScript);
        focusNumberTextField(target);
       // target.focusComponent(editor);
    }


    /**
     * Invoked when the label is in edit mode, received a new input, but that input didn't validate
     *
     * @param target the ajax request target
     */
    protected void onError(final AjaxRequestTarget target) {
        if (editor.hasErrorMessage()) {
            Serializable errorMessage = editor.getFeedbackMessages().first(FeedbackMessage.ERROR);
            target.appendJavaScript("window.status='" +
                    JavaScriptUtils.escapeQuotes(errorMessage.toString()) + "';");
        }
        String selectAndFocusScript = String.format(
                "(function(){var el=Wicket.$('%s'); if (el.select) el.select(); el.focus();})()",
                editor.getMarkupId());
        target.appendJavaScript(selectAndFocusScript);
    }

    /**
     * Invoked when the editor was successfully updated. Use this method e.g. to persist the changed
     * value. This implementation displays the label and clears any window status that might have
     * been set in onError.
     *
     * @param target The ajax request target
     */
    protected void onSubmit(final AjaxRequestTarget target) {
        label.setVisible(true);
        label.add(new AttributeAppender("class", " baseColor"));
        editor.setVisible(false);
        target.add(AjaxEditableNumberTextField.this);
        target.appendJavaScript("window.status='';");
        oldValue = getModelObject();
      //  callback.accept(target);
    }

    /**
     * Lazy initialization of the label and editor components and set tempModel to null.
     *
     * @param model The model for the label and editor
     */
    private void initLabelAndEditor(final IModel<T> model) {
        editor = newEditor(this, "editor", model);
        label = newLabel(this, "label", model);
        add(label);
        add(editor);
    }

    /**
     * Model that accesses the parent model lazily. this is required since we eventually request the
     * parents model before the component is added to the parent.
     */
    private class WrapperModel implements IModel<T>, IObjectClassAwareModel<T> {
        @Override
        public T getObject() {
            return getParentModel().getObject();
        }

        @Override
        public void setObject(final T object) {
            getParentModel().setObject(object);
        }

        @Override
        public void detach() {
            getParentModel().detach();
        }

        @Override
        public Class<T> getObjectClass() {
            if (getParentModel() instanceof IObjectClassAwareModel) {
                return ((IObjectClassAwareModel) getParentModel()).getObjectClass();
            } else {
                return null;
            }
        }
    }

    /**
     * @return Gets the parent model in case no explicit model was specified.
     */
    private IModel<T> getParentModel() {
        // the #getModel() call below will resolve and assign any inheritable
        // model this component can use. Set that directly to the label and
        // editor so that those components work like this enclosing panel
        // does not exist (must have that e.g. with CompoundPropertyModels)
        IModel<T> m = getModel();

        // check that a model was found
        if (m == null) {
            Component parent = getParent();
            String msg = "No model found for this component, either pass one explicitly or "
                    + "make sure an inheritable model is available.";
            if (parent == null) {
                msg += " This component is not added to a parent yet, so if this component "
                        + "is supposed to use the model of the parent (e.g. when it uses a "
                        + "compound property model), add it first before further configuring "
                        + "the component calling methods like e.g. setType and addValidator.";
            }
            throw new IllegalStateException(msg);
        }
        return m;
    }

    /**
     * Override this to display a different value when the model object is null. Default is
     * <code>...</code>
     *
     * @return The string which should be displayed when the model object is null.
     */
    protected String defaultNullLabel() {
        return "...";
    }

    /**
     * Dummy override to fix WICKET-1239
     */
    @Override
    protected void onModelChanged() {
        super.onModelChanged();
    }

    /**
     * Dummy override to fix WICKET-1239
     */
    @Override
    protected void onModelChanging() {
        super.onModelChanging();
    }

    public void onSave(AjaxCallback callback) {
        this.callback = callback;
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        add(new AttributeAppender("style", "display:inline-flex;"));
    }

    @Override
    protected void onConfigure() {

        super.onConfigure();
        addOrReplace(saveButton = new AjaxLink<Void>("save") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                 onSubmit(target);
                callback.accept(target);
                isSubmit=false;
                System.out.println("click");
            }

            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(editor!=null&&editor.isVisible());
               // add(new AttributeModifier("style"," position: relative; right: 7rem"));
            }

            @Override
            protected void onInitialize() {
                super.onInitialize();
                add(new AjaxEventBehavior("mousedown") {
                    @Override
                    protected void onEvent(AjaxRequestTarget target) {
                        isSubmit=true;
                      //  System.out.println("mousedown");
                      //  onSubmit(target);
                    }
                });
            }
        });
        saveButton.setOutputMarkupId(true);
        addOrReplace(cancelButton = new AjaxLink<Void>("cancel") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                onCancel(target);

            }

            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(editor != null && editor.isVisible());
            }

        });
        saveButton.setOutputMarkupId(true);

    }

    public AjaxEditableNumberTextField<T> setMinValue(T minValue) {
        ( ((AjaxNumberTextField<T>)getEditor())).setMinimum(minValue);
        return AjaxEditableNumberTextField.this;
    }



    public AjaxEditableNumberTextField<T> setEnable(Boolean statue) {
        AjaxEditableNumberTextField.this.setEnabled(statue);
        return AjaxEditableNumberTextField.this;
    }

    @Override
    protected String getHtml() {
        StringBuilder builder = new StringBuilder();

        builder.append("<span class='' wicket:id='label'/>");
        builder.append("<i class='fas fa-pencil-alt baseColor hide'/>");
        builder.append("<input type='number' wicket:id='editor'/>");
        builder.append("<div class='display: inline-flex;'>");
        builder.append("<a class='k-button k-primary' wicket:id='save'><i class='fas fa-check'/></a>");
        builder.append("<a class='k-button' wicket:id='cancel'><i class='fas fa-times'/></a>");
        builder.append("</div>");
        return builder.toString();
        //  return "<span wicket:id='label'></span><input type='number' wicket:id='editor'/><a><i class='fas fa-save'/></a>";
    }


    public void focusNumberTextField(AjaxRequestTarget target){

      target.appendJavaScript(" $('#"+editor.getMarkupId()+ "').data('kendoNumericTextBox').focus();");

    }


}
