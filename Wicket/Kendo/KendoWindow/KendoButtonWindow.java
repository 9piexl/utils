package local.p9x.Ui.Wicket.Kendo.KendoWindow;






import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import local.p9x.Ui.Wicket.FaFaIcon.FaFaIcon;
import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import local.p9x.Ui.Wicket.Lamba.LambdaCallBackFormPanel;
import local.p9x.Ui.Wicket.Lamba.LambdaCallBackPanel;

import org.apache.wicket.Component;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.util.visit.IVisit;
import org.apache.wicket.util.visit.Visits;
import org.wicketstuff.jquery.core.JQueryBehavior;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class KendoButtonWindow<T> extends KendoWindow<T> {
    private static final long serialVersionUID = 1L;

    /* Default Button names */
    public static final String OK = "OK";
    public static final String NO = "NO";
    public static final String YES = "YES";
    public static final String CLOSE = "CLOSE";
    public static final String CANCEL = "CANCEL";
    public static final String SUBMIT = "SUBMIT";
    public IModel<String> formName = Model.of("form");
    /* Default Button labels */


    private Map<String, WindowButton> buttons = new HashMap<>();
    private Form<?> form;
    WindowButtonPanel windowButtonPanel;

    public KendoButtonWindow(String id, String string) {
        super(id, string);
     /*   buttons.add(WindowButton.of(Window.OK, Model.of("Ok"), KendoIcon.CHECK, true));
        buttons.add(WindowButton.of(Window.CANCEL, Model.of("cancel"), KendoIcon.CANCEL, false));
*/
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        this.setOutputMarkupId(true);
    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);
        tag.put("component", "kendoButtonWindow");
    }

    @Override
    public KendoButtonWindow<T> setContent(Component component) {
        super.setContent(component);
        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> yesNoButton(boolean defaultFormPro) {
        this.addButton(NO, new StringResourceModel("no").getString(), FaFaIcon.TIMES().toString()).
                addButton(YES, new StringResourceModel("yes").getString(), FaFaIcon.CHECK().toString(),defaultFormPro, Boolean.TRUE);
        return KendoButtonWindow.this;
    }
    public KendoButtonWindow<T> saveCloseButton(boolean defaultFormPro) {
        this.addButton(CLOSE, new StringResourceModel("close").getString(), FaFaIcon.TIMES().toString()).
                addButton(SUBMIT, new StringResourceModel("save").getString(), FaFaIcon.FLOPPY_DISK().toString(),defaultFormPro, Boolean.TRUE);
        return KendoButtonWindow.this;
    }



    /**
     * Can't  use in the panel with form Post,
     * only lambda  button is ok
     */
    public KendoButtonWindow<T> setLazyLoadContent(final Component component) {
        super.setLazyLoadContent(component);
        return KendoButtonWindow.this;
    }


    @Override
    public KendoButtonWindow<T> setTitleText(String title) {

        super.getTitleModel().setObject(title);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setIcon(String icon) {
        super.setIcon(icon);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setIcon(FaFaConfig icon) {
        return setIcon(icon.toString());
    }

    @Override
    public KendoButtonWindow<T> setClosable(boolean closable) {
        super.setClosable(closable);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setTitleButtonStatus(boolean minable, boolean maxable, boolean closable) {
        super.setClosable(closable);
        super.setMinable(minable);
        super.setMaxable(maxable);
        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> setTitleButtonStatus(boolean sameStatus) {
        setResizable(sameStatus); // set disable if all disabled
        return setTitleButtonStatus(sameStatus, sameStatus, sameStatus);
    }

    /*@Override
    public KendoButtonWindow<T> setIcon(FaFaIcon icon) {
        super.setIcon(icon.config().toString());
        return KendoButtonWindow.this;
    }
*/
    @Override
    public KendoButtonWindow<T> setResizable(boolean resizable) {
        super.setResizable(resizable);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setMinable(boolean minable) {
        super.setMinable(minable);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setMaxable(boolean maxable) {
        super.setMaxable(maxable);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setWindowSize(Integer vh, Integer vw) {
        super.setWindowSize(vh, vw);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setAnimation(boolean animation) {
        super.setAnimation(animation);
        return KendoButtonWindow.this;

    }

    @Override
    public KendoButtonWindow<T> setCloseAction(CloseActionEvent closeAction) {
        super.setCloseAction(closeAction);
        return KendoButtonWindow.this;
    }

    @Override
    public KendoButtonWindow<T> setOpenAction(OpenActionEvent openAction) {
        super.setOpenAction(openAction);
        return KendoButtonWindow.this;
    }



    /*@Override
    protected IMarkupSourcingStrategy newMarkupSourcingStrategy() {
        return new PanelMarkupSourcingStrategy(false);
    }
*/

    @Override
    protected void onConfigure() {
        super.onConfigure();
        buttons = new HashMap<>();
//        this.form = newForm("form");
        this.form = newForm(formName.getObject());
        this.addOrReplace(this.form);
        this.form.addOrReplace(windowButtonPanel = this.newButtonPanel("buttons", this.getButtons()));
        windowButtonPanel.setOutputMarkupId(true);
        this.addOrReplace(getContent());
        this.setMinable(false);
    }

    public KendoButtonWindow<T> setFormName(String formName) {
        this.formName.setObject(formName);
        return KendoButtonWindow.this;
    }

    @Override
    public void onBeforeRender(JQueryBehavior behavior) {
        super.onBeforeRender(behavior);

    }

    @Override
    protected void onOpen(IPartialPageRequestHandler handler) {
        super.onOpen(handler);
        this.addOrReplace(getContent());

        windowButtonPanel = this.newButtonPanel("buttons", this.getButtons());
        windowButtonPanel.setOutputMarkupId(true);
        handler.add(form, windowButtonPanel);

    }

    protected Form<?> getPanelForm(WindowButton components) {
        if (components.getDefaultFormProcessing()) {
            return findFormComponent(getContent());
        }

        return this.form;
    }

    protected Form<?> getButtonForm() {
        //return (Form<?>)findComponentInstances(getContent(),"form");
        return form;
        //  return this.form;
    }

    /**
     * Gets the list of {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButton}{@code s} This method an be overridden to provide a behavioral helper for instance
     *
     * @return the list of {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButton}{@code s}
     * @see WindowButtonUtils#setDefaultFormProcessing(WindowButtons, boolean)
     */
    protected List<WindowButton> getButtons() {
        return new ArrayList<>(this.buttons.values());
    }


    public KendoButtonWindow<T> addButton(String buttonName, String displayName,
                                          String icon, String cssColor, AjaxCallback callback, boolean defaultFormProcessing) {
        buttons.put(buttonName, WindowButton.of(buttonName, Model.of(displayName), icon, defaultFormProcessing, callback));
        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> addButton(String buttonName, String displayName,
                                          String icon, AjaxCallback callback, boolean defaultFormProcessing) {
        buttons.put(buttonName, WindowButton.of(buttonName, Model.of(displayName), icon, defaultFormProcessing, callback));
        return KendoButtonWindow.this;
    }

    //only for LambdaCallBackPanel
    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          String icon, Boolean closeAfterSubmit) {


        if (this.getContent() instanceof LambdaCallBackFormPanel) {
            LambdaCallBackFormPanel panel = (LambdaCallBackFormPanel) this.getContent();

            if (buttonName.equals(SUBMIT) || buttonName.equals(OK) || buttonName.equals(YES)) {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, true, panel.getYesCallBack(), closeAfterSubmit));
            } else {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, false, panel.getNoCallBack(), closeAfterSubmit));
            }

        } else if (this.getContent() instanceof LambdaCallBackPanel) {
            LambdaCallBackPanel panel = (LambdaCallBackPanel) this.getContent();
            if (buttonName.equals(SUBMIT) || buttonName.equals(OK) || buttonName.equals(YES)) {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, true, panel.getYesCallBack(), closeAfterSubmit));
            } else {
                buttons.put(buttonName,WindowButton.of(buttonName, Model.of(name), icon, false, panel.getNoCallBack(), closeAfterSubmit));
            }
        } else {
            buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, false, t -> {
            }, closeAfterSubmit));
        }

        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          String icon, boolean defaultFormProcessing, boolean closeAfterSubmit) {

        if (this.getContent() instanceof LambdaCallBackFormPanel) {
            LambdaCallBackFormPanel panel = (LambdaCallBackFormPanel) this.getContent();

            if (buttonName.equals(SUBMIT) || buttonName.equals(OK) || buttonName.equals(YES)) {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, defaultFormProcessing, panel.getYesCallBack(), closeAfterSubmit));
            } else {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, defaultFormProcessing, panel.getNoCallBack(), closeAfterSubmit));
            }

        } else if (this.getContent() instanceof LambdaCallBackPanel) {
            LambdaCallBackPanel panel = (LambdaCallBackPanel) this.getContent();
            if (buttonName.equals(SUBMIT) || buttonName.equals(OK) || buttonName.equals(YES)) {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, defaultFormProcessing, panel.getYesCallBack(), closeAfterSubmit));
            } else {
                buttons.put(buttonName,WindowButton.of(buttonName, Model.of(name), icon, defaultFormProcessing, panel.getNoCallBack(), closeAfterSubmit));
            }
        } else {
            buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, false, t -> {
            }, closeAfterSubmit));
        }

        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          String icon) {

        return KendoButtonWindow.this.addButton(buttonName, name, icon, true);
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          FaFaConfig icon, AjaxCallback callback) {

        return KendoButtonWindow.this.addButton(buttonName, name, icon.toString(), "",
                callback, false);
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          FaFaConfig icon, String cssColor, Boolean closeAfterSubmit) {

        return KendoButtonWindow.this.addButton(buttonName, name, icon.toString(), cssColor, closeAfterSubmit);
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          FaFaConfig icon, String cssColor, Boolean closeAfterSubmit, Boolean updateForm) {

        return KendoButtonWindow.this.addButton(buttonName, name, icon.toString(), cssColor, closeAfterSubmit, updateForm);
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          String icon, String cssColor) {
        return KendoButtonWindow.this.addButton(buttonName, name, icon.toString(), cssColor, true);
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          FaFaConfig icon, String cssColor) {
        return KendoButtonWindow.this.addButton(buttonName, name, icon.toString(), cssColor, true);
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          String icon, String cssColor, Boolean closeAfterSubmit, Boolean updateForm) {
        if (this.getContent() instanceof LambdaCallBackPanel) {
            LambdaCallBackPanel<T> panel = (LambdaCallBackPanel) this.getContent();
            if (buttonName.equals(SUBMIT) || buttonName.equals(OK) || buttonName.equals(YES)) {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, cssColor, true, panel.getYesCallBack(), closeAfterSubmit, updateForm));
            } else {
                buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, cssColor, false, panel.getNoCallBack(), closeAfterSubmit));
            }

        } else {
            buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, false, t -> {
            }));
        }

        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          String icon, String cssColor, Boolean closeAfterSubmit) {

        return KendoButtonWindow.this.addButton(buttonName, name, icon.toString(), cssColor, closeAfterSubmit, false);
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          String icon, AjaxCallback callback) {
        buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon, false, callback));
        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          FaFaConfig icon, String cssColor, AjaxCallback callback) {
        buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon.toString(), cssColor, false, callback));
        return KendoButtonWindow.this;
    }

    public KendoButtonWindow<T> addButton(String buttonName, String name,
                                          FaFaConfig icon, String cssColor, AjaxCallback callback, Boolean closeAfterSubmit) {
        buttons.put(buttonName, WindowButton.of(buttonName, Model.of(name), icon.toString(), cssColor, false, callback, closeAfterSubmit));
        return KendoButtonWindow.this;
    }

    // Events //

    /**
     * Triggered when the form is submitted, but the validation failed
     *
     * @param target the {@link AjaxRequestTarget}
     * @param button the {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButton}
     */
    protected void onError(AjaxRequestTarget target, WindowButton button) {
        // noop
        System.out.println("error");

    }

    /**
     * Triggered when the form is submitted, and the validation succeed
     *
     * @param target the {@link AjaxRequestTarget}
     * @param button the {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButton}
     */
    protected void onSubmit(AjaxRequestTarget target, WindowButton button) {

        // Form<?> form = getPanelForm();

        if (button.getDefaultFormProcessing()) {
            getPanelForm(button).process(this.getPanelForm(button).findSubmitter());
            if (getPanelForm(button).hasError()) {
                onError(target, button);
            } else {
                button.getCallback().accept(target);
                onAfterSubmit(target, button);
            }
        } else {
            button.getCallback().accept(target);
        }

        //this.form = (Form<?>)findComponentInstances(getContent(),"form");
        // noop
    }

    /**
     * Triggered after the form is submitted, and the validation succeed<br>
     * Closes the dialog by default
     *
     * @param target the {@link AjaxRequestTarget}
     * @param button the {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButton}
     */
    protected void onAfterSubmit(AjaxRequestTarget target, WindowButton button) {
      /*  if(!this.form.hasError())
        this.close(target);*/
        if (!button.getDefaultFormProcessing()) {
            if (button.getCloseAfterSubmit() || button.getCallback() == null) {
                this.close(target);
            }
        } else {
            if (button.getCloseAfterSubmit() && (getPanelForm(button) != null) && !getPanelForm(button).hasError()) {
                this.close(target);
            }
        }
        //
        if (!button.getCloseAfterSubmit() && (getPanelForm(button) != null) && !getPanelForm(button).hasError() &&
                button.isUpdateFormAfterSubmit()) {
            target.add(getPanelForm(button));
        }

    }

    // Factories //

    /**
     * Gets a new {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButtonPanel}
     *
     * @param id      the markup id
     * @param buttons the list of {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButton}
     * @return the new {@link com.googlecode.wicket.kendo.ui.widget.window.WindowButtonPanel}
     */
    protected WindowButtonPanel newButtonPanel(String id, List<WindowButton> buttons) {
        return new WindowButtonPanel(id, buttons, this.form) {

            private static final long serialVersionUID = 1L;

            @Override
            protected List<WindowButton> getButtons() {
                return KendoButtonWindow.this.getButtons();
            }

            @Override
            protected Form<?> getForm(WindowButton components) {
                return KendoButtonWindow.this.getPanelForm(components);
            }

            @Override
            protected void onError(AjaxRequestTarget target, WindowButton button) {
                KendoButtonWindow.this.onError(target, button);
            }

            @Override
            protected void onSubmit(AjaxRequestTarget target, WindowButton button) {

                KendoButtonWindow.this.onSubmit(target, button);
            }

            @Override
            protected void onAfterSubmit(AjaxRequestTarget target, WindowButton button) {
                KendoButtonWindow.this.onAfterSubmit(target, button);
            }


        };
    }

    private static Form<Void> newForm(String id) {
        return new Form<Void>(id) {

            private static final long serialVersionUID = 1L;

            @Override
            protected boolean wantSubmitOnParentFormSubmit() {
                return false;
            }


        };
    }

    @Override
    public void onClose(IPartialPageRequestHandler handler) {
        buttons = new HashMap<>();
        super.onClose(handler);
    }


    private Form<?> findFormComponent(Component container) {

        IModel<Form<?>> comp = new Model<>();
        Visits.visitChildren((MarkupContainer) container, (Component object, IVisit<Void> visit) -> {
            //System.out.println(object.getId());
            if (object.getParent().getClass().equals(this.getClass())) {
                visit.dontGoDeeper();
            }
            if (object instanceof Form) {
                comp.setObject((Form<?>) object);
            }

        });
        return comp.getObject();
    }


}
