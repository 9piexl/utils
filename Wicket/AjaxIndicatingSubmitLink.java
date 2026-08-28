package local.p9x.Ui.Wicket;

import org.apache.wicket.ajax.IAjaxIndicatorAware;
import org.apache.wicket.ajax.markup.html.form.AjaxSubmitLink;

public class AjaxIndicatingSubmitLink extends AjaxSubmitLink implements IAjaxIndicatorAware {
    private static final long serialVersionUID = 1L;
    private String markupId;

    public AjaxIndicatingSubmitLink(String id, String markupId) {
        super(id);
        this.markupId = markupId;
    }

    @Override
    public String getAjaxIndicatorMarkupId() {
        return markupId;
    }
}
