package local.p9x.Ui.Wicket.Kendo.KendoLogPanel;


import local.p9x.shareLib.wicket.log.core.ILogService;
import org.apache.wicket.markup.html.panel.GenericPanel;
import org.apache.wicket.markup.repeater.data.IDataProvider;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.model.util.ListModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.lang.Generics;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.kendo.ui.datatable.DataTable;
import org.wicketstuff.kendo.ui.datatable.column.DatePropertyColumn;
import org.wicketstuff.kendo.ui.datatable.column.IColumn;
import org.wicketstuff.kendo.ui.datatable.column.PropertyColumn;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

public class KendoExtendLogPanel extends GenericPanel<List<ExtendLogInfo>> {

    private DataTable<ExtendLogInfo> dt;

    @SpringBean
    private ILogService logService;

    public KendoExtendLogPanel(String id) {
        super(id);
    }


    public KendoExtendLogPanel(String id, List<ExtendLogInfo> list) {
        super(id, new ListModel<>(list));
        list.sort((x, y) -> -x.getLogDate().compareTo(y.getLogDate()));
    }


    public KendoExtendLogPanel(String id, Class<? extends ExtendLogInfo> t, String refPropertyName, Long entryId) {
        super(id);
        List<ExtendLogInfo> list =
                logService.getLogs(t, refPropertyName, entryId).stream().map(y -> (ExtendLogInfo) y).collect(Collectors.toList());
        list.sort((x, y) -> -x.getLogDate().compareTo(y.getLogDate()));
        setModel(new ListModel<>(list));
    }


    @Override
    protected void onConfigure() {
        super.onConfigure();
        dt = new DataTable<ExtendLogInfo>("dt", getColumnList(), getDataProvider(), 10) {
            @Override
            public void onConfigure(JQueryBehavior behavior) {
                super.onConfigure(behavior);
             /*   Options sortable =  new Options("mode", Options.asString("single"));
                sortable.set("allowUnsort",false);
                behavior.setOption("sortable", sortable);*/
            }
        };
        addOrReplace(dt.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true));
    }

    IDataProvider<ExtendLogInfo> getDataProvider() {
        IDataProvider<ExtendLogInfo> provider = new IDataProvider<ExtendLogInfo>() {
            @Override
            public Iterator<ExtendLogInfo> iterator(long first, long count) {
                return count != 0 ? getModelObject().iterator() : Collections.emptyIterator();
            }

            @Override
            public long size() {
                return getModelObject() == null ? 0 : getModelObject().size();
            }

            @Override
            public IModel<ExtendLogInfo> model(ExtendLogInfo object) {
                return new Model<>(object);
            }
        };
        return provider;
    }

    protected List<IColumn> getColumnList() {

        List<IColumn> columns = Generics.newArrayList();
        columns.add(new DatePropertyColumn(new StringResourceModel("logInfoPanel.logDateHeader"), "logDate", 70) {
            @Override
            public String getFormat() {
                return "{0:yyyy-MM-dd HH:mm}";
            }
        });
        columns.add(new PropertyColumn(new StringResourceModel("logInfoPanel.userHeader"), "logUser", 80));
        columns.add(new PropertyColumn(new StringResourceModel("logInfoPanel.operationHeader"), "operation", 50) {
            @Override
            public Object getValue(Object object) {
                String defaultValue = (String) super.getValue(object);

               return new StringResourceModel("OperationDisplay." + defaultValue).getString();
                //return getString("log.operation." + defaultValue, null, defaultValue);

            }
        });

        columns.add(new PropertyColumn(new StringResourceModel("remark"), "remark",200){
            @Override
            public Object getValue(Object object) {
                String defaultValue = (String) super.getValue(object);
                if(defaultValue == null)
                {
                    return "";
                }
                return  defaultValue.replace("\n", "</br>");
            }

            @Override
            public String toString() {
                return super.toString()+",'encoded':false";
            }
        });
        return columns;
    }

}
