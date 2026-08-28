package local.p9x.Ui.Wicket.Kendo.KendoFloatingActionButton;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import local.p9x.Ui.Wicket.FaFaIcon.FaFaIcon;
import local.p9x.Ui.Wicket.Kendo.KendoComponent;
import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.util.ListModel;
import org.danekja.java.util.function.serializable.SerializableSupplier;
import org.wicketstuff.jquery.core.IJQueryWidget;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.KendoIcon;
import org.wicketstuff.kendo.ui.KendoUIBehavior;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class KendoFloatingActionButton extends WebMarkupContainer implements IJQueryWidget, KendoComponent {

    // AjaxEventBehavior ajaxEventBehavior;

    AjaxCallback clickCallback = null;
 //   FaFaConfig icon = FaFaIcon.PLUS();not work in new kenodo
    String  icon ;
    ListModel<KendoFloatingButton> listModel = new ListModel<>(new ArrayList<>());
    String label = "";
    String size = "small";
    SerializableSupplier<Boolean> visible = () -> true;
    public KendoFloatingActionButton(String id) {
        super(id);
    }

    public KendoFloatingActionButton(String id, IModel<?> model) {
        super(id, model);
    }

    @Override
    protected void onConfigure() {
        super.onConfigure();

        setOutputMarkupId(true);
        setOutputMarkupPlaceholderTag(true);
        this.add(IJQueryWidget.JQueryWidget.newWidgetBehavior(this));
        if (clickCallback != null) {
            add(new AjaxEventBehavior("click") {
                @Override
                protected void onEvent(AjaxRequestTarget target) {
                    clickCallback.accept(target);
                }
            });
        }

    }


    public KendoFloatingActionButton onClick(AjaxCallback clickCallback) {
        this.clickCallback = clickCallback;
        return this;
    }

    public KendoFloatingActionButton setIcon(String icon) {
        this.icon = icon;
        return this;
    }

    /**
     * @param jQueryBehavior
     */
    @Override
    public void onBeforeRender(JQueryBehavior jQueryBehavior) {

    }

    /**
     * @param jQueryBehavior
     */
    @Override
    public void onConfigure(JQueryBehavior jQueryBehavior) {
        setVisible(visible.get());
        jQueryBehavior.setOption("positionMode", Options.asString("fixed"));
        jQueryBehavior.setOption("align", Options.asString("bottom end"));
        Options alignOffset = new Options("y",50);
       // alignOffset.set("x",0);
        jQueryBehavior.setOption("alignOffset", alignOffset);
        if (!FaFaIcon.NONE().equals(icon)) {
            jQueryBehavior.setOption("icon", Options.asString(icon));
            jQueryBehavior.setOption("expand","(ev)=>{ ev.sender.element.parent().append('<div class=\"k-overlay\"/>'); ev.sender.icon('x');}");
            jQueryBehavior.setOption("collapse","(ev)=>{ev.sender.element.parent().children('.k-overlay').remove();ev.sender.icon('"+icon+"');}");
        }
        if (StringUtils.isNotEmpty(label)) {
            jQueryBehavior.setOption("text", Options.asString(label));
        }
        jQueryBehavior.setOption("size", Options.asString(size));
        jQueryBehavior.setOption("themeColor", Options.asString("info"));

        listModel.getObject().stream()
                .filter(KendoFloatingButton::getVisible)
                .forEach(s -> add(s.getAjaxEventBehavior()));
        try {
            jQueryBehavior.setOption("items", new ObjectMapper()
                    .writeValueAsString(listModel.getObject().stream()
                            .filter(KendoFloatingButton::getVisible)
                            .collect(Collectors.toList())));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @param s
     * @return
     */
    @Override
    public JQueryBehavior newWidgetBehavior(String s) {
        return new KendoUIBehavior(s, "kendoFloatingActionButton");
    }

    public KendoFloatingActionButton add(KendoFloatingButton s) {
        listModel.getObject().add(s);
        return this;
    }

    public KendoFloatingActionButton setLabel(String label) {
        this.label = label;
        return this;
    }

    public KendoFloatingActionButton setVisible(SerializableSupplier<Boolean> visible) {
        this.visible = visible;
        return this;
    }
    public KendoFloatingActionButton setSize(String size) {
        this.size = size;
        return this;
    }


}
