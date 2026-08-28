package local.p9x.Ui.Wicket.AjaxDropDownTree;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public interface ITreeNode {
    @JsonProperty("value")
    Long getValue();
    ITreeNode getParent();
    @JsonProperty("children")
    List getChildren();
    @JsonProperty("name")
    String getDisplayName();
    @JsonProperty("disabled")
    default boolean isDisabled() {return false;}

}
