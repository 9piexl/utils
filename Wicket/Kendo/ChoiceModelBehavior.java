package local.p9x.Ui.Wicket.Kendo;//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//


import com.github.openjson.JSONArray;
import com.github.openjson.JSONObject;

import org.apache.wicket.request.IRequestParameters;
import org.wicketstuff.jquery.core.behavior.AjaxCallbackBehavior;
import org.wicketstuff.jquery.core.data.IChoiceProvider;
import org.wicketstuff.jquery.core.renderer.ITextRenderer;
import org.wicketstuff.jquery.core.template.IJQueryTemplate;
import org.wicketstuff.jquery.core.utils.ListUtils;

import java.util.Collections;
import java.util.List;

public abstract class ChoiceModelBehavior<T> extends AjaxCallbackBehavior implements IChoiceProvider<T> {
    private static final long serialVersionUID = 1L;
    protected static final String FILTER_VALUE = "filter[filters][0][value]";
    protected final ITextRenderer<? super T> renderer;
    protected final IJQueryTemplate template;

    protected ChoiceModelBehavior(ITextRenderer<? super T> renderer) {
        this(renderer, (IJQueryTemplate)null);
    }

    protected ChoiceModelBehavior(ITextRenderer<? super T> renderer, IJQueryTemplate template) {
        this.renderer = renderer;
        this.template = template;
    }

    /**
     * Gets the property list that should be appended to the JSON response.<br>
     * The value corresponding to the property is retrieved from the {@link ITextRenderer#getText(Object, String)}
     *
     * @return the property list
     */
    protected List<String> getProperties()
    {
        if (this.template != null)
        {
            return ListUtils.exclude(this.template.getTextProperties(), this.renderer.getFields()); // #198
        }

        return Collections.emptyList();
    }

    @Override
    protected String getResponse(IRequestParameters parameters)
    {
        final JSONArray payload = new JSONArray();
        final List<T> choices = this.getChoices(getFilterValue(parameters));

        if (choices != null)
        {
            for (T choice : choices)
            {
                // ITextRenderer //
                final JSONObject object = this.renderer.render(choice);

                // Additional properties (like template properties) //
                List<String> properties = this.getProperties();

                for (String property : properties)
                {
                    object.put(property, this.renderer.getText(choice, property));
                }

                payload.put(object);
            }
        }

        return payload.toString();
    }

    public  List<T>  getChoices(String keyword){

        return this.getChoices();
    }
    public String getFilterValue(IRequestParameters parameters){
        String keyword =null;
        if (parameters.getParameterNames().contains(FILTER_VALUE)) {
             keyword = parameters.getParameterValue(FILTER_VALUE).toString();
        }
        return keyword;
    }
}
