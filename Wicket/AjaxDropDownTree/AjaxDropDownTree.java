package local.p9x.Ui.Wicket.AjaxDropDownTree;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.datatype.hibernate5.Hibernate5Module;


import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import local.p9x.Util.GCSSystemUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.Component;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AbstractDefaultAjaxBehavior;
import org.apache.wicket.ajax.AjaxEventBehavior;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.attributes.AjaxCallListener;
import org.apache.wicket.ajax.attributes.AjaxRequestAttributes;
import org.apache.wicket.markup.head.*;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.ListModel;
import org.apache.wicket.request.resource.CssResourceReference;
import org.apache.wicket.request.resource.JavaScriptResourceReference;
import org.apache.wicket.util.lang.Generics;
import org.apache.wicket.util.string.StringValue;
import org.apache.wicket.util.string.Strings;
import org.apache.wicket.util.template.PackageTextTemplate;
import org.apache.wicket.validation.IValidator;
import org.apache.wicket.validation.ValidationError;
import org.wicketstuff.jquery.core.Options;


import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/// implements IGenericComponent<T, FormComponent<T>>
//extends Panel implements IGenericComponent<List<T>, AjaxDropDownTree<T>>
public class AjaxDropDownTree<T> extends FormComponent<List<T>> {
    AbstractDefaultAjaxBehavior ajaxEventBehavior;

    List<T> chooseList;
  //  List<T> chooseTreeList= new ArrayList<>();
    List<T> selected = Generics.newArrayList();
    IModel<List<T>> model;
    int openLevel = 0;
    boolean singleSelect = false;
    //Disable select parent Node
    boolean disabledBranchNode = false;
    AjaxEventBehavior optionsLoadBehavior;
    String getDropDataJs="getdb().then((r)=>{var tree=document.querySelector('#%s').tree;tree.options=r;tree.value=[%s];tree.mount();})";

    @Override
    protected void onConfigure() {

        super.onConfigure();
        add((IValidator<List<T>>) validate -> {
            if (CollectionUtils.isEmpty(model.getObject())) {
                validate.error(new ValidationError().setMessage("errorFound_button"));
            }
        });
        add(new AbstractDefaultAjaxBehavior() {
            @Override
            protected void respond(AjaxRequestTarget target) {

            }

            @Override
            public void renderHead(Component component, IHeaderResponse response) {
                super.renderHead(component, response);
                String value="";
                value= model.getObject().stream().map(x->
                        ((ITreeNode) x).getValue().toString()).collect(Collectors.joining(","));
                response.render(OnDomReadyHeaderItem.forScript(String.format(getDropDataJs, getMarkupId(),value)));
            }
        });
    }




    public AjaxDropDownTree(String id,List<T> list) {
        super(id);
        this.chooseList = list;
        model = new ListModel<>(selected);
        AjaxDropDownTree.this.setDefaultModel(model);

   /*   optionsLoadBehavior = new AjaxEventBehavior("a") {
           @Override
           protected void onEvent(AjaxRequestTarget target) {
               ObjectMapper objectMapper = new ObjectMapper();
               objectMapper.registerModule(new Hibernate5Module());
               String json = null;
               try {
                   json = objectMapper.writeValueAsString(convertToTreeList(chooseList));
               } catch (JsonProcessingException e) {
                   throw new RuntimeException(e);
               }
               String jsCode = "options=" + json+";\n";
               jsCode+="var treeselect =document.querySelector('#"+AjaxDropDownTree.this.getMarkupId()+"');";
               jsCode+="treeselect.tree.options = [];treeselect.tree.options = options;treeselect.tree.mount();";
               target.appendJavaScript(jsCode);
               System.out.println("loaded");
           }


           @Override
           public void renderHead(Component component, IHeaderResponse response) {
               super.renderHead(component, response);

              // target.appendJavaScript(jsCode);
             response.render(OnDomReadyHeaderItem.forScript(this.getCallbackScript()));
           }
       };
        add(optionsLoadBehavior);*/

        add(new JsGetEndPoint("getdb") {
            @Override
            protected String onDataRequest() {
                //chooseTreeList.clear();
             //   chooseTreeList= (List<T>)chooseList.clone();
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.registerModule(new Hibernate6Module());
//                objectMapper.registerModule(new Hibernate5Module());
                String json = null;
                try {
                    json = objectMapper.writeValueAsString(convertToTreeList(chooseList.stream().map(t->(T)SerializationUtils.clone((Serializable) t)).collect(Collectors.toList())));
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                return json;
            }
        });

        add(ajaxEventBehavior = new AbstractDefaultAjaxBehavior() {

            @Override
            protected void respond(AjaxRequestTarget target) {
                String input = String.valueOf(getRequest().getRequestParameters().getParameterValue("selected"));
                conventInput(input);
                GCSSystemUtil.writeLog(model.getObject().size() + "");
                onSelectionChanged(target);
            }

            @Override
            public void renderHead(Component component, IHeaderResponse response) {
                super.renderHead(component, response);

              /*  try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    objectMapper.registerModule(new Hibernate5Module());
                    String json = objectMapper.writeValueAsString(convertToTreeList(chooseList));
                    // GCSSystemUtil.writeLog(json);
                    this.renderPriorityHeaderItem(JavaScriptHeaderItem.forScript("options=" + json, "options"), response);
                    PackageTextTemplate template = new PackageTextTemplate(AjaxDropDownTree.class, "AjaxDropDownTree.js");
                    response.render(OnDomReadyHeaderItem.forScript(template.asString(variables)));
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }*/
            }

            protected void renderPriorityHeaderItem(HeaderItem item, IHeaderResponse response) {
                response.render(new PriorityHeaderItem(item));
            }

            @Override
            protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
                super.updateAjaxAttributes(attributes);
                attributes.setMethod(AjaxRequestAttributes.Method.POST);
                AjaxCallListener myAjaxCallListener = new AjaxCallListener() {
                    @Override
                    public CharSequence getBeforeHandler(Component component) {
                        return "console.log(e.detail)";
                    }
                };
                //   attributes.getAjaxCallListeners().add(myAjaxCallListener);
                // String undoEn = "return {'selected': JSON.stringify(e.detail) };";
                attributes.getDynamicExtraParameters().add("return {'selected': JSON.stringify(e.detail) };");

            }
        });
    }

    public void setSingleSelect(boolean singleSelect) {
        this.singleSelect = singleSelect;
    }

    public void onSelectionChanged(AjaxRequestTarget target) {
        if (this.selected != null && this.isVersioned()) {
            this.addStateChange();
        }

    }

    public void conventInput(String input) {
       super.convertInput();
        ObjectMapper objectMapper = new ObjectMapper();
        List<Long> ids = new ArrayList<>();
        List<T> selected = new ArrayList<>();

        if (StringUtils.isNotEmpty(input) && !input.equals("null")) {
            try {
                if (singleSelect) {
                    ids.add(Long.parseLong(input));
                } else {
                    ids = Arrays.asList(objectMapper.readValue(input, Long[].class));
                }
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
            ids.forEach(x -> {
                chooseList.stream()
                        .filter(y -> ((ITreeNode) y).getValue().equals(x))
                        .findFirst().ifPresent(y -> selected.add(y));
            });
        }

        model.setObject(selected);
        setModelObject(selected);
      //  convertInput();
    }


    public List<T> convertToTreeList(List<T> categories) {

        Map<Long, T> map = new HashMap<>();
        T root = null;
        List<T> rootList = new ArrayList<>();
        for (T category : categories) {
            map.put(((ITreeNode) category).getValue(), category);
        }

        for (T category : categories) {
            if (((ITreeNode) category).getParent() == null) {
                root = map.get(((ITreeNode) category).getValue());
                rootList.add(category);
            } else {
                T parent = map.get(((ITreeNode) category).getParent().getValue());
                if (parent != null) {
                    T chi = map.get(((ITreeNode) category).getValue());
                 if(!((ITreeNode) parent).getChildren().contains(chi)){
                     ((ITreeNode) parent).getChildren().add(chi);
                 }

                }
            }
        }
     /*   List alist =
                map.values().stream().filter(entry->entry.getParent()==null)
                        .collect(Collectors.toList());*/

        return rootList.stream().distinct().collect(Collectors.toList());
    }

    public List<T> getModelObject() {
        return model.getObject();
    }

    public void cleanInput(AjaxRequestTarget target) {
        model.getObject().clear();
        target.add(AjaxDropDownTree.this);

    }



    public List<T> getChooseList() {
        return chooseList;
    }

    @Override
    public void renderHead(IHeaderResponse response) {
        super.renderHead(response);
        response.render(CssReferenceHeaderItem.forReference(new CssResourceReference(AjaxDropDownTree.class, "treeselectjs.css")));
        response.render(JavaScriptHeaderItem.forReference(new JavaScriptResourceReference(AjaxDropDownTree.class, "treeselectjs.umd.js")));

        Map<String, Object> variables = new HashMap<>();
        variables.put("id", "#" + AjaxDropDownTree.this.getMarkupId());
        variables.put("selectCallback", ajaxEventBehavior.getCallbackScript());
        /*variables.put("default", Options.asString(model.getObject().stream().map(x->
                ((ITreeNode) x).getValue()).collect(Collectors.toList())));*/
        variables.put("default", model.getObject().stream().map(x->
                ((ITreeNode) x).getValue()).collect(Collectors.toList()));
        variables.put("openLevel", openLevel);
        variables.put("isSingleSelect", singleSelect);
        variables.put("disabledBranchNode", disabledBranchNode);
        //         variables.put("openCallBack", optionsLoadBehavior.getCallbackScript());  //async load json
        PackageTextTemplate template = new PackageTextTemplate(AjaxDropDownTree.class, "AjaxDropDownTree.js");
        response.render(OnDomReadyHeaderItem.forScript(template.asString(variables)));
    }

    @Override
    public String[] getInputAsArray() {
        List<StringValue> list = getParameterValues("selected");

        String[] values = null;
        if (list != null) {
            values = new String[list.size()];
            for (int i = 0; i < list.size(); ++i) {
                values[i] = list.get(i).toString();
            }
        }

        if (!isInputNullable()) {
            if (values != null && values.length == 1 && values[0] == null) {
                return new String[]{""};
            }
        }
        return values;
    }

    public int getOpenLevel() {
        return openLevel;
    }

    public void setOpenLevel(int openLevel) {
        this.openLevel = openLevel;
    }

    public boolean isDisabledBranchNode() {
        return disabledBranchNode;
    }

    public void setDisabledBranchNode(boolean disabledBranchNode) {
        this.disabledBranchNode = disabledBranchNode;

    }


    public void setDefaultModel(List<T> selected) {

        model.setObject(selected);

    }
}

