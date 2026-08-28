package local.p9x.Util;


import org.apache.wicket.Component;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.kendo.ui.KendoUIBehavior;

import static local.p9x.Util.ComponentType.*;


enum ComponentType {
    kendoMultiSelect,
    kendoDropDownList,
    kendoTextBox,
    kendoWindow,
    kendoCalendar,
    kendoComboBox
}

public class KendoUtil {


    public static void setVisible(IPartialPageRequestHandler target, Component dropaddComponent, Boolean visible) {

        if (visible) {
            target.appendJavaScript(getScript(dropaddComponent) + ".wrapper.show();");
        } else {
            target.appendJavaScript(getScript(dropaddComponent) + ".wrapper.hide();");
        }
    }

    public static void setOption(IPartialPageRequestHandler target, Component dropaddComponent, Options options) {
        target.appendJavaScript(getScript(dropaddComponent) + ".setOptions(" + options.toString() + ");");
    }

    public static void open(IPartialPageRequestHandler target, Component dropaddComponent) {
        target.appendJavaScript(getScript(dropaddComponent) + getMethod("open"));
    }

    public static void close(IPartialPageRequestHandler target, Component dropaddComponent) {
        target.appendJavaScript(getScript(dropaddComponent) + getMethod("close"));
    }

    public static void setEnable(IPartialPageRequestHandler target, Component dropaddComponent, Boolean enable) {
        target.appendJavaScript(getScript(dropaddComponent) + getMethod("enable", enable));
    }

    public static void reloadDataSource(IPartialPageRequestHandler target, Component dropaddComponent) {
        target.appendJavaScript(getScript(dropaddComponent) + ".dataSource.read();");
    }

    public static void refresh(IPartialPageRequestHandler target, Component dropaddComponent) {
        target.appendJavaScript(getScript(dropaddComponent) + getMethod("refresh"));
    }

    public static void select(IPartialPageRequestHandler target, Component dropaddComponent, int selectIndex) {
        target.appendJavaScript(getScript(dropaddComponent) + getMethod("select", selectIndex));
    }

    public static void trigger(IPartialPageRequestHandler target, Component dropaddComponent, String methodName) {
        target.appendJavaScript(getScript(dropaddComponent) + getMethod("trigger", "'" + methodName + "'"));
    }

    public static void destroy(IPartialPageRequestHandler target, Component dropaddComponent) {
        target.appendJavaScript(getScript(dropaddComponent) + getMethod("refresh"));
    }

    public static String getMethod(String methodName) {
        return "." + methodName + "();";
    }

    public static String getMethod(String methodName, Object value) {
        return "." + methodName + "(" + value + ");";
    }
@Deprecated
    public static String getScript(Component kendoComponent) {

        String kendoComponentName = "";

        if (kendoComponent.getClass().getSuperclass().getPackage().getName().contains("kendo")) {
            if (kendoComponent.getClass().getSuperclass().getPackage().getName().contains("dropdown")) {
                kendoComponentName = kendoDropDownList.name();
            } else if (kendoComponent.getClass().getSuperclass().getPackage().getName().contains("calendar")) {
                kendoComponentName = kendoCalendar.name();
            } else if (kendoComponent.getClass().getSuperclass().getPackage().getName().contains("textbox")) {
                kendoComponentName = kendoTextBox.name();
            } else if (kendoComponent.getClass().getSuperclass().getPackage().getName().contains("multiselect")) {
                kendoComponentName = kendoMultiSelect.name();
            } else if (kendoComponent.getClass().getSuperclass().getPackage().getName().contains("combobox")) {
                kendoComponentName = kendoComboBox.name();
            } else {
                return "";
            }
            return KendoUIBehavior
                    .widget("#" + kendoComponent.getMarkupId(), kendoComponentName);
        }
        return "";
    }

    public static String getBaseHtml(Component kendoComponent) {
        String rowHtml = kendoComponent.getMarkup().get(0).toString();
        rowHtml = rowHtml.replace("wicket:", "")
                .replace(kendoComponent.getId(), kendoComponent.getMarkupId())
                .replace(">", "/>");
        return rowHtml;
    }

    /**
     *
     * @param kendoComponent
     * @return Js
     * find the kendo component tag nad it's parent  html and replace it to pure html
     */
    public static String getReplaceScript(Component kendoComponent) {
//  //      String script = "$('label[for=%s]').remove();var t=$('#%s'); t.parent('span.k-widget,div.k-widget').length>0?t.parent('span.k-widget,div.k-widget').replaceWith('%s'):t.closest('span.k-widget,div.k-widget').replaceWith('%s');";
        //  String script = "$('label[for=%s]').remove();var t=$('#%s'); t.parent('span.k-widget,div.k-widget').replaceWith('%s')";
        String script = "var t=$('#%s'); t.parent().parent('span.k-widget,div.k-widget').length>0 ? t.closest('span.k-widget,div.k-widget').replaceWith('%s'):t.parent('span.k-widget,div.k-widget').replaceWith('%s')";

        //String script = "$('label[for=%s]').remove();$('#%s').closest('span.k-widget,div.k-widget').replaceWith('%s');";

        return ((String.format(script,
                kendoComponent.getMarkupId()
                , getBaseHtml(kendoComponent), getBaseHtml(kendoComponent))));
        //  return  "";
    }

    public static void updateKendoComponent(IPartialPageRequestHandler target, Component kendoComponent) {
        target.appendJavaScript(getReplaceScript(kendoComponent));
    }

}
