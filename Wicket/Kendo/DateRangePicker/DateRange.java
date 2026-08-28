package local.p9x.Ui.Wicket.Kendo.DateRangePicker;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.wicket.util.io.IClusterable;

import java.util.Date;

public class DateRange implements IClusterable {
    @JsonProperty("start")
    Date startDate;
    @JsonProperty("end")
    Date endDate;
    @JsonProperty("target")
    TARGET target;

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public TARGET getTarget() {
        return target;
    }

    public void setTarget(TARGET target) {
        this.target = target;
    }
}
