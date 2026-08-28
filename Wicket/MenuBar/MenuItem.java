package local.p9x.Ui.Wicket.MenuBar;



import local.p9x.Ui.Wicket.FaFaIcon.FaFaConfig;
import local.p9x.Ui.Wicket.Lamba.AjaxCallback;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxFallbackLink;
import org.apache.wicket.behavior.AttributeAppender;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.danekja.java.util.function.serializable.SerializableSupplier;
import org.wicketstuff.kendo.ui.widget.menu.item.IMenuItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


public class MenuItem extends Panel implements IMenuItem {
    String menuName;
    FaFaConfig icon;
    IModel<String> displayName=()->"";
    AjaxFallbackLink<String> link;
    ListView<MenuItem> listButton;
    List<MenuItem> lists = new ArrayList<>();
    WebMarkupContainer child;
    AjaxCallback clickAction = t -> {};
  //  Label iconLabel;
    String css="";

    private WebMarkupContainer parentClass;
    private Boolean visible = true;
    Component component =null;
    private WebMarkupContainer componentDiv=new WebMarkupContainer("component");
    private Label diaplayLabel;

    public MenuItem(String id) {
        super(id);
    }


    public MenuItem(String id, IModel<String> model) {
        super(id);
        setRenderBodyOnly(true);
        this.displayName = model;


    }

    public MenuItem(String id, String model, FaFaConfig icon) {
        super(id);
        setRenderBodyOnly(true);
        this.displayName = Model.of(model);
        this.icon = icon;
        this.menuName = id;
    }

    public MenuItem(String id, Component component) {
       this(id,component,null);
    }
    public MenuItem(String id, Component component, FaFaConfig icon) {
        super(id);
        setRenderBodyOnly(true);
        this.displayName = Model.of("");
        this.menuName = id;
        this.component =component;
        this.componentDiv=new WebMarkupContainer("component");
        this.icon=icon;
    }

    public MenuItem(String menuName, SerializableSupplier<String> model, FaFaConfig icon, SerializableSupplier<Boolean> visible , AjaxCallback clickAction) {
      //  super("c");
        super(menuName);
        setRenderBodyOnly(true);
        this.displayName=Model.of(model.get());
        this.icon = icon;
        this.menuName = menuName;
        this.clickAction = clickAction;
        this.visible = visible.get();
        this.css="boldText";
    }

    public MenuItem(String menuName, SerializableSupplier<String> model, FaFaConfig icon, AjaxCallback clickAction) {
        this(menuName,model,icon,()->true,clickAction);
    }


    public MenuItem(String menuName, SerializableSupplier<String> model, FaFaConfig icon,  Class<? extends WebPage> webPage) {
        this(menuName,model,icon,()->true,webPage);
    }
    public MenuItem(String menuName, SerializableSupplier<String> model, FaFaConfig icon, SerializableSupplier<Boolean> visible ,Class<? extends WebPage> webPage) {
        super(menuName);
        setRenderBodyOnly(true);
        this.displayName.setObject(model.get());
        this.icon = icon;
        this.menuName = menuName;
        this.clickAction = t -> setResponsePage(webPage);
        this.visible = visible.get();
        this.css="boldText";
    }
    public MenuItem(String menuName, SerializableSupplier<String> model, FaFaConfig icon) {
        this(menuName,model,icon,()->true,t->{});
    }


    public MenuItem(IModel<String> model, AjaxCallback clickAction) {
        this(model.getObject(), clickAction);

    }

    public MenuItem(String model, AjaxCallback clickAction) {
        super("c");
        this.displayName = Model.of(model);
        this.clickAction = clickAction;
        this.icon = null;
    }

    public MenuItem(FaFaConfig icon, String model, AjaxCallback clickAction) {
        this("", model, icon, clickAction);
    }

    public MenuItem(FaFaConfig icon, String model) {
        this("", model, icon, t -> {
        });
    }

    public MenuItem(String menuName, String model, FaFaConfig icon, AjaxCallback clickAction) {
        super("c");
        this.menuName = menuName;
        this.displayName = Model.of(model);
        this.clickAction = clickAction;
        if (clickAction != null) {
            this.icon = icon;
        }
    }



    @Override
    protected void onConfigure() {
        super.onConfigure();

        setRenderBodyOnly(true);
        MenuItem.this.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
        addOrReplace(parentClass = new WebMarkupContainer("parentClass"));
        parentClass.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true).setVisible(visible);

        if (MenuItem.this.getParent() instanceof WebPage) {
            parentClass.add(new AttributeAppender("class", " menu-item "));
            ;
            if (!lists.isEmpty()) {
                parentClass.add(new AttributeAppender("class", "is-dropdown-submenu-parent opens-left"));
            }
            parentClass.add(new AttributeAppender("data-is-click=", "false"));

        } else {
            parentClass.add(new AttributeAppender("class", "is-submenu-item is-dropdown-submenu-item"));

        }
        parentClass.addOrReplace(link = new AjaxFallbackLink<String>("link") {
            /**
             * @param target ajax target if this linked was invoked using ajax, null otherwise
             */
            @Override
            public void onClick(Optional<AjaxRequestTarget> target) {
                target.ifPresent(x->clickAction.accept(x));
            }


        });

        link.addOrReplace(diaplayLabel =new Label("label", displayName){
            @Override
            protected void onComponentTag(ComponentTag tag) {
                super.onComponentTag(tag);
                tag.put("class",css);
            }
        });
        diaplayLabel.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
        link.addOrReplace(new Label("icon") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                add(new AttributeAppender("class", icon != null ? icon.toString() : ""));
            }

            @Override
            public boolean isVisible() {
                return icon != null;
            }
        });
        link.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true);
        child = new WebMarkupContainer("child");

        listButton = new ListView<MenuItem>("listButton", lists) {
            @Override
            protected void populateItem(ListItem<MenuItem> item) {
                item.add(item.getModelObject());
            }
        };
        child.addOrReplace(listButton);
        parentClass.addOrReplace(child);

        if (lists.isEmpty()) {
            child.setVisible(false);
        }

        if(component==null){
            link.setVisible(true);
            componentDiv.setVisible(false);
            parentClass.addOrReplace(componentDiv);
        }else{
            link.setVisible(false);
            // component.setRenderBodyOnly(true);
            parentClass.addOrReplace(component);
            //  componentDiv.setVisible(true);
        }


    }

    public void addMenuItem(MenuItem m) {
        lists.add(m);
    }
    public MenuItem add(MenuItem m) {
        lists.add(m);
        return MenuItem.this;
    }

    public List<MenuItem> getMenuItems() {
        return lists;
    }


    public List<MenuItem> findMenuItems(String itemName) {
        return lists.stream().filter(c -> itemName.equals(c.menuName)).collect(Collectors.toList());
    }

    public MenuItem findMenuItem(String itemName) {
        return lists.stream().filter(c -> itemName.equals(c.menuName)).findFirst().orElse(null);
    }

    public void setCss(String css) {
        this.css = css;
    }

    /**
     * @return
     */
    @Override
    public IModel<String> getTitle() {
        return displayName;
    }

    /**
     * @return
     */
    @Override
    public String getIcon() {
        return icon.toString();
    }

    /**
     * @return
     */
    @Override
    public boolean isSelected() {
        return false;
    }

    /**
     * @return
     */
    @Override
    public List<IMenuItem> getItems() {
        return lists.stream().map(c -> (IMenuItem) c).collect(Collectors.toList());
    }

    /**
     * @param target the {@link AjaxRequestTarget}
     */
    @Override
    public void onClick(AjaxRequestTarget target) {
        clickAction.accept(target);
    }
}
