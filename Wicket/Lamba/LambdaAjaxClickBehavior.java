package local.p9x.Ui.Wicket.Lamba;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;

public class LambdaAjaxClickBehavior extends LambdaAjaxEventBehavior{

    public LambdaAjaxClickBehavior( AjaxCallback callback) {
        super("click", callback);
    }

    @Override
    public void onConfigure(Component component) {
        super.onConfigure(component);
        component.add(new AttributeModifier("style", "cursor: pointer;"));
    }

    public static LambdaAjaxClickBehavior onClick(AjaxCallback callback){
        return new LambdaAjaxClickBehavior(callback);
    }
}
