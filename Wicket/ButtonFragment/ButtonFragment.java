package local.p9x.Ui.Wicket.ButtonFragment;



import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import org.apache.wicket.Component;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.wicketstuff.kendo.ui.widget.tooltip.TooltipBehavior;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ButtonFragment extends HtmlFragment {


    @FunctionalInterface
    public  interface ClickFunction extends Serializable {
        void onClick(IPartialPageRequestHandler target);
    }
    @FunctionalInterface
    public  interface EnableState extends Serializable {
        boolean isEnabled();
    }

    List<Component> links = new ArrayList<>();
    private Integer buttonInLine=3;
    Boolean hideOnDisable = false;
    String itemCss="";

    public ButtonFragment(String id, String markupId, MarkupContainer markupProvider, IModel<?> model) {
        super(id, markupId, markupProvider, model);
    }
    public ButtonFragment(String id, String markupId, MarkupContainer markupProvider, IModel<?> model ,Integer lineIcon) {
        super(id, markupId, markupProvider, model);
        this.buttonInLine=lineIcon;
    }


    @Override
    protected void onConfigure() {
        super.onConfigure();
        links.forEach(this::addOrReplace);
        this.setOutputMarkupPlaceholderTag(true).setOutputMarkupId(true);
    }

    public void setHideOnDisable(Boolean hideOnDisable) {
        this.hideOnDisable = hideOnDisable;
    }

    @Override
    protected String getHtml() {

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(String.format("<div class=' "+getCssClass()+" '>",
                buttonInLine,buttonInLine,buttonInLine));
        for(int i=0 ; i<links.size(); i++){
            stringBuilder.append(String.format("<div class='%s'>",links.get(i).isVisible()?"cell " +getItemCss():""));
            if(links.get(i) instanceof  AjaxLink) {
                stringBuilder.append(String.format("<a wicket:id='%s'><i class='%s'></i></a>",getClass().getSimpleName()+i, links.get(i).getDefaultModelObjectAsString()));
            }else{
                stringBuilder.append(String.format("<div wicket:id='%s'></div>",getClass().getSimpleName()+ i));
            }
            stringBuilder.append("</div>\n");
        }
        stringBuilder.append("</div>");
        return stringBuilder.toString();
    }

    public  String getCssClass(){
        return " grid-x small-up-%s medium-up-%s large-up-%s' style='width: 100%%;text-align: center ";
    }

    public void  addButton( String iconClass,ClickFunction f){
        addButton( iconClass, (Behavior) null,()->true,()->true ,f);
    }
    public void  addButton(FaFaConfig iconClass, ClickFunction f){
        addButton( iconClass.toString(), null,()->true,()->true ,f);
    }
    public void  addButton( String iconClass,String tooltipText,ClickFunction f){
        addButton( iconClass,new TooltipBehavior(Model.of(tooltipText)),()->true,()->true ,f);
    }
    public void  addButton(FaFaConfig iconClass, String tooltipText, ClickFunction f){
        addButton( iconClass.toString(),new TooltipBehavior(Model.of(tooltipText)), ()->true,()->true, f);
    }
    /**
     * Adds a button to the UI with the specified icon, tooltip text, enable state, and click function.
     *
     * @param  iconClass    the icon class for the button
     * @param  tooltipText  the tooltip text for the button
     * @param  enableState  the enable state for the button
     * @param  f            the click function for the button
     */
    public void  addButton(FaFaConfig iconClass, String tooltipText,EnableState enableState, ClickFunction f){
        addButton( iconClass.toString(),new TooltipBehavior(Model.of(tooltipText)), enableState,()->true, f);
    }
    public void  addButton(FaFaConfig iconClass, String tooltipText,EnableState enableState,EnableState visibleState, ClickFunction f){
        addButton( iconClass.toString(),new TooltipBehavior(Model.of(tooltipText)), enableState,visibleState, f);
    }
   public void  addButton(String iconClass, Behavior behavior,EnableState enableState,EnableState visibleState,ClickFunction f ){
       //LambdaAjaxLink
       if(f!=null){
           links.add(new AjaxLink<String>(this.getClass().getSimpleName()+links.size(), Model.of(iconClass)){
               @Override
               protected void onInitialize() {
                   super.onInitialize();
                   Optional.ofNullable(behavior).ifPresent(this::add);
                   this.setOutputMarkupPlaceholderTag(true).setOutputMarkupId(true);
               }
               @Override
               public void onClick(AjaxRequestTarget target) {
                   f.onClick(target);
               }

               @Override
               public boolean isEnabled() {
                   return enableState.isEnabled();
               }

               @Override
               public boolean isVisible() {
                   if(hideOnDisable){
                      return enableState.isEnabled();
                   }else{
                       return visibleState.isEnabled();
                   }
               }

               @Override
               protected void onComponentTag(ComponentTag tag) {
                   super.onComponentTag(tag);
                   if(!enableState.isEnabled()){
                       tag.put("disabled","");
                   }
               }
           });
       }else{
           links.add(new WebMarkupContainer(this.getClass().getSimpleName()+links.size(), Model.of(iconClass)){
               @Override
               protected void onInitialize() {
                   super.onInitialize();
                   Optional.ofNullable(behavior).ifPresent(this::add);
                   this.setOutputMarkupPlaceholderTag(true).setOutputMarkupId(true);
               }
           });
       }

    }
    public void  addButton(ClickFunction f){
       String iconClass = " fas fa-eye fa-lg ";
       addButton( iconClass,(Behavior) null,()->true, ()->true,f);
    }

    @Override
    public String getCacheKey(MarkupContainer container, Class<?> containerClass) {
        //fix html  Cached  problem
        return null;
    }

    public String getItemCss() {
        return itemCss +" ";
    }

    public void setItemCss(String itemCss) {
        this.itemCss = itemCss;
    }
}
