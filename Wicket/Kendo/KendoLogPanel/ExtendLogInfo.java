package local.p9x.Ui.Wicket.Kendo.KendoLogPanel;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import local.p9x.shareLib.wicket.log.entity.LogInfo;



@MappedSuperclass
public class ExtendLogInfo extends LogInfo {

    @Column(length = 1024)
    String remark;
    @Override
    public Long getId() {
        return null;
    }

    @Override
    public void setId(Long aLong) {

    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
