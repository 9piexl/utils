package local.p9x.Ui.Wicket.Kendo.KendoLogPanel;



import local.p9x.Ui.Wicket.Kendo.KendoWindow.KendoWindow;
import local.p9x.shareLib.wicket.log.core.ILogService;
import local.p9x.shareLib.wicket.log.entity.LogInfo;
import org.apache.wicket.markup.html.panel.GenericPanel;
import org.apache.wicket.markup.repeater.data.IDataProvider;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.model.util.ListModel;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.lang.Generics;
import org.wicketstuff.kendo.ui.datatable.DataTable;
import org.wicketstuff.kendo.ui.datatable.column.DatePropertyColumn;
import org.wicketstuff.kendo.ui.datatable.column.IColumn;
import org.wicketstuff.kendo.ui.datatable.column.PropertyColumn;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

public class KendoLogPanel extends GenericPanel<List<LogInfo>> {

    private DataTable<LogInfo> dt;
    //private List<? extends LogInfo> cached;
    @SpringBean
    private ILogService logService;

    public KendoLogPanel(String id) {
        super(id);
    }


    public KendoLogPanel(String id, List<LogInfo> list) {
        super(id, new ListModel<>(list));
        list.sort((x, y) -> -x.getLogDate().compareTo(y.getLogDate()));
    }

    public KendoLogPanel(String id, Class<? extends LogInfo> t, String refPropertyName, Long entryId) {
        super(id);
        List<LogInfo> list =
                logService.getLogs(t, refPropertyName, entryId).stream().map(y -> (LogInfo) y).collect(Collectors.toList());
        list.sort((x, y) -> -x.getLogDate().compareTo(y.getLogDate()));
        setModel(new ListModel<>(list));
    }
    public KendoLogPanel(KendoWindow<?> kendoWindow, Class<? extends LogInfo> t, String refPropertyName, Long entryId) {
       this(kendoWindow.getContentId(), t, refPropertyName, entryId);
    }


    @Override
    protected void onConfigure() {
        super.onConfigure();
        dt = new DataTable<LogInfo>("dt", getColumnList(), getDataProvider(), 10) {
        };
        addOrReplace(dt.setOutputMarkupId(true).setOutputMarkupPlaceholderTag(true));
    }

    IDataProvider<LogInfo> getDataProvider() {
        IDataProvider<LogInfo> provider = new IDataProvider<LogInfo>() {
            @Override
            public Iterator<LogInfo> iterator(long first, long count) {
                return count != 0 ? getModelObject().iterator() : Collections.emptyIterator();
            }

            @Override
            public long size() {
                return getModelObject() == null ? 0 : getModelObject().size();
            }

            @Override
            public IModel<LogInfo> model(LogInfo object) {
                return new Model<>(object);
            }
        };
        return provider;
    }

    public List<IColumn> getColumnList() {

        List<IColumn> columns = Generics.newArrayList();
        columns.add(new DatePropertyColumn(new StringResourceModel("logInfoPanel.logDateHeader"), "logDate", 100) {
            @Override
            public String getFormat() {
                return "{0:yyyy-MM-dd HH:mm}";
            }
        });
        columns.add(new PropertyColumn(new StringResourceModel("logInfoPanel.userHeader"), "logUser", 100));
        columns.add(new PropertyColumn(new StringResourceModel("logInfoPanel.operationHeader"), "operation", 80) {
            @Override
            public Object getValue(Object object) {
                String defaultValue = (String) super.getValue(object);
                return getString("log.operation." + defaultValue, null, defaultValue);
            }
        });

        columns.add(new PropertyColumn(new StringResourceModel("remark"), "remark", 100) {
            @Override
            public Object getValue(Object object) {
                if(object !=null) {
                    PropertyModel m=new PropertyModel(object,"remark");
                    return   m.getObject();
                }
                else{
                    return "";
                }
            }
        });
        return columns;
    }
}
