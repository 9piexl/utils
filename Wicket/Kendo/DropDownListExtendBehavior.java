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
package local.p9x.Ui.Wicket.Kendo;



import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.util.lang.Args;
import org.wicketstuff.jquery.core.JQueryEvent;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.jquery.core.ajax.IJQueryAjaxAware;
import org.wicketstuff.jquery.core.ajax.JQueryAjaxBehavior;
import org.wicketstuff.jquery.core.event.ISelectionChangedListener;
import org.wicketstuff.kendo.ui.KendoDataSource;
import org.wicketstuff.kendo.ui.KendoUIBehavior;
import org.wicketstuff.kendo.ui.ajax.OnChangeAjaxBehavior;

/**
 * Provides a {@value #METHOD} behavior
 *
 * @author Sebastien Briquet - sebfz1
 *
 */
public abstract class DropDownListExtendBehavior extends KendoUIBehavior implements IJQueryAjaxAware
{

	private static final long serialVersionUID = 1L;
	public static final String METHOD = "kendoDropDownList";
	private final ISelectionChangedListener listener;
	private JQueryAjaxBehavior onChangeAjaxBehavior;
	private KendoDataSource kendoDataSource;

	public DropDownListExtendBehavior(String selector, ISelectionChangedListener listener) {
		this(selector, "kendoDropDownList", listener);
	}

	public DropDownListExtendBehavior(String selector, String method, ISelectionChangedListener listener) {
		super(selector, method);
		this.onChangeAjaxBehavior = null;
		this.listener = (ISelectionChangedListener)Args.notNull(listener, "listener");
	}

	public void bind(Component component) {
		super.bind(component);
		if (this.listener.isSelectionChangedEventEnabled()) {
			this.onChangeAjaxBehavior = new OnChangeAjaxBehavior(this, new FormComponent[0]);
			component.add(new Behavior[]{this.onChangeAjaxBehavior});

			// data-source //
			this.kendoDataSource = new KendoDataSource(component){
				//  this.dataSource = new KendoDataSource.HierarchicalDataSource(component,"json"){
				@Override
				public Options build() {
					if(getServerFifter()){super.build().set("serverFiltering", true);}
					return super.build();//.set("serverFiltering", true);
				}
			};
			this.add(this.kendoDataSource);

		}

	}

	public void onConfigure(Component component) {
		if (this.onChangeAjaxBehavior != null) {
			this.setOption("change", this.onChangeAjaxBehavior.getCallbackFunction());
		}

		super.onConfigure(component);
	}

	public void onAjax(AjaxRequestTarget target, JQueryEvent event) {
		if (event instanceof OnChangeAjaxBehavior.ChangeEvent) {
			this.listener.onSelectionChanged(target);
		}

	}

	public Boolean getServerFifter() {
		return false;
	}
	public String getDataSourceToken() {
		return this.kendoDataSource != null ? this.kendoDataSource.getName() : null;
	}
/*	private static final long serialVersionUID = 1L;

	public static final String METHOD = "kendoDropDownList";

	private final ISelectionChangedListener listener;
//	private KendoDataSource dataSource;

	private JQueryAjaxBehavior onChangeAjaxBehavior = null;

	private Boolean serverFifter=false;

	public DropDownListExtendBehavior(String selector, ISelectionChangedListener listener)
	{
		super(selector, METHOD);

		this.listener = Args.notNull(listener, "listener");
	}

	// Methods //

	@Override
	public void bind(Component component)
	{
		super.bind(component);

		// data-source //
		this.dataSource = new KendoDataSource(component){
			//  this.dataSource = new KendoDataSource.HierarchicalDataSource(component,"json"){
			@Override
			public Options build() {
				if(getServerFifter()){super.build().set("serverFiltering", true);}
				return super.build();//.set("serverFiltering", true);
			}
		};
		this.add(this.dataSource);

		// events //
		if (this.listener.isSelectionChangedEventEnabled())
		{
			this.onChangeAjaxBehavior = new OnChangeAjaxBehavior(this);
			component.add(this.onChangeAjaxBehavior);
		}
	}

	// Properties //

	@Override
	public boolean isEnabled(Component component)
	{
		return component.isEnabledInHierarchy();
	}

	protected abstract CharSequence getDataSourceUrl();

	*//**
	 * Gets the datasource name
	 * 
	 * @return the datasource name
	 *//*
	public String getDataSourceName()
	{
		if (this.dataSource != null)
		{
			return this.dataSource.getName();
		}

		return null;
	}

	*//**
	 * Gets the datasource token
	 * 
	 * @return the datasource token
	 *//*
	public String getDataSourceToken()
	{
		if (this.dataSource != null)
		{
			return this.dataSource.getToken();
		}

		return null;
	}

	// Events //

	@Override
	public void onConfigure(Component component)
	{
		this.setOption("autoBind", true); // immutable

		// events //
		if (this.onChangeAjaxBehavior != null)
		{
			this.setOption("change", this.onChangeAjaxBehavior.getCallbackFunction());
		}

		// data-source //
		// TODO onConfigure (see MultiSelectBehavior)
		this.setOption("dataSource", this.getDataSourceName());

		if (this.isEnabled(component))
		{
			this.dataSource.setTransportReadUrl(this.getDataSourceUrl());
		}

		super.onConfigure(component);
	}

	@Override
	public void onAjax(AjaxRequestTarget target, JQueryEvent event)
	{
		if (event instanceof ChangeEvent)
		{
			this.listener.onSelectionChanged(target);
		}
	}*/



}
