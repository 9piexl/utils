package local.p9x.Ui.Wicket.Kendo.KendoWindow;


import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import local.p9x.Ui.Wicket.FaFaIcon.FaFaIcon;
import local.p9x.Ui.Wicket.Lamba.LambdaMessageWindow;
import org.apache.commons.io.IOUtils;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AbstractDefaultAjaxBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.attributes.AjaxRequestAttributes;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.model.StringResourceModel;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class KendoConfirmWindow extends AbstractDefaultAjaxBehavior {

  /*  String msgTmpl = "kendo.confirm('%s').then(function () {%s}, function () {%s});";
    String titleTmpl = "$('.k-window-titlebar.k-dialog-titlebar.k-header>span.k-window-title.k-dialog-title').text('%s');";
    String title ="";*/

    String jsTmpl="";
    LambdaMessageWindow.ButtonClickAction yAction = t -> {
    };
    LambdaMessageWindow.ButtonClickAction nAction = t -> {
    };
    String id = "KendoConfirmWindow";
    Map<String,String> map= new HashMap<>();
    FaFaConfig icon;


    @Override
    public void onConfigure(Component component) {
        super.onConfigure(component);
        map.put("id",id);
    }

    public void onOpen(IPartialPageRequestHandler target, String title, String msg, LambdaMessageWindow.ButtonClickAction y, LambdaMessageWindow.ButtonClickAction n) {
        yAction=y;
        nAction=n;
        map.put("title",title);
        map.put("msg",msg.replace("\n","<br>"));
        map.put("yesTxt",  getLabel("okLabel"));
        map.put("noTxt",getLabel("cancelLabel"));
        map.put("yesCallBack",getJsScript(true));
        map.put("noCallBack",getJsScript(false));
        map.put("icon",icon==null?"":icon.toHtml());
        map.put("yesCss","yesCss");
        map.put("noCss","noCss"); //new kenod not support icon
        map.put("yesIcon",FaFaIcon.CHECK().soild().size(1).toHtml());
        map.put("noIcon",FaFaIcon.X().soild().size(1).toHtml());

        String runJs = stringReplace(jsTmpl,map);
        /*String runJs = String.format(jsTmpl,title,msg, getLabel("okLabel"),getLabel("cancelLabel"),
                getJsScript(true),getJsScript(false));*/
        target.appendJavaScript(runJs);
    }

    public void onOpen(IPartialPageRequestHandler target,String title,String msg, LambdaMessageWindow.ButtonClickAction yes) {
        onOpen(target,title,msg,yes,n->{});
    }
    public void onOpen(IPartialPageRequestHandler target,StringResourceModel title,StringResourceModel msg, LambdaMessageWindow.ButtonClickAction yes) {
        onOpen(target,title.getString(),msg.getString(),yes,n->{});
    }
    public void onOpen(IPartialPageRequestHandler target,String msg, LambdaMessageWindow.ButtonClickAction yes) {
        onOpen(target,"",msg ,yes,n->{});
    }


    @Override
    protected void respond(AjaxRequestTarget ajaxRequestTarget) {
        String paramValue = getComponent().getRequest().getRequestParameters().getParameterValue("callBackData").toString();

        switch (paramValue) {
            case "Y":
                yAction.takeAction(ajaxRequestTarget);
                restAction();
                break;
            case "N":
                nAction.takeAction(ajaxRequestTarget);
                restAction();
                break;
            default:
                break;
        }
        ajaxRequestTarget.appendJavaScript(" let kw=$('#"+id+"');kw.data('kendoDialog').close();");
    }

    @Override
    protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
        super.updateAjaxAttributes(attributes);
        attributes.getExtraParameters().put("callBackData", "%s");
    }


    @Override
    public void renderHead(Component component, IHeaderResponse response) {
        super.renderHead(component, response);

        try {
            InputStream in = KendoConfirmWindow.class.getResourceAsStream(KendoConfirmWindow.class.getSimpleName()+".js");
            assert in != null;
            jsTmpl = IOUtils.toString(in, StandardCharsets.UTF_8);
            in.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public FaFaConfig getIcon() {
        return icon;
    }

    public KendoConfirmWindow setIcon(FaFaConfig icon) {
        this.icon = icon;
        return  KendoConfirmWindow.this;
    }

    public String getJsScript(Boolean choose) {
        try{
            return String.format(KendoConfirmWindow.this.getCallbackScript().toString(), choose ? "Y" : "N");
        } catch(Exception e){
            return  KendoConfirmWindow.this.getCallbackScript().toString().replace("%s", choose ? "Y" : "N") ;
        }

    }

    String getLabel(String label) {
        return new StringResourceModel(label).getString();
    }

    private void restAction(){
        yAction = t -> {
        };
        nAction = t -> {
        };

    }

    public static String stringReplace(String query, Map<String, String> parameters) {
        if (parameters != null) {
            for (String parameter : parameters.keySet()) {
                String value = parameters.get(parameter);
                if (value == null)
                    value = "";
                query = query.replaceAll("(?i)\\$\\{" + parameter + "\\}", value);
            }
        }
        return query;
    }

}
