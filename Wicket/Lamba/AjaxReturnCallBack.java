package local.p9x.Ui.Wicket.Lamba;


import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;

import java.io.Serializable;

public interface AjaxReturnCallBack<T>  extends Serializable {
    void accept(IPartialPageRequestHandler t,  T var) ;//throws Exception;
}