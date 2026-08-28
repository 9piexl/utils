package local.p9x.Ui.Wicket.IframePanel;

import org.apache.wicket.Page;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.OnDomReadyHeaderItem;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.link.InlineFrame;
import org.apache.wicket.markup.html.pages.RedirectPage;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;

public class IframePanel extends Panel {
    InlineFrame iFrame;

    public IframePanel(String id, IModel<?> model) {
        super(id, model);
      iFrame = new InlineFrame ("myFrame",  new RedirectPage("") ){
            @Override
            protected CharSequence getURL() {
                return model.getObject().toString();
            }
        };
        add (iFrame);
    }
    public IframePanel(String id, WebPage webPage) {
        super(id);
        iFrame = new InlineFrame ("myFrame",   webPage);
        add (iFrame);
    }

    public<C extends Page> IframePanel(String id, Class<C> webPage , PageParameters pageParameters) {
        super(id);
        iFrame = new InlineFrame ("myFrame",   webPage,pageParameters);
        add (iFrame);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
       // iFrame.add(new AttributeAppender("style","display:none"));
    }

    public String getOnLoadedScript(String iframeId){
        return  "";//String.format("$('#%s').show();", iframeId);
    }

    @Override
    public void renderHead(IHeaderResponse response) {
        super.renderHead(response);
        iFrame.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);

        response.render(
                OnDomReadyHeaderItem.forScript(
                        String.format("$('iframe').on('load', ()=>{%s});", getOnLoadedScript(iFrame.getMarkupId()))));
    }

    @Override
    protected void onComponentTag(ComponentTag tag) {
        super.onComponentTag(tag);
        tag.put("style","height:100%");
    }

}
