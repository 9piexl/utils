package local.p9x.Ui.Wicket.Kendo.DateRangePicker;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;


import org.apache.wicket.core.request.handler.IPartialPageRequestHandler;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.wicketstuff.jquery.core.IJQueryWidget;
import org.wicketstuff.jquery.core.JQueryBehavior;
import org.wicketstuff.jquery.core.Options;
import org.wicketstuff.jquery.core.event.IValueChangedListener;
import org.wicketstuff.jquery.core.utils.RequestCycleUtils;

public class AjaxDateRangePicker extends WebMarkupContainer implements IJQueryWidget, IValueChangedListener {
    private static final long serialVersionUID = 1L;
    protected Options options;
    private  Locale locale;
    private static final String DEFAULT_PATTERN = "yyyy/MM/dd";
    private String datePattern=DEFAULT_PATTERN;
    private  ObjectMapper objectMapper = new ObjectMapper();
    private IModel<DateRange> dateRangeModel= new Model<>();
    private String startLabel="Start";
    private String endLabel="End";
    public AjaxDateRangePicker(String id) {
        super(id);
        this.options = new Options();
    }
    public AjaxDateRangePicker(String id ,IModel<DateRange> dateRangeModel)  {
        super(id);
        this.options = new Options();
        this.dateRangeModel=dateRangeModel;
    }

    public AjaxDateRangePicker(String id, Options options) {
        super(id);
         this.options = options;
         locale =null;
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        this.add(this.newWidgetBehavior(this.getMarkupId()));
    }


    @Override
    public void onBeforeRender(JQueryBehavior jQueryBehavior) {

    }

    @Override
    public void onConfigure(JQueryBehavior jQueryBehavior) {
        Options messages = new Options();
        options.set("startLabel", Options.asString(startLabel))
                .set("endLabel", Options.asString(endLabel));
        jQueryBehavior.setOption("calendarButton", true)
                .setOption("clearButton", true)
                .setOption("format", Options.asString(datePattern))
                .setOption("messages", messages);
        if(dateRangeModel.getObject()!=null) {
            Options range = new Options();
            if(dateRangeModel.getObject().startDate!=null){
                LocalDate starDate
                        = dateRangeModel.getObject().startDate.toInstant().
                        atZone(ZoneId.of("GMT+8")).toLocalDate();
                range.set("start", String.format("new Date(%s,%s,%s)",starDate.getYear()
                        ,starDate.getMonthValue(),starDate.getDayOfMonth()));
            }
            if(dateRangeModel.getObject().endDate!=null){
                LocalDate endDate
                        = dateRangeModel.getObject().startDate.toInstant().
                        atZone(ZoneId.of("GMT+8")).toLocalDate();
                range.set("end", String.format("new Date(%s,%s,%s)",endDate.getYear()
                        ,endDate.getMonthValue(),endDate.getDayOfMonth()));
            }
        }
    }

    @Override
    public void onValueChanged(IPartialPageRequestHandler iPartialPageRequestHandler) {
        System.out.println(dateRangeModel.getObject().startDate);
    }

    @Override
    public JQueryBehavior newWidgetBehavior(String selector) {
        IValueChangedListener listener = new IValueChangedListener() {
            private static final long serialVersionUID = 1L;

            public void onValueChanged(IPartialPageRequestHandler handler) {
               String jsonStr = RequestCycleUtils.getPostParameterValue("value").toString();
                try {
                   DateRange dateRange   = objectMapper.readValue(jsonStr, DateRange.class);
                   dateRangeModel.setObject(dateRange);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                AjaxDateRangePicker.this.onValueChanged(handler);
            }
        };
        return new DateRangePickerBehavior("#"+selector, this.options, listener);
    }
}

enum TARGET{
    start,
    end
}

