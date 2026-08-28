package local.p9x.Ui.Wicket.FaFaIcon;


import org.apache.commons.lang3.StringUtils;
import org.apache.wicket.markup.head.CssReferenceHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.request.resource.PackageResourceReference;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class FaFaConfig implements Serializable {
   // FaFaIcon faIcon =null;
   // int version = 6;
    Map<String, String> config= new HashMap<>();
    Set<String> brands = Arrays.stream(FaFaBrand.values())
            .map(x -> x.name().replace("_", "-"))
            .collect(Collectors.toSet());

/*    public   FaFaConfig(FaFaIcon icon){
        config.clear();
        config.put("pefixes",icon.getPefixes());
        config.put("size", icon.getSize());
        config.put("main", icon.getMain());
    }*/
    public   FaFaConfig(String main){
        config.clear();
       // config.put("pefixes",icon.getPefixes());
        if (brands.contains(main)) {
            this.brands();
        } else {
            this.soild();
        }
        config.put("size", "fa-lg");
        config.put("main", main);
    }
    public   FaFaConfig(){
        config.clear();
    }


    public FaFaConfig regular(){
        if(FaFaVersion.VERSION.getVersion()==6){
            config.put("pefixes","fa-regular");
        }else if(FaFaVersion.VERSION.getVersion()==5){
            config.put("pefixes","far");
        }else{
            config.put("pefixes","fa");
        }
        //  pefixes ="fa-regular";
        return FaFaConfig.this;
    }
    public FaFaConfig soild(){
        if(FaFaVersion.VERSION.getVersion()==6){
            config.put("pefixes","fa-solid");
        }else if(FaFaVersion.VERSION.getVersion()==5){
            config.put("pefixes","fas");
        }else{
            config.put("pefixes","fa");
        }
       ;
        return FaFaConfig.this;
    }
    public FaFaConfig brands(){

        if(FaFaVersion.VERSION.getVersion()==6){
            config.put("pefixes","fa-brands");
        }else if(FaFaVersion.VERSION.getVersion()==5){
            config.put("pefixes","fab");
        }else{
            config.put("pefixes","fa");
        }
        ;
        return FaFaConfig.this;
    }


    public FaFaConfig sizeXS(){
        config.put("size","fa-xs");
//        suffix += " fa-xs ";
        return FaFaConfig.this;
    }
    public FaFaConfig sizeSm(){
        config.put("size","fa-sm"); // suffix += " fa-sm ";
        return FaFaConfig.this;
    }
    public FaFaConfig sizeLg(){
        config.put("size","fa-lg");
        return FaFaConfig.this;
    }
    public FaFaConfig size2X(){
        config.put("size","fa-2x");
        return FaFaConfig.this;
    }
    public FaFaConfig size3X(){
        config.put("size","fa-3x");
        return FaFaConfig.this;
    }
    public FaFaConfig size4X(){
        config.put("size","fa-4x");
        return FaFaConfig.this;
    }
    public FaFaConfig size5X(){
        config.put("size","fa-5x");
        return FaFaConfig.this;
    }

    public FaFaConfig sizeX(int x){
        config.put("size","fa-"+x+"x");
        return FaFaConfig.this;
    }

    public FaFaConfig size(int x){
        config.put("size",String.format("fa-%sx",x));
        // suffix += String.format(" fa-%sx ",x);
        return FaFaConfig.this;
    }
    public FaFaConfig size(String sizeStr){
        config.put("size",sizeStr);
        // suffix += String.format(" fa-%sx ",x);
        return FaFaConfig.this;
    }
    public FaFaConfig sizeXL(){
        config.put("size","fa-xl");
        // suffix += " fa-xl ";
        return FaFaConfig.this;
    }
    public FaFaConfig size2XL() {
        config.put("size","fa-2xl");
        // suffix += " fa-2xl ";
        return FaFaConfig.this;
    }

    public FaFaConfig spin() {
        config.put("spin","fa-spin");
        // suffix += " fa-spin ";
        return FaFaConfig.this;
    }
    public FaFaConfig rotate90() {
        config.put("rotate","fa-rotate-90");
        //  suffix += " fa-rotate-90 ";
        return FaFaConfig.this;
    }
    public FaFaConfig rotate180() {
        config.put("rotate","fa-rotate-180");
        //  suffix += " fa-rotate-180 ";
        return FaFaConfig.this;
    }
    public FaFaConfig rotate270() {
        config.put("rotate","fa-rotate-270");
        //  suffix += " fa-rotate-270 ";
        return FaFaConfig.this;
    }

    public FaFaConfig color(String cssColor) {
        config.put("color",cssColor);
        return FaFaConfig.this;
    }
    public FaFaConfig fixedWidth() {
        config.put("fixedWidth","fa-fw");
        return FaFaConfig.this;
    }

    public FaFaConfig other(String otherCss) {
        config.put("other",otherCss);
        return FaFaConfig.this;
    }

    @Override
    public String toString() {
        String result =String.format(" %s ",String.join(" ", config.values()));
        return result ;
    }

    public String toHtml(String otherCss) {
        return String.format("<i class=' %s '></i> ",toString(otherCss));
    }

    public  FaFaConfig shadow(){
        config.put("shadow","icon-shadow");
        return this;
    }
    public String toHtml() {
        return String.format("<i class=' %s '></i> ",this);
    }
    public String toString(String otherCss) {
        config.put("otherCss",otherCss);
        return toString();
    }
    public String empty() {

        return "";
    }
    public FaFaConfig fade() {
        config.put("fade","fa-fade");
        return FaFaConfig.this;
    }
    public FaFaConfig beat() {
        config.put("fade","fa-beat");
        return FaFaConfig.this;
    }
    public FaFaConfig beatFade() {
        config.put("fade","fa-beat-fade");
        return FaFaConfig.this;
    }
    public FaFaConfig bounce() {
        config.put("bounce","fa-bounce");
        return FaFaConfig.this;
    }
    public FaFaConfig flip() {
        config.put("flip","fa-flip");
        return FaFaConfig.this;
    }
    public FaFaConfig shake() {
        config.put("shake","fa-shake");
        return FaFaConfig.this;
    }

    public String getOther() {
        return this.config.get("other");
    }
    public String stackIcon(FaFaConfig insideIcon){
       String thisSize=this.config.get("size");
       /* if("fa-lg".equals(this.config.get("size"))){
            this.config.put("size","fa-stack-1x");
        }else{
            this.config.put("size","fa-stack-2x");
        }*/
        this.config.put("size","fa-stack-2x");
        insideIcon.size("fa-stack-1x");
        if(StringUtils.isEmpty(insideIcon.getOther())){
            insideIcon.other("fa-inverse");
        }
        String result = String.format("<span class='fa-stack %s '><i class='%s'></i><i class='%s'></i></span>",
                thisSize  ,this,insideIcon);
        //insideIcon.restData();
        return result ;
    }

    public static void installResource(IHeaderResponse response ) {
        if(FaFaVersion.VERSION.getVersion()==5){
            response.render(CssReferenceHeaderItem
                    .forReference(new PackageResourceReference(FaFaConfig.class, "font-awesome5/css/all.min.css")));
            response.render(CssReferenceHeaderItem
                    .forReference(new PackageResourceReference(FaFaConfig.class, "font-awesome5/css/v4-shims.min.css")));
        }else if(FaFaVersion.VERSION.getVersion()==6){
            response.render(CssReferenceHeaderItem
                    .forReference(new PackageResourceReference(FaFaConfig.class, "font-awesome6/css/all.min.css")));
            response.render(CssReferenceHeaderItem
                    .forReference(new PackageResourceReference(FaFaConfig.class, "font-awesome6/css/v5-font-face.min.css")));
            response.render(CssReferenceHeaderItem
                    .forReference(new PackageResourceReference(FaFaConfig.class, "font-awesome6/css/v4-shims.min.css")));
        }
    }


}
