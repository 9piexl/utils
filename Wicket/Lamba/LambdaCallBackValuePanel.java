package local.p9x.Ui.Wicket.Lamba;



import local.p9x.Ui.Wicket.Kendo.KendoWindow.KendoWindow;
import org.apache.wicket.Component;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.html.panel.GenericPanel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.visit.IVisit;
import org.apache.wicket.util.visit.Visits;

import java.util.Optional;

public class LambdaCallBackValuePanel<T>  extends GenericPanel<T> {
    AjaxReturnCallBack<T>  yesAction;

    AjaxReturnCallBack<T> noAction;
    public LambdaCallBackValuePanel(String id) {
        super(id);
    }

    public LambdaCallBackValuePanel(String id, IModel<T> model) {
        this(id, model,
                (y,o)->{},(n,o)->{});
    }
    public LambdaCallBackValuePanel(String id, AjaxReturnCallBack<T> yesAction) {
        //super(id);
      this(id, null,yesAction, (n,o)->{});
    }
    public LambdaCallBackValuePanel(String id, IModel<T> model, AjaxReturnCallBack<T> yesAction, AjaxReturnCallBack<T> noAction) {
        super(id,model);
        this.yesAction =yesAction;
        this.noAction =noAction;
    }
    public LambdaCallBackValuePanel(String id, IModel<T> model, AjaxReturnCallBack<T> yesAction) {
        super(id,model);
        this.yesAction =yesAction;
        this.noAction =(n, o)->{};
    }
    

    public AjaxReturnCallBack<T> getYesCallBack() {
        return yesAction!=null?yesAction:(t,o)->{};
    }
    public AjaxReturnCallBack<T> getNoCallBack() {
        return noAction!=null?noAction:(t,o)->{};
    }

    public void setYesCallback(AjaxReturnCallBack<T> action) {
        this.yesAction = action;
    }
    public void setNoCallback(AjaxReturnCallBack<T> action) {
        this.noAction = action;
    }

    public void actionYes(IPartialPageRequestHandler target) {
        getYesCallBack().accept(target, getModelObject());
        onYesCallBack();
    }
    public void actionNo(IPartialPageRequestHandler target) {
        getNoCallBack().accept(target,getModelObject());
        onNoCallBack();
    }
    public void onYesCallBack() {

    }
    public void onNoCallBack() {

    }

    public void closeKendoWindow(AjaxRequestTarget ajaxRequestTarget){
        Optional.of(findComponentInstances(getPage(),"kendoWindow"))
                .ifPresent(x->((KendoWindow)x).close(ajaxRequestTarget));
    }

    private Component findComponentInstances(Component container, String componentId) {
         IModel<Component> comp = new Model<>();
        Visits.visitChildren((MarkupContainer) container, (Component object, IVisit<Void> visit) -> {
            // System.out.println(object.getId());
            if (object.getParent().getClass().equals(this.getClass())) {
                visit.dontGoDeeper();
            }
            if(object.getId().equals(componentId)){
                comp.setObject(object);
            }

        });
        /*if (container != null && container instanceof MarkupContainer) {
            Visits.visitChildren((MarkupContainer) container, (Component object, IVisit<Void> visit) -> {
                SValidationFeedbackHandler handler = get(object);
                if (handler != null) {
                    visit.dontGoDeeper();
                    comps.add(object);
                }
            });
        }*/
        return comp.getObject();
    }

}
