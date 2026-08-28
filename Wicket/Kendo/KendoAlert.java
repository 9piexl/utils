package local.p9x.Ui.Wicket.Kendo;


import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import org.apache.wicket.ajax.AbstractDefaultAjaxBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.html.WebPage;

public   class KendoAlert implements  KendoComponent {
    static  String js="kendo.alert('%s').title('%s')";
    static  String callbackjs=".bind('hide',%s)";
// Wicket.Ajax.get({ u: '${callbackUrl}' + '${args}' });

    public static void  open(IPartialPageRequestHandler target, String message) {
        target.appendJavaScript(String.format(js,message,""));
    }
    public static void  open(IPartialPageRequestHandler target, String message, String title) {
        target.appendJavaScript(String.format(js,message,title));
    }

    public static void open(IPartialPageRequestHandler target, String message, String title, AjaxCallback callback) {
        AbstractDefaultAjaxBehavior ajaxEventBehavior;
        ((WebPage) target.getPage()).add(ajaxEventBehavior=new AbstractDefaultAjaxBehavior(){

            @Override
            protected void respond(AjaxRequestTarget target) {
                callback.accept(target);
            }
        });
        target.appendJavaScript(String.format((js+callbackjs),message,title,ajaxEventBehavior.getCallbackFunction()));
    }

}
