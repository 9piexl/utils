package local.p9x.Ui.Wicket.Kendo.KendoWindow;



import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.extensions.ajax.markup.html.AjaxLazyLoadPanel;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.widget.window.AbstractWindow;


import java.io.Serializable;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class KendoWindow<T> extends AbstractWindow<T> {

    @FunctionalInterface
    public interface CloseActionEvent extends Serializable {
        /**
         * A description of the `onClosing` function.
         *
         * @param target The `IPartialPageRequestHandler` object.
         */
        void onClosing(IPartialPageRequestHandler target);
    }

    @FunctionalInterface
    public interface OpenActionEvent extends Serializable {
        void onOpening(IPartialPageRequestHandler target);
    }

    private CloseActionEvent actionEvent;
    private OpenActionEvent openActionEvent;
    private static final long serialVersionUID = 1L;
    private static final String CONTENT_ID = "content";
    private int defaultWidth = 60;
    private int defaultHeight = 60;
    private boolean closable = true;
    private boolean maxable = true;
    private boolean minable = false;
    private boolean resizable = true;
    private boolean openMaxSize = false;
    private boolean animation = true;
    private String iconClass = "";
    private Integer zIndex = 0;

    private final String loadingIcon = " fas fa-circle-notch  fa-3x fa-spin ";

    public KendoWindow(String id, String string) {
        super(id, string);
        addOrReplace(getContent().setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true));
    }

    public KendoWindow<T> setContent(final Component component) {
        component.setOutputMarkupPlaceholderTag(true);
        component.setOutputMarkupId(true);
        component.setVisible(true);
        addOrReplace(component);

        return this;
    }

    public KendoWindow<T> setLazyLoadContent(final Component component) {
        // component.setOutputMarkupPlaceholderTag(true).setOutputMarkupId(true).setVisible(true);
        component.add(new AttributeAppender("class", "contentMax"));
        component.setVisible(true);
        AjaxLazyLoadPanel ajaxLazyLoadPanel = new AjaxLazyLoadPanel(component.getId()) {
            @Override
            public Component getLazyLoadComponent(String s) {
                return component;
            }

//            @Override
//            public Duration getUpdateInterval() {
////                return Duration.seconds(0);
//                return Duration.ofSeconds(1L);
//            }

            @Override
            public Component getLoadingComponent(String markupId) {
                //return super.getLoadingComponent(markupId);
                return new Label(markupId)
                        .add(new AttributeAppender("class", getLoadingIcon()))
                        .add(new AttributeAppender("alt", "Loading..."));
            }

            @Override
            protected void onComponentTag(ComponentTag tag) {
                super.onComponentTag(tag);
                tag.put("class", "contentMax");
            }
        };
        addOrReplace(ajaxLazyLoadPanel.setOutputMarkupPlaceholderTag(true).setOutputMarkupId(true));
        return this;
    }

    @Override
    protected void onConfigure() {
        super.onConfigure();
        addOrReplace(getContent());
    }

    @Override
    public void onConfigure(JQueryBehavior behavior) {
        super.onConfigure(behavior);
        behavior.setOption("width", "'" + defaultWidth + "+vw'");
        behavior.setOption("height", "'" + defaultHeight + "+vh'");
        behavior.setOption("actions", Options.asString(getActionButton()));
    }

    public String getContentId() {
        return CONTENT_ID;
    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);
        tag.put("style", "overflow:hidden;");
    }

    protected final Component getContent() {
        if (get(getContentId()) == null) {
            return new WebMarkupContainer(getContentId()).setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true)
                    .setVisible(true);
        }
        return get(getContentId()).setOutputMarkupId(true);
    }

    public void closeAll(AjaxRequestTarget target) {
        target.appendJavaScript("$('.k-window-content').each(function(){ $(this).data('kendoWindow').close();});");
    }

    public void closeAll(IPartialPageRequestHandler target) {
        target.appendJavaScript("$('.k-window-content').each(function(){ $(this).data('kendoWindow').close();});");
    }

    /**
     * @deprecated Please  replace by {@link #setWidth(int vw)} ()}
     */
    @Deprecated
    public KendoWindow<T> setWidth(AjaxRequestTarget target, String width) {
        target.appendJavaScript("$('#" + getMarkupId() + "').data('kendoWindow').wrapper.width('" + width + "');");
        //	sizeChange=false;
        return this;
    }

    /**
     * @deprecated Please  replace by {@link #setWidth(int vw)} ()}
     */
  /*  @Deprecated
    public KendoWindow<T> setWidth(IPartialPageRequestHandler target, String width) {
        target.appendJavaScript("$('#" + getMarkupId() + "').data('kendoWindow').wrapper.width('" + width + "');");
        return this;
    }*/


/*
    public KendoWindow<T> setSize(IPartialPageRequestHandler target, String height, String width) {
        target.appendJavaScript(String.format("$('#%s').data('kendoWindow').wrapper.css({width: '%s',height: '%s'});"
                , getMarkupId(), width, height));
        return this;
    }*/
    public KendoWindow<T> setCloseAction(CloseActionEvent closeAction) {
        this.actionEvent = closeAction;
        return this;
    }


    public KendoWindow<T> setOpenAction(OpenActionEvent openAction) {
        this.openActionEvent = openAction;
        return this;
    }

    public KendoWindow<T> setWindowSize(Integer vh, Integer vw) {
        defaultHeight = vh;
        defaultWidth = vw;
        return this;
    }

    @Override
    protected void onOpen(IPartialPageRequestHandler handler) {
        //super.onOpen(handler);
	/*	handler.add(getContent());
		setTitle(handler, getTitle());
		handler.appendJavaScript(String.format("$('#%s').data('kendoWindow').center();",getMarkupId()));*/

//		if(sizeChange){
//			setWidth(handler,defaultWidth);
//		}
        Optional.ofNullable(this.openActionEvent).ifPresent(x -> x.onOpening(handler));
        Options options = new Options();
        options.set("resizable", isResizable());
        options.set("actions", Options.asString(getActionButton()));
        // options.set("animation",getAnimationOptions(animation));

        if (StringUtils.isNotBlank(getTitle())) {
            options.set("title", Options.asString(getTitle()));
        }
        String resultJs = String.format("$('#%s').data('kendoWindow').setOptions(%s);",
                this.getMarkupId(), options);
        resultJs += getWindowsSizeJs(this.getMarkupId());
        if (openMaxSize) {
            resultJs += String.format("$('#%s').data('kendoWindow').maximize();",
                    this.getMarkupId());
        }
        if (StringUtils.isNotBlank(iconClass)) {
            resultJs += String.format("$('.k-window-title').prepend('<i class=\"%s\"></i>&nbsp;');",
                    iconClass);
        }
        if (zIndex > 0) {
            resultJs += String.format("$('.k-window').css('z-index', %s);",
                    zIndex);
        }
        handler.add(getContent());
        handler.appendJavaScript(resultJs);
        closable = maxable = minable = resizable = true;
        defaultHeight = defaultWidth = 60;
        openMaxSize = false;
        iconClass = "";
        setTitle("");
        animation = true;

       /* if (StringUtils.isNotBlank(getTitle())) {
            options.set("title", Options.asString(getTitle()));
        }
        String resultJs = String.format("$('#%s').data('kendoWindow').center().setOptions(%s);",
                this.getMarkupId(), options);
        resultJs += getWindowsSizeJs(this.getMarkupId());
        handler.add(getContent());
        //   setTitle(handler, getTitle());
        handler.appendJavaScript(resultJs);
        closable = maxable = minable = resizable = true;
        defaultHeight = defaultWidth = 60;
        setTitle("");*/
    }


    @Override
    public void onClose(IPartialPageRequestHandler handler) {
        super.onClose(handler);
        /*        handler.add(get(getContentId()).setVisible(false));*/

        Optional.ofNullable(this.actionEvent).ifPresent(x -> x.onClosing(handler));
        //setContent(new WebMarkupContainer(getContentId()).setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true));

        handler.add(getContent().setVisible(false));
        this.actionEvent = x -> {
        };
        this.openActionEvent = x -> {
        };

    }

    @Override
    public void onAction(AjaxRequestTarget target, String action) {
        target.appendJavaScript(String.format("$('#%s').data('kendoWindow').center().toFront();", getMarkupId()));
    }

    public KendoWindow<T> setTitleText(String title) {
        // setTitle(title);
        this.getTitleModel().setObject(title);
        return this;
    }

    // Properties //
    @Override
    public boolean isCloseEventEnabled() {
        return true;
    }


    @Override
    public boolean isActionEventEnabled() {
        return true;
    }

    public boolean isClosable() {
        return closable;
    }


    public KendoWindow<T> setClosable(boolean closable) {
        this.closable = closable;
        return this;
    }

    @Override
    public boolean isResizable() {
        return resizable;
    }

    public KendoWindow<T> setResizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    public boolean isMaxable() {
        return maxable;
    }

    public KendoWindow<T> setMaxable(boolean maxable) {
        this.maxable = maxable;
        return this;
    }

    public KendoWindow<T> setTitleButtonStatus(boolean minable, boolean maxable, boolean closable) {
        setClosable(closable);
        setMinable(minable);
        setMaxable(maxable);
        return this;
    }
    public KendoWindow<T> setTitleButtonStatus(boolean allStatus) {
        setClosable(allStatus);
        setMinable(allStatus);
        setMaxable(allStatus);
        return this;
    }

    public boolean isMinable() {
        return minable;
    }



    public KendoWindow<T> setMinable(boolean minable) {
        this.minable = minable;
        return KendoWindow.this;
    }

    public int getWidth() {
        return defaultWidth;
    }

    public void setWidth(int defaultWidth) {
        this.defaultWidth = defaultWidth;
    }

    public int getHeight() {
        return defaultHeight;
    }

    public void setHeight(int defaultHeight) {
        this.defaultHeight = defaultHeight;
    }

    public KendoWindow<T> setMaxSize(boolean isMaxWindow) {
        openMaxSize = isMaxWindow;
        return KendoWindow.this;
    }

    public KendoWindow<T> setIcon(String icon) {
        iconClass = icon;
        return KendoWindow.this;
    }

    public KendoWindow<T> setIcon(FaFaConfig icon) {
        return setIcon(icon.toString());
    }

    /*public KendoWindow<T> setIcon(FaFaIcon icon) {
        return setIcon(icon.config().toString());
    }*/

    public KendoWindow setzIndex(Integer zIndex) {
        this.zIndex = zIndex;
        return KendoWindow.this;
    }

    private List<String> getActionButton() {
        List<String> args = new ArrayList<>();
        if (isMinable()) {
            args.add("Minimize");
        }
        if (isMaxable()) {
            args.add("Maximize");
        }
        if (isClosable()) {
            args.add("Close");
        }
        return args;
    }

    /*    private void addSaveButton(){
            args.add("Save");
             myWindow.data("kendoWindow").wrapper
                            .find(".k-i-custom").parent().click(function (e) {
                                alert("Custom action button clicked");
                                e.preventDefault();
                            });
        }*/
    private String getWindowsSizeJs(String id) {
        if (defaultWidth == 60 && defaultHeight == 60) {
            return "";
        } else {
            Options options = new Options();
            if (defaultWidth != 60) {
                if (defaultWidth == 0) {
                    options.set("width", Options.asString("auto"));
                } else {
                    options.set("width", Options.asString(defaultWidth + "vw"));
                }

            }
            if (defaultHeight != 60) {
                if (defaultHeight == 0) {
                    options.set("height", Options.asString("auto"));
                } else {
                    options.set("height", Options.asString(defaultHeight + "vh"));
                }
            }
           // options.set("position",Options.asString((100-defaultHeight)/ 2+ "vh"));
           // options.set("top",0);
            return String.format("$('#%s').data('kendoWindow').wrapper.css(%s);", id, options);
        }
    }

    public String getLoadingIcon() {
        return loadingIcon;
    }

    public boolean isAnimation() {
        return animation;
    }

    public IModel<?> getContentModel() {
        return getContent().getDefaultModel();
    }

    public KendoWindow<T> setAnimation(boolean animation) {
        this.animation = animation;
        return KendoWindow.this;
    }

    public Options getAnimationOptions(boolean animation) {
        Options options = new Options();
        if (animation) {
            Options cfg = new Options();
            cfg.set("open", new Options("duration", 1000).set("effects", Options.asString("fade:out")));
            cfg.set("close", new Options("duration", 1000).set("effects", Options.asString("fade:out")));
            options.set("animation", cfg);
        } else {
            options.set("animation", animation);
        }
        return options;
    }
/*  private String getWindowsSizeJs(String id) {
        if (defaultWidth == 60 && defaultHeight == 60) {
            return "";
        } else {
            Options options = new Options();
            if (defaultWidth != 60) {
                options.set("width", Options.asString(defaultWidth + "vw"));
            }
            if (defaultHeight != 60) {
                options.set("height", Options.asString(defaultHeight + "vh"));
            }
            return String.format("$('#%s').data('kendoWindow').wrapper.css(%s);", id, options);
        }
    }*/
}
