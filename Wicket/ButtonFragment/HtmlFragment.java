package local.p9x.Ui.Wicket.ButtonFragment;

import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupCacheKeyProvider;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.markup.html.panel.IMarkupSourcingStrategy;
import org.apache.wicket.markup.html.panel.PanelMarkupSourcingStrategy;
import org.apache.wicket.model.IModel;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;

public abstract class HtmlFragment extends Fragment implements IMarkupResourceStreamProvider, IMarkupCacheKeyProvider {
    private static final long serialVersionUID = 1L;

    public HtmlFragment(String id) {
        super(id, "", null);
    }

    public HtmlFragment(String id, String markupId, MarkupContainer markupProvider, IModel<?> model) {
        super(id, markupId, markupProvider, model);
    }

    public HtmlFragment(String id, String markupId, MarkupContainer markupProvider) {
        super(id, markupId, markupProvider);
    }

    protected abstract String getHtml();

    @Override
    protected IMarkupSourcingStrategy newMarkupSourcingStrategy() {
        return new PanelMarkupSourcingStrategy(false);
    }

    @Override
    public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
        String str = "<wicket:panel>" + getHtml() + "</wicket:panel>";
        return new StringResourceStream(str);
    }

    @Override
    public String getCacheKey(MarkupContainer container, Class<?> containerClass) {
        //return containerClass.isAnonymousClass() ? containerClass.getSuperclass().getSimpleName() : containerClass.getSimpleName();
        final String classname =   containerClass.isAnonymousClass() ? containerClass.getSuperclass().getSimpleName() : containerClass.getSimpleName();
        return classname+"_"+this.getMarkupId();
    }
}

