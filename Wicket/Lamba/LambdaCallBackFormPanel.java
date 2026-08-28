package local.p9x.Ui.Wicket.Lamba;


import org.apache.wicket.model.IModel;

public class LambdaCallBackFormPanel<T>  extends LambdaCallBackPanel<T> {


    public LambdaCallBackFormPanel(String id) {
        super(id);
    }
    public LambdaCallBackFormPanel(String id, AjaxCallback yesAction) {

        this(id, null,yesAction, n->{});
    }
    public LambdaCallBackFormPanel(String id, IModel<T> model, AjaxCallback yesAction, AjaxCallback noAction) {
        super(id,model);
        this.yesAction =yesAction;
        this.noAction =noAction;
    }

    public String getFormId() {
        return "form";
    }



/*    public LambdaCallBackFormPanel(String id) {
        super(id);
    }*/
   /* AjaxCallback yesAction;

    AjaxCallback noAction;
    public LambdaCallBackFormPanel(String id) {
        super(id);
    }

    public LambdaCallBackFormPanel(String id, IModel<T> model) {
        this(id, model,y->{},N->{});
    }
    public LambdaCallBackFormPanel(String id, AjaxCallback yesAction) {
        //super(id);
      this(id, null,yesAction, n->{});
    }
    public LambdaCallBackFormPanel(String id, IModel<T> model, AjaxCallback yesAction, AjaxCallback noAction) {
        super(id,model);
        this.yesAction =yesAction;
        this.noAction =noAction;
    }
    public LambdaCallBackFormPanel(String id, IModel<T> model, AjaxCallback yesAction) {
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
    }
    public void actionNo(IPartialPageRequestHandler target) {
        getNoCallBack().accept(target);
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
        *//*if (container != null && container instanceof MarkupContainer) {
            Visits.visitChildren((MarkupContainer) container, (Component object, IVisit<Void> visit) -> {
                SValidationFeedbackHandler handler = get(object);
                if (handler != null) {
                    visit.dontGoDeeper();
                    comps.add(object);
                }
            });
        }*//*
        return comp.getObject();
    }
*/

}
