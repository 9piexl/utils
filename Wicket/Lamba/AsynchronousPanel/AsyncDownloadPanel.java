package local.p9x.Ui.Wicket.Lamba.AsynchronousPanel;


import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import local.p9x.Ui.Wicket.Lamba.AjaxReturnCallBack;
import local.p9x.Ui.Wicket.Lamba.LambaAjaxDownloadBehavior;
import org.apache.wicket.request.resource.ResourceStreamResource;

import java.util.concurrent.Callable;


public class AsyncDownloadPanel<T> extends AsynchronousUpdatePanel<T> {


    // LambaAjaxDownloadBehavior ajaxDownloadBehavior;
    AjaxCallback onBeforeDownload = t -> {
    };


    public AsyncDownloadPanel(String id) {
        super(id);
    }

    public AsyncDownloadPanel(String id, Callable<T> callable, LambaAjaxDownloadBehavior ajaxDownloadBehavior, String fileName, AjaxCallback successAction, AjaxReturnCallBack errorAction) {
        super(id, callable, t -> {
        }, errorAction);
        /*LambaAjaxDownloadBehavior ajaxDownloadBehavior;
        window.getPage().add( ajaxDownloadBehavior = new LambaAjaxDownloadBehavior(() -> null) {
            @Override
            protected void onDownloadCompleted(AjaxRequestTarget target) {super.onDownloadCompleted(target);}

            @Override
            protected void onBeforeDownload(IPartialPageRequestHandler handler) {
                super.onBeforeDownload(handler);

        });*/

        AsyncDownloadPanel.this.setCallBackSuccessAction(t -> {
            try {
                ajaxDownloadBehavior.setLambaResource(() -> {
                    ResourceStreamResource fileResource =
                            (ResourceStreamResource) AsyncDownloadPanel.this.getModelObject();
                    return fileResource.setFileName(fileName);
                });
                ajaxDownloadBehavior.initiate(t);
                successAction.accept(t);

            } catch (Exception e) {
                errorAction.accept(t, e);
            }
        });


    }


    public AsyncDownloadPanel(String id, Callable<T> callable, String fileName, AjaxCallback successAction, AjaxReturnCallBack errorAction) {
        super(id, callable, t -> {
        }, errorAction);
        LambaAjaxDownloadBehavior ajaxDownloadBehavior = new LambaAjaxDownloadBehavior(() -> null);
        AsyncDownloadPanel.this.getPage().add(ajaxDownloadBehavior);
        AsyncDownloadPanel.this.setCallBackSuccessAction(t -> {
            try {
                ajaxDownloadBehavior.setLambaResource(() -> {
                    ResourceStreamResource fileResource =
                            (ResourceStreamResource) AsyncDownloadPanel.this.getModelObject();
                    return fileResource.setFileName(fileName);
                });
                ajaxDownloadBehavior.initiate(t);
                successAction.accept(t);

            } catch (Exception e) {
                errorAction.accept(t, e);
            }
        });


    }
}
