package local.p9x.Ui.Wicket.Kendo;/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */



import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.wicketstuff.jquery.core.IJQueryWidget;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.JQueryEvent;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.jquery.core.event.ISelectionChangedListener;
import org.wicketstuff.jquery.core.event.SelectionChangedListenerWrapper;
import org.wicketstuff.jquery.core.renderer.IChoiceRenderer;
import org.wicketstuff.jquery.core.template.IJQueryTemplate;
import org.wicketstuff.kendo.ui.renderer.ChoiceRenderer;
import org.wicketstuff.kendo.ui.template.KendoTemplateBehavior;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides a Kendo UI DropDownList widget.<br>
 * It should be created on a HTML &lt;input /&gt; element
 * Enable Server filtering
 * @param <T> the type of the model object
 * @author Sebastien Briquet - sebfz1
 */
public class AjaxDropDownList<T> extends TextField<T> implements IJQueryWidget, ISelectionChangedListener, KendoComponent// NOSONAR
{
    private static final long serialVersionUID = 1L;

    /**
     * widget behavior
     */
    private DropDownListExtendBehavior widgetBehavior = null;

    /**
     * cache of current choices, needed to retrieve the user selected object
     */
    private final IModel<List<T>> choices;
    private ChoiceModelBehavior<T> choiceModelBehavior;

    /**
     * the data-source renderer
     */
    private final IChoiceRenderer<? super T> renderer;

    /**
     * the template
     */

    private final IJQueryTemplate template;
    private KendoTemplateBehavior templateBehavior = null;

    /**
     * inner list width. 0 means that it will not be handled
     */
    private int width = 0;


    /**
     * Constructor
     *
     * @param id      the markup id
     * @param choices the list of choices
     */
    public AjaxDropDownList(String id, List<T> choices) {
        this(id, Model.ofList(choices), new ChoiceRenderer<T>());
    }

    /**
     * Constructor
     *
     * @param id       the markup id
     * @param choices  the list of choices
     * @param renderer the renderer to be used, so the renderer item text and its values can be dissociated
     */
    public AjaxDropDownList(String id, List<T> choices, IChoiceRenderer<? super T> renderer) {
        this(id, Model.ofList(choices), renderer);
    }

    /**
     * Constructor
     *
     * @param id      the markup id
     * @param choices the list model of choices
     */
    public AjaxDropDownList(String id, IModel<List<T>> choices) {
        this(id, choices, new ChoiceRenderer<T>());
    }

    /**
     * Constructor
     *
     * @param id       the markup id
     * @param choices  the list model of choices
     * @param renderer the renderer to be used, so the renderer item text and its values can be dissociated
     */
    public AjaxDropDownList(String id, IModel<List<T>> choices, IChoiceRenderer<? super T> renderer) {
        super(id);

        this.choices = choices;
        this.renderer = renderer;
        this.template = this.newTemplate();
    }

    /**
     * Constructor
     *
     * @param id      the markup id
     * @param model   the {@link IModel}
     * @param choices the list of choices
     */
    public AjaxDropDownList(String id, IModel<T> model, List<T> choices) {
        this(id, model, Model.ofList(choices), new ChoiceRenderer<T>());
    }

    /**
     * Constructor
     *
     * @param id       the markup id
     * @param model    the {@link IModel}
     * @param choices  the list model of choices
     * @param renderer the renderer to be used, so the renderer item text and its values can be dissociated
     */
    public AjaxDropDownList(String id, IModel<T> model, List<T> choices, IChoiceRenderer<? super T> renderer) {
        this(id, model, Model.ofList(choices), renderer);
    }

    /**
     * Constructor
     *
     * @param id      the markup id
     * @param model   the {@link IModel}
     * @param choices the list model of choices
     */
    public AjaxDropDownList(String id, IModel<T> model, IModel<List<T>> choices) {
        this(id, model, choices, new ChoiceRenderer<T>());
    }

    /**
     * Constructor
     *
     * @param id       the markup id
     * @param model    the {@link IModel}
     * @param choices  the list model of choices
     * @param renderer the renderer to be used, so the renderer item text and its values can be dissociated
     */
    public AjaxDropDownList(String id, IModel<T> model, IModel<List<T>> choices, IChoiceRenderer<? super T> renderer) {
        super(id, model);

        this.choices = choices;
        this.renderer = renderer;
        this.template = this.newTemplate(); // TODO: move to onInitialize (check the other classes)
    }

    // Properties //

    @Override
    protected final String getModelValue() {
        return this.renderer.getValue(this.getModelObject()); // renderer cannot be null.
    }

    /**
     * Gets the {@link ChoiceModelBehavior} callback url
     *
     * @return the {@code ChoiceModelBehavior} callback url
     */
    protected CharSequence getCallbackUrl() {
        return this.choiceModelBehavior.getCallbackUrl();
    }

    /**
     * Gets the template script token/id
     *
     * @return the template script token/id
     */
    public String getTemplateToken() {
        if (this.templateBehavior != null) {
            return this.templateBehavior.getToken();
        }

        return null;
    }

    /**
     * Gets the template script token/id
     *
     * @return the template script token/id
     */
    public String getDataSourceToken() {
        if (this.widgetBehavior != null) {
            return this.widgetBehavior.getDataSourceToken();
        }

        return null;
    }

    /**
     * Gets the (inner) list width.
     *
     * @return the list width
     */
    public int getListWidth() {
        return this.width;
    }

    /**
     * Sets the (inner) list width.
     *
     * @param width the list width
     * @return this, for chaining
     */
    public AjaxDropDownList<?> setListWidth(int width) {
        this.width = width;

        return this;
    }

    // Methods //

    @Override
    public void convertInput() {
        String input = this.getInput();

        for (T choice : this.choices.getObject()) {
            if (this.renderer.getValue(choice).equals(input)) {
                this.setConvertedInput(choice);
                break;
            }
        }
    }

    // Events //

    @Override
    protected void onInitialize() {
        super.onInitialize();

        this.choiceModelBehavior = this.newChoiceModelBehavior();
        this.add(this.choiceModelBehavior);

        this.widgetBehavior = (DropDownListExtendBehavior) JQueryWidget.newWidgetBehavior(this);
        this.add(this.widgetBehavior);

        this.add(JQueryWidget.newWidgetBehavior(this));

        if (this.template != null) {
            this.templateBehavior = new KendoTemplateBehavior(this.template);
            this.add(this.templateBehavior);
        }
    }

    @Override
    public void onConfigure(JQueryBehavior behavior) {
        behavior.setOption("dataTextField", Options.asString(this.renderer.getTextField()));
        behavior.setOption("dataValueField", Options.asString(this.renderer.getValueField()));
        behavior.setOption("filter", Options.asString("contains")); //default
        // set template (if any) //
        if (this.templateBehavior != null) {
            behavior.setOption("template", String.format("jQuery('#%s').html()", this.getTemplateToken()));
            // TODO replace with kendo.template(jQuery('#%s').html()) - everywhere
        }

        // set list-width //
        if (this.getListWidth() > 0) {
            behavior.setOption("open", String.format("function(e) { e.sender.list.width(%d); }", this.getListWidth()));
        }
    }

    @Override
    public void onBeforeRender(JQueryBehavior behavior) {
        // noop
    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);
        if(!isEnabled()){//show value text when disabled
            tag.put("value",renderer.getText(AjaxDropDownList.this.getModelObject()));
        }
    }
    // IJQueryWidget //

    @Override
    public JQueryBehavior newWidgetBehavior(String selector) {
        return new DropDownListExtendBehavior(selector,  newSelectionChangedListenerWrapper()) {
            @Override
            public void onAjax(AjaxRequestTarget ajaxRequestTarget, JQueryEvent jQueryEvent) {

            } // NOSONAR

            private static final long serialVersionUID = 1L;

            @Override
            public Boolean getServerFifter() {
                return AjaxDropDownList.this.getServerFifter();
            }


            protected CharSequence getDataSourceUrl() {
                return AjaxDropDownList.this.getCallbackUrl();
            }
        };
    }

    public Boolean getServerFifter() {
        return false;
    }
    public Boolean defaultShowAll() {
        return true;
    }


    // Factories //

    /**
     * Gets a new {@link IJQueryTemplate} to customize the rendering<br>
     * The properties used in the template text (ie: ${data.name}) should be of the prefixed by "data." and should be identified in the list returned by {@link IJQueryTemplate#getTextProperties()} (without "data.")
     *
     * @return null by default
     */
    protected IJQueryTemplate newTemplate() {
        return null;
    }

    /**
     * Gets a new {@link ChoiceModelBehavior}
     *
     * @return a new {@code ChoiceModelBehavior}
     */
    protected ChoiceModelBehavior<T> newChoiceModelBehavior() {
        return new ChoiceModelBehavior<T>(this.renderer, this.template) {

            private static final long serialVersionUID = 1L;

            @Override
            public List<T> getChoices() {
                return this.getChoices();
            }

            @Override
            public  List<T> getChoices(String parameters) {
                if(StringUtils.isNotEmpty(parameters)){
                    return getFifterChoice(parameters);
                }else{
                    if(BooleanUtils.isFalse(getServerFifter())||BooleanUtils.isTrue(defaultShowAll())){
                        return  getChoice();
                    }
                }
                return new ArrayList<>();
               //return this.getChoices();
            }
        };
    }

    protected final ISelectionChangedListener newSelectionChangedListenerWrapper()
    {
        return new SelectionChangedListenerWrapper(this) {

            private static final long serialVersionUID = 1L;

            @Override
            public void onSelectionChanged(AjaxRequestTarget target)
            {
               AjaxDropDownList.this.onSelectionChanged(); // updates the model
               AjaxDropDownList.this.onSelectionChanged(target);
            }
        };
    }
    public final void onSelectionChanged()
    {
        this.convertInput();
        this.updateModel();
    }

    /**
     * @return
     */
    @Override
    public boolean isSelectionChangedEventEnabled() {
        return true;
    }

    @Override
    public void onSelectionChanged(AjaxRequestTarget target)
    {
        // noop
    }



    public List<T> getFifterChoice(String  keyword){
            return AjaxDropDownList.this.choices.getObject();
    }


    public List<T> getChoice(){
        return AjaxDropDownList.this.choices.getObject();
    }

    public ChoiceRenderer getChoiceRenderer(){
      return   new ChoiceRenderer<T>();
    }


}
