/*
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
package local.p9x.Ui.Wicket.Kendo.KendoWindow;


import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.markup.repeater.RepeatingView;
import org.apache.wicket.model.IModel;
import org.wicketstuff.jquery.core.IJQueryWidget;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.KendoIcon;
import org.wicketstuff.kendo.ui.form.button.AjaxIndicatingButtonBehavior;
import org.wicketstuff.kendo.ui.form.button.ButtonBehavior;
import org.wicketstuff.kendo.ui.widget.window.Window;

import java.util.List;

/**
 * Provides a {@link Panel} of {@link WindowButton}{@code s} to be used in {@link Window}
 * 
 * @author Sebastien Briquet - sebfz1
 */
public abstract class WindowButtonPanel extends Panel
{
	private static final long serialVersionUID = 1L;
	RepeatingView view ;
	Form<?> form;
	public WindowButtonPanel(final String id, final List<WindowButton> button ,Form<?> form)
	{
		super(id);
		this.form=form;
		view= new RepeatingView("buttons");

		this.addOrReplace(view);
	}

	@Override
	protected void onConfigure() {
		super.onConfigure();

		view= new RepeatingView("buttons");

		for (WindowButton button : getButtons())
		{
			view.add(this.newAjaxButton(view.newChildId(), button));
		}
		this.addOrReplace(view);
    }

	@Override
	protected void onInitialize() {
		super.onInitialize();

	}

	protected abstract List<WindowButton> getButtons();

	// Properties /

	/**
	 * Gets the {@link Form} that should be submitted and validated
	 * 
	 * @return the {@link Form}
	 */
	protected abstract Form<?> getForm(WindowButton components);

	// Events //

	/**
	 * Triggered when the form is submitted, but the validation failed
	 * 
	 * @param target the {@link AjaxRequestTarget}
	 * @param button the {@link WindowButton}
	 */
	protected abstract void onError(AjaxRequestTarget target, WindowButton button);

	/**
	 * Triggered when the form is submitted, and the validation succeed
	 * 
	 * @param target the {@link AjaxRequestTarget}
	 * @param button the {@link WindowButton}
	 */
	protected abstract void onSubmit(AjaxRequestTarget target, WindowButton button);

	/**
	 * Triggered after the form is submitted, and the validation succeed
	 * 
	 * @param target the {@link AjaxRequestTarget}
	 * @param button the {@link WindowButton}
	 */
	protected abstract void onAfterSubmit(AjaxRequestTarget target, WindowButton button);

	// Factories //

	protected AjaxButton newAjaxButton(final String id, WindowButton button)
	{
		return new AjaxButton(id, form) {

			private static final long serialVersionUID = 1L;

			// Properties //

			@Override
			protected String getIcon()
			{
				return button.getIcon();
			}

			@Override
			public boolean isEnabled()
			{
				return button.isEnabled();
			}

			@Override
			public boolean isVisible()
			{
				return button.isVisible();
			}

			// Events //

			@Override
			protected void onInitialize()
			{
				super.onInitialize();

				this.add(new Label("text", button.getModel()).setRenderBodyOnly(true));
			}

			@Override
			protected void onConfigure()
			{
				super.onConfigure();
				this.setOutputMarkupId(true);
				this.setDefaultFormProcessing(button.getDefaultFormProcessing());
				if(StringUtils.isNotEmpty(button.getCssColor())){
					this.add(new AttributeAppender("class"," "+button.getCssColor()+ " "));
				}
            }

			@Override
			protected void onSubmit(AjaxRequestTarget target)
			{
				WindowButtonPanel.this.onSubmit(target, button);
			}

			@Override
			protected void onError(AjaxRequestTarget target)
			{
				WindowButtonPanel.this.onError(target, button);
			}

			@Override
			protected void onAfterSubmit(AjaxRequestTarget target)
			{
				WindowButtonPanel.this.onAfterSubmit(target, button);
			}

			// Factories //

			@Override
			public ButtonBehavior newWidgetBehavior(String selector)
			{
				if (button.isIndicating())
				{
					return new AjaxIndicatingButtonBehavior(selector) {

						private static final long serialVersionUID = 1L;

						@Override
						protected Options newOnClickOptions()
						{
							Options options = super.newOnClickOptions();
							options.set("enable", false); // disabled on click

							return options;
						}
					};
				}

				return super.newWidgetBehavior(selector);
			}

			@Override
			Form<?> getParentForm() {
//				if(button.getDefaultFormProcessing()){
//					return   WindowButtonPanel.this.getForm();
//				}
//				return this.form;
				return WindowButtonPanel.this.getForm(button);
			}


		};
	}

	public abstract class AjaxButton extends org.apache.wicket.ajax.markup.html.form.AjaxButton implements IJQueryWidget
	{
		private static final long serialVersionUID = 1L;


		public AjaxButton(String id)
		{
			super(id);
		}


		public AjaxButton(String id, Form<?> form)
		{
			super(id, form);
		}


		public AjaxButton(String id, IModel<String> model)
		{
			super(id, model);
		}


		public AjaxButton(String id, IModel<String> model, Form<?> form)
		{
			super(id, model, form);
		}

		// Properties //


		protected String getIcon()
		{
			return KendoIcon.NONE; // used in #onConfigure
		}

		// Events //

		@Override
		protected void onInitialize()
		{
			super.onInitialize();

			this.add(JQueryWidget.newWidgetBehavior(this)); // cannot be in ctor as the markupId may be set manually afterward
		}

		@Override
		public void onConfigure(JQueryBehavior behavior)
		{
			final String icon = this.getIcon();

			if (!KendoIcon.isNone(icon))
			{
                if(icon.contains("fa-")){
                    behavior.setOption("spriteCssClass", Options.asString(icon));
                }else{
                    behavior.setOption("icon", Options.asString(icon));
                }

			}
		}



		@Override
		public void onBeforeRender(JQueryBehavior behavior)
		{
			// noop
		}

		@Override
		protected void onError(AjaxRequestTarget target)
		{
			// noop
		}

		// IJQueryWidget //

		/*@Override
		public ButtonBehavior newWidgetBehavior(String selector)
		{
			return new ButtonBehavior(selector);
		}*/

		@Override
		public ButtonBehavior newWidgetBehavior(String selector) {
			return new AjaxIndicatingButtonBehavior(selector);
		}
		@Override
		public Form<?> getForm() {

			return getParentForm();
		}
		abstract Form<?> getParentForm();
	}
}
