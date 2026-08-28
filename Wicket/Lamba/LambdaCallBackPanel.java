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

public class LambdaCallBackPanel<T>  extends GenericPanel<T> {
    AjaxCallback yesAction;

    AjaxCallback noAction;
    public LambdaCallBackPanel(String id) {
        super(id);
    }

    public LambdaCallBackPanel(String id, IModel<T> model) {
        this(id, model,y->{},N->{});
    }
    public LambdaCallBackPanel(String id, AjaxCallback yesAction) {
        //super(id);
      this(id, null,yesAction, n->{});
    }
    public LambdaCallBackPanel(String id, IModel<T> model, AjaxCallback yesAction, AjaxCallback noAction) {
        super(id,model);
        this.yesAction =yesAction;
        this.noAction =noAction;
    }
    public LambdaCallBackPanel(String id, IModel<T> model, AjaxCallback yesAction) {
        super(id,model);
        this.yesAction =yesAction;
        this.noAction =N->{};
    }
    

    public AjaxCallback getYesCallBack() {
        return yesAction!=null?yesAction:t->{};
    }
    public AjaxCallback getNoCallBack() {
        return noAction!=null?noAction:t->{};
    }

    public void setYesCallback(AjaxCallback action) {
        this.yesAction = action;
    }
    public void setNoCallback(AjaxCallback action) {
        this.noAction = action;
    }

    public void actionYes(IPartialPageRequestHandler target) {
        getYesCallBack().accept(target);
        onYesCallBack(target);
    }
    public void actionNo(IPartialPageRequestHandler target) {
        getNoCallBack().accept(target);
        onNoCallBack(target);
    }
    public void onYesCallBack(IPartialPageRequestHandler target) {

    }
    public void onNoCallBack(IPartialPageRequestHandler target) {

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
