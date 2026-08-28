package local.p9x.Ui.Wicket.Lamba.AsynchronousPanel;



import local.p9x.Ui.Wicket.FaFaIcon.FaFaIcon;
import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import local.p9x.Ui.Wicket.Lamba.AjaxReturnCallBack;
import local.p9x.Ui.Wicket.Lamba.LambdaCallBackPanel;
import local.p9x.Util.GCSSystemUtil;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AbstractAjaxTimerBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.EmptyPanel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.StringResourceModel;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.concurrent.*;
import java.time.Duration;

public  class AsynchronousUpdatePanel<T> extends LambdaCallBackPanel<T> {
    // TODO: allow configuration of loading resource using preconfigured or parameters
    protected static final String STATUS_COMPONENT_ID = "status";
//    protected static final int DEFAULT_TIMER_DURATION_SECS = 2;
    protected static final long DEFAULT_TIMER_DURATION_SECS = 2L;
    protected static final ExecutorService executor = Executors.newFixedThreadPool(10);
    protected transient Future<T> future;
    protected Callable<T> callable;
    protected AjaxCallback callBackSuccessAction;
    protected AjaxReturnCallBack<String> callBackErrorAction;
    /**
     * Construct panel with default timer interval of every 2 seconds
     *
     * @param id The panel ID
   //  * @param callableParameterModel The model used to pass parameters to the callable
     */
    public AsynchronousUpdatePanel(String id){
        this(id,()-> null,t->{}, Duration.ofSeconds(DEFAULT_TIMER_DURATION_SECS));
    }
    public AsynchronousUpdatePanel(String id,Callable<T> callable){
        this(id,callable,t->{},  Duration.ofSeconds(DEFAULT_TIMER_DURATION_SECS));
    }
    public AsynchronousUpdatePanel(String id,Callable<T> callable,  AjaxCallback action){
        this(id,callable, action, Duration.ofSeconds(DEFAULT_TIMER_DURATION_SECS));
    }
    public AsynchronousUpdatePanel(String id,Callable<T> callable,  AjaxCallback actionSuccess , AjaxCallback actionError){
        this(id,callable, actionSuccess, Duration.ofSeconds(DEFAULT_TIMER_DURATION_SECS));
    }

    /**
     * Construct panel
     *
     * @param id The panel ID
  //   * @param callableParameterModel The model used to pass parameters to the callable
     * @param durationSecs The duration in seconds between each check of the future task and potential component update
     */
    public AsynchronousUpdatePanel(String id,Callable<T>  callable,AjaxCallback action, Duration durationSecs){
       this(id,callable, action,(t,v)->{}, durationSecs);
    }
    public AsynchronousUpdatePanel(String id,Callable<T>  callable,AjaxCallback successAction,AjaxReturnCallBack errorAction) {
        this(id,callable, successAction,errorAction,  Duration.ofSeconds(1));
    }

    public AsynchronousUpdatePanel(String id,Callable<T>  callable,AjaxCallback successAction,AjaxReturnCallBack errorAction, Duration durationSecs) {
        super(id);
        AsynchronousUpdatePanel.this.setDefaultModel((Model)null);
        //  future = executor.submit(createCallable(callableParameterModel));
        // final Callable<T> callable = createCallable();
        this.callBackSuccessAction = successAction;
        this.callBackErrorAction = errorAction;
        future = executor.submit(callable);
        FutureUpdateBehavior<T> behaviour = new FutureUpdateBehavior<T>(durationSecs, future){
            @Override
            protected void onPostSuccess(AjaxRequestTarget target) {
                AsynchronousUpdatePanel.this.replace(new EmptyPanel(STATUS_COMPONENT_ID));
                target.add(AsynchronousUpdatePanel.this);
                callBackSuccessAction.accept(target);
                System.out.println("success");
            }

            @Override
            protected void onUpdateError(AjaxRequestTarget target, Exception e) {
                String message = "Error occurred while fetching data: "+e.getMessage();
                Label errorLabel = new Label(STATUS_COMPONENT_ID, message);

                AsynchronousUpdatePanel.this.replace(errorLabel);
                errorAction.accept(target,e);
                target.add(AsynchronousUpdatePanel.this);

            }

            @Override
            protected void onTimer(AjaxRequestTarget target) {
                super.onTimer(target);
            /*    AsynchronousUpdatePanel.this.replace( new Label(STATUS_COMPONENT_ID, new Date()));
                target.add(AsynchronousUpdatePanel.this);*/
            }
        };
        add(behaviour);
        add(getLoadingComponent(STATUS_COMPONENT_ID));
    }
    /**
     * Create a callable that encapsulates the actual fetching of the data needed
     * by the panel for rendering.
     *
    // * @param callableParameterModel Model providing access to parameters needed by the callable
     * @return A callable instance that encapsulates the logic needed to obtain the panel data
     */
    public  Callable<T>  createCallable(){
        return ()->null;
    };

    // Alternative with an overlay: http://javathoughts.capesugarbird.com/2008/03/ajax-button-with-overlay-div-and-wait.html
    public Component getLoadingComponent(final String markupId){
        String tmpl=String.format("%s%s", FaFaIcon.SPINNER().spin().toHtml(),new StringResourceModel("loading").getObject());
//        <i class='fas fa-spinner fa-spin'></i>
        return new Label(markupId, tmpl)
                .setEscapeModelStrings(false);
    }
    @SuppressWarnings("unchecked")
    public T getModelObject() {
        return (T) getDefaultModelObject();
    }

    @SuppressWarnings("unchecked")
    public IModel<T> getModel() {
        return (IModel<T>) getDefaultModel();
    }

    protected  String getHtml(){
        return "<div wicket:id='status'></div>"  ;
    };

    public void setCallBackSuccessAction(AjaxCallback successAction){
        this.callBackSuccessAction=successAction;
    }
    public void setCallBackErrorAction(AjaxReturnCallBack errorAction){
        this.callBackErrorAction=errorAction;
    }

}

 abstract class FutureUpdateBehavior<T> extends AbstractAjaxTimerBehavior {
    private final Logger logger = LoggerFactory.getLogger(FutureUpdateBehavior.class);
    private transient Future<T> future;

    public FutureUpdateBehavior(Duration updateInterval, Future<T> future) {
        super(updateInterval);
        this.future = future;
    }

    protected abstract void onPostSuccess(AjaxRequestTarget target);

    protected abstract void onUpdateError(AjaxRequestTarget target, Exception e);

    protected void onTimer(final AjaxRequestTarget target){
        try{
            if(future.isDone()){
                try{
                    T data = future.get();
                    //getComponent().setDefaultModelObject(data);
                    getComponent().setDefaultModel(()->data);
                    // stop();t
                    onPostSuccess(target);
                }
                catch(InterruptedException | ExecutionException e){
                    // stop();
                    String message = "Error occurred while fetching data: "+e.getMessage();
                    logger.error(message, e);
                    onUpdateError(target, e);
                }
                this.stop(target);
            }
        }catch (NullPointerException e){
            GCSSystemUtil.writeLog(e);
        }

    }


}